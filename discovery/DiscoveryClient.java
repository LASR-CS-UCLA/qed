
package qed.discovery;

import java.util.Vector;
import net.sourceforge.jpcap.net.*;
import net.sourceforge.jpcap.capture.*;



/**
 * The Discovery Client listens for spheres and tells the panapoly
 * about them.
 */
public class DiscoveryClient implements Runnable,  PacketListener {

  // -1 := listen indefinitly
  private static final int PACKET_COUNT = -1;
  // port packets will be comming from
  private static final String SRCPORT = "4999"; 
  // the sepcific packets we are looking for
  private static final String FILTER = "udp and ip broadcast and src port " + SRCPORT;



  private final String device;

  public DiscoveryClient(String _d) {
    device = _d;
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
  
  public void packetArrived(Packet packet) {
    // we know it must be a TCP packet because of the filter.
    UDPPacket udpP = (UDPPacket) packet;
    byte[] data = new byte[udpP.getUDPData().length -20];
    System.arraycopy( udpP.getUDPData(), 20, data, 0, data.length);
    
    System.out.println("");
    System.out.println("Data: " + udpP.toColoredString(true));
    System.out.println("Realy Data: " + new String(data) + ".");
  }
	
  public static void main(String[] args) {
    if (args.length == 0) {
      System.out.println("Usage: java DiscoveryClient device");
      System.exit(1);
    }
    DiscoveryClient dc = new DiscoveryClient(args[0]);
    dc.run();
  }


}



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
