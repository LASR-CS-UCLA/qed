

import java.net.*;

/**
 * EDTarget is run on the target by ???. It listens for connections
 * (which are modules being sent) and starts up an EDTargetProcessor
 * to handle the incomming connection.
 *
 * @author panoply@lasr.cs.ucla.edu
 */

public class EDTarget implements Runnable {
    
  //  private final static int EDTARGETPORT = 15001;
  private String platform;
  
  public EDTarget(String sPlatform) {
    platform = sPlatform;
  }
  
  /**
   * Starts the EDTarget Thread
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
    ServerSocket welcomeSocket = new ServerSocket(EDConsts.EDTARGETPORT);

    while(true) {
      // start a Processor once we get an incomming connection
      Socket s = welcomeSocket.accept();
      EDTargetProcessor p = new EDTargetProcessor(s, platform);
      Thread thread = new Thread(p);
      thread.start();
    }
    
    //      welcomeSocket.close();
  }
  

  public static void main(String Argv[]) {
    if (Argv.length == 0) {
      System.out.println("usage: java EDTarget platform_string");
      System.exit(-1);
    }
    
    try {
      EDTarget ed = new EDTarget(Argv[0]);
      ed.listen();
    }
    catch (Exception e) {
      e.printStackTrace();
    }
  }
  
  
}

