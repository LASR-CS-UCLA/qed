

import java.net.*;

/**
 * Discover server. Broadcasts a UDP packet with this spheres base
 * information.
 */
public class DiscoveryServer implements Runnable  {

  private static final int WAITTIME = 2000;

  private boolean _die = false;
  private final String panapolyBeacon = "panapoly";
  private static final int SRCPORT = 4999;
  private static final String BCAST = "255.255.255.255";
  private static final String DESTHOST = BCAST;

  /**
   * Part of the Runnable interface. This just starts the beacon.
   */
  public void run() {
    try {


      //
      // Open a file and get all the service information
      //



      DatagramSocket ds = new DatagramSocket(SRCPORT);
      ds.setBroadcast(true);
      while (!_die) {
	ds.send(new DatagramPacket(panapolyBeacon.getBytes(),
				   panapolyBeacon.length(),
				   InetAddress.getByName(DESTHOST),
				   SRCPORT));
	Thread.sleep(WAITTIME);
      }
    }
    catch (Exception e) {
      e.printStackTrace();
    }
  }
  
  /**
   * For the controlling thread to tell this one to stop.
   */
  public void die() {
    _die = true;
  }

  public static void main(String argc[]) {
    DiscoveryServer ds = new DiscoveryServer();
    ds.run();
  }

}


