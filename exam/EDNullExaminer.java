
import java.io.InputStream;
import java.io.OutputStream;
import java.io.DataInputStream;
import java.io.IOException;

/**
 * This is the Examiner version of the NullModule. It listens for a 1
 * from the Target. Please see EDModule.java for the method
 * definitions.
 */
public class EDNullExaminer extends EDModule {

    public String start(InputStream is, OutputStream os, String args) {
	byte b[] = new byte[1];
	b[0] = 0x00;
	try {
	    System.out.println("Module waiting for response");
	    DataInputStream dis = new DataInputStream(is);
	    dis.readFully(b);
	}
	catch (IOException e) {
	    e.printStackTrace();
	    System.out.println("EDNullExaminerModule: error reading from socket");
	    return "MERR error reading from stream";
	}
	if (b[0] == 0x01) {
	    return "CONT Received 0x01 from Target";
	}
	return "CONT error... invalud response from Target";
    }	

    public String getInfo() {
	return "This is the NullExaminerModule. It expects a 0x01 form the Target.";
    }


}

