package qed.exam;

/**
 * This is used by the QED Client, and by the EDTargetProcessor to
 * pass messages around. These message right now only say 'Accept
 * Module' or 'Reject Module'
 *
 */
public class EDMessage {

  public static String ACCEPTMODULE = "ACCEPT";
  public static String REJECTMODULE = "REJECT";

  private boolean available;
  private String message;
  private String newArgs;

  public EDMessage() {
    available = false;
  }

  public synchronized String get() {
    while (available == false) {
      try {
	wait();
      } catch (InterruptedException e) {
	e.printStackTrace();
      }
    }
    available = false;
    notifyAll();
    return message;
  }

  public synchronized void set(String m) {
    while (available == true) {
      try {
	wait();
      } catch (InterruptedException e) {
	e.printStackTrace();
      }
    }
    message = m;
    available = true;
    notifyAll();
  }
  
  public synchronized void setArgs(String a) {
    newArgs = a;
  }
  public synchronized String getArgs() {
    return newArgs;
  }
}
