
import java.util.*;


/**
 * Filler class until the QED Client is actually completed.
 */

public class QEDClient implements EventListener {

  /**
   * This _MUST_ be implemented by whatever wants to receive the
   * events from the EDTargetProcessor
   *
   * @param m is the message we receive with the event
   */
  public void handelEDEvent(EDMessage m)
  {
    try {
      String modInfo = m.get();
      System.out.println(modInfo);

      // -- call off into other methods to query user
      Thread.sleep(7000);

      System.out.println("Accepting module");
      m.set(EDMessage.ACCEPTMODULE);
    }
    catch (Exception e) {
      e.printStackTrace();
    }
  }


  public static void main(String argv[]) throws Exception
  {
    if (argv.length == 0) {
      System.out.println("usage: java EDTarget platform_string");
      System.exit(-1);
    }

    QEDClient qedc = new QEDClient();
    // argv is the platform string. see exam.conf ...
    EDTarget ed = new EDTarget(argv[0]);
    ed.addListener(qedc);
    Thread thread = new Thread(ed);
    thread.start();
    thread.join();
    // now just chill and wait for an event
    
  }


}
