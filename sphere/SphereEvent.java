package qed.sphere;

import java.io.*;

public abstract class SphereEvent implements Serializable {
    
    public SphereEvent() {
	System.out.println("SphereEvent constuctor called.");
    }

    public abstract void handler(Sphere referrer);
    
}


