import java.io.*;
import java.util.*;

/**
 * This module does package updating (decontamination) based on
 * information passed to it from other modules. The arguments the
 * argument that should be passed to this module is a list of the
 * packages that need to be updated.
 *
 */
public class RpmUpdateExaminer extends EDModule {


  // module return constants
  private static final String mContinue = "CONT";
  private static final String mExecute = "EXEC";
  private static final String mError = "MERR";

  private static final String sendingFile = "FILE";
  private static final String updatedOK = "UPOK";
  private static final String doneSending = "DONE";

  private OutputStream os;
  private EDInputStream is;
  private HashMap fileNameHM;
  private String updateDir;

  public String start(EDInputStream _is, OutputStream _os, String args) {
    
    is = _is;
    os = _os;
    
    StringTokenizer argsST = new StringTokenizer(args);
    
    // build the packagename->filename hash
    fileNameHM = new HashMap();
    String rpmFileInfo = new String(getFileBytes(argsST.nextToken()));
    StringTokenizer rpmFileST = new StringTokenizer(rpmFileInfo, "| \n");
    updateDir = rpmFileST.nextToken();
    while (rpmFileST.hasMoreTokens()) {
      String name = rpmFileST.nextToken();
      rpmFileST.nextToken(); // toss out the build date
      fileNameHM.put(name, rpmFileST.nextToken());
    }

    // begin the send process
    while (argsST.hasMoreTokens()) {
	sendRPM(argsST.nextToken());
    }


    try {
      writeOut(doneSending + "\n");
      String response = is.readLine();
      if(!response.startsWith(updatedOK)) {
	System.out.println(mError + " " + response);
	return mError + " " + response;
      }
    }
    catch (Exception e) {
      e.printStackTrace();
      return mError + " Error getting ok response";
    }
    return mContinue;
			     
  }

  
  private byte[] getFileBytes(String f) {
    try {
      File pFile = new File(f);
      int length = (int) pFile.length();
      FileInputStream inStream = new FileInputStream(pFile);
      byte[] fileBytes = new byte[length];
      inStream.read(fileBytes);
      inStream.close();
      return fileBytes;
    }
    catch (Exception e) {
      e.printStackTrace();
      System.out.println("Error reading file from disk");
    }
    return new byte[0];
  }  
  
  
  
  private void sendRPM(String rpmName) {
    String rpmFileName = (String) fileNameHM.get(rpmName);
    System.out.println("sending: " + updateDir + "/" + rpmFileName);
    byte[] rpmBytes = getFileBytes(updateDir + "/" +  rpmFileName);
    try {
      writeOut(sendingFile + " " + rpmFileName + " " + rpmBytes.length + "\n");
      os.flush();
      os.write(rpmBytes);
      os.flush();
    }
    catch (Exception e) {
      e.printStackTrace();
      System.out.println("Error sending file " + rpmFileName);
    }
  }

  private final void writeOut(String s) throws IOException {
    os.write(s.getBytes());
  }


  public String getInfo() {
    return "This will update the packages that the EDPackage module has found to be out of date";
  }







}
