
import java.io.InputStream;
import java.io.OutputStream;
import java.io.IOException;

/**
 * This is the Server version of the NullModule. It listens for a -1,
 * 0, or 1 from the client. Please see EDModule.java for the method
 * definitions.
 */
public class EDNullServerModule extends EDModule {

    public String start(InputStream is, OutputStream os) {
	String result;
	byte[] b = new byte[1];
	b[0] = 0x00;
	try {
	    is.read(b);
	}
	catch (IOException e) {
	    e.printStackTrace();
	    System.out.println("EDNullServerModule: error reading from socket");
	    return "EDNullServerModule: error reading from socket";
	}
	if (b[0] == 0x01) {
	    return "EDNullServerModule: Received 0x01 from Client";
	}
	return "EDNullServerModule: error... invalud response from Client";
    }	

    public String getInfo() {
	return "This is the NullServerModule. It expects a 0x01 form the client.";
    }


}

