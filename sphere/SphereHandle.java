package qed.sphere;

import qed.network.*;
import java.util.*;
import java.net.*;
import java.nio.*;
import java.nio.channels.*;
import java.io.*;

public class SphereHandle implements Serializable{
    protected Network net;  
     
    public SphereHandle(Sphere caller) {
	//net = netdesc; //the network description of the represented sphere
    }
    
    public void queueEvent() {};  //Queue an outbound event for this sphere
    public void join (Sphere s) {  //Join this sphere
	

    }
    public void leave () { }; //Leave this sphere
    public void reconnect () { };
    public void disconnect () { };
    public void getServices () { };
    public void requestService ( ) { };
}
