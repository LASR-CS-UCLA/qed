package qed.heartbeat;

import java.lang.String;

public class IPAddress {
    //    public static void main(String args[]) throws Exception {
    //	InetAddress addr;
	
    //	addr = InetAddress.getByName("131.2.3.193");

    //	System.out.println(IPAddress.toString(addr.getAddress()));
    //    }

    public static String toString(byte[] rawIP) {
	return ((((int) rawIP[0]) & 0xff) + "." + 
		(((int) rawIP[1]) & 0xff) + "." + 
		(((int) rawIP[2]) & 0xff) + "." + 
		(((int) rawIP[3]) & 0xff) );
    }
}
