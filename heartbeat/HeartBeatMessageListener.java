package qed.heartbeat;

import java.security.*;
import java.security.interfaces.*;
import java.security.spec.*;
import java.io.*;
import java.lang.*;
import java.math.*;
import java.net.*;

public class HeartBeatMessageListener extends Thread {
    DatagramSocket socket = null;

    static final long timeout = 3000;

    public HeartBeatMessageListener(int messagePort) {
	try {
	    socket = new DatagramSocket(messagePort);
	} 
	catch(IOException e) {
	    e.printStackTrace();
	    System.exit(-1);
	}
    }

    public void run() {

    }


    public void receive(DatagramPacket packet) {
	try {
	    socket.receive(packet);
	}
	catch(IOException e) {
	    e.printStackTrace();
	}
    }

}
