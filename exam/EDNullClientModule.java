
import java.io.InputStream;
import java.io.OutputStream;
import java.io.IOException;

/**
 * This is the Client version of the NullModule. It sends a 1 to the
 * server. Please see EDModule.java for the method definitions.
 */
public class EDNullClientModule extends EDModule {

    public String start(InputStream is, OutputStream os) {
	try {
	    byte[] b = new byte[1];
	    b[0] = 0x01;
	    os.write(b);
	}
	catch (IOException e) {
	    e.printStackTrace();
	    System.out.println("EDNullClientModule: error writing to socket");
	    return "EDNullClientModule: error writing to socket";
	}
	return "EDNullClientModule: sent 0x01 sucessfully";
    }	

    public String getInfo() {
	return "This is the NullClientModule. It simple returnes a 0x01 to the Server.";
    }



}

