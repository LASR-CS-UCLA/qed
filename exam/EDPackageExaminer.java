import java.io.*;
import java.util.*;

/*
 * This module does package comparisons based on build dates.  The
 * arguments that should be passed to this module are as follows:
 * ExamineLocation File
 *
 * ExamineLocation: do the examination on the Examiner or the Target
 * File: The list of package names and build dates
 *
 */


public class EDPackageExaminer extends EDModule {

  // module return constants
  private static final String mContinue = "CONT";
  private static final String mExecute = "EXEC";
  private static final String mError = "MERR";

  // module comm constants
  // Examiner messages
  private static final String modID = "PKGC"; // package compare
  private static final String sendingAll = "SNDA";
  private static final String sendingNames = "SNDN";
  // Target responses
  private static final String gotNamesOK = "GOTN";
  private static final String gotAllOK = "GOTA";
  private static final String targetUptoDate = "UP2D";
  private static final String targetOutofDate = "OUTD";

  private static final int sendRetry = 1;

  BufferedReader br;
  OutputStream os;
  InputStream is;

  public String start(InputStream _is, OutputStream _os, String args) {

    is = _is;
    os = _os;
    br = new BufferedReader(new InputStreamReader(is));
    
    // get the ExamineLocation and process...
    StringTokenizer st = new StringTokenizer(args," ");
    if (st.countTokens() < 2) {
      return mError + " Invalid Parameters to PackageExaminer Module";
    }

    if(st.nextToken().equals("Target")) {
      return examOnTarget(new File(st.nextToken()));
    } else {
      return examOnExaminer(new File(st.nextToken()));
    }

  }


  /**
   * Handels the communication if the package comparisons are goign to
   * be done on the Target. It sends the bytes of the file that
   * contains the packages and their build dates, then waits for the
   * comparison to be done and passes up the information about what
   * module should be run.
   *
   * @param f is the File that contains the pacakge info
   * @returns String which communicates the the Framework what to do next
   */
  private String examOnTarget(File f) {

    if (!f.exists()) {
      return mError + " Invalid file of packagenames to PackageExaminer Module";
    }

    // Read in the package info
    int length = (int) f.length();
    byte[] fileBytes = new byte[length];
    try {
      FileInputStream fs = new FileInputStream(f);
      fs.read(fileBytes);
      fs.close();
    }
    catch (Exception e) {
      e.printStackTrace();
      return mError + " Error reading file of packagesnames in PackageExaminer";
    }
    System.out.println("Going to send:\n" + new String(fileBytes));
    

    // send the package info and wait for OK
    try {
      sendAllInfo(fileBytes);
    } catch (Exception e) {
      System.out.println(mError + " Error sending/recieving package info to Target in PackageExaminer");
      e.printStackTrace();
      return mError + " Error sending/recieving package info to Target in PackageExaminer";
    }


    // wait for the results response
    try {
      String response = br.readLine();
      if (response.equals(modID + " " + targetUptoDate)) {
	System.out.println(mContinue + " Target Packages are up to date");
	return mContinue + " Target Packages are up to date";
      }
      else {
	String oldPacks = br.readLine();
	System.out.println("Out of date packages... running decontamination for the following packages: " + oldPacks);
	System.out.println(mExecute + " Null " + oldPacks);
	return mExecute + " Null " + oldPacks;
      }
    }
    catch (Exception e) {
      System.out.println("Error receiving compare results from Target");
      e.printStackTrace();
      return mError + " Error receiving compare results from Target";
    }

  }



  /**
   * This sends the whole package list with build dates and waits for
   * the OK response.
   *
   * @param fileBytes the bytes to be sent
   */
  private void sendAllInfo(byte[] fileBytes) throws Exception {
    String response = "";
    int retry = sendRetry;
    while (!(response.startsWith(modID + " " + gotAllOK) || retry == 0)) {
      writeOut(modID + " " + sendingAll + " " + fileBytes.length + "\n");
      os.write(fileBytes);
      response = br.readLine();
      retry--;
    }
    //      if (retry == 0) {
    //	System.out.println(mError + " Target error receiving All package info");
    //	return mError + " Target error receiving All package info";
    //      }
  }




  private String examOnExaminer(File f) {

    if (!f.exists()) {
      return mError + " Invalid file of packagenames to PackageExaminer Module";
    }

    // Read in the package info, and send the filenames
    String packageInfo;
    try {
      int length = (int) f.length();
      byte[] fileBytes = new byte[length];
      FileInputStream fs = new FileInputStream(f);
      fs.read(fileBytes);
      fs.close();
      packageInfo = new String(fileBytes);
    }
    catch (Exception e) {
      e.printStackTrace();
      return mError + " Error reading file of packagesnames in PackageExaminer";
    }

    // figure out what to send
    StringTokenizer st1 = new StringTokenizer(packageInfo, "| \n");
    HashMap examHM = new HashMap();
    String sendPackage = "";
    // first get all the names and stuff into a data structure
    while (st1.hasMoreTokens()) {
      String name = st1.nextToken();
      sendPackage += name + " ";
      examHM.put(name, new Integer(st1.nextToken()));
    }

    System.out.println("Sending: " + sendPackage);

    // send and wait for the correct information
    String targetPackageInfo;
    try {
      writeOut(modID + " " + sendingNames + "\n");
      writeOut(sendPackage + "\n");
      String response = br.readLine();
      if (!response.startsWith(modID + " " + gotNamesOK)) {
	return mError + " Error sending package names to target";
      }
      targetPackageInfo = br.readLine();
    } catch (Exception e) {
      e.printStackTrace();
      return mError + " error sending or receiving package info with Target";
    }

    // now do the compare
    StringTokenizer st3 = new StringTokenizer(targetPackageInfo, "| \n");
    String outdatedPackages = "";
    String pName;
    while (st3.hasMoreTokens()) {
      pName = st3.nextToken();
      if (pName.startsWith("package")) {
	st3.nextToken(); st3.nextToken(); st3.nextToken(); st3.nextToken();
      }
      else {
	if ((new Integer(st3.nextToken())).compareTo(examHM.get(pName)) < 0) {
	  outdatedPackages += pName;
	}
      }
    }

    System.out.println("Target has these outdated pacakges " + outdatedPackages);
    
    // now send target the packates that were out of date
    try {
      if (outdatedPackages.equals("")) {
	writeOut(modID + " " + targetUptoDate + "\n");
	return mContinue + " Target is up todate!";
      }
      else {
	writeOut(modID + " " + targetOutofDate + "\n");
	writeOut(outdatedPackages + "\n");
	return mExecute + " Null " + outdatedPackages;
      }

    } catch (Exception e) {
      e.printStackTrace();
      return mError + " Error sending package update info to Target " + outdatedPackages; 
    }

    // send/recv response and  take action
    //    return mContinue;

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


  public String getInfo() {
    return "This is the PackageExaminer Module";

  }


  private void sendPackageNames() throws Exception {
    //    StringTokenizer st = new StringTokenizer(packageInfo, "| \n");
    //    String sendMe = "";

    //    while (st.hasMoreTokens()) {
      
    //      st.nextToken();
    //    }



  }

  private void getPackageDates() throws Exception {

  }


  public static void main(String args[]) {
    EDModule te = new EDTestExaminer();
    String arg;
    
    if (args.length > 0)
      arg = args[0];
    else
      arg = "";
    System.out.println(te.start(System.in, System.out, arg));
  }



}

