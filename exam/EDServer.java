

import java.io.*;
import java.net.*;

/**
 *
 *
 *
 *
 *
 */

public class EDServer implements Runnable {

    private static final int EDCLIENTPORT = 15001;




    public void run() {


    }



    public static void main(String Argv[]) throws Exception {



	// comment the below out eventually :

	
	if (Argv.length == 0) {
	    System.out.println("usage: java EDServer ipaddress");
	    System.exit(-1);
	}


	// how to setup a TCP connection
	InetAddress IP = InetAddress.getByName(Argv[0]);
	Socket socket = new Socket(IP, EDCLIENTPORT);
	// could also have been :
	// Socket socket = new Socket(Argv[0], EDCLIENTPORT);
	


	// how to write strings to a tcp connection
	BufferedReader inbuf = new BufferedReader(new InputStreamReader(socket.getInputStream()));
	DataOutputStream outbuf = new DataOutputStream(socket.getOutputStream());
	// reads until the end of line... see API for BufferedReader
	String fromsocket = inbuf.readLine();
	// writes a string 
	outbuf.writeBytes(fromsocket);




	// how to read raw bytes from a socket
	int size = 20;
	DataInputStream dbuf = new DataInputStream(socket.getInputStream());
	byte[] classBytes = new byte[size];
	dbuf.read(classBytes,0,size);


	
	// how to write raw bytes to a socket
	DataOutputStream dout = new DataOutputStream(socket.getOutputStream());
	dout.write(classBytes,0,size);


    }


}

