package qed.sphere;

import java.io.*;

public abstract class SphereEvent implements Serializable {
    
    static final int JOIN_EVENT = 0;
    
    int eventtype;
    
    public SphereEvent() {
	System.out.println("SphereEvent constuctor called.");
    }

    public abstract void handler(Sphere referrer);
    
}


