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

  OutputStream os;
  EDInputStream is;
  HashMap examHM;

  String packageFile;

  public String start(EDInputStream _is, OutputStream _os, String args) {

    is = _is;
    os = _os;

    
    // get the ExamineLocation and process...
    StringTokenizer st = new StringTokenizer(args," ");
    if (st.countTokens() < 2) {
      return mError + " Invalid Parameters to PackageExaminer Module";
    }


    if(st.nextToken().equals("Target")) {
      packageFile = st.nextToken();
      return examOnTarget(new File(packageFile));
    } else {
      packageFile = st.nextToken();
      return examOnExaminer(new File(packageFile));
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

    try {
      // get the file info
      int length = (int) f.length();
      byte[] fileBytes = new byte[length];
      FileInputStream fs = new FileInputStream(f);
      fs.read(fileBytes);
      fs.close();

      // send the info
      sendAllInfo(fileBytes);
      // get response
      String response = is.readLine();
      System.out.println(response);
      if (response.equals(modID + " " + targetUptoDate)) {
	//	System.out.println(mContinue + " Target Packages are up to date");
	return mContinue + " Target Packages are up to date";
      }
      else {
	response = is.readLine();
	System.out.println(mExecute + " Null " + response);
	return mExecute + " RpmUpdate " + packageFile + " " + response;
      }
    }
    catch (Exception e) {
      e.printStackTrace();
      return mError + " " + e.getMessage();// + " " + e.getCause();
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
    int retry = sendRetry; // DO WE NEED THE sendRetry stuff?!?!?
    while (!(response.startsWith(modID + " " + gotAllOK) || retry == 0)) {
      writeOut(modID + " " + sendingAll + " " + fileBytes.length + "\n");
      os.write(fileBytes);
      response = is.readLine();
      retry--;
    }
    System.out.println(response);
    //      if (retry == 0) {
    //	System.out.println(mError + " Target error receiving All package info");
    //	return mError + " Target error receiving All package info";
    //      }
  }



  /**
   * Handels the communication if the package comparisons are goign to
   * be done on the Examiner. It sends the names of the packages in
   * the file that contains the package names and their build dates,
   * then waits for the Target to send the build dates, does the
   * comparison, and passes up the information about what module
   * should be run next.
   *
   * @param f is the File that contains the pacakge info
   * @returns String which communicates the the Framework what to do next
   */
  private String examOnExaminer(File f) {

    if (!f.exists()) {
      return mError + " Invalid file of packagenames to PackageExaminer Module";
    }

    try {
      // do everything
      String outdatedPackages = doCompare(sendPackageNames(getPackageInfo(f)));
      

      if (outdatedPackages.equals("")) {
	writeOut(modID + " " + targetUptoDate + "\n");
	return mContinue + " Target is up todate!";
      }
      else {
	writeOut(modID + "  outOfDate \n");
	writeOut(outdatedPackages + "\n");
	return mExecute + " RpmUpdate " + packageFile + " " + outdatedPackages;
      }
    } catch (Exception e) {
      e.printStackTrace();
      return mError + " " + e.getMessage();// + " " + e.getCause();
    }

  }


  /**
   * This sends the package names to the Target and waits for the
   * response that it got everything ok. The response is followed by
   * the builddates of the packages the Examiner wishs to check on.
   *
   * @param packageInfo is the package names and build dates for comparison
   * @return String which is the list of build date from the Target
   */
  private String sendPackageNames(String packageInfo) throws Exception {

    StringTokenizer st = new StringTokenizer(packageInfo, "| \n");
    examHM = new HashMap();
    String sendPackage = "";

    // toss out the first line, which contains where the updates are
    st.nextToken();

    // first get all the names and stuff into a data structure
    while (st.hasMoreTokens()) {
      String name = st.nextToken();
      sendPackage += name + " ";
      examHM.put(name, new Integer(st.nextToken()));
      // remove the full file name
      st.nextToken();
    }
        System.out.println("Sending: " + sendPackage);

    // now send the names and wait for response
    writeOut(modID + " " + sendingNames + "\n");
    writeOut(sendPackage + "\n");
    String response = is.readLine();
    if (!response.startsWith(modID + " " + gotNamesOK)) {
      throw new Exception(mError + " Error sending package names to target");
    }
    return is.readLine();
    
  }


  /**
   * This method does the comparison of the build dates the Target has
   * sent back wit hthe build dates the Examiner has on record. If
   * figured out which packages on the Target are out of date.
   *
   * @param tpi the list of packages and build dates from the Target
   * @return String the packages which are outdated on the Target
   */
  private String doCompare(String tpi) {
    //    System.out.println("Got following from target: " + tpi);
    
    StringTokenizer st = new StringTokenizer(tpi, "| \n");
    String outdatedPackages = "";
    String pName;
    while (st.hasMoreTokens()) {
      pName = st.nextToken();
      if (pName.startsWith("package")) {
	// if the package didn't exist on the target, we need to skip
	// past the 'package %{NAME} is not installed'
	st.nextToken(); st.nextToken(); st.nextToken(); st.nextToken();
      }
      else {
	if ((new Integer(st.nextToken())).compareTo(examHM.get(pName)) < 0) {
	  outdatedPackages += pName + " ";
	}
      }
    }

    //    System.out.println("Target has these outdated pacakges " + outdatedPackages);
    return outdatedPackages;

  }



  /**
   * Reads in a file into a string.
   *
   * @param f the file with the package info
   * @returns String containing the package info
   */
  private String getPackageInfo(File f) throws Exception {
    int length = (int) f.length();
    byte[] fileBytes = new byte[length];
    FileInputStream fs = new FileInputStream(f);
    fs.read(fileBytes);
    fs.close();
    return new String(fileBytes);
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


  public static void main(String args[]) {
    EDModule te = new EDTestExaminer();
    String arg;
    
    if (args.length > 0)
      arg = args[0];
    else
      arg = "";
    System.out.println(te.start(new EDInputStream(System.in), System.out, arg));
  }



}

