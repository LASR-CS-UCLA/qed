package qed.exam.modules;

import qed.exam.EDInputStream;
import qed.exam.EDModule;
import java.io.*;

/**
 * This is the Examiner version of the NullModule. It listens for a 1
 * from the Target. Please see EDModule.java for the method
 * definitions.
 */
public class EDTestExaminer extends EDModule {
  
  public String start(EDInputStream is, OutputStream os, String args) {
    String line;
    try {
      System.out.println("Test Module (" + args + ")");
      line = is.readLine();
      System.out.println("Got " + line);
    }
    catch (IOException e) {
      e.printStackTrace();
      System.out.println("EDNullExaminerModule: error reading from socket");
      return "MERR error reading from stream";
    }
    return "EXEC " + args;
  }	
  
  public String getInfo() {
    return "This is the TestExaminerModule.";
  }
  
  public static void main(String args[]) {
    EDModule te = (EDModule) new EDTestExaminer();
    String arg;
    
    if (args.length > 0)
      arg = args[0];
    else
      arg = "";
    System.out.println(te.start(new EDInputStream(System.in), System.out, arg));
  }
  
}

