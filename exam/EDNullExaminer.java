
import java.io.InputStream;
import java.io.OutputStream;
import java.io.IOException;

/**
 * This is the Examiner version of the NullModule. It listens for a 1
 * from the Target. Please see EDModule.java for the method
 * definitions.
 */
public class EDNullExaminer extends EDModule {

    public String start(InputStream is, OutputStream os) {
	byte[] b = new byte[1];
	b[0] = 0x00;
	try {
	    is.read(b);
	}
	catch (IOException e) {
	    e.printStackTrace();
	    System.out.println("EDNullExaminerModule: error reading from socket");
	    return "EDNullExaminerModule: error reading from socket";
	}
	if (b[0] == 0x01) {
	    return "EDNullExaminerModule: Received 0x01 from Target";
	}
	return "EDNullExaminerModule: error... invalud response from Target";
    }	

    public String getInfo() {
	return "This is the NullExaminerModule. It expects a 0x01 form the Target.";
    }


}

