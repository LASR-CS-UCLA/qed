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

  private static final String sendingFile = "FILE";
  private static final String updatedOK = "UPOK";
  private static final String doneSending = "DONE";

  private static final String tmpRpmDir = "rpms/";

  OutputStream os;
  EDInputStream is;

  public String start(EDInputStream _is, OutputStream _os,  String args) {
    
    is = _is;
    os = _os;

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

    try {
      String line = is.readLine();
      while (!line.startsWith(doneSending)) {
	System.out.println(line);
	StringTokenizer st = new StringTokenizer(line);
	if(!line.startsWith(sendingFile) || st.countTokens() < 3) {
	  System.out.println("Error in file sending protocol");
	  continue;
	}
	else {
	  st.nextToken();
	  //	  getRpm(filename, length);
	  getRpm(st.nextToken(), Integer.valueOf(st.nextToken()).intValue());
	}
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
	while (updateResult.indexOf('\n') != -1) {
	  updateResult.replace('\n',' ');
	}
	writeOut("Update module error " + updateResult + "\n");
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
  
    
  private String doUpdate() {
    try {
      Runtime rt = Runtime.getRuntime();
      Process proc = rt.exec("rpm -U --quiet --nosignature --nodigest " + tmpRpmDir + "*" );
      BufferedReader in = new BufferedReader(new InputStreamReader(proc.getInputStream()));
	    
      String returnResult =  "";
      String input = in.readLine();
      while(input != null) {
	returnResult += input;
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
  
  private void getRpm(String rpmFileName, int length) throws Exception {
    FileOutputStream rpmFileOut = new FileOutputStream(new File(tmpRpmDir + rpmFileName));
    byte[] rpmBytes = new byte[length];
    int readBytes = 0;
    while (readBytes < length) {
      readBytes += is.read(rpmBytes,readBytes,length-readBytes);
    } 
    rpmFileOut.write(rpmBytes);
    rpmFileOut.close();
  }
  
  
  private final void writeOut(String s) throws IOException {
    os.write(s.getBytes());
  }
  
  public String getInfo() {
    return "This will update the packages that the EDPackage module has found to be out of date";
  }
  
}
