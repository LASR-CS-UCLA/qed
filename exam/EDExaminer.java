
package qed.exam;

import java.io.*;
import java.net.*;
import java.util.*;
import java.security.MessageDigest;
//import qed.exam.modules.*;

/** EDExaminer connects to the target platform and sends appropriate
 *  examination modules to be executed on the target. After examination
 *  it launches the decontamination module
 */

public class EDExaminer implements Runnable {

  // ALL CONSTANTS ARE IN EDConsts.java

  private InetAddress targetIP;
  private Socket sock;
  private EDInputStream is;
  private OutputStream os;
  private ConfPlatformList cpl;
  

  public EDExaminer(InetAddress tip) throws Exception {
    targetIP = tip;
    sock = new Socket(targetIP, EDConsts.EDTARGETPORT);
    is = new EDInputStream(sock.getInputStream());
    os = sock.getOutputStream();
    loadConfig();
  }
  
  
  /** Set up the socket, and initiate communication with 1 target
   */
  public void run() {
    try {
      
      // send the init
      writeOut(EDConsts.cSCAN +"\n");
      
      String line = is.readLine();
      System.out.println(line);
      
      if ((line == null) || !line.startsWith(EDConsts.rPlatform)) {
	throw new Exception("Expected code " + EDConsts.rPlatform);
      }
      
      if (line.length() < 5) {
	throw new Exception("Expected platform in code " + EDConsts.rPlatform);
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
	//	cme.print();
	
	// send target module
	if (!sendModule(platform, cme.getName())) {
	  System.out.println("Module " + cme.getName() + " not sent correctly... moving on");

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
	
	if (result.startsWith(EDConsts.mContinue)) { // continue to next
	  if (li.hasNext()) {
	    cme = (ConfModuleEntry)li.next();
	  }
	  else {
	    cme = null;
	  }
	}
	else if (result.startsWith(EDConsts.mExecute)) {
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
      writeOut(EDConsts.cQUIT + "\n");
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
    
    System.out.print(EDConsts.cVRFY + " " + module + " " + modHash + "\n");
    writeOut(EDConsts.cVRFY + " " + module + " " + modHash + "\n");
    
    String line = is.readLine();
    if (line.startsWith(EDConsts.rSendNo)) {
      return true;
    } 
    else if (!line.startsWith(EDConsts.rSendYes)) {
      throw new Exception ("Invalid return 2xx");
    }

    System.out.print(EDConsts.cSEND + " " + module + " " + modBytes.length + " " + modHash + "\n");
    writeOut(EDConsts.cSEND + " " + module + " " + modBytes.length + " " + modHash + "\n");
    os.write(modBytes);
    
    line = is.readLine();
    if (line.startsWith(EDConsts.rReceiveOK)) {
      //      System.out.println(line);
      return true;
    }
    else if (line.startsWith(EDConsts.rReceiveFailed)) {
      //      System.out.println(line + " -- send failed");
      return false;
    }
    else {
      throw new Exception ("Invalid return 3xx");
    }

  }
  

    /** 
     * runModule() instructs the remote computer to load the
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
      writeOut(EDConsts.cLOAD + " " + module + " " + args + "\n");
    }
    else {
      writeOut(EDConsts.cLOAD + " " + module + "\n");
    }
    
    String line = is.readLine();
    System.out.println(line);
    String result;
    if (line.startsWith(EDConsts.rModuleAccept)) {
      System.out.println("");
      byte examModBytes[] = getModBytes(platform, module, false);
      EDModule m = (EDModule) loadModule(module, examModBytes);
      result = m.start(is,os,args);
    }
    else {
      result = EDConsts.mError + " Target rejected module!";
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
    File modFile;
    try {
      if (target) {
	modFile = new File(EDConsts.modDir + platform + "/" + modName + "Target.class");
      } else {
	modFile = new File(EDConsts.modDir + platform + "/" + modName + "Examiner.class");
      }
    }
    catch (NullPointerException e) {
      e.printStackTrace();
      System.out.println("EDExaminer: Invalid path name: " + EDConsts.modDir + platform + "/" + modName);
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





  public static void main(String Argv[]) throws Exception {
      Process proc;
      BufferedReader br;
      String currline;
      String ip = null;
      // comment the below out eventually :
    
    try {
      if(Argv.length<1) {
	proc = Runtime.getRuntime().exec("tail -f -n0 /var/log/secure");
	br = new BufferedReader(new InputStreamReader(proc.getInputStream()));
	while(true) {
	    while(br.ready()) {
		currline = br.readLine();
		if(currline.indexOf("pluto") >=0)
		  if(currline.indexOf("SA established")>=0) {
		    System.out.println(currline);
		    StringTokenizer st = new StringTokenizer(currline," \t\"");
		    for(int i=0;i<6;i++) ip = st.nextToken();
		    ip=ip.substring(4,ip.length());
		    InetAddress IP = InetAddress.getByName(ip);
		    long begintime = System.currentTimeMillis();
		    EDExaminer ed = new EDExaminer(IP);
		    System.out.println("Examining " + ip);
		    ed.run();
		    long endtime = System.currentTimeMillis();
		    System.out.println("\n\n\n--------------------------------\nTotal ED run time was:\n" + (endtime - begintime) + " miliseconds\n-----------------------------\n\n\n");

		    currline = br.readLine();		    
		    currline = br.readLine();		    
		  }

	    }
	    
	    
	}
      }
      else {
	InetAddress IP = InetAddress.getByName(Argv[0]);
	long begintime = System.currentTimeMillis();
	EDExaminer ed = new EDExaminer(IP);
	System.out.println("Examining " + ip);
	ed.run();
	long endtime = System.currentTimeMillis();
	System.out.println("\n\n\n--------------------------------\nTotal ED run time was:\n" + (endtime - begintime) + " miliseconds\n-----------------------------\n\n\n");
      }
    } catch (Exception e) {e.printStackTrace();}

    
    

  }
  



  /** loadConfig() loads configuration data from exam.conf into
   * configuration structures to be queried when a target connects.
   */
  public void loadConfig() throws Exception {
    //    File configFile = new File(EDConsts.CONFNAME);
    FileReader fReader = new FileReader(EDConsts.CONFNAME);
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
      while (li.hasNext()) {
	ConfPlatformEntry cpe = (ConfPlatformEntry)li.next();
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

