package qed.exam.modules;

import qed.exam.EDInputStream;
import qed.exam.EDConsts;
import qed.exam.EDModule;
import java.io.*;
import java.util.LinkedList;
import java.util.HashMap;
import java.util.StringTokenizer;

/**
 * The Target process:
 * 1. Receive list of files
 * 2. run rpm to determine if the packages are installed
 * 3. Send the list of the installed ones to the examiner
 * 4. receive the files
 * 5. run the verify command
 * 6. return results to Examiner and to local user
 */

public class BaseMD5Target extends EDModule {

  private OutputStream os;
  private EDInputStream is;
  
  private static final String pList = "PACKAGES";
  private static final String rpmFile = "FILE";
  private static final String modDone = "DONE";
  private static final String tempRPMDir = "rpms/";
    
  private LinkedList rpmList;
  private HashMap vInfo;

  public String start(EDInputStream _is, OutputStream _os, String args) {

    os = _os;
    is = _is;

    //
    // get the list of rpms to check
    //
    String packList = "";
    try { packList = is.readLine(); } catch (Exception e) 
      { e.printStackTrace(); return EDConsts.mError + " error receiving initial package list "; }
    if (!packList.startsWith(pList)) {
      return EDConsts.mError + " error in comm... expecting pacakge list";
    }
    // trim
    packList = packList.substring(pList.length());

    
    //
    // run rpm once to find out whats installed
    //
    String packInst;
    try {
      packInst = getInstalledRPMS(packList);
    } catch (Exception e) {
      e.printStackTrace();
      return EDConsts.mError + " error determining which packages are installed";
    }


    //
    // send list
    //
    try { writeOut(pList + " " + packInst + "\n"); } catch (Exception e)
      { e.printStackTrace(); return EDConsts.mError + " error sending package list "; }



    //
    // receive files
    //
    try {
      getRPMS();
    } catch (Exception e) {
      return EDConsts.mError + " Error receiving and writing rpm file";
    }



    //
    // now run the verify command
    //
    String rpmOutput;
    try {
      rpmOutput = doVerify();
    } catch (Exception e) {
      e.printStackTrace();
      return EDConsts.mError + " error running rpm command ";
    }

    
    //
    // so something with the results;
    //
    cleanOutput(rpmOutput);
    System.out.println(get_vInfo());
    try { deleteTmp(); } catch (Exception e) {e.printStackTrace();}
    //    System.out.println("Result of rpm command is: \n" + rpmOutput);
    

    return EDConsts.mContinue;
  }


  /**
   * cleans up the output, and fills in vInfo
   */
  private void cleanOutput(String output) {
    StringTokenizer st = new StringTokenizer(output, "\n");
    String line = st.nextToken();
    vInfo = new HashMap();
    while (st.hasMoreTokens()) {   // VERY UGLY! CLEAN UP! 
      if (line.startsWith("RPM:")) {
	String p = line.substring(5);
	LinkedList vLines = new LinkedList();
	line = st.nextToken();
	while (!line.startsWith("RPM:")) {
	  vLines.add(line);
	  if (!st.hasMoreTokens()) {
	    break;
	  }
	  line = st.nextToken();
	}
	if (vLines.size() != 0) {
	  vInfo.put(p, vLines);
	}
      }
    }
  }



  /**
   * return a parsed vInfo as a string
   */
  private String get_vInfo() {
    java.util.Vector packages = new java.util.Vector(vInfo.keySet());
    String theInfo = "";
    for (int i = 0; i < packages.size(); ++i) {
      String p = (String) packages.elementAt(i);
      Object [] verI = ((LinkedList) vInfo.get(p)).toArray();
      theInfo += "The package " + p + " has these problems: \n";
      for (int j = 0; j < verI.length; ++j) {
	theInfo += parseVLine((String) verI[j]) + "\n";
      }
      theInfo += "\n";

      doForcedInstall(p);
    }
    return theInfo;
  }

  private void doForcedInstall(String pkg) {
      String rpm = tempRPMDir + pkg;
      String rpmOutput = "";
      try {
	  System.out.println("Replacing package " + pkg);
	  Runtime rt = Runtime.getRuntime();
	  
	  Process proc = rt.exec("rpm -Uvh --force " + rpm);

	  
	  BufferedReader in = new BufferedReader(new InputStreamReader(proc.getInputStream()));
	  rpmOutput += "rpm -Uvh --force " + rpm + "\n";
	  String outputLine;
	  while ((outputLine = in.readLine()) != null) {
	      rpmOutput += outputLine + "\n";
	  }
	  
	  System.out.println(rpmOutput + "\n" + modDone + "\n");  
      } catch (Exception e) {e.printStackTrace(); }
      
  

  }

  /**
   * provides a pritable string of what the problems are with a
   * particular file.
   * @param line the line output from rpm
   * @returns String containing the analysis of the line
   */
  // Example output:  S.5....T c /etc/pam.d/system-auth
  private String parseVLine(String line) {
    String file = line.substring(11);
    String parsed = "File " + file + " has these problems:\n";
    for (int i = 0; i < 8; ++i) {
      if (line.startsWith("missing")) {
	parsed += "\t- This file is missing! -\n";
	break;
      }
      else if (line.charAt(i) != '.') {
	if (line.charAt(i) == '?') {
	  parsed += "\t- Undetermined error with: ";
	}
	else {
	  parsed += "\t- ";
	}
	switch(i) {
	case 0:
	  parsed += "File Size -\n";
	  break;
	case 1:
	  parsed += "File Mode -\n";
	  break;
	case 2:
	  parsed += "MD5 Sum -\n";
	  break;
	case 3:
	  parsed += "Device major/minor number mis-match -\n";
	  break;
	case 4:
	  parsed += "readlink(2) path mis-match -\n";
	  break;
	case 5:
	  parsed += "File User Ownership -\n";
	  break;
	case 6:
	  parsed += "File Group Ownership -\n";
	  break;
	case 7:
	  parsed += "File Time -\n";
	  break;
	default:
	  parsed += "General Module Error !!! -\n";
	}
      }
    }
    return parsed;
  }


  /**
   * Run rpm -V on all the rpms we got form the exminer, and then send
   * the results to the Exmainer, and delete the rpms
   * @throws Exception when something goes wrong
   */
  private String doVerify() throws Exception {
    if (rpmList == null) {
      throw new Exception("rpmList is null... it must be initialized before doVerify() is called");
    }  
    
    String rpmOutput = "";
    while (rpmList.size() > 0) {
      String rpm = (String) rpmList.removeFirst();
      Runtime rt = Runtime.getRuntime();
      Process proc = rt.exec("rpm -Vp " + rpm);
      BufferedReader in = new BufferedReader(new InputStreamReader(proc.getInputStream()));
      rpmOutput += "RPM: " + rpm + "\n";
      String outputLine;
      while ((outputLine = in.readLine()) != null) {
	rpmOutput += outputLine + "\n";
      }
    }
    writeOut(rpmOutput + "\n" + modDone + "\n");

    return rpmOutput;
  }



  /**
   * delete the tmpdir and everything in it
   */
  private void deleteTmp() {
    // delete files
    File tempdir = new File(tempRPMDir);
    File[] allfiles = tempdir.listFiles();
    for (int i = 0; i < allfiles.length; ++i) {
      allfiles[i].delete();
    }
    tempdir.delete();
  }



  /**
   * Get the rpms from the Examiner and build a file list
   * @throws Exception if something goes wrong
   */
  private void getRPMS() throws Exception {
    File tempdir = new File(tempRPMDir);
    if (!tempdir.exists()) {
      tempdir.mkdir();
    }
    rpmList = new LinkedList();
    String fileLine = is.readLine();
    while (!fileLine.startsWith(modDone)) {
      System.out.println(fileLine);
      StringTokenizer st = new StringTokenizer(fileLine);
      st.nextToken();
      String fileName = st.nextToken();
      rpmList.add(tempRPMDir + fileName);
      int fileSize = Integer.parseInt(st.nextToken());
      byte [] fileBytes = new byte[fileSize];
      FileOutputStream theFile = new FileOutputStream(tempRPMDir + fileName);
      int readBytes = 0;
      while (readBytes < fileSize) {
	readBytes += is.read(fileBytes, readBytes, fileSize-readBytes);
      }
      fileLine = is.readLine();
      theFile.write(fileBytes);
      theFile.close();
    }
  }



  /**
   * Determine what packages that the Examiner wants to query are
   * actually installed.
   * @param packList the whole list of packages from the Examiner
   * @retruns String which is the list of packages actually installed
   * @throws Excaption if something went wrong
   */
  private String getInstalledRPMS(String packList) throws Exception {
    String packInst = "";
    Runtime rt = Runtime.getRuntime();
    Process proc = rt.exec("rpm -q " + packList + " --queryformat %{NAME}\\n");
    String pName;
    BufferedReader in = new BufferedReader(new InputStreamReader(proc.getInputStream())); 
    while ((pName = in.readLine()) != null) {
      if (!pName.startsWith("package ")) {
	packInst += pName + " ";
      }
    }
    return packInst;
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
    EDModule te = new BaseMD5Target();
    String arg;
    
    if (args.length > 0)
      arg = args[0];
    else
      arg = "";
    System.out.println(te.start(new EDInputStream(System.in), System.out, arg));
  }
}
