
package qed.discovery;

import java.util.Vector;
import java.util.Hashtable;
import java.util.Date;
import java.util.EventObject;
import net.sourceforge.jpcap.net.*;
import net.sourceforge.jpcap.capture.*;
import qed.client.QEDClient;


/**
 * The Discovery Client listens for spheres and tells the panapoly
 * about them.
 */
public class DiscoveryClient extends EventObject implements Runnable,  PacketListener {

  // -1 := listen indefinitly
  private static final int PACKET_COUNT = -1;
  // port packets will be comming from
  private static final String SRCPORT = "4999"; 
  // the sepcific packets we are looking for
  private static final String FILTER = "udp and ip broadcast and src port " + SRCPORT;

  private final String device;
  private Vector listeners;
  private Vector connectedNetwork;
  private Hashtable spheres;
  private long sphere_timeout = 10000;


  public DiscoveryClient(String _d) {
    super(new Object());
    device = _d;
    spheres = new Hashtable();
    connectedNetwork = new Vector();
    listeners = new Vector();
  }


  /**
   * Part of the Runnable interface. This will setup and start the
   * Discovery client listening for packets specified by FILTER.
   */
  public void run() {
    try {
      PacketCapture pc = new PacketCapture();

      System.out.println("Opening Device: " + device);
      pc.open(device, true);

      pc.setFilter(FILTER, true);

      //      pc.addPacketListener(new PacketHandler());
      pc.addPacketListener(this);

      pc.capture(PACKET_COUNT);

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
  public void packetArrived(Packet packet) {
    // we know it must be a UDP packet because of the filter.

    UDPPacket udpP = (UDPPacket) packet;
    byte[] data = new byte[udpP.getUDPData().length -20];
    System.arraycopy( udpP.getUDPData(), 20, data, 0, data.length);
    //System.out.println("");
    //    System.out.println("Packet: " + udpP.toColoredString(true));
    //System.out.println("Data: " + new String(data) + ".");

    String sphere = new String(data);
    //    System.out.println("Data: " + sphere);
    long t = (new Date()).getTime();
    Long l = new Long(t);


    if (spheres.get(sphere) == null) {
      System.out.println("New network (" + sphere + ") detected, notifying client...");
      spheres.put(sphere,l);
      //      connectedNetwork.add(sphere);
    }
    else if ( !connectedNetwork.contains(sphere) &&
	      (t - ((Long) spheres.get(sphere)).longValue() >= sphere_timeout))  {
      System.out.println("Seen the same network... > than 10 seconds... notifying listerns");
      spheres.put(sphere,l);
    }

    // clean out the spheres vector...

    System.out.print(".");
    
  }


  /**
   * Get the sphere timeout
   * @returns time between renotifications
   */
  public long getSphereTimeout() { return sphere_timeout; }
  /**
   * Set hte sphere timeout
   * @param t is the time between renotifications
   */
  public void setSphereTimeout(long t) { sphere_timeout = t;}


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
  public void addDiscoveryListener(QEDClient q) { listeners.add(q); }

  /**
   * Unregister a listener.
   *
   * @param el is the listener to unregister
   */
  public void removeDiscoveryListener(QEDClient q) { listeners.remove(q); }

  /**
   * Call this once we see a new network
   *
   * @param s network name to pass to the QEDClient
   */
  public void notifyListeners(String s) {
    for (int i = 0; i < listeners.size(); i++) {
      QEDClient q = (QEDClient) listeners.elementAt(i);
      //q.handleDiscoveryEvent(s);
      System.out.println("Sending Discovery Event: Found network " + s);
    }
  }

  /**
   * EventObject's getSource implementation returns self as source
   *
   * @returns this source
   */
  public Object getSource() { return this; }

  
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
		
		System.out.println("");
		System.out.println("----- data length should be: " + (udpP.getUDPData().length -20));

		System.out.println("Data: " + new String(udpP.getUDPData()));

		System.out.println("Data: " + udpP.toColoredString(true));

		System.out.println("Realy Data: " + new String(data) + ".");
		
  }

}


*/
