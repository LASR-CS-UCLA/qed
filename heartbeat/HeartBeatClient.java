import java.security.*;
import java.security.interfaces.*;
import java.security.spec.*;
import java.io.*;
import java.lang.*;
import java.math.*;
import java.net.*;

public class HeartBeatClient {

    static final int destinationPort = 5555;
    static final int packetBufferSize = 2048;

    //    static final String broadcastIP = "131.179.192.255";

    static final long timeout = 3000;

    public static void main(String[] args) {
	System.out.println("Starting Main");

	//	final InetAddress broadcast = 
	//  InetAddress.getByName(broadcastIP);

	DatagramSocket socket = null;
	DatagramPacket packet;
	byte[] payload = new byte[packetBufferSize];
	HeartBeatMessage message;

	HeartBeatMessageNotary notary = new HeartBeatMessageNotary();
	HeartBeatClientTimer timer = new HeartBeatClientTimer(timeout);

	InetAddress[] revoked;
	InetAddress[] added;

	int seqNum;
	
	notary.loadPublicKey("rsa");

	try {
	    socket = new DatagramSocket(destinationPort);
	} 
	catch(IOException e) {
	    e.printStackTrace();
	    System.exit(-1);
	}
	
	packet = new DatagramPacket(payload, packetBufferSize);
	timer.start();
	
	while(true) {
	    try {
		socket.receive(packet);
		timer.reset();
	    }
	    catch(IOException e) {
		e.printStackTrace();
		continue;
	    }
	    
	    payload = packet.getData();
	    message = new HeartBeatMessage(payload);
	    
	    if(notary.verify(message)) {
		System.out.println(message.toString());
		
		if(message.getPacketRevoked() > 0) {
		    revoked = message.getRevokedAddresses();
		    for(int i = 0; i < revoked.length; ++i) {
			//System.out.println("Revoking: " + 
			//revoked[i].getHostAddress());
		    }
		}
		if(message.getPacketAdded() > 0) {
		    added = message.getAddedAddresses();
		    for(int i = 0; i < added.length; ++i) {
			//System.out.println("Announced: " +
			//added[i].getHostAddress());
		    }
		}
		
	    }
	    else{
		System.err.println("Invalid signature!\n");
	    }

	}
    }

    public void handlePacket(DatagramPacket packet) {
	
    }
}
