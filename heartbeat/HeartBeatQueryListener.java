package qed.heartbeat;

import java.lang.*;
import java.net.*;
import java.io.*;

public class HeartBeatQueryListener extends Thread {
    HeartBeatQueryHandler queryHandler;

    DatagramSocket socket = null;
    DatagramPacket packet;
    
    byte[] payload;
    int packetBufferSize;

    public HeartBeatQueryListener(int queryPort, int packetBufferSize_) {
	packetBufferSize = packetBufferSize_;
	
	try {
	    socket = new DatagramSocket(queryPort);
	}
	catch(IOException e) {
	    e.printStackTrace();
	    System.exit(-1);
	}
    }
    
    public void run() {
	while(true) {
	    payload = new byte[packetBufferSize];
	    packet = new DatagramPacket(payload, packetBufferSize);

	    try {
		socket.receive(packet);
	    }
	    catch(IOException e) {
		e.printStackTrace();
		continue;
	    }

	    new HeartBeatQueryHandler(packet);
	}
    }

}
