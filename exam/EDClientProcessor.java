
import java.io.*;
import java.net.*;
import java.util.*;

/**
 * The EDClientProcessor does the following in this order.
 * 1: Obtains the EDModule name and hash code from the EDServer
 * 2: Checks the local cache to see if the modules exists
 * 3: If the modules exists, then continue to 4, otherwise d/l the
 *    module
 * 4: Instantiate the EDModule, and ask it 'what it does'
 * 5: Decide whether to accept the modules or not and let the
 *    EDServer know 
 * 6: Run the module
 * 7: ????? talk to whoever is controlling this thread ?????
 *
 * At some point this might actually be an interactive processes, so
 * the user can decide whether to accept the ED module or not... or
 * there might be some sort of system policy that determines which
 * modules are acceptable.
 *
 * @author panoply@lasr.cs.ucla.edu
 */
public class EDClientProcessor implements Runnable {

    private Socket _socket;
    private static final String _cacheDir = "cache/";
    private String platform;


    public EDClientProcessor(Socket s, String sPlatform) {
	_socket = s;
	platform = sPlatform;
    }


    /**
     * Starts the EDClientProcessor Thread
     */
    public void run() {
	try {
	    beginProcess();
	    _socket.close();
	}	
	catch (Exception e) {
	    e.printStackTrace();
	}	
    }


    /**
     * This handles the flow and the main communication with the
     * EDServer (i.e. it runs the steps in the class description)
     *
     * @throws Exception if something goes wrong
     */
    private void beginProcess() throws Exception {
	
	BufferedReader inbuf = new BufferedReader(new InputStreamReader(_socket.getInputStream()));
	DataOutputStream outbuf = new DataOutputStream(_socket.getOutputStream());
	EDModule m;

	/*
	 * 1 & 2 & 3: get "name\nhash\n" from the stream and process
	 */
	String str;
	str = inbuf.readLine();
	if (!str.equals("examplatform?")) {
		throw new Exception("syntax error: '" + str + "'");
	}
	outbuf.writeBytes(platform + "\n");
	
	str = inbuf.readLine();
	while (str != null) {
		if (str.equals("module")) {
			String cName = inbuf.readLine();
			String cHash = inbuf.readLine();

			if (moduleExists(cName,cHash)) {
				// send a 'dontsend' response and load the local module
				outbuf.writeBytes("donotsendmodule\n");
				m = (EDModule) loadLocalModule(cName);
			} else {
				// send a 'pleasesend; response and load the remote module
				outbuf.writeBytes("pleasesendmodule\n");
				m = (EDModule) loadRemoteModule(cName);
			}


			/*
			 * 4: Ask the module what it does
			 */
			// for now just print the message
			System.out.println(m.getInfo());


			/*
			 * 5 & 6: Decide whether to accept or not, and then run it
			 */
			boolean acceptModule = true; 	// just accept it for now
			int moduleSucess;
			if (!acceptModule) {
				System.out.println("EDClientProcessor: not accepting module");
				outbuf.writeBytes("modulenotaccepted\n");
				moduleSucess = 0;
			}
			else {
				outbuf.writeBytes("moduleaccepted\n");
				System.out.println("EDClientProcessor: accepting module and running...");
				moduleSucess = m.start(_socket);
			}


			/*
			 * 7: ???????? do something with the result of the module
			 */
			System.out.println("EDClientPRocessor: module return code: " + moduleSucess);
		}
		else if (str.equals("done")) {
			return;
		}
		else {
			throw new Exception("invalid command");
		}
	}

    }



    /**
     * This loads the module from the local cache directory and
     * returns an instance of it
     *
     * @param className is the name of the class
     *
     * @return Object a new instance the EDClientModule
     */
    private Object loadLocalModule(String className) throws Exception {

	// first read in the file
	File classFile;
	try {
	    classFile = new File(_cacheDir + className + ".class");
	}
	catch (NullPointerException e) {
	    e.printStackTrace();
	    System.out.println("EDClientProcessor: Invalid path name: " + _cacheDir + className);
	    throw new FileNotFoundException("EDClientProcessor: Somethings wrong. Class was in the cache, but has disappeared");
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
     * This loads the module from the Server, stores it, and returns
     * an instace of it
     *
     * @param className is the name of the class
     *
     * @return Object a new instance of the EDClientModule
     */
    private Object loadRemoteModule(String className) throws Exception {

	/*
	 * The protocol is:
	 * size\n
	 * rawbytes from class
	 *
	 */

	// read the file size from the socket
	BufferedReader inbuf = new BufferedReader(new InputStreamReader(_socket.getInputStream()));
	int size = Integer.parseInt(inbuf.readLine());

	byte[] classBytes = new byte[size];
	DataInputStream dbuf = new DataInputStream(_socket.getInputStream());	
	dbuf.read(classBytes,0,size);

	// Save the class to the cache dir
	File classFile;
	try {
	    classFile = new File(_cacheDir + className + ".class");
	    FileOutputStream outStream = new FileOutputStream(classFile);
	    outStream.write(classBytes);
	    outStream.close();
	}
	catch (NullPointerException e) {
	    e.printStackTrace();
	    System.out.println("EDClientProcessor: Cannot store file "  + _cacheDir + className + ".class in cache...");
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
	    classFile = new File(_cacheDir + className + ".class");
	}
	catch (NullPointerException e) {
	    System.out.println("EDClientProcessor: Invalid path name: " + _cacheDir + className);
	    System.out.println("EDClientProcessor: File not in cache");
	    return false;
	}	

	if (!(classFile.exists() && classFile.canRead())) {
	    System.out.println("EDClientProcessor: File not in cache or not readable: " + className);
	    return false;
	}

	// then take a hash of the file. How do we take hashes?
	// maybe we could just do file sizes? as a cheap way now?

	// ??????????????????

	System.out.println("EDClientProcessor: File in cache, loading " + className + "...");
	
	return true;
    }


}
