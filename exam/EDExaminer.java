import java.io.*;
import java.net.*;
import java.util.*;

/** EDExaminer connects to the target platform and sends appropriate
 *  examination modules to be executed on the target. After examination
 *  it launches the decontamination module
 *
 *
 *
 */

public class EDExaminer implements Runnable {

    private static final int EDTARGETPORT = 15001;
    private static final String CONFNAME = "exam.conf";

    // command constants
    private static final String SCAN = "SCAN";
    private static final String VRFY = "VRFY";
    private static final String SEND = "SEND";
    private static final String LOAD = "LOAD";
    private static final String QUIT = "QUIT";

    // response constants
    private static final String PLTF = "100"; // platform
    private static final String YSND = "200"; // yes send
    private static final String NSND = "201"; // no send
    private static final String RXOK = "300"; // recieve ok
    private static final String DENY = "401"; // deny module
    private static final String ERRV = "900"; // error during verify parse
    private static final String ERRS = "901"; // error during send parse 1
    private static final String ERRM = "902"; // error during send parse 2
    private static final String ERRL = "903"; // error during load parse
    private static final String ERRR = "904"; // error .. unknown command


    private InetAddress targetIP;
    private Socket sock;
    private InputStream is;
    private OutputStream os;
    private BufferedReader bin;
    private ConfPlatformList cpl;



    public EDExaminer(InetAddress tip) throws Exception {
	targetIP = tip;
	sock = new Socket(targetIP, EDTARGETPORT);
	is = sock.getInputStream();
	os = sock.getOutputStream();
	bin = new BufferedReader(new InputStreamReader(is));
	loadConfig();
    }
    


    /** Set up the socket, and initiate communication with 1 target
     */
    public void run() {
	try {

	    // send the init
	    writeOut(SCAN +"\n");
	    
	    String line = bin.readLine();
	    
	    if ((line == null) || !line.startsWith(PLTF)) {
		throw new Exception("Expected code " + PLTF);
	    }
	    
	    if (line.length() < 5) {
		throw new Exception("Expected platform in code " + PLTF);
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
		
		System.out.print(VRFY + " " + cme.module + " 9999\n");
		writeOut(VRFY + " " + cme.module + " 9999\n"); // replace 9999 with module hash (size?)
		
		byte modBytes[] = loadModule("modules/" + platform + "/ED" + cme.module + "Target.class"); // prefetch from disk
		
		line = bin.readLine();
		if (line.startsWith(YSND)) {
		    // send module
		    System.out.print(SEND + " " + cme.module + " " + modBytes.length + "\n");
		    writeOut(SEND + " " + cme.module + " " + modBytes.length + "\n");
		    os.flush();
		    os.write(modBytes, 0, modBytes.length);
		    os.flush();
		    
		    line = bin.readLine();
		    System.out.println(line);
		}
		else if (!line.startsWith(NSND)) {
		    throw new Exception ("Invalid return 2xx");
		}
		// load module
		writeOut(LOAD + " " + cme.module + "\n");
		

		// next load module on examiner
		// then execute module
		// then find return code... if failed, load fail module
		// else continue to next
		


		
	    }
	    
	    writeOut(QUIT + "\n");
	    // sock.close();
	}
	catch (Exception e) {
	    e.printStackTrace();
	}
    }

    
    /**
     * This simple writes the string we want to the output
     * stream. This is here to make the code look a little cleaner. We
     * can also change how we are writing to the stream.
     *
     * @param string is the string we want to write
     *
     * @throws IOException if something goes wrong
     */
    private final void writeOut(String s) throws IOException {
	os.write(s.getBytes());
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
	    System.out.println("usage: java EDExaminer ipaddress");
	    System.exit(-1);
	}


	InetAddress IP = InetAddress.getByName(Argv[0]);
	EDExaminer ed = new EDExaminer(IP);
	ed.run();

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

