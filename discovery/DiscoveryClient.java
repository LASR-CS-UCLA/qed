
package qed.discovery;

import java.util.Vector;
import java.util.Hashtable;
import java.util.Set;
import java.util.Date;
import java.util.EventObject;

import net.sourceforge.jpcap.net.*;
import net.sourceforge.jpcap.capture.*;

import qed.client.QEDClient;
import qed.iface.*;
import qed.util.*;
import qed.network.*;


/**
 * The Discovery Client listens for spheres and tells the panapoly
 * about them.
 */
public class DiscoveryClient extends EventObject implements Runnable,  RawPacketListener {
    
    // -1 := listen indefinitly
    private static final int PACKET_COUNT = 10;
    // port packets will be comming from
    private static final String SRCPORT = "4999"; 
    // the sepcific packets we are looking for
    
    //private static final String FILTER = "udp and ip broadcast and src port " + SRCPORT;
    private static final String FILTER = " ";
    private final String device;
    private Vector listeners;
    private Vector connectedNetworks;
    private Hashtable spheres;
    private Set justSpheres;
    private long sphereTimeout = 10000; // 10 secs 
    private long sphereRenotification = 10000; // 10 seconds
    
    private DiscoveryMessage disMsg = new DiscoveryMessage();
    
    public PacketCapture pc;
    private WirelessConfig wl;

    boolean die = false;

    public DiscoveryClient(String _d) {
	super(new Object());
	device = _d;
	spheres = new Hashtable();
	justSpheres = spheres.keySet();
	connectedNetworks = new Vector();
	listeners = new Vector();
	wl = new WirelessConfig(device);
	P80211.initHash();
  }


    public void close() {

	die=true;
    }
    

  /**
   * Part of the Runnable interface. This will setup and start the
   * Discovery client listening for packets specified by FILTER.
   */
    public void run() {
	try {
	    die = false;
	    wl.setMonitor(true);
	    pc = new PacketCapture();
	    
	    System.out.println("Opening Device: " + device);
	    pc.open(device, true);
	    
	    pc.setFilter(FILTER, true);
	    
	    pc.addRawPacketListener(this);
	    
	    while(!die) {
		
		pc.capture(PACKET_COUNT);

	    }
	    
	    System.out.println("Discovery agent closing.");
	    wl.setMonitor(false);
	}
    catch (CaptureDeviceOpenException cdoE) {
      System.out.println("Invalid device name passed to Mognet.");
      System.out.println("Check device name and status.");
      cdoE.printStackTrace();
    }
    catch (CapturePacketException cpE) {
      System.out.println("Device not available.");
      System.out.println("Try 'ifconfig "+device+" up' and re-run Discovery Client.");
      cpE.printStackTrace();
    }
    catch (InvalidFilterException ife) {
      System.out.println("Invalid Filter Expression");
      ife.printStackTrace();
    }

  }



  /**
   * Implements the PacketListener interface.
   */
    public void rawPacketArrived(RawPacket packet) {
	//	System.out.println(ViewBytes.viewBytes(packet.getData(),8));  
        Network foo = processPacket(packet);
	if(foo==null) return;
	
	String sphere = foo.toString();
	//    System.out.println("Data: " + sphere);
	long t = (new Date()).getTime();
	Long l = new Long(t);


	if (spheres.get(sphere) == null) {
	    //new network detected!
	    spheres.put(sphere,l);
	    disMsg.set(new Vector(justSpheres));
	    notifyListeners();
	    //connectedNetworks = disMsg.get();
	}
	else if ( !connectedNetworks.contains(sphere) &&
		  (t - ((Long) spheres.get(sphere)).longValue() >= sphereRenotification))  {
	    spheres.put(sphere,l);
	    disMsg.set(new Vector(justSpheres));
	    notifyListeners();
	    //connectedNetworks = disMsg.get();
	}
	
	
	// clean up spheres list
	// NEED TO OPTIMIZE THE BELOW!!!  TOO MUCH OVERHEAD!!!
	try {
	    Vector removeMe = new Vector();
	    Object [] sa = justSpheres.toArray();
	    for (int i = 0; i < sa.length; i++) {
		if (t-((Long) spheres.get((String) sa[i])).longValue() > sphereTimeout &&
		    !connectedNetworks.contains((String) sa[i])) {
		    removeMe.add(sa[i]);
		}
	    }
	    for (int i = 0; i < removeMe.size(); i++) {
		spheres.remove(removeMe.elementAt(i));
	    }
	}
	catch (Exception e) {
	    e.printStackTrace();
	}
	
	
	
    }


  /**
   * Get the sphere timeout
   * @return time until sphere is removed from list
   */
  public long getSphereTimeout() { return sphereTimeout; }
  /**
   * Set the sphere timeout
   * @param t time until sphere is removed from list
   */
  public void setSphereTimeout(long t) { sphereTimeout = t;}
	
  /**
   * Get the sphere renotification
   * @return time between renotifications
   */
  public long getSphereRenotification() { return sphereRenotification; }
  /**
   * Set the sphere renotification
   * @param t is the time between renotifications
   */
  public void setSphereRenotification(long t) { sphereRenotification = t;}
	



  /**
   * Run stand alone
   */
  public static void main(String[] args) {
    if (args.length == 0) {
      System.out.println("Usage: java DiscoveryClient device");
      System.exit(1);
    }
    DiscoveryClient dc = new DiscoveryClient(args[0]);
    dc.run();
  }




  //
  // All the EventObject Stuff
  //




  /**
   * Register a listener. This should be done by QEDClient.
   *
   * @param el is the listner to register
   */
  //public void addDiscoveryListener(QEDClient q) { listeners.add(q); }
	public void addDiscoveryListener(Object q) { listeners.add(q); }

  /**
   * Unregister a listener.
   *
   * @param el is the listener to unregister
   */
	//  public void removeDiscoveryListener(QEDClient q) { listeners.remove(q); }
  public void removeDiscoveryListener(Object q) { listeners.remove(q); }

  /**
   * Call this once we see a new network
   *
   * @param s network name to pass to the QEDClient
   */
  public void notifyListeners() {
    for (int i = 0; i < listeners.size(); i++) {
			 Interface q = (Interface) listeners.elementAt(i);
			//QEDClient q = (QEDClient) listeners.elementAt(i);
			q.handleDiscoveryEvent(disMsg);
    }
  }

  /**
   * EventObject's getSource implementation returns self as source
   *
   * @return this source
   */
  public Object getSource() { return this; }

  

public Network processPacket(RawPacket packet)
	{
		byte[] frame		=packet.getData();
		int frameMainType	=(frame[0] & 0x0c) >> 2;

		int frameSubType	=(frame[0] & 0xf0) >> 4;
		int frameType		=(frameMainType << 4) | frameSubType;
		int toDS		=frame[1] & P80211.FLAG_TO_DS;
		int fromDS		=frame[1] & P80211.FLAG_FROM_DS;

		Object[] data		=new Object[4];
		byte[] destMac		=new byte[6];
		byte[] srcMac		=new byte[6];
		Network net;

		//		data[0]			=(String)P80211.subtypeHash.get(new Integer(frameType));

		switch(frameType)
		{
			case P80211.DATA:
			    if(toDS==0 && fromDS==0)
				{
					System.arraycopy(frame, 4, destMac, 0, 6);
					System.arraycopy(frame, 10, srcMac, 0, 6);
				}
				else if(toDS==0 && fromDS==1)
				{
					System.arraycopy(frame, 4, destMac, 0, 6);
					System.arraycopy(frame, 16, srcMac, 0, 6);
				}
				else if(toDS==1 && fromDS==0)
				{
					System.arraycopy(frame, 16, destMac, 0, 6);
					System.arraycopy(frame, 10, srcMac, 0, 6);
				}
				else if(toDS==1 && fromDS==1)
				{
					System.arraycopy(frame, 16, destMac, 0, 6);
					System.arraycopy(frame, 24, srcMac, 0, 6);
				}
				
				data[3]=new String();
				if(frame.length>60) {
				    byte[] network = new byte[frame.length-60];
				    System.arraycopy(frame, 60, network, 0, frame.length-60);
				    data[3]=new String(network);
				    data[1]=new String(srcMac);
				    if(((String)data[3]).matches("QED.*"))
					return (new Network(0,new String((String) data[3] + (String) data[2])));
					else return null;
				}
				
				data[1]=MognetUtils.getHex(srcMac);
				data[2]=MognetUtils.getHex(destMac);
				
				return null;
				
		case P80211.MGT_BEACON:
		    System.arraycopy(frame, 4, destMac, 0, 6);
		    System.arraycopy(frame, 10, srcMac, 0, 6);
		    int length=frame[37] & 0xff;
		    int wepenabled=(frame[1] & P80211.FLAG_WEP) >> 6;
		    String channel = P80211.getTaggedParam(frame,36,P80211.TAG_DS_PARAMETER);
		    byte[] ssid=new byte[length];
		    
		    if(38+length<frame.length)
			{
			    System.arraycopy(frame, 38, ssid, 0, length);
			}
		    
		    data[1]=MognetUtils.getHex(srcMac);
		    data[2]=MognetUtils.getHex(destMac);
		    data[3]=new String(ssid);
		    net = new Network(1,new String((String) data[3]+ P80211.getTaggedParam(frame,36,P80211.TAG_IBSS_PARAMETER)),
				      (new Integer(channel)).intValue());
		    
		    
		default:
		    data[1]=new String();
		    data[2]=data[1];
		    data[3]=data[1];
		    break;
				
		}
		return null;
	}


}







/*
private class Sphere {

private String sphere;
private int time;

public Sphere(String s, int t) {
sphere = s;
time = t;
}

public synchronized String getSphere() {
return sphere;
}
public synchronized void setSphere(String s) {
sphere = s;
}
public synchronized int getTime() {
return time;
}
public synchronized void setTime(int t) {
time = t;
}

}
*/


/**
 * The PacketHandler does all the work. It takes action when a packet
 * is received. What this action is will be determined in a little
 * bit. // should eventually extend eventobject and implement runnable
 */
//class PacketHandler implements PacketListener {
  // a list of all the sphers we have seen recently.
//  private static Vector spheres;

  /**
   * Part of the PackedtListener Interface. Called when packets are
   * received.
   */
/*
	public void packetArrived(Packet packet) {
    // we know it must be a TCP packet because of the filter.
    UDPPacket udpP = (UDPPacket) packet;
		byte[] data = new byte[udpP.getUDPData().length -20];
		System.arraycopy( udpP.getUDPData(), 20, data, 0, data.length);
		
		System.out.println
("");
		System.out.println("----- data length should be: " + (udpP.getUDPData().length -20));

		System.out.println("Data: " + new String(udpP.getUDPData()));

		System.out.println("Data: " + udpP.toColoredString(true));

		System.out.println("Realy Data: " + new String(data) + ".");
		
  }

}


*/
