
package qed.discovery;


import qed.network.*;

import java.io.*;
import java.net.*;
import java.util.*;
import java.beans.*;


/**
 * Discover server. Broadcasts a UDP packet with this spheres base
 * information.
 */
public class DiscoveryServer implements Runnable  {

    private static final int WAITTIME = 500;
    public int beaconvar = 0;
    private boolean _die = false;
    private String panoplyBeacon = "QED-Boelter-3564";
    
    private static final int SRCPORT = 4999;
    private static final String BCAST = "255.255.255.255";
    private static final String DESTHOST = BCAST;

    private static final String iface = "wlan0"; //pull this out of QED.properties

    private static Network localnet;
    private static InetAddress localadd;
    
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

	NetworkInterface nic = NetworkInterface.getByName(iface);
	Enumeration addresses = nic.getInetAddresses();
	byte []qedheader = (new String("QED")).getBytes();
	localadd = (InetAddress) addresses.nextElement();
	localnet = new Network(0,"QED-Boelter-3564",3);
	localnet.setManaged(false);
	localnet.setWEP(false);
	localnet.setIPSecGateway(localadd);
	
	
	DatagramSocket ds = new DatagramSocket(SRCPORT,localadd);
	ByteArrayOutputStream baos = new ByteArrayOutputStream();
	XMLEncoder xenc = new XMLEncoder(baos);
	baos.write(qedheader,0,qedheader.length);
	xenc.writeObject(localnet);
	
      while (!_die) {
	
	//System.out.println(new String(baos.toByteArray()));
	  ds.send(new DatagramPacket(baos.toByteArray(),
				     panoplyBeacon.length(),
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



