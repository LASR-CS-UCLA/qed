package qed.exam.modules;

import qed.exam.EDInputStream;
import qed.exam.ModuleLoader;
import qed.exam.EDModule;
import java.io.*;

/**
 * This is the Target version of the NullModule. It sends a 1 to the
 * Examiner. Please see EDModule.java for the method definitions.
 */
public class EDTestTarget extends EDModule {
  public String start(EDInputStream is, OutputStream os, String args) {
    try {
      os.write(new String("take " + args + "\n").getBytes());
      os.flush();
    }
    catch (Exception e) {
      e.printStackTrace();
      System.out.println("EDNullTargetModule: error writing to stream");
      return "MERR error writing to stream";
	}
    return "CONT";
  }	
  
  public String getInfo() {
    return "This is the TestTargetModule.";
  }

  public static void main(String args[]) {
    EDModule te = new EDTestExaminer();
    
    System.out.println(te.start(new EDInputStream(System.in), System.out, ""));
  }
  
}

