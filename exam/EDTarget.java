package qed.exam;

import java.net.*;
import java.util.*;
import qed.client.*;

/**
 * EDTarget is run on the target by ???. It listens for connections
 * (which are modules being sent) and starts up an EDTargetProcessor
 * to handle the incomming connection.
 *
 * @author panoply@lasr.cs.ucla.edu
 */

public class EDTarget implements Runnable {
    
  //  private final static int EDTARGETPORT = 15001;
  private boolean _die = false;
  private String platform;
  private QEDClient qedc;

  public EDTarget(String sPlatform) 
  {
    // setup the EDTarget
    platform = sPlatform;
  }
  
  /**
   * Starts the EDTarget Thread
   */
  public void run() 
  {
    try {
      listen();
    }
    catch (Exception e) {
      e.printStackTrace();
    }
  }
  
  /**
   * Kill the server socket and exit the thread
   */
  public void die() {
    _die = true;
  }

  /**
   * Main method which accepts incomming connections and starts a
   * thread to handel the connection.
   *
   * @throws Exception if something goes wrong
   */
  private void listen() throws Exception 
  {
    
    // setup connection
    ServerSocket welcomeSocket = new ServerSocket(EDConsts.EDTARGETPORT);

    Thread thread = null;
    while(!_die) {
      // start a Processor once we get an incomming connection
      Socket s = welcomeSocket.accept();
      long begintime = System.currentTimeMillis();
      EDTargetProcessor p = new EDTargetProcessor(s, platform);
      p.addListener(qedc);
      thread = new Thread(p);
      thread.start();
      thread.join();
      long endtime = System.currentTimeMillis();
      /*      java.io.FileOutputStream logOut = new java.io.FileOutputStream("RunLog1", true);
      logOut.write(("TotalRuntime:" + (endtime - begintime) + "-----------------------------\n\n").getBytes());
      logOut.close();*/
      System.out.println("**" + qedc.startTime +" " + qedc.dhcpTime + " " + qedc.ipsecTime +" "+ (new GregorianCalendar().getTimeInMillis()));
      System.exit(0);
      /*
      // delete the files
      java.io.File cd = new java.io.File(EDConsts.cacheDir);
      java.io.File[] allm = cd.listFiles();
      for (int i = 0; i < allm.length; ++i) {
	allm[i].delete();
      }
	
      // downgrade the rpms
      Runtime rt = Runtime.getRuntime();
      Process proc = rt.exec("rpm -U --quiet --nodigest --oldpackage oldrpms/*");
      proc.waitFor();
      System.out.println("OK to run Examiner");
			  
      */

    }
    welcomeSocket.close();
    if (thread != null) {
      thread.join();
    }
  }
  

  /**
   * Stores the QEDClient, so the EDTarget processor can send an Event
   * back up to the QEDClient.
   *
   * @param _qedc is the QEDclient which started this thread and will
   * be waiting for the events.
   */
  public void addListener(QEDClient _qedc) {
    qedc = _qedc;
  }


  public static void main(String Argv[])
  {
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

