
import java.io.*;
import java.net.*;
import java.util.*;
import java.security.MessageDigest;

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
  private DataInputStream dis;


  private static final String hashAlgorithm = "MD5";
  // other hash algorithms are MD2, MD5, SHA-1 ... see the following link
  // http://java.sun.com/j2se/1.4.1/docs/guide/security/CryptoSpec.html#AppA
 
  // command constants
  private static final String cSCAN = "SCAN";
  private static final String cVRFY = "VRFY";
  private static final String cSEND = "SEND";
  private static final String cLOAD = "LOAD";
  private static final String cQUIT = "QUIT";
  
  // module return constants
  private static final String mContinue = "CONT";
  private static final String mExecute = "EXEC";
  private static final String mError = "MERR";
  
  // response constants
  private static final String rPlatform = "100"; // platform
  private static final String rSendYes = "200"; // yes send
  private static final String rSendNo = "201"; // no send
  private static final String rReceiveOK = "300"; // recieve ok
  private static final String rReceiveFailed = "301"; // recieve failed
  private static final String rModuleAccept = "400"; // accept module
  private static final String rModuleDeny = "401"; // deny module
  private static final String rErrorVerify = "900"; // error during verify parse
  private static final String rErrorSend1 = "901"; // error during send parse 1
  private static final String rErrorSend2 = "902"; // error during send parse 2
  private static final String rErrorLoad = "903"; // error during load parse
  private static final String rErrorUnknown = "904"; // error .. unknown command
  
  
  public EDTargetProcessor(Socket s, String sPlatform) throws Exception{
    socket = s;
    is = socket.getInputStream();
    os = socket.getOutputStream();
    bin = new BufferedReader(new InputStreamReader(is));
    dis = new DataInputStream(is);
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
    
    if (!line.startsWith(cSCAN)) {
      throw new Exception("EDTargetProcessor: netcomm error... expectin SEND");
    }
    
    writeOut(rPlatform + " " + platform + "\n");
    
    /*
     * 1 & 2 & 3: get module name and check if we accpet it
     */
	 
    line = bin.readLine();
    
    while (line != null) {
      System.out.println(line);
      strTok = new StringTokenizer(line, " ");
      if (!strTok.hasMoreTokens()) {
	line = bin.readLine();
	continue;
      }
	    
      command = strTok.nextToken();
      
      if (command.equals(cVRFY)) {
	if (strTok.countTokens() != 2) {
	  writeOut(rErrorVerify + " Incorrect Parameters\n");
	  line = bin.readLine();
	  continue;
	}
	String modName = strTok.nextToken();
	String modHash = strTok.nextToken();
		
	if (moduleExists(modName, modHash)) {
	  writeOut(rSendNo + " Module Found\n");
	}
	else {
	  writeOut(rSendYes + " Module Not Found\n");
	}
      }
      else if (command.equals(cSEND)) {
	if (strTok.countTokens() != 3) {
	  writeOut(rErrorSend1 + " Incorrect Parameters\n");
	  line = bin.readLine();
	  continue;
	}
	
	String modName = strTok.nextToken();
	int modSize;
	try {
	  modSize = Integer.parseInt(strTok.nextToken());
	}
	catch (NumberFormatException e) {
	  writeOut(rErrorSend2 + " Parse Error\n");
	  line = bin.readLine();
	  continue;
	}
	String modHash = strTok.nextToken();
// 	byte[] b1 = new byte[1];
//	b1[0] = 0;
//	os.write(b1);	
	byte modBytes[] = new byte[modSize];
//	System.out.println("About to receive module");
//	for(int i =0; i < modSize; i++) {
//		int r = is.read(modBytes,i,1);
//		System.out.println("Readbytes " + r + " into " + i + " as " + modBytes[i]);
//	}		
	//		is.read(modBytes,0,modSize);
	dis.readFully(modBytes);		

	if (modHash.equals(getModHash(modBytes))) {
	  writeOut(rReceiveOK + " Received Module OK\n"); 
	  cacheModule(modName, modBytes);
	} else {
	  writeOut(rReceiveFailed + " Receive Failed\n");
	  System.out.println(rReceiveFailed + " Receive Failed");
	}
	
      }
      else if (command.equals(cLOAD)) {
	if (strTok.countTokens() < 1) {
	  writeOut(rErrorLoad + " Incorrect Parameters\n");
	  line = bin.readLine();
	  continue;
	}
	String modName = strTok.nextToken();
	String modArgs;
	if (strTok.hasMoreTokens()) {
	  modArgs = strTok.nextToken("").trim();
	}
	else {
	  modArgs = "";
	}
	byte[] modBytes = getModBytes(modName);
	m = (EDModule) loadModule(modName, modBytes);
	
	// now decide and run
	System.out.println("\nModule info: " + m.getInfo() + "\n");
	
	// deciding logic/method call/policy lookup goes here
	boolean acceptmodule = true;
	String result;
	
	if (acceptmodule) {
	  System.out.println(rModuleAccept + " Request Acepted, running " + modName + ":");
	  writeOut(rModuleAccept + " Request Acepted\n");
	  result = m.start(is,os,modArgs); // run the module
	} else {
	  System.out.println(rModuleDeny + " Request Denied");
	  writeOut(rModuleDeny + " Request Denied\n");
	  result = "Module has been Denied";
	}
	
	// just printing the result from the module for now.
	System.out.println(result);

      }
      else if (command.startsWith(cQUIT)) {
	break;
      }
      else {
	System.out.println("Invalid command: " + command);
	writeOut(rErrorUnknown + " Invalid Command\n");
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
      System.out.println("EDTargetProcessor: Cannot store file " + cacheDir + modName + ".class in cache...");
    }
  }
  

  /**
   * This gets the hash of the module file using the algorithm
   * specified by hashAlgorithm
   *
   * @param modBytes the bytes from the module file
   * @return String the hash as a string
   */
  private String getModHash(byte[] modBytes) throws Exception {
    MessageDigest md = MessageDigest.getInstance(hashAlgorithm);
    byte[] b = md.digest(modBytes);

    String hits = "0123456789ABCDEF";
    String result = "";

    for (int i = 0; i < b.length; i++) {
      int j = ((int) b[i]) & 0xFF;

      char first = hits.charAt(j / 16);
      char second = hits.charAt(j % 16);

      result += first;
      result += second;
    }
    return result;

  }

  
  
  /**
   * This checks to see if the modules exists in the local cache
   *
   * @param modName is the name of the class
   * @param modHash is the hash for the class
   *
   * @return boolean true if modules exists in local cache false ow.
   */
  private boolean moduleExists(String modName, String modHash) {
    
    File modFile;
    
    // first check if the file even exists...
    try {
      modFile = new File(cacheDir + "ED" + modName + "Target.class");
    }
    catch (NullPointerException e) {
      System.out.println("EDTargetProcessor: Invalid path name: " + cacheDir + modName);
      System.out.println("EDClientProcessor: File not in cache");
      return false;
    }	
    
    if (!(modFile.exists() && modFile.canRead())) {
      System.out.println("Module " + modName + " does not exist");
      return false;
    }

    try {
      int length = (int) modFile.length();
      FileInputStream fis = new FileInputStream(modFile);
      byte[] modBytes = new byte[length];
      fis.read(modBytes);
      fis.close();
      
      if (!modHash.equals(getModHash(modBytes))) {
	System.out.println("Module " + modName + " hash mismatch");
	return false;
      }
    }
    catch (Exception e) {
      System.out.println("EDTargetProcessor: File error... can't read to create hash: " + modName);
      return false;
    }

    System.out.println("Module " + modName + " in cache");
    return true;
  }
  
  
}
