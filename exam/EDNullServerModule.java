
import java.io.*;
import java.net.*;

/**
 * This is the Server version of the NullModule. It listens for a -1,
 * 0, or 1 from the client. Please see EDModule.java for the method
 * definitions.
 */
public class EDNullServerModule extends EDModule {

    Socket _socket;

    public int start(Socket s) {
	_socket = s;
	String result;
	try {
	    BufferedReader inbuf = new BufferedReader(new InputStreamReader(_socket.getInputStream()));
	    result = inbuf.readLine();
	}
	catch (IOException e) {
	    e.printStackTrace();
	    System.out.println("EDNullServerModule: error reading from socket");
	    return 0;
	}
	return Integer.parseInt(result);
    }	

    public String getInfo() {
	return "This is the NullServerModule. It expects a -1, 0, or 1 form the client.";
    }


}

