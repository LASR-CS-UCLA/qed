package qed.sphere;

import qed.network.*;
import java.io.*;
import java.util.*;
import java.net.*;



public class SphereHandle implements Serializable{
    protected Network net;  
     
    public SphereHandle(Sphere caller) {
	//net = netdesc; //the network description of the represented sphere
    }
    
    public void queueEvent() {};  //Queue an outbound event for this sphere
    public void join (Sphere s) {  //Join this sphere
	try {
	Socket sock = new Socket(net.getGateway(), Sphere.EXT_INCOMING_PORT);
	ObjectOutputStream oos = new ObjectOutputStream(sock.getOutputStream());
	oos.writeObject(new SphereJoinEvent(this));
	sock.close();
	} catch (Exception e) {e.printStackTrace();}
    }
    public void leave () { }; //Leave this sphere
    public void reconnect () { };
    public void disconnect () { };
    public void getServices () { };
    public void requestService ( ) { };
}
