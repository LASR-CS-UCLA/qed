package qed.sphere;

import qed.network.*;
import java.util.*;
import java.net.*;

public class SphereHandle {
    protected Network net;  
    protected Sphere local;  //the local sphere
    
    public SphereHandle(Network netdesc, Sphere caller) {
	net = netdesc; //the network description of the represented sphere
	local = caller; 
    }
    
    public void queueEvent() {};  //Queue an outbound event for this sphere
    public void join () { }; //Join this sphere
    public void leave () { }; //Leave this sphere
    public void reconnect () { };
    public void disconnect () { };
    public void getServices() { };
    
}
