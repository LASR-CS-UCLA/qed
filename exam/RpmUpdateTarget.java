import java.io.*;
import java.util.*;

/**
 * This module does package updating (decontamination) based on
 * information passed to it from other modules. This module does not
 * require any arguments.
 *
 */
public class RpmUpdateTarget extends EDModule {

  // module return constants
  private static final String mContinue = "CONT";
  private static final String mExecute = "EXEC";
  private static final String mError = "MERR";

  // module comm constants
  private static final String sendingFile = "FILE";
  private static final String updatedOK = "UPOK";
  private static final String doneSending = "DONE";

  private static final String tmpRpmDir = "rpms/";

  OutputStream os;
  EDInputStream is;

  public String start(EDInputStream _is, OutputStream _os,  String args) {
    
    is = _is;
    os = _os;

    // check for the tempdir to store the rpms
    try {
      File tempdir = new File(tmpRpmDir);
      if (!tempdir.exists()) {
	tempdir.mkdir();
      }
    }
    catch (Exception e) {
      System.out.println("Error creating temp directory for download");
      return mError + " Error creating temp directory for download";
    }


    // get the rpms
    try {
      String line = is.readLine();
      while (!line.startsWith(doneSending)) {
	System.out.println(line);
	StringTokenizer st = new StringTokenizer(line);
	if(!st.nextToken().equals(sendingFile) || st.countTokens() < 2) {
	  System.out.println("Error in file sending protocol");
	  continue;
	}
	getRpm(st.nextToken(), Integer.valueOf(st.nextToken()).intValue());
	line = is.readLine();
      }
    }
    catch (Exception e) {
      e.printStackTrace();
      System.out.println("Error receiving or writing file");
      return mError;
    }
      

    // run the rpm command
    System.out.println("Running update ... ");
    String updateResult = doUpdate();
    System.out.println("updateResult is : " + updateResult);


    // send back ok
    try {
      if (!updateResult.startsWith(mError)) {
	writeOut(updatedOK + "\n");
      }
      else {
	writeOut("Update module error " + updateResult + "\n");
	System.out.println("Update module error " + updateResult + "\n");
	return mError + " " + "Update module error " + updateResult;
      }
      
      // delete everything
      File tempdir = new File(tmpRpmDir);
      File[] allfiles = tempdir.listFiles();
      for (int i = 0; i < allfiles.length; ++i) {
	allfiles[i].delete();
      }
      tempdir.delete();
      
    }
    catch (Exception e) {
      e.printStackTrace();
    }
    
    return mContinue;
  }
  
    
  /**
   * Runs the rpm updated command on all the received rpms.
   *
   * @returns String the output of the rpm update command (if any)
   */
  private String doUpdate() {
    try {
      Runtime rt = Runtime.getRuntime();
      Process proc = rt.exec("rpm -U --quiet --nosignature --nodigest " + tmpRpmDir + "*" );
      BufferedReader in = new BufferedReader(new InputStreamReader(proc.getInputStream()));
	    
      String returnResult =  "";
      proc.waitFor();
      String input = in.readLine();
      while(input != null) {
	returnResult += input + " ";
	input = in.readLine();
      }
      in.close();
      return returnResult;
    }
    catch (Exception e) {
      e.printStackTrace();
      return mError + " Error during rpm update";
    }
  }
  
  /**
   * Get the rpm from the inputstream.
   *
   * @param rpmFileName the name of the file to save the data as
   * @param length the number of bytes to get out of the inputstream
   *
   * @throws IOException if there is an I/O error
   */
  private void getRpm(String rpmFileName, int length) throws IOException {
    FileOutputStream rpmFileOut = new FileOutputStream(new File(tmpRpmDir + rpmFileName));
    byte[] rpmBytes = new byte[length];
    int readBytes = 0;
    while (readBytes < length) {
      readBytes += is.read(rpmBytes,readBytes,length-readBytes);
    } 
    rpmFileOut.write(rpmBytes);
    rpmFileOut.close();
  }
  
  /**
   * write a string into the output stream. This is here so the code
   * looks cleaner.
   *
   * @param s the string we want to send
   * @throws IOException is there is an I/O error
   */  
  private final void writeOut(String s) throws IOException {
    os.write(s.getBytes());
  }
  
  public String getInfo() {
    return "This will update the packages that the EDPackage module has found to be out of date";
  }
  
}
