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
public class EDPackageTarget extends EDModule {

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

  OutputStream os;
  EDInputStream is;

  public String start(EDInputStream _is, OutputStream _os, String args) {

    is = _is;
    os = _os;

    // get the ExamineLocation and process...
    StringTokenizer st = new StringTokenizer(args," ");
    if (st.countTokens() < 1) {
      return mError + " Invalid Parameters to PackageTarget Module";
    }

    if(st.nextToken().equals("Target")) {
      return examOnTarget();
    } else {
      return examOnExaminer();
    }

  }



  /**
   * Handels the communication if the package comparisons are goign to
   * be done on the Target. It a list of packages and their build
   * dates, then compares them to the local packages to be done and passes up the
   * information about what module should be run.
   *
   * @returns String returning info to the ED framework
   */
  private String examOnTarget() {

    // get the package info and return OK
    try {

      String needUpdates = localCompare(getRemotePackageInfo());
      
      if (needUpdates.equals("")) {
	System.out.println(modID + " " + targetUptoDate);
	writeOut(modID + " " + targetUptoDate + "\n");
	os.flush();
      }
      else {
	System.out.println(modID + " " + targetOutofDate + " " + needUpdates);
	writeOut(modID + " " + targetOutofDate + "\n");
	writeOut(needUpdates + "\n");
	os.flush();
      }

      return "--Packages which need updating are: " + needUpdates;

    }
    catch (Exception e) {
      e.printStackTrace();
      return mError + " " + e.getMessage();// + " " + e.getCause();
    }


  }





  /**
   * This get the list of packages and build dates from the Examier so
   * we can do the comparison on the local Target.
   *
   * @return String list of package names and build dates
   */
  private String getRemotePackageInfo() throws Exception {
    
    String result = is.readLine();
    System.out.println(result);
    
    if (!result.startsWith(modID + " " + sendingAll)) {
      writeOut(modID + " Invalid command... expecting package list\n");
      throw new Exception(mError + " Invalid command... expecting package list");
    }
    
    /*    StringTokenizer st = new StringTokenizer(result);
    if (st.countTokens() < 3) {
      writeOut(modID + " Invalid params to SendAll command\n");
      throw new Exception(mError + " Invalid params to SendAll command");	
    }
    st.nextToken(); st.nextToken();
    */

    //    int size = Integer.valueOf(st.nextToken()).intValue();
    int size = Integer.valueOf(result.substring(10)).intValue();
    byte[] dataBytes = new byte[size];
    int readBytes = 0;
    while (readBytes < size) {
      readBytes = is.read(dataBytes,readBytes,size-readBytes);
    }

    writeOut(modID + " " + gotAllOK + "\n");
    return new String(dataBytes);
    
  }
  




  /**
   * This method takes the list of packages and build dates received
   * from the Examiner and compares them to the local packages.
   *
   * @param packageInfo the list of packages and build dates
   * @return String the list of out of date packages
   */
  private String localCompare(String packageInfo) throws Exception {
    
    StringTokenizer st = new StringTokenizer(packageInfo, "| \n");
    HashMap hm = new HashMap();
    String comparePackage = "";

    // toss out first line which contains where the updates are on the
    // examiner
    st.nextToken();

    // first get all the names and stuff into a data structure
    while (st.hasMoreTokens()) {
      String name = st.nextToken();
      comparePackage += name + " ";
      hm.put(name, new Integer(st.nextToken()));
      // toss out the full file name
      st.nextToken();
    }

    //    System.out.println("Local packages we compare to: " + comparePackage);

    // next get the rpminfo out and do the compare
    String returnResult = "";
    Runtime rt = Runtime.getRuntime();
    Process proc = rt.exec("rpm -q " + comparePackage + " --queryformat %{NAME}\\n%{BUILDTIME}\\n");
    BufferedReader in = new BufferedReader(new InputStreamReader(proc.getInputStream()));
    String pName;
    while ((pName = in.readLine()) != null) {
      if (!pName.startsWith("package ")) {
	if ((new Integer(in.readLine())).compareTo(hm.get(pName)) < 0) {
	  returnResult += pName + " ";
	}
      }
    }
    in.close();

    return returnResult;
  }






  /**
   * Handels the communication if the package comparisons are goign to
   * be done on the Examiner. It receives the names of the packages
   * the Examiner wants to check, looks up the build dates, sends them
   * to the Examiner, and then waits for the Examiner to do the
   * comparison, then passes up the information about what module
   * should be run next.
   *
   * @returns String which communicates the the Framework what to do next
   */
  private String examOnExaminer() {

    // get package info from the examiner
    try {
      String response = is.readLine();
      System.out.println(response);
      if (!response.equals(modID + " " + sendingNames)) {
	System.out.println(mError + " Invalid command from Examiner ");
	writeOut(modID + " error getting files "); 
	return mError + " Invalid command from Examiner ";
      }

      // get, process, and send the info
      sendPackageInfo(is.readLine());

      // now listen for the list of packages
      response = is.readLine();
      System.out.println(response);
      if (response.equals(modID + " " + targetUptoDate)) {
	return mContinue + " local target is uptodate";
      }
      else {
	response = is.readLine();
	return mExecute + " Null " + response;
      }
    } catch (Exception e) {
      e.printStackTrace();
      return mError + " " + e.getMessage();// + " " + e.getCause();
    }

  }


  /**
   * This method looks up the build dates and sends them to the
   * examiner.
   *
   * @param packages is the list of packages to lookup
   */
  private void sendPackageInfo(String packages) throws Exception {
    Runtime rt = Runtime.getRuntime();
    Process proc = rt.exec("rpm -q " + packages + " --queryformat %{NAME}|%{BUILDTIME}|");
    BufferedReader in = new BufferedReader(new InputStreamReader(proc.getInputStream()));
    writeOut(modID + " " + gotNamesOK + "\n");
    String returnResult = in.readLine();
    Thread.sleep(10000);
    while (!returnResult.substring(returnResult.length()-1).equals("|") &&
	   in.ready() ) {
      returnResult += "|" + in.readLine();
      System.out.println(in.ready());
      System.out.println("Now at: " + returnResult);
      
    }
    System.out.println("tried with packages: " + packages);
    System.out.println("sending: " + returnResult + "\n");
    writeOut(returnResult + "\n");
    in.close();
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
    return "This is the PackageTarget Module";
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
