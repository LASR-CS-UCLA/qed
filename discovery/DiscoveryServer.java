
package qed.discovery;


import java.net.*;


/**
 * Discover server. Broadcasts a UDP packet with this spheres base
 * information.
 */
public class DiscoveryServer implements Runnable  {

    private static final int WAITTIME = 2000;
    public int beaconvar = 0;
    private boolean _die = false;
    private String panapolyBeaconbase = "QED-Boelter-3564";
    private String panapolyBeacon;
  private static final int SRCPORT = 4999;
  private static final String BCAST = "255.255.255.255";
  private static final String DESTHOST = BCAST;


  //ServiceEntryList sel;;

  /**
   * Part of the Runnable interface. This just starts the beacon.
   */
  public void run() {
    try {
			
			
      //
      // Open a file and get all the service information or doe fancy
      // ServiceEntry stuff...
      //

	
      DatagramSocket ds = new DatagramSocket(SRCPORT);
      //ds.setBroadcast(true);
      while (!_die) {
	  panapolyBeacon = panapolyBeaconbase +":"+ (beaconvar++);
	  System.out.println(panapolyBeacon);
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


  /**
   * Run independent of higher layers
   */
  public static void main(String argc[]) {
    DiscoveryServer ds = new DiscoveryServer();
    ds.run();
  }

}




	/*
		// I DON"T THINK THIS IS NEEDED
	public void loadConfig() {
	try {
	BufferedReader buf = new BufferedReader(new FileReader("netinfo"));
	}
	catch (Exception e) {
	e.printStackTrace();
	System.out.println("Error opening service info file");
	return;
	}
	
	ServiceEntry se = null;
	sel = new ServiceEntryList();
	
	String line = buf.readLine();
	while (line != null) {
	if (!line.startWith("#")) {
	
	
	// do stuff
	
	
	}
line = buf.readLine();
}

}

private class ServiceEntryList extends LinkedList {
  public ServiceEntry findEntry(String e) {
  ListIterator li = listIterator(0);
while (li.hasNext()) {
  ServiceEntry se = (ServiceEntry)li.next();
if (se.getService().equals(e)) {
  return se;
}

}
return null;
}


}
*/



