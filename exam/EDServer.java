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
    private InputStream is;
    private OutputStream os;
    private BufferedReader bin;
	private	DataInputStream din;
    private DataOutputStream dout;
    private ConfPlatformList cpl;

	public EDServer(InetAddress tip) throws Exception {
		targetIP = tip;
		sock = new Socket(targetIP, EDCLIENTPORT);
		is = sock.getInputStream();
		os = sock.getOutputStream();
		bin = new BufferedReader(new InputStreamReader(is));
		din = new DataInputStream(is);
		dout = new DataOutputStream(os);
		loadConfig();
	}

	/** Set up the socket, and initiate communication with 1 target
	*/

    public void run() {
		try {
			dout.writeBytes("SCAN\n");
			
			String line, code;
			
			line = bin.readLine();
			
			if ((line == null) || !line.startsWith("100")) {
				throw new Exception("Expected code 100");
			}
			
			if (line.length() < 5) {
				throw new Exception("Expected platform in code 100");
			}
			
			String platform = line.substring(4);
			System.out.println("Platform read " + platform);
			
			ConfPlatformEntry cpe = cpl.findEntry(platform);
			if (cpe == null) {
				throw new Exception("Platform not found in config");
			}
			
			ListIterator li = cpe.modules.listIterator(0);
			while (li.hasNext()) {
				ConfModuleEntry cme = (ConfModuleEntry)li.next();
				cme.print();
				
				System.out.print("VRFY " + cme.module + " 9999\n");
				dout.writeBytes("VRFY " + cme.module + " 9999\n"); // replace 9999 with module hash (size?)
				
				byte modBytes[] = loadModule("modules/" + platform + "/ED" + cme.module + "Target.class"); // prefetch from disk
				
				line = bin.readLine();
				if (line.startsWith("200")) {
					// send module
					System.out.print("SEND " + cme.module + " " + modBytes.length + "\n");
					dout.writeBytes("SEND " + cme.module + " " + modBytes.length + "\n");
					dout.write(modBytes, 0, modBytes.length); // does not work... buffered stream probably cause
					
					dout.writeBytes("\n");
					
					line = bin.readLine();
					System.out.println(line);
				}
				else if (!line.startsWith("201")) {
					throw new Exception ("Invalid return 2xx");
				}
				// load module
				dout.writeBytes("LOAD " + cme.module + "\n");
				
				// next load module on server
				// then execute module
				// then find return code... if failed, load fail module
				// else continue to next
				
				System.out.println(modBytes.length);
			}
			
			dout.writeBytes("QUIT\n");
			// sock.close();
		}
		catch (Exception e) {
			e.printStackTrace();
		}
    }

	private byte[] loadModule(String fileName) throws Exception {
		System.out.println(fileName);
		File classFile = new File(fileName);

		int length = (int) classFile.length();
		FileInputStream inStream = new FileInputStream(classFile);
		byte[] classBytes = new byte[length];
		inStream.read(classBytes);
		return classBytes;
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
		ConfPlatformEntry cpe = null;
		cpl = new ConfPlatformList();

		str = fBuf.readLine();
		while (str != null) {
			if (!str.startsWith("#")) {
				StringTokenizer strTok = new StringTokenizer(str, " ");
				if (!strTok.hasMoreTokens()) {
					str = fBuf.readLine();
					continue;
				}
				String token = strTok.nextToken();
				if (token.equals("platform")) {
					if (strTok.countTokens() != 1) {
						throw new Exception("Error in config, platform line");
					}
					token = strTok.nextToken();
					cpe = cpl.newEntry(token);
				}
				else if (token.equals("addmodule")) {
					if (cpe == null) {
						throw new Exception("Error in config, addmodule before platform");
					}
					if (!strTok.hasMoreTokens()) {
						throw new Exception("Error in config, addmodule line");
					}
					token = strTok.nextToken();
					String fail;
					if (strTok.hasMoreTokens()) {
						fail = strTok.nextToken();
					}
					else {
						fail = "";
					}
					cpe.addEntry(token, fail);
				}
			}
			str = fBuf.readLine();
		}
	}

	private class ConfPlatformList {
		private LinkedList platforms;
		
		public ConfPlatformList() {
			platforms = new LinkedList();
		}
		
		public ConfPlatformEntry findEntry(String tag) {
			ListIterator li = platforms.listIterator(0);
			while (li.hasNext()) {
				ConfPlatformEntry cpe = (ConfPlatformEntry)li.next();
				if (cpe.platform.equals(tag)) {
					return cpe;
				}
			}
			return null;
		}
		
		public ConfPlatformEntry newEntry(String tag) {
			ConfPlatformEntry cpe = findEntry(tag);
			if (cpe == null) {
				cpe = new ConfPlatformEntry(tag);
			}
			platforms.add(cpe);
			return cpe;
		}
	}
			
	private class ConfPlatformEntry {
		public LinkedList modules;
		public String platform;
		
		public ConfPlatformEntry(String sPlatform) {
			platform = sPlatform;
			modules = new LinkedList();
		}
		
		public void addEntry(String sModule, String sFail) {
			modules.add(new ConfModuleEntry(sModule, sFail));
		}
		
		public void print() {
			ListIterator li = modules.listIterator(0);
			while (li.hasNext()) {
				((ConfModuleEntry)li.next()).print();
			}
		}
	}
	
	private class ConfModuleEntry {
		public String module;
		public String failmodule;
		
		public ConfModuleEntry(String sModule, String sFail) {
			module = sModule;
			failmodule = sFail;
		}
		
		public void print() {
			System.out.println("Module: " + module + ", Fail: " + failmodule);
		}
	}
}

