package qed.heartbeat;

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

    static long timeout = 15000;

    public static void main(String[] args) {
	System.out.println("Starting Main");

	timeout = (new Long(args[0])).longValue();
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

	Runtime rt = Runtime.getRuntime(); //runtime object to call iptables

      	int seqNum;
	int exitVal = 0; //exit value from iptables process

	notary.loadPublicKey("keys/rsa");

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
		//System.out.println(message.toString());
		try {
		    if(message.getPacketRevoked() > 0) {
			revoked = message.getRevokedAddresses();
			for(int i = 0; i < revoked.length; ++i) {
			    System.out.println("Revoking: " + 
					       revoked[i].getHostAddress());
			    exitVal = rt.exec("/sbin/iptables -I block -s " +
					      revoked[i].getHostAddress() + 
					      " -j droplog").waitFor();
			    if(exitVal != 0) {
				System.out.println("Error returning from " + 
						   "/sbin/iptables revoke call.");
			    }
			}
		    }
		    if(message.getPacketAdded() > 0) {
			added = message.getAddedAddresses();
			for(int i = 0; i < added.length; ++i) {
			    System.out.println("Now accepting: " +
					       added[i].getHostAddress());
			    exitVal = rt.exec("/sbin/iptables -I block -s " +
					      added[i].getHostAddress() + 
					      " -j ACCEPT").waitFor();
			}
			if(exitVal != 0) {
			    System.out.println("Error returning from " + 
					       "/sbin/iptables accept call.");
			}
		    }
		} catch (Exception e) { e.printStackTrace(); }
		
	    }
	    else{
		System.err.println("Invalid signature!\n");
	    }

	}
    }

    public void handlePacket(DatagramPacket packet) {
	
    }
}
