package qed.sphere;

import java.util.*;

import qed.discovery.*;
import qed.network.*;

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
    
    public void addLocalSphere(Network net) {
	localSpheres.addElement(net);
    }
    public void delLocalSphere(Network net) {
	localSpheres.remove(net);
    }
    
    public void clearLocalSpheres() {
	localSpheres.clear();

    }

    public boolean containsLocalSphere(Network net) {
	return localSpheres.contains(net);
    }

    public void touchLocalSphere(Network net) {
	((Network )localSpheres.elementAt(localSpheres.indexOf(net))).touch();

    }

    public Vector getConnectedSpheres() {
	return connectedSpheres;
    }
    

}
