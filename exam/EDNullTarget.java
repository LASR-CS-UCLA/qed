
import java.io.InputStream;
import java.io.OutputStream;
import java.io.IOException;

/**
 * This is the Target version of the NullModule. It sends a 1 to the
 * Examiner. Please see EDModule.java for the method definitions.
 */
public class EDNullTarget extends EDModule {


    public String start(InputStream is, OutputStream os, String args) {
	try {
	    byte b[] = new byte[1];
	    b[0] = 0x01;
	    //	    Thread.sleep(1000);
	    os.write(b,0,1);
	    os.flush();
	}
	catch (Exception e) {
	    e.printStackTrace();
	    System.out.println("EDNullTargetModule: error writing to stream");
	    return "MERR error writing to stream";
	}
	return "CONT sent 0x01 sucessfully";
    }	

    public String getInfo() {
	return "This is the NullTargetModule. It simple returnes a sucessful";
    }



}

