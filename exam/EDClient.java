

import java.net.*;

/**
 * EDClient is run on the client by ???. It listens for connections
 * (which are modules being sent) and starts up an EDClientProcessor
 * to handle the incomming connection.
 *
 * @author panoply@lasr.cs.ucla.edu
 */

public class EDClient implements Runnable {
    
    private final static int EDCLIENTPORT = 15001;
    private String platform;

	public EDClient(String sPlatform) {
		platform = sPlatform;
	}

    /**
     * Starts the EDClient Thread
     */
    public void run() {
	try {
	    listen();
	}
	catch (Exception e) {
	    e.printStackTrace();
	}
    }
    
    
    /**
     * Main method which accepts incomming connections and starts a
     * thread to handel the connection.
     *
     * @throws Exception if something goes wrong
     */
    private void listen() throws Exception {
	
	// setup connection
	ServerSocket welcomeSocket = new ServerSocket(EDCLIENTPORT);

	while(true) {
	    // start a Processor once we get an incomming connection
	    Socket s = welcomeSocket.accept();
	    EDClientProcessor p = new EDClientProcessor(s, platform);
	    Thread thread = new Thread(p);
	    thread.start();
	}

	//	welcomeSocket.close();
    }
    

    public static void main(String Argv[]) {
	if (Argv.length == 0) {
	    System.out.println("usage: java EDClient platform_string");
	    System.exit(-1);
	}
	
	try {
	    EDClient ed = new EDClient(Argv[0]);
	    ed.listen();
	}
	catch (Exception e) {
	    e.printStackTrace();
	}
    }


}

