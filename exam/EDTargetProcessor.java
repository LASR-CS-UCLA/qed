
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

    // module return constants
    private static final String SUCS = "SUCS";
    private static final String FAIL = "FAIL";
    private static final String MERR = "MERR";

    // response constants
    private static final String PLTF = "100"; // platform
    private static final String YSND = "200"; // yes send
    private static final String NSND = "201"; // no send
    private static final String RXOK = "300"; // recieve ok
    private static final String ACPT = "400"; // accept module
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

		cacheModule(modName, modBytes);
		
	    }
	    else if (command.equals(LOAD)) {
		if (strTok.countTokens() != 1) {
		    writeOut(ERRL + " Incorrect Parameters\n");
		    line = bin.readLine();
		    continue;
		}
		System.out.println("Received load");
		
		String modName = strTok.nextToken();
		byte[] modBytes = getModBytes(modName);
		m = (EDModule) loadModule(modName, modBytes);

		// now decide and run
		System.out.println(m.getInfo());

		// deciding logic/method call/policy lookup goes here
		boolean acceptmodule = true;
		String result;

		if (acceptmodule) {
		    System.out.println("Module Accepted... running module " + modName);
		    writeOut(ACPT + " Request Acepted\n");
		    result = m.start(is,os); // run the module
		} else {
		    writeOut(DENY + " Request Denied\n");
		    result = "Module has been Denied";
		}
		
		// just printing the result from the module for now.
		System.out.println(result);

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
     * This loads the module using the bytes as a parameter
     *
     * @param modName is the name of the class
     *
     * @return Object a new instance the EDTargetModule
     */
    private Object loadModule(String modName, byte[] modBytes) throws Exception {
	// instnatiate the module
	ModuleLoader ml = new ModuleLoader(modBytes);
	return ml.loadModule("ED" + modName + "Target");
    }


    /**
     * This reads a cached module from disk.
     *
     * @param modName is the name of the module we wish to load
     * @returns byte[] the raw bytes from the file
     */

    private byte[] getModBytes(String modName) throws Exception {

	// first read in the file
	File modFile;
	try {
	    modFile = new File(cacheDir + "ED" + modName + "Target.class");
	}
	catch (NullPointerException e) {
	    e.printStackTrace();
	    System.out.println("EDTargetProcessor: Invalid path name: " + cacheDir + modName);
	    throw new FileNotFoundException("EDTargetProcessor: Somethings wrong. Class was in the cache, but has disappeared");
	}

	int length = (int) modFile.length();
	FileInputStream inStream = new FileInputStream(modFile);
	byte[] modBytes = new byte[length];
	inStream.read(modBytes);
	inStream.close();
	return modBytes;
    }



    /**
     * This loads the module from the Examiner, stores it, and returns
     * an instace of it
     *
     * @param modName is the name of the class
     * @param modBytes is the data
     *
     * @throws Exception if something is wrong
     */
    private void cacheModule(String modName, byte[] modBytes) throws Exception {
	File modFile;
	try {
	    modFile = new File(cacheDir + "ED" + modName + "Target.class");
	    FileOutputStream outStream = new FileOutputStream(modFile);
	    outStream.write(modBytes);
	    outStream.close();
	}
	catch (NullPointerException e) {
	    e.printStackTrace();
	    System.out.println("EDTargetProcessor: Cannot store file "  + cacheDir + modName + ".class in cache...");
	}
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
