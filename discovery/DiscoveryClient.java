
package qed.discovery;

import java.util.*;

import net.sourceforge.jpcap.net.*;
import net.sourceforge.jpcap.capture.*;

import qed.client.QEDClient;
import qed.iface.*;
import qed.util.*;
import qed.network.*;
import qed.sphere.*;

/**
 * The Discovery Client listens for spheres and tells the panapoly
 * about them.
 */
public class DiscoveryClient extends EventObject implements Runnable,  RawPacketListener {
    
    // -1 := listen indefinitly
    private int PACKET_COUNT = -1;
    // port packets will be comming from
    private static final String SRCPORT = "4999"; 
    // the specific packets we are looking for
    
    //private static final String FILTER = "udp and ip broadcast and src port " + SRCPORT;
    private static final String FILTER = " ";
    private final String device;
    private Vector listeners;
    private Vector connectedNetworks;
    private Hashtable spheres;
    private Set justSpheres;
    private SphereManager sphereMgr;
    
    private long sphereTimeout = 10000; //timeout networks in 10 secs
    private long sphereRenotification = 10000; // 10 seconds
    
    private DiscoveryMessage disMsg = new DiscoveryMessage();
    
    public SyncPacketCapture pc;
    public SphereNotifier sn;
    private WirelessConfig wl;
    public Thread ct;
    boolean die = false;

    public DiscoveryClient(String _d) {
	super(new Object());
	device = _d;
	spheres = new Hashtable();
	justSpheres = spheres.keySet();
	sphereMgr = new SphereManager();
	connectedNetworks = new Vector();
	listeners = new Vector();
	wl = new WirelessConfig(device);
	P80211.initHash();
  }


    public void close() {
	if(die==false) {
	       die=true;
	    //pc.close();
	    //sn.close();
	    //wl.setMonitor(false);
	}
    }
    

  /**
   * Part of the Runnable interface. This will setup and start the
   * Discovery client listening for packets specified by FILTER.
   */
    public void run() {
		try {


	    die = false;
	    
	    
	    wl.setMonitor(true);
	    	    pc = new SyncPacketCapture();
	    
	    sn = new SphereNotifier(sphereRenotification);
	    sn.addListener(this);
	    (new Thread(sn)).start();
	    System.out.println("Opening Device: " + device);
	    pc.open(device, 512, true, 1000); //512 is snaplen, 1000 is timeout
	    
	    pc.setFilter(FILTER, true);
	    
	    pc.addRawPacketListener(this);
	    
	    
	    while(!die) {
		System.out.println("Capturing " + PACKET_COUNT);
		pc.capture(PACKET_COUNT);
	    
	    }

	    System.out.println("PC.isstopped = " + pc.isstopped);
	    
	    ct = pc.ct;
	    
	    pc = null;
	    System.gc();
	    System.runFinalization();
	    wl.setMonitor(false);
	    
	
	  
	    byte srcmac[] = new byte[] {0,1,2,3,4,5};
	    
	    //Network panoplynet = new Network(1,new String("panoply"),1,srcmac);
	    //panoplynet.setManaged(false);
	    //panoplynet.setWEP(false);
	    //sphereMgr.addLocalSphere(panoplynet);
	    //System.out.println(panoplynet.toString());
	    //disMsg.set(sphereMgr.getLocalSpheres());
	    
	    //notifyListeners();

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
	long t = (new Date()).getTime();
	Network tmp;
        if(packet !=null) {
	    Network sphere = processPacket(packet);

	    if(sphere==null) return;
	    
	    
	    if (!sphereMgr.containsLocalSphere(sphere)) {
		//new network detected!
		sphereMgr.addLocalSphere(sphere);
	    //connectedNetworks = disMsg.get();
	    }
	    else sphereMgr.touchLocalSphere(sphere);
	}
	// clean up spheres list

	try {
	    for (Enumeration e = sphereMgr.getLocalSpheres().elements(); e.hasMoreElements();) {
		tmp = ((Network)e.nextElement());
		if ((t - tmp.getTime()) > sphereTimeout) {
		    sphereMgr.delLocalSphere(tmp);
		}
	    }
	}
	catch (Exception e) {
	    e.printStackTrace();
	}
	
	disMsg.set(sphereMgr.getLocalSpheres());
	notifyListeners();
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
		byte[] packetdata = new byte[frame.length-4];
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

		//		    System.out.println(P80211.dissect(frame));

		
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
				//				System.out.println(ViewBytes.viewBytes(frame,16));
				if(frame.length>302) {
				    if(network[240]==53 && network[241]==1 && network[242] == 2) {
					sphereMgr.setDHCPSphere(srcMac);
				    }
				    //				    else if(network[240] == 53) System.out.println(network[240]+":"+network[241]+":"+network[242]);
				}

				if(((String)data[3]).matches(".*QED.*")) {
				    System.out.println(packet.getDroplen());
				    System.out.println(frame.length);
				    System.out.println("Found QED net.");
				    //System.out.println(((String) data[3]).length() - ((String)data[3]).indexOf("QED"));
			            //System.out.println(ViewBytes.viewBytes(frame,16));		
		}
				//if(((String)data[3]).matches(".*QED.*"))
				//  return (new Network(0,new String((String) data[3] + (String) data[2])));
				//else 
				return null;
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
		    String IBSS = P80211.getTaggedParam(frame,36,P80211.TAG_IBSS_PARAMETER);
		    
		    byte[] ssid=new byte[length];
		    
		    if(38+length<frame.length)
			{
			    System.arraycopy(frame, 38, ssid, 0, length);
			}
		    
		    data[1]=MognetUtils.getHex(srcMac);
		    data[2]=MognetUtils.getHex(destMac);
		    data[3]=new String(ssid);
		    net = new Network(1,(String) data[3],
				      (new Integer(channel)).intValue(),srcMac);
		    net.setManaged(IBSS.length() < 1 ? true : false);
		    net.setWEP(wepenabled == 1 ? true : false);
		     return net;
		    
		default:
		    data[1]=new String();
		    data[2]=data[1];
		    data[3]=data[1];
		    break;
				
		}
		return null;
	}


}

class SphereNotifier implements Runnable {
    long notifySphereTimeout = 0;
    DiscoveryClient dc = null;
    boolean die = false;
    public SphereNotifier(long notificationInterval) {
	notifySphereTimeout = notificationInterval;
    }
    
    public void addListener(DiscoveryClient client) {
	dc = client;
    }
    
    public void close() {
	die = true;
    }
    
    public void run() {
	while(!die) {
	    try {
	    Thread.sleep(notifySphereTimeout);
	    } catch (Exception e){e.printStackTrace();}
	    if(!die) if(dc!=null) dc.rawPacketArrived(null);
	}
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
