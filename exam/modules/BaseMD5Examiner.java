package qed.exam.modules;

import qed.exam.EDInputStream;
import qed.exam.EDConsts;
import qed.exam.EDModule;
import java.io.*;
import java.util.HashMap;
import java.util.StringTokenizer;

/**
 * Theexaminers process:
 * 1. ??
 * 2. Send packages names to be scaned
 * 3. Get response about which packages are actually there
 * 4. Send packages and do the verify
 * 5. Wait for response
 * 6, Client and Examiner notify higher layers of problems
 */

public class BaseMD5Examiner extends EDModule {

  private OutputStream os;
  private EDInputStream is;

  private static final String pList = "PACKAGES";
  private static final String rpmFile = "FILE";
  private static final String modDone = "DONE";
  HashMap packNames;

  private static String rpmPrefix;

  public String start(EDInputStream _is, OutputStream _os, String args) {
    
    os = _os;
    is = _is;

    
    //
    // args contains file name, so we open it, get the list of package names
    //
    String fileContents;
    try {
      fileContents = initModule(args);
    } catch (Exception e) {
      e.printStackTrace();
      return EDConsts.mError + " error opening file containing package list " + args;
    }
    


    //
    // get the names we want out of the file
    //
    String packageList = createPackageList(fileContents);



    //
    // send the package list
    //
    try {writeOut(pList + " " + packageList + "\n");} catch (Exception e)
      { e.printStackTrace(); return EDConsts.mError + " error sending package list "; }
    


    //
    // find out which packages the Target actually has
    //
    String receive;
    try { receive = is.readLine(); } catch (Exception e) 
      { e. printStackTrace(); return EDConsts.mError + " error reciving package list "; }
    if (!receive.startsWith(pList)) {
      return EDConsts.mError + " error in comm protocol... excection list of installed packages";
    }
    // trim 
    receive = receive.substring(pList.length());



    //
    // send the files
    //
    try {
      sendFiles(receive);
    } catch (Exception e) {
      e.printStackTrace();
      return EDConsts.mError + " error loading and sending rpm file ";
    }



    //
    // now collect the response
    //
    String result = "";
    try {
      receive = is.readLine();
      while (!receive.startsWith(modDone)) {
	result += receive + "\n";
	receive = is.readLine();
      }
    } catch (Exception e) {
      e.printStackTrace();
      return EDConsts.mError + " error receiving results from target ";
    }



    //
    // all we know how to do now is continue;
    //
    System.out.println("\n The Result is: \n");
    System.out.println(result);

    
    return EDConsts.mContinue;

  }



  /**
   * Opens the file with the rpms to run the scan with.
   * @param filename the name of the file to open
   * @returns String the contents of the file;
   * @throws Exception if something is wrong
   */
  private String initModule(String filename) throws Exception {
    byte [] fileBytes;
    File packageList = new File(filename);
    if (!packageList.exists()) { throw new Exception (" Invalid filename to BaseMD5Examiner: " + filename); }
    fileBytes = new byte[(int) packageList.length()];
    FileInputStream fs = new FileInputStream(packageList);
    fs.read(fileBytes);
    fs.close();
    return new String(fileBytes);
  }



  /**
   * Create and return the list of packages to send to the client, and
   * initiliaze the rpm-rpmfilename hash
   * @param fileContents is the contents of the file we opened
   * @returns String the list of packages
   */
  private String createPackageList(String fileContents) {
    StringTokenizer st = new StringTokenizer(fileContents, " \n|");
    rpmPrefix = st.nextToken();
    String returnMe = "";
    packNames = new HashMap();
    while (st.hasMoreTokens()) {
      String name = st.nextToken();
      returnMe += name + " ";
      packNames.put(name,st.nextToken());
    }
    return returnMe;
  }



  /**
   * Takes the list of package names, and sends all the files to the
   * Target. packNames _must_ be initialized!!!
   * @param packList the list of packages to send
   * @throws Exception if something is wrong
   */
  private void sendFiles(String packList) throws Exception {
    if (packNames == null) {
      throw new Exception("Package to PackageFileName hash has not been initialized");
    }
    StringTokenizer st = new StringTokenizer(packList);
    byte [] fileBytes;
    // now send each file
    while (st.hasMoreTokens()) {
      String fileName = rpmPrefix + (String) packNames.get(st.nextToken());
      File rpm = new File(fileName);
      if (!rpm.exists()) { throw new Exception("File " + fileName + " does not exists"); }

      System.out.println("Sending: " + fileName + " " + rpm.length());
      fileName = fileName.substring(fileName.indexOf('/') +1);
      writeOut(rpmFile + " " + justFileName(fileName) + " " + rpm.length() + "\n");
      FileInputStream fs = new FileInputStream(rpm);
      fileBytes = new byte[(int) rpm.length()];
      fs.read(fileBytes);
      os.write(fileBytes);
      fs.close();
    }
    writeOut(modDone + "\n");
  }

  /**
   * Helper function for sendFiles()... this removes all the
   * directories, and sends just the filename from the string variable
   */
   private String justFileName(String f) {
     String returnString = new String(f); // get a copy 
     while (returnString.indexOf('/') != -1) {
       returnString = returnString.substring(returnString.indexOf('/') +1);
     }
     return returnString;
   }



  /**
   * This writes the string we want to the output stream. This is here
   * to make the code look a little cleaner. We can also change how we
   * are writing to the stream.
   *
   * @param string is the string we want to write
   *
   * @throws IOException if something goes wrong
   */
  private final void writeOut(String s) throws IOException {
    os.write(s.getBytes());
  }

  public String getInfo() {    
    return "This module checks the integritiy for these 5 installed packages: .....";
  }
  
  
  public static void main(String args[]) {
    EDModule te = new BaseMD5Examiner();
    String arg;
    
    if (args.length > 0)
      arg = args[0];
    else
      arg = "";
    System.out.println(te.start(new EDInputStream(System.in), System.out, arg));
  }
}
