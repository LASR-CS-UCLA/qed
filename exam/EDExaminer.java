import java.io.*;
import java.net.*;
import java.util.*;
import java.security.MessageDigest;


/** EDExaminer connects to the target platform and sends appropriate
 *  examination modules to be executed on the target. After examination
 *  it launches the decontamination module
 */

public class EDExaminer implements Runnable {

  private static final int EDTARGETPORT = 15001;
  private static final String CONFNAME = "exam.conf";
  private static final String modDir = "modules/";

  private static final String hashAlgorithm = "MD5";
  // other hash algorithms are MD2, MD5, SHA-1 ... see the following link
  // http://java.sun.com/j2se/1.4.1/docs/guide/security/CryptoSpec.html#AppA

  private static final int sendRetry = 3;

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
  
  private InetAddress targetIP;
  private Socket sock;
  private EDInputStream is;
  private OutputStream os;
  private ConfPlatformList cpl;
  

  public EDExaminer(InetAddress tip) throws Exception {
    targetIP = tip;
    sock = new Socket(targetIP, EDTARGETPORT);
    is = new EDInputStream(sock.getInputStream());
    os = sock.getOutputStream();
    loadConfig();
  }
  
  
  /** Set up the socket, and initiate communication with 1 target
   */
  public void run() {
    try {
      
      // send the init
      writeOut(cSCAN +"\n");
      
      String line = is.readLine();
      System.out.println(line);
      
      if ((line == null) || !line.startsWith(rPlatform)) {
	throw new Exception("Expected code " + rPlatform);
      }
      
      if (line.length() < 5) {
	throw new Exception("Expected platform in code " + rPlatform);
      }
      
      String platform = line.substring(4);
      System.out.println(platform);
      
      ConfPlatformEntry cpe = cpl.findEntry(platform);
      if (cpe == null) {
	throw new Exception("Platform not found in config");
      }
      
      ListIterator li = cpe.listIterator(0);
      ConfModuleEntry cme = null;
      if (li.hasNext()) {
	cme = (ConfModuleEntry)li.next();
      }
      while (cme != null) {
	cme.print();
	
	// send target module
	if (!sendModule(platform, cme.getName())) {
	  System.out.println("Module " + cme.getName() + " not sent correctly... moving on");

	  // is this wrong?
	  if (li.hasNext()) {
	    cme = (ConfModuleEntry)li.next();
	  }
	  else {
	    cme = null;
	  }
	  continue;
	}
	
	// load modules
	String result = runModule(platform, cme.getName(), cme.getArgs());
	System.out.println(result);
	
	if (result.startsWith(mContinue)) { // continue to next
	  if (li.hasNext()) {
	    cme = (ConfModuleEntry)li.next();
	  }
	  else {
	    cme = null;
	  }
	}
	else if (result.startsWith(mExecute)) {
	  StringTokenizer execTok = new StringTokenizer(result);
	  if (execTok.countTokens() < 2) {
	    throw new Exception("Module did not return enough parameters for exec");
	  }
	  execTok.nextToken();
	  String execName = execTok.nextToken();
	  String execArg;
	  
	  if (execTok.hasMoreTokens()) {
	    execArg = execTok.nextToken("").trim();
	  }
	  else {
	    execArg = null;
	  }
	  
	  cme = new ConfModuleEntry(execName, execArg);
	}
	else {
	  System.out.println(result);
	  throw new Exception(result);
	}
      }	    
      writeOut(cQUIT + "\n");
      // sock.close();
    }
    catch (Exception e) {
      e.printStackTrace();
    }
  }
  

    /** sendModule() attempts to send the specified module to the
     * remote computer. It issues a VRFY command and then a SEND
     * command if the remote side does not already have the module.
     *
     * @param platform is the platform of the target
     * @param module is the name of the module to send
     *
     * @return true if module is now on the target
     */
  private boolean sendModule(String platform, String module) throws Exception {
    
     // prefetch from disk so we can compute the hash
    byte modBytes[] = getModBytes(platform, module, true); 
    String modHash = getModHash(modBytes);
    
    System.out.print(cVRFY + " " + module + " " + modHash + "\n");
    writeOut(cVRFY + " " + module + " " + modHash + "\n");
    
    String line = is.readLine();
    if (line.startsWith(rSendYes)) {

      // send module
      int resend = sendRetry;

      while (resend != 0) {
	System.out.print(cSEND + " " + module + " " + modBytes.length + " " + modHash + "\n");
	writeOut(cSEND + " " + module + " " + modBytes.length + " " + modHash + "\n");
//	is.read(new byte[1]);
	os.flush();
//	Thread.sleep(3000);	
	os.write(modBytes);
//	for (int i =0; i < modBytes.length; i++) {
//		System.out.println("sending byte " + i + " as " + modBytes[i]);
//		os.write(modBytes,i,1);
//	}
	//os.write(modBytes, 0, modBytes.length );
	os.flush();
	
	line = is.readLine();
	if (line.startsWith(rReceiveOK)) {
	  System.out.println(line);
	  return true;
	}
	else if (line.startsWith(rReceiveFailed)) {
	  System.out.println(line + " retrying send " + resend + " more times");
	  resend--;
	  if (resend == 0) 
	    return false;
	}
	else {
	  throw new Exception ("Invalid return 3xx");
	}
      }

    }
    else if (!line.startsWith(rSendNo)) {
      throw new Exception ("Invalid return 2xx");
    }
    return true;

  }


    /** runModule() instructs the remote computer to load the
     * specified module and loads the corresponding module locally,
     * running the start() method with the specified arguments.
     *
     * @param platform is the platform of the target
     * @param module is the name of the module to load
     * @param args are the arguments to pass to the modules
     *
     * @returns String with the result generated by the module
     */
  private String runModule(String platform, String module, String args) throws Exception {
    if (args != null) {
      writeOut(cLOAD + " " + module + " " + args + "\n");
    }
    else {
      writeOut(cLOAD + " " + module + "\n");
    }
    
    String line = is.readLine();
    System.out.println(line);
    String result;
    if (line.startsWith(rModuleAccept)) {
      System.out.println("");
      byte examModBytes[] = getModBytes(platform, module, false);
      EDModule m = (EDModule) loadModule(module, examModBytes);
      result = m.start(is,os,args);
    }
    else {
      result = mError + " Target rejected module!";
    }
    
    return result;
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
   * This gets the bytes from a module stored on the local disk
   *
   * @param platform the module platform
   * @param modName the module name
   * @param target true means get the target mod, ow get the examiner mod
   *
   * @return byte[] the raw module bytes
   */
  private byte[] getModBytes(String platform, String modName, boolean target) throws Exception {
  
    // first read in the file
 
    File modFile;
    try {
      if (target) {
	modFile = new File(modDir + platform + "/" + modName + "Target.class");
      } else {
	modFile = new File(modDir + platform + "/" + modName + "Examiner.class");
      }
    }
    catch (NullPointerException e) {
      e.printStackTrace();
      System.out.println("EDExaminer: Invalid path name: " + modDir + platform + "/" + modName);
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
   * This loads the module using the bytes as a parameter
   *
   * @param modName is the name of the class
   *
   * @return Object a new instance the EDTargetModule
   */
  private Object loadModule(String modName, byte[] modBytes) throws Exception {
    // instnatiate the module
    ModuleLoader ml = new ModuleLoader(modBytes);
    return ml.loadModule(modName + "Examiner");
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
  

    /** loadConfig() loads configuration data from exam.conf into
     * configuration structures to be queried when a target connects.
     */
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
	StringTokenizer strTok = new StringTokenizer(str);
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
	  String args;
	  if (strTok.hasMoreTokens()) {
	    args = strTok.nextToken("").trim();
	  }
	  else {
	    args = null;
	  }
	  cpe.addEntry(token, args);
	}
      }
      str = fBuf.readLine();
    }
  }


    /** ConfPlatformList holds a list of ConfPlatformEntries and is
     * keyed by platform name
     */
  private class ConfPlatformList extends LinkedList {
    public ConfPlatformEntry findEntry(String tag) {
      ListIterator li = listIterator(0);
      System.out.println("platform to match is: " + tag + ":");
      while (li.hasNext()) {
	ConfPlatformEntry cpe = (ConfPlatformEntry)li.next();
	cpe.print();
	if (cpe.getPlatform().equals(tag)) {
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
      add(cpe);
      return cpe;
    }
  }
  
      /** ConfPlatformEntry holds a list of modules and their
       * arguments and is keyed by module name
       */
  private class ConfPlatformEntry extends LinkedList {
    private String platform;
    
    public ConfPlatformEntry(String sPlatform) {
      platform = sPlatform;
    }
    
    public String getPlatform() {
      return platform;
    }
    
    public void addEntry(String sName, String sArgs) {
      add(new ConfModuleEntry(sName, sArgs));
    }
    
    public void print() {
	System.out.println("confplatformentry: " + platform + ":");
      ListIterator li = listIterator(0);
      while (li.hasNext()) {
	((ConfModuleEntry)li.next()).print();
      }
    }
  }
  

    /** ConfModuleEntry holds a name and argument for a module entry
     * in a ConfPlatformEntry
     */
  private class ConfModuleEntry {
    private String name;
    private String args;
    
    public ConfModuleEntry(String sName, String sArgs) {
      name = sName;
      args = sArgs;
    }
    
    public String getName() {
      return name;
    }
    
    public String getArgs() {
      return args;
    }
    
    public void print() {
      System.out.println("Module Name: " + name + ", Args: " + args);
    }
  }
}

