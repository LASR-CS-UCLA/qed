package qed.sphere;

import java.net.*;
import java.util.*;

import qed.discovery.*;
import qed.network.*;


public class Sphere extends HashMap implements Runnable {

    
    static public int INCOMING_PORT = 1701;
    boolean physical = false; //do we represent a physical area or grouping?
    
    String myname; //local identifier
    
    //Attribute []attrs; //local attributes--structured XML?
    //Service []svcs; //services we can extend to other spheres
    
    Sphere children[]; //my immediate children
    Sphere parents[];  //my parents
    Sphere peers[];    //other spheres with whom I have an active relationship
    
    //ConnectionGraph
    
    SphereHandle spheremgr; //who manages this sphere and sphere security
    

    private DiscoveryServer ds;
    private String iface = new String("eth0"); //read from properties,
					       //or autodetect
    static private ServerSocket srvSock = null;                           
    public Sphere(String spherename) {
	myname = spherename;
	
	//identify if sphere already exists, and if so, join it
       	//find the Sphere Manager, if one exists
	//otherwise, start one.
	
    }
    
    //My local policy
    //Locally offered services
    
    public void registerLocalService() { }; //Service newservice);  
     //register a local service
    
    //a new sphere is joining us
    public void addChild(Sphere child) { } 

    //we're joining another sphere
    public void joinParent(Sphere parent) { } 
    
    //we're merging with another sphere
    public void mergeSphere(Sphere mergingsphere) { }
    
    public void start() { //We need to start all normal sphere functions
	//SecurityManager sm = new SecurityManager();
	//sm.start();            //start security manager
	//if a physical sphere, start beacon
	if(physical) {
	    try {
		NetworkInterface nic = NetworkInterface.getByName(iface);
		Enumeration addresses = nic.getInetAddresses();
		InetAddress localadd = (InetAddress) addresses.nextElement();
		Network localnet = new Network(0,myname,3);
		localnet.setManaged(false);
		localnet.setWEP(false);
		localnet.setIPSecGateway(localadd);
		System.out.println("Running Beacon");
		Thread t = new Thread(new DiscoveryServer(localnet.writeOut(),localadd));
		t.start();

	    } catch (SocketException se) {se.printStackTrace();}
	}
	
	//identify other local spheres
	//register with other spheres as appropriate
	//wait for incoming connections
	System.out.println((physical == true ? "physical " : "" )+"Sphere " + myname + " started.");
    }
    
    public void run() {
	System.out.println("Sphere running");
	
	//Open a server socket and wait for incoming connections
	
	try {
	    srvSock = new ServerSocket(Sphere.INCOMING_PORT);
	    while(true) {
		Socket connection = srvSock.accept();
		(new Worker(connection)).start();
	    }
	}
	
	catch(Exception e) {
	    e.printStackTrace();
		}
	
    }

    public static void main(String args[]) { //boot strap a sphere

	//Process command-line arguments using jgetopt?
	Sphere me = new Sphere(args[0]);
	if(args.length > 1 && args[1].equals("physical")) me.physical = true;
	me.start();
	me.run();
    }

    protected void finalize() {
        if (srvSock != null) {
            try {
		System.out.println("Closing server socket.");
                srvSock.close();
            } catch (Exception e) {
                e.printStackTrace();
            }
            srvSock = null;
        }
    }

}

/*

Sphere vocabulary:

Sibling--a sphere is a sibling to another if they share at least one parent

Child--Sphere A is a child of sphere B if sphere A claims membership
to sphere B and sphere B accepts.



*/
class Worker extends Thread {
	Socket sock = null;
	Worker(Socket s) {
		sock = s;
	}
	
	public void run() {
		try {
		    
			sock.close();
		}
		catch (Exception e) {
			e.printStackTrace();
		}
	}
							
}
