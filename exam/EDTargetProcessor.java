package qed.exam;

import qed.client.*;
import qed.exam.modules.*;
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
public class EDTargetProcessor extends EventObject implements Runnable {

  private Socket socket;
  private String platform;
  private EDInputStream is;
  private OutputStream os;

  private FileOutputStream logOutput;
  // ALL CONSTANTS ARE IN EDConsts.java

  // for the event stuff
  private Vector listeners = new Vector();
  private EDMessage edm = new EDMessage();
  
  public EDTargetProcessor(Socket s, String sPlatform) throws Exception{
    // setup the EventObject
    super(new Object());
    socket = s;
    //    InputStream instream = socket.getInputStream();
    //    is = new EDInputStream(instream);
    is = new EDInputStream(socket.getInputStream());
    os = socket.getOutputStream();
    platform = sPlatform;
  }
  
  
  
  /**
   * Starts the EDTargetProcessor Thread
   */
  public void run() {
    try {
      logOutput = new FileOutputStream("RunLog1", true);
      beginProcess();
      is.close();
      os.close();
      logOutput.close();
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
    long modStart = System.currentTimeMillis();
    /*
     * 0 & 0.5 get initialization and send platform name
     */
    
    String line, command;
    StringTokenizer strTok;
    
    line = is.readLine();
    //    System.out.println(line);
    if (!line.startsWith(EDConsts.cSCAN)) {
      throw new Exception("EDTargetProcessor: netcomm error... expectin SEND");
    }
    
    writeOut(EDConsts.rPlatform + " " + platform + "\n");
    
    /*
     * 1 & 2 & 3: get module name and check if we accpet it
     */
	 
    line = is.readLine();
    
    while (line != null) {
      //      System.out.println(line);
      strTok = new StringTokenizer(line, " ");
      if (!strTok.hasMoreTokens()) {
	line = is.readLine();
	continue;
      }
	    
      command = strTok.nextToken();
      
      if (command.equals(EDConsts.cVRFY)) {
	if (strTok.countTokens() != 2) {
	  writeOut(EDConsts.rErrorVerify + " Incorrect Parameters\n");
	  line = is.readLine();
	  continue;
	}
	String modName = strTok.nextToken();
	String modHash = strTok.nextToken();
		
	if (moduleExists(modName, modHash)) {
	  writeOut(EDConsts.rSendNo + " Module Found\n");
	}
	else {
	  writeOut(EDConsts.rSendYes + " Module Not Found\n");
	}
      }
      else if (command.equals(EDConsts.cSEND)) {
	if (strTok.countTokens() != 3) {
	  writeOut(EDConsts.rErrorSend1 + " Incorrect Parameters\n");
	  line = is.readLine();
	  continue;
	}
	
	String modName = strTok.nextToken();
	int modSize;
	try {
	  modSize = Integer.parseInt(strTok.nextToken());
	}
	catch (NumberFormatException e) {
	  writeOut(EDConsts.rErrorSend2 + " Parse Error\n");
	  line = is.readLine();
	  continue;
	}
	String modHash = strTok.nextToken();
	byte modBytes[] = new byte[modSize];
	int gotBytes = 0;
	while (gotBytes < modSize) { // readFully
	  gotBytes += is.read(modBytes,gotBytes,modSize-gotBytes);
	}

	if (modHash.equals(getModHash(modBytes))) {
	  writeOut(EDConsts.rReceiveOK + " Received Module OK\n"); 
	  cacheModule(modName, modBytes);
	} else {
	  writeOut(EDConsts.rReceiveFailed + " Receive Failed\n");
	  //	  System.out.println(EDConsts.rReceiveFailed + " Receive Failed");
	}
	
      }
      else if (command.equals(EDConsts.cLOAD)) {
	if (strTok.countTokens() < 1) {
	  writeOut(EDConsts.rErrorLoad + " Incorrect Parameters\n");
	  line = is.readLine();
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
	//	System.out.println("\nModule info: " + m.getInfo() + "\n");
	edm.set("\nModule info: " + m.getInfo() + "\n" +
		"Module args: " + modArgs + "\n\n");
	notifyListeners();
	
	// parse message and decide.
	boolean acceptmodule = true;
	if(!edm.get().equals(EDMessage.ACCEPTMODULE)) {
	  acceptmodule = false;
	}
	
	String result;
	if (acceptmodule) {
	  //	  System.out.println(EDConsts.rModuleAccept + " Request Acepted, running " + modName + ":");
	  writeOut(EDConsts.rModuleAccept + " Request Acepted\n");
	  long st = System.currentTimeMillis();
	  result = m.start(is,os,modArgs); // run the module
	  long fin = System.currentTimeMillis();
	  logOutput.write((modName + " runtime: " + (fin-st) + "\n").getBytes());
	  
	} else {
	  //	  System.out.println(EDConsts.rModuleDeny + " Request Denied");
	  writeOut(EDConsts.rModuleDeny + " Request Denied\n");
	  result = "Module has been Denied";
	}
	
	// just printing the result from the module for now.
	//	System.out.println(result);
	long modDone = System.currentTimeMillis();
	logOutput.write((modName + " loadandrun: " + (modDone-modStart) + "\n").getBytes());
	modStart = System.currentTimeMillis();
      }
      else if (command.startsWith(EDConsts.cQUIT)) {
	break;
      }
      else {
	//	System.out.println("Invalid command: " + command);
	writeOut(EDConsts.rErrorUnknown + " Invalid Command\n");
      }
      
      line = is.readLine();
      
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
    return ml.loadModule(modName + "Target");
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
      modFile = new File(EDConsts.cacheDir + modName + "Target.class");
    }
    catch (NullPointerException e) {
      e.printStackTrace();
      System.out.println("EDTargetProcessor: Invalid path name: " + EDConsts.cacheDir + modName);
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
    try {
      File cache = new File(EDConsts.cacheDir);
      if (!cache.exists()) {
	//	System.out.println("Creating cache dir...");
	cache.mkdir();
      }
      File modFile = new File(EDConsts.cacheDir + "/" + modName + "Target.class");
      FileOutputStream outStream = new FileOutputStream(modFile);
      outStream.write(modBytes);
      outStream.close();
    }
    catch (NullPointerException e) {
      e.printStackTrace();
      System.out.println("EDTargetProcessor: Cannot store file " + EDConsts.cacheDir + modName + ".class in cache...");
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
    MessageDigest md = MessageDigest.getInstance(EDConsts.hashAlgorithm);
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
      modFile = new File(EDConsts.cacheDir + "/" + modName + "Target.class");
    }
    catch (NullPointerException e) {
      System.out.println("EDTargetProcessor: Invalid path name: " + EDConsts.cacheDir + modName);
      System.out.println("EDClientProcessor: File not in cache");
      return false;
    }	
    
    if (!(modFile.exists() && modFile.canRead())) {
      //      System.out.println("Module " + modName + " does not exist");
      return false;
    }

    try {
      int length = (int) modFile.length();
      FileInputStream fis = new FileInputStream(modFile);
      byte[] modBytes = new byte[length];
      fis.read(modBytes);
      fis.close();
      
      if (!modHash.equals(getModHash(modBytes))) {
	//	System.out.println("Module " + modName + " hash mismatch");
	return false;
      }
    }
    catch (Exception e) {
      System.out.println("EDTargetProcessor: File error... can't read to create hash: " + modName);
      return false;
    }

    //    System.out.println("Module " + modName + " in cache");
    return true;
  }


  

  //
  // EVENT STUFF for communication with higher and lower threads.
  //

  /**
   * Register a listener. This should be done by EDTarget, and
   * EDTarget should set it to whoever wants to the accepting of
   * modules or not.
   *
   * @param el is the listner to register
   */
  public void addListener(QEDClient el)
  {
    listeners.add(el);
  }

  /**
   * Unregister a listener.
   *
   * @param el is the listener to unregister
   */
  public void removeListener(QEDClient el) {
    listeners.remove(el);
  }

  /**
   * This is called after we find out what a modules does.
   *
   */
  protected void notifyListeners() {
    for (int i=0; i < listeners.size(); i++) {
      QEDClient el = (QEDClient) listeners.elementAt(i);
      el.handelEDEvent(edm);
      //      System.out.println("sending event");
    }
  }

  /**
   * EventObject's getSource implementation returns self as source
   *
   * @returns this source
   */
  public Object getSource() { return this; }
  
  
}
