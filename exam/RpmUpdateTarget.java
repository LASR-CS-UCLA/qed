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

  BufferedReader br;
  OutputStream os;
  InputStream is;
  DataInputStream dis;

  public String start(InputStream _is, OutputStream _os,  String args) {
    
    is = _is;
    os = _os;
    br = new BufferedReader(new InputStreamReader(is));
    dis = new DataInputStream(is);
    
    try {
      File tempdir = new File(tmpRpmDir);
      if (!tempdir.exists()) {
	tempdir.createNewFile();
      }
    }
    catch (Exception e) {
      System.out.println("Error creating temp directory for download");
      return mError + " Error creating temp directory for download";
    }

    try {
      String line = br.readLine();
      while (!line.startsWith(doneSending)) {
	StringTokenizer st = new StringTokenizer(line);
	if(!st.nextToken().startsWith(sendingFile) || st.countTokens() < 3) {
	  System.out.println("Error in file sending protocol");
	  continue;
	}
	else {
	  getRpm(st.nextToken(), Integer.valueOf(st.nextToken()).intValue());
	}
      }
    }
    catch (Exception e) {
      e.printStackTrace();
      System.out.println("Error receiving or writing file");
      return mError;
    }
      

    // run the rpm command
    

    // send back ok
    try {
      writeOut(updatedOK + "\n");
    }
    catch (Exception e) {
      e.printStackTrace();
    }

    return mContinue;
  }


  private void getRpm(String rpmFileName, int length) throws Exception {
    FileOutputStream rpmFileOut = new FileOutputStream(new File(tmpRpmDir + rpmFileName));
    byte[] rpmBytes = new byte[length];
    dis.readFully(rpmBytes);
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
