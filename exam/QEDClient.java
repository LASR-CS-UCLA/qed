
import java.util.*;


/**
 * Filler class until the QED Client is actually completed.
 */

public class QEDClient implements EventListener {


  public void handelEDEvent(EDMessage m)
  {
    try {
      String modInfo = m.get();
      System.out.println(modInfo);
      // process -- call off into other methods
      Thread.sleep(7000);
      System.out.println("Accepting module");
      m.set(EDMessage.ACCEPTMODULE);
      // done.
    }
    catch (Exception e) {
      e.printStackTrace();
    }
  }

  public void startEDTarget(String arg) {

    try {
      // argv is the platform string. see exam.conf ...
      EDTarget ed = new EDTarget(arg);
      ed.addListener(this);
      Thread thread = new Thread(ed);
      thread.start();
      thread.join();
    }
    catch (Exception e) {
      e.printStackTrace();
    }  

    // now just chill and wait for an event

  }


  public static void main(String argv[])
  {
    if (argv.length == 0) {
      System.out.println("usage: java EDTarget platform_string");
      System.exit(-1);
    }

    QEDClient qedc = new QEDClient();
    qedc.startEDTarget(argv[0]);
    
    // now just chill and wait for an event
    
  }


}
