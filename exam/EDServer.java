import java.io.*;
import java.net.*;
import java.util.*;

/** EDServer connects to the target platform and sends appropriate
 *  examination modules to be executed on the target. After examination
 *  it launches the decontamination module
 *
 *
 *
 */

public class EDServer implements Runnable {

    private static final int EDCLIENTPORT = 15001;
    private static final String CONFNAME = "exam.conf";
    private InetAddress targetIP;
    private Socket sock;
    private BufferedReader inbuf;
    private DataOutputStream outbuf;
    private String platform;

	public EDServer(InetAddress tip) {
		targetIP = tip;
	}

	/** Set up the socket, and initiate communication with 1 target
	*/

    public void run() {
		try {
			loadConfig();
			sock = new Socket(targetIP, EDCLIENTPORT);
			inbuf = new BufferedReader(new InputStreamReader(sock.getInputStream()));
			outbuf = new DataOutputStream(sock.getOutputStream());
			outbuf.writeBytes("examplatform?\n");
			platform = inbuf.readLine();
			System.out.println("Got platform " + platform);
			outbuf.writeBytes("done\n");
			sock.close();
		}
		catch (Exception e) {
			e.printStackTrace();
		}
    }

    public static void main(String Argv[]) throws Exception {

	// comment the below out eventually :
	if (Argv.length == 0) {
	    System.out.println("usage: java EDServer ipaddress");
	    System.exit(-1);
	}


	// how to setup a TCP connection
	InetAddress IP = InetAddress.getByName(Argv[0]);
	EDServer ed = new EDServer(IP);
	ed.run();
/*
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
*/

    }

	public void loadConfig() throws Exception {
		File configFile = new File(CONFNAME);
		FileReader fReader = new FileReader(configFile);
		BufferedReader fBuf = new BufferedReader(fReader);
		
		String str;

		str = fBuf.readLine();
		while (str != null) {
			if (!str.startsWith("#")) {
				StringTokenizer strTok = new StringTokenizer(str, " ");
				
				System.out.println(strTok.nextToken());
			}
			str = fBuf.readLine();
		}
	}

}

