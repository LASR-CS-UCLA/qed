
import java.io.*;

/**
 * This is the Examiner version of the NullModule. It listens for a 1
 * from the Target. Please see EDModule.java for the method
 * definitions.
 */
public class EDNullExaminer extends EDModule {

    public String start(InputStream is, OutputStream os, String args) {
      String s;
	try {
	    System.out.println("Module waiting for response");
	    BufferedReader br = new BufferedReader(new InputStreamReader(is));
	    s = br.readLine();
	}
	catch (IOException e) {
	    e.printStackTrace();
	    System.out.println("EDNullExaminerModule: error reading from socket");
	    return "MERR error reading from stream";
	}
	if (s.equals("1")) {
	    return "CONT Received 1 from Target";
	}
	return "CONT error... invalud response from Target";
    }	

    public String getInfo() {
	return "This is the NullExaminerModule. It expects a 1 form the Target.";
    }


}

