package qed.sphere;

import qed.network.*;
import java.io.*;
import java.util.*;
import java.net.*;



public class SphereHandle implements Serializable{
    protected Network net;  
    protected Socket sock;
    public SphereHandle(Sphere caller) {
	net = caller.getNetwork();
    }
    public SphereHandle(Network netdesc) {
	net = netdesc;
    }
    
    public void queueEvent() {};  //Queue an outbound event for this sphere
    public void join (Sphere s) {  //Join this sphere
	try {
	    sock = new Socket(net.getGateway(), Sphere.EXT_INCOMING_PORT);
	    ObjectOutputStream oos = new ObjectOutputStream(sock.getOutputStream());
	    oos.writeObject(new SphereJoinEvent(s.getHandle()));
	    oos.flush();
	    
	} catch (Exception e) {e.printStackTrace();}
    }
    
    public void confirmJoin (Sphere s) {  //Join this sphere
	try {
	    sock = new Socket(net.getGateway(), Sphere.EXT_INCOMING_PORT);
	    ObjectOutputStream oos = new ObjectOutputStream(sock.getOutputStream());
	    oos.writeObject(new SphereConfirmJoinEvent(s.getHandle()));
	    oos.flush();
	    
	} catch (Exception e) {e.printStackTrace();}
    }
    
    public void leave () { }; //Leave this sphere
    public void reconnect () { };
    public void disconnect () { };
    public void getServices () { };
    public void requestService ( ) { };

    public static void main(String args[]) {

	Network testnet = new Network(0,"test",3);
	testnet.setManaged(false);
	testnet.setWEP(false);
	try {
	testnet.setGateway(InetAddress.getByName(args[1]));
	} catch(Exception e) {e.printStackTrace();}
	SphereHandle sh = new SphereHandle(testnet);
	Sphere s = new Sphere(args[0]);
	s.physical = true;
	Thread t = new Thread(s);
	s.start();
	t.start();
	System.out.println(sh);
	sh.join(s);

    }

    public String toString() {
	return net.writeOut();
    }
}
