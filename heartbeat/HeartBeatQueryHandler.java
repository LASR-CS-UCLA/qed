package qed.heartbeat;

import java.lang.*;
import java.net.*;
import java.io.*;

public class HeartBeatQueryHandler extends Thread {
    DatagramPacket packet;
    byte[] payload;

    HeartBeatQuery query;

    public HeartBeatQueryHandler(DatagramPacket packet_) {
	packet = packet_;

	setDaemon(true);
	start();
    }
    
    public void run() {
	payload = packet.getData();
	query = new HeartBeatQuery(payload);

	//deal with the query;
	
    }

}
