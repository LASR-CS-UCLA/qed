
import java.io.*;
import java.net.*;

/**
 * This is the Client version of the NullModule. It sends a 1 to the
 * server. Please see EDModule.java for the method definitions.
 */
public class EDNullClientModule extends EDModule {

    Socket _socket;

    public int start(Socket s) {
	_socket = s;
	try {
	    DataOutputStream outbuf = new DataOutputStream(_socket.getOutputStream());
	    outbuf.writeBytes("1\n");
	}
	catch (IOException e) {
	    e.printStackTrace();
	    System.out.println("EDNullServerModule: error writing to socket");
	    return 0;
	}
	return 1;
    }	

    public String getInfo() {
	return "This is the NullClientModule. It simple returnes a '1' to the Server.";
    }



}

