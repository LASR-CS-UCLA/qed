package qed.heartbeat;

import java.lang.*;

public class HeartBeatClientTimer extends Thread {
    long timeout;
    int nano;

    Object mutex = new Object();

    public HeartBeatClientTimer(long timeout_) {
	timeout = timeout_;
	nano = 0;

	setDaemon(true);
    }

    public HeartBeatClientTimer(long timeout_, int nano_) {
	timeout = timeout_;
	nano = nano_;

	setDaemon(true);
    }

    public void run() {
	while(true) {
	    try {
		if(nano == 0) {
		    Thread.sleep(timeout);
		}
		else {
		    Thread.sleep(timeout, nano);
		}
	    }
	    catch(InterruptedException e) {
		continue;
	    }
	    
	    synchronized(mutex) {
		timeoutReached();
	    }
	}
    }

    public void reset() {
	interrupt();
    }

    public void timeoutReached() {
	System.out.println("Timeout reached.");

	//	Thread[] threads = new Thread[4];
	//	enumerate(threads);

	//	for(int i = 0; i < threads.length; ++i) {
	//	    System.out.println(threads[i]);
	//	}
	
	//	threads[0].destroy();

	//	System.out.println("I'm still ok!");

    }

    public void interrupt() {
	synchronized(mutex) {
	    super.interrupt();
	}
    }
}
