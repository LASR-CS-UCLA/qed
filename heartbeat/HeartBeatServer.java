import java.security.*;
import java.security.interfaces.*;
import java.security.spec.*;
import java.io.*;
import java.lang.*;
import java.math.*;
import java.net.*;

public class HeartBeatServer {

    static final int broadcastPort = 5555;
    //    static final String broadcastIP = "131.179.192.255";
    static final String broadcastIP = "131.179.188.255";

    static final int queryPort = 4444;
    static final int queryBufferSize = 2048;

    static final long heartBeatInterval = 1000;

    public static void main(String[] args) {
	InetAddress broadcastAddress = null;

	InetAddress[] added;
	InetAddress[] revoked;
	
	HeartBeatMessageFactory factory;
	HeartBeatMessageSpec messageSpec;
	HeartBeatMessageNotary notary;
	HeartBeatMessage message;

	HeartBeatQueryListener queryListener;
		
	DatagramSocket socket = null;
	DatagramPacket packet;
	
	byte[] payload;

	factory = new HeartBeatMessageFactory();
	messageSpec = new HeartBeatMessageSpec();
	notary = new HeartBeatMessageNotary(loadPrivateKey("rsa"));
	
	try {
	    broadcastAddress = InetAddress.getByName(broadcastIP);
	    socket = new DatagramSocket();
	}
	catch(IOException e) {
	    e.printStackTrace();
	    System.exit(-1);
	}

	revoked = new InetAddress[4];
	added = new InetAddress[2];

	try {
	    revoked[0] = InetAddress.getByName("0.0.0.0");
	    revoked[1] = broadcastAddress;
	    revoked[2] = InetAddress.getByName("134.173.42.99");
	    revoked[3] = InetAddress.getByName("1.2.3.4");
	
	    added[0] = broadcastAddress;
	    added[1] = InetAddress.getByName("255.255.0.1");
	}
	catch(UnknownHostException e) {
	    e.printStackTrace();
	    System.exit(-1);
	}

	// What about largest packet size?
	messageSpec = new HeartBeatMessageSpec(added, revoked);

	queryListener = new HeartBeatQueryListener(queryPort, queryBufferSize);
	queryListener.start();

	while(true) {
	    message = factory.getInstance(messageSpec);
	    //	    System.out.println(message.toString());

	    message = notary.sign(message);
	    payload = message.toBytes();
	    
	    packet = new DatagramPacket(payload, payload.length,
					broadcastAddress, broadcastPort);
	    
	    try {
		socket.send(packet);
	    }
	    catch(IOException e) {
		System.err.println("Failed to send heartbeat.");
		e.printStackTrace();
		continue;
	    }
	    try {
		Thread.sleep(heartBeatInterval);
	    }
	    catch(InterruptedException e) {
	    }
	}
    }
    
    
    public static PrivateKey loadPrivateKey(String namePrefix) {
	File privateKeyFile = new File(namePrefix + "_private");
	File modulusFile = new File(namePrefix + "_modulus");

	FileInputStream privateKeyStream = null;
	FileInputStream modulusStream = null;

	try {
	    privateKeyStream = new FileInputStream(privateKeyFile);
	    modulusStream = new FileInputStream(modulusFile);
	}
	catch(FileNotFoundException e) {
	    e.printStackTrace();
	    System.exit(-1);
	}
	
	int privateKeyLength = (int) privateKeyFile.length();
	int modulusLength = (int) modulusFile.length();

        byte[] privateKeyBytes = new byte[privateKeyLength];
	byte[] modulusBytes = new byte[modulusLength];

	try {
	    if(privateKeyStream.read(privateKeyBytes) != privateKeyLength) {
		System.err.println("Failed to fully read private key!");
		throw new IOException();
	    }
	    if(modulusStream.read(modulusBytes) != modulusLength) {
		System.err.println("Failed to fully read modulus!");
		throw new IOException();
	    }
	}
	catch(IOException e) {
	    e.printStackTrace();
	    System.exit(-1);
	}

	BigInteger privateExp = new BigInteger(new String(privateKeyBytes));
	BigInteger modulus = new BigInteger(new String(modulusBytes));

	RSAPrivateKeySpec privateKeySpec;
	PrivateKey privateKey = null;

	privateKeySpec = new RSAPrivateKeySpec(modulus, privateExp);

	try {
	    privateKey = 
		KeyFactory.getInstance("RSA").generatePrivate(privateKeySpec);
	}
	catch(GeneralSecurityException e) {
	    e.printStackTrace();
	    System.exit(-1);
	}

	return privateKey;
    }
}
