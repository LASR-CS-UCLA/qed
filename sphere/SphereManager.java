package qed.sphere;

import java.util.*;

import qed.discovery.*;

public class SphereManager {
    protected boolean isConnected = false;
    protected boolean isLocallyConnected = false;
    protected Vector localSpheres;
    protected Vector homeSpheres;
    protected Vector connectedSpheres;
    
    public SphereManager() {
	localSpheres = new Vector();
	homeSpheres = new Vector();
	connectedSpheres = new Vector();
    }
    
    
    public synchronized void registerLocalSpheres(Vector incominglocals) {
	localSpheres = incominglocals;
    }

    public Vector getLocalSpheres() {
	return localSpheres;
    }
    
    public Vector getConnectedSpheres() {
	return connectedSpheres;
    }
    
    public synchronized void connectToLocalSphere(String sphere) {
	
    }


}
