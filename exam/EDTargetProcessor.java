
import java.io.*;
import java.net.*;
import java.util.*;

/**
 * The EDTargetProcessor does the following in this order.
 * 0: Get 'Prepare to be scanned message'
 * 0.5: Send local platform name
 * 1: Obtains the EDModule name and hash code from the EDExaminer
 * 2: Checks the local cache to see if the modules exists
 * 3: If the modules exists, then continue to 4, otherwise d/l the
 *    module
 * 4: Instantiate the EDModule, and ask it 'what it does'
 * 5: Decide whether to accept the modules or not and let the
 *    EDExaminer know 
 * 6: Run the module
 * 7: goto 1 if sever requests it
 * 8: ????? talk to whoever is controlling this thread ?????
 *
 * At some point this might actually be an interactive processes, so
 * the user can decide whether to accept the ED module or not... or
 * there might be some sort of system policy that determines which
 * modules are acceptable.
 *
 * @author panoply@lasr.cs.ucla.edu
 */
public class EDTargetProcessor implements Runnable {

    private Socket socket;
    private static final String cacheDir = "cache/";
    private String platform;
    private InputStream is;
    private OutputStream os;
    private BufferedReader bin;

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


    public EDTargetProcessor(Socket s, String sPlatform) throws Exception{
	socket = s;
	is = socket.getInputStream();
	os = socket.getOutputStream();
	bin = new BufferedReader(new InputStreamReader(is));
	platform = sPlatform;
    }



    /**
     * Starts the EDTargetProcessor Thread
     */
    public void run() {
	try {
	    beginProcess();
	    socket.close();
	}	
	catch (Exception e) {
	    e.printStackTrace();
	}	
    }


    /**
     * This handles the flow and the main communication with the
     * EDExaminer (i.e. it runs the steps in the class description)
     *
     * @throws Exception if something goes wrong
     */
    private void beginProcess() throws Exception {
	
	EDModule m;

	/*
	 * 0 & 0.5 get initialization and send platform name
	 */
	
	String line, command;
	StringTokenizer strTok;
	
	line = bin.readLine();
	
	if (!line.startsWith(SCAN)) {
	    throw new Exception("EDTargetProcessor: netcomm error... expectin SEND");
	}
	
	System.out.println("Received scan");
	writeOut(PLTF + " " + platform + "\n");
	
	/*
	 * 1 & 2 & 3: get module name and check if we accpet it
	 */
	 
	line = bin.readLine();
	
	while (line != null) {
	    System.out.println("got line: " + line);
	    strTok = new StringTokenizer(line, " ");
	    if (!strTok.hasMoreTokens()) {
		line = bin.readLine();
		continue;
	    }
	    
	    command = strTok.nextToken();
	    
	    if (command.equals(VRFY)) {
		System.out.println("Received verify");
		if (strTok.countTokens() != 2) {
		    writeOut(ERRV + " Incorrect Parameters\n");
		    line = bin.readLine();
		    continue;
		}
		String modName = strTok.nextToken();
		String modHash = strTok.nextToken();
		
		if (moduleExists(modName, modHash)) {
		    writeOut(NSND + " Module Found\n");
		}
		else {
		    writeOut(YSND + " Module Not Found\n");
		}
	    }
	    else if (command.equals(SEND)) {
		System.out.println("Received send");
		if (strTok.countTokens() != 2) {
		    writeOut(ERRS + " Incorrect Parameters\n");
		    line = bin.readLine();
		    continue;
		}
		
		String modName = strTok.nextToken();
		int modSize;
		try {
		    modSize = Integer.parseInt(strTok.nextToken());
		}
		catch (NumberFormatException e) {
		    writeOut(ERRM + " Parse Error\n");
		    line = bin.readLine();
		    continue;
		}
		
		byte modBytes[] = new byte[modSize];

		is.read(modBytes,0,modSize);
		System.out.println("'" + new String(modBytes) + "'");
		writeOut(RXOK + " Receive OK\n"); // Really?
		
	    }
	    else if (command.equals(LOAD)) {
		if (strTok.countTokens() != 1) {
		    writeOut(ERRL + " Incorrect Parameters\n");
		    line = bin.readLine();
		    continue;
		}
		System.out.println("Received load");
		
		String modName = strTok.nextToken();
			
		writeOut(DENY + " Request Denied\n");
	    }
	    else if (command.startsWith(QUIT)) {
		System.out.println("Received quit");
		break;
	    }
	    else {
		System.out.println("Invalid command: " + command);
		writeOut(ERRR + " Invalid Command\n");
	    }
	    
	    line = bin.readLine();
	    
	}
	
	/*
	  boolean acceptModule = true; 	// just accept it for now
	    String moduleSucess;
	    if (!acceptModule) {
		System.out.println("EDTargetProcessor: not accepting module");
		oneByte[0] = 0x0A;
		os.write(oneByte);
		moduleSucess = "0";
	    }
	    else {
		System.out.println("EDTargetProcessor: accepting module and running...");
		oneByte[0] = 0x0B;
		os.write(oneByte);
		moduleSucess = m.start(is,os);
	    }
	    

	    /*
	     * 7 & 8
	    is.read(oneByte);
	    if (oneByte[0] != 0x04 || oneByte[0] != 0x0C) {
		throw new Exception("EDTargetProcessor: netcomm error... expectin 0x0C or 0x04");
	    }
	    System.out.println("EDTargetPRocessor: module return code: " + moduleSucess);

	}
*/

	//	socket.close();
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



    /**
     * This loads the module from the local cache directory and
     * returns an instance of it
     *
     * @param className is the name of the class
     *
     * @return Object a new instance the EDTargetModule
     */
    private Object loadLocalModule(String className) throws Exception {

	// first read in the file
	File classFile;
	try {
	    classFile = new File(cacheDir + "ED" + className + "Target.class");
	}
	catch (NullPointerException e) {
	    e.printStackTrace();
	    System.out.println("EDTargetProcessor: Invalid path name: " + cacheDir + className);
	    throw new FileNotFoundException("EDTargetProcessor: Somethings wrong. Class was in the cache, but has disappeared");
	}

	int length = (int) classFile.length();
	FileInputStream inStream = new FileInputStream(classFile);
	byte[] classBytes = new byte[length];
	inStream.read(classBytes);
	
	// now instnatiate the module
	ModuleLoader ml = new ModuleLoader(classBytes);
	return ml.loadModule(className);

    }


    /**
     * This loads the module from the Examiner, stores it, and returns
     * an instace of it
     *
     * @param className is the name of the class
     *
     * @return Object a new instance of the EDTargetModule
     */
    private Object loadRemoteModule(String className) throws Exception {

	/*
	 * The protocol is:
	 * 1 byte 0x08
	 * 4 bytes size
	 * rawbytes from class
	 *
	 */
	byte[] oneByte = new byte[1];
	is.read(oneByte);
	if (oneByte[0] != 0x08) {
	    throw new Exception("EDTargetProcessor: netcomm error... expectin 0x08");
	}

	// read the file size from the socket
	int size = (new DataInputStream(is)).readInt();



	byte[] classBytes = new byte[size];
	is.read(classBytes);

	// Save the class to the cache dir
	File classFile;
	try {
	    classFile = new File(cacheDir + "ED" + className + "Target.class");
	    FileOutputStream outStream = new FileOutputStream(classFile);
	    outStream.write(classBytes);
	    outStream.close();
	}
	catch (NullPointerException e) {
	    e.printStackTrace();
	    System.out.println("EDTargetProcessor: Cannot store file "  + cacheDir + className + ".class in cache...");
	}
	
	// now instantiate the module
	ModuleLoader ml = new ModuleLoader(classBytes);
	return ml.loadModule(className);

    }



    /**
     * This checks to see if the modules exists in the local cache
     *
     * @param className is the name of the class
     * @param classHash is the hash for the class
     *
     * @return boolean true if modules exists in local cache false ow.
     */
    private boolean moduleExists(String className, String classHash) {

	File classFile;

	// first check if the file even exists...
	try {
	    classFile = new File(cacheDir + "ED" + className + "Target.class");
	}
	catch (NullPointerException e) {
	    System.out.println("EDTargetProcessor: Invalid path name: " + cacheDir + className);
	    System.out.println("EDClientProcessor: File not in cache");
	    return false;
	}	

	if (!(classFile.exists() && classFile.canRead())) {
	    System.out.println("EDTargetProcessor: File not in cache or not readable: " + className);
	    return false;
	}

	// then take a hash of the file. How do we take hashes?
	// maybe we could just do file sizes? as a cheap way now?

	// ??????????????????

	System.out.println("EDTargetProcessor: File in cache, loading " + className + "...");
	
	return true;
    }


}
