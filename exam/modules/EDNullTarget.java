package qed.exam.modules;

import qed.exam.EDInputStream;
import qed.exam.EDModule;
import java.io.InputStream;
import java.io.OutputStream;
import java.io.IOException;

/**
 * This is the Target version of the NullModule. It sends a 1 to the
 * Examiner. Please see EDModule.java for the method definitions.
 */
public class EDNullTarget extends EDModule {


  public String start(EDInputStream is, OutputStream os, String args) {
    try {
      String s = new String("1\n");

      //	    Thread.sleep(1000);
      os.write(s.getBytes());
      os.flush();

    }
    catch (Exception e) {
      e.printStackTrace();
      System.out.println("EDNullTargetModule: error writing to stream");
      return "MERR error writing to stream";
    }
    return "CONT sent 1 sucessfully";
  }	
  
  public String getInfo() {
    return "This is the NullTargetModule. It simple returnes a sucessful";
  }

  

}

