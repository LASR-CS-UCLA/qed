package qed.network;

import java.io.*;

public class WirelessConfig {
    String iface;
    Runtime rt;
    static boolean monitoring = false;
    
	public WirelessConfig(String device) {
	iface = device;
	rt = Runtime.getRuntime();
    }
    
    public void setESSID(String essid) {
	try {
	    String command[] = new String[] {"/sbin/iwconfig", iface,"essid",essid};
	    //(rt.exec("/sbin/iwconfig " + iface + " essid " + essid)).waitFor();
	    (rt.exec(command)).waitFor();
	//System.out.println("Essid set to "+essid);
	} catch (Exception ioe){ioe.printStackTrace();}
    }
    
    public void setChannel(int chan) {
	try {
	    (rt.exec("/sbin/iwconfig " + iface + " channel " + chan)).waitFor();
	    //System.out.println("Channel set to "+chan);
	} catch (Exception ioe){ioe.printStackTrace();}
    }


    /*************
     ** setMode **
     *************
     ** setMode sets the connectivity mode for the wireless interface **
     ** 0 indicates managed
     ** 1 indicates ad-hoc 
     *******************************************************************/
    public void setMode(int mode) {
	try {
	//System.out.println("received : "+mode);
	(rt.exec("/sbin/iwconfig " + iface + " mode " + (mode==1 ? "ad-hoc" : "managed"))).waitFor();
	//System.out.println("Mode set to "+(mode==1 ? "ad-hoc" : "managed"));
	} catch (Exception ioe){ioe.printStackTrace();}

    }
    
    /****************
     ** setMonitor **
     ****************
     ** setMonitor turns on/off monitoring
     ** false -- turn off monitoring (reset interface) 
     ** true -- turn on monitoring
     *******************************************************************/
    public void setMonitor(boolean monitor) {
	if(monitoring && (monitor==false)) { 
	    resetIface();
	    monitoring = false;
	}
	else if(!monitoring && (monitor==true)) {
	    monitorIface();
	    monitoring=true;
	}
    }

    public void resetIface() {
	System.out.println("resetting interface.");	
             try {
	    (rt.exec("/usr/bin/killall qedhopper")).waitFor();
	    (rt.exec("/sbin/iwpriv " + iface + " monitor 0 0")).waitFor();
    	    (rt.exec("/sbin/iwpriv " + iface + " card_reset")).waitFor();
	    (rt.exec("/sbin/iwpriv " + iface + " monitor 0 0")).waitFor();
            
	} catch (Exception ioe){ioe.printStackTrace();}

    }
    
    public void monitorIface() {
	try {
	    rt.exec("/sbin/iwpriv " + iface + " monitor 2 2");
	    rt.exec("/sbin/qedhopper " + iface + " -n 400");
	} catch (Exception ioe){ioe.printStackTrace();}
    }
     
     public void joinNetwork(Network target) {
	try {
	    //(rt.exec("echo /sbin/iwpriv " + iface + " monitor 0 0")).waitFor();
            //(rt.exec("echo /sbin/iwpriv " + iface + " card_reset")).waitFor();
            //(rt.exec("echo /sbin/iwpriv " + iface + " monitor 0 0")).waitFor();
	    
	    Thread.sleep(500);
	    (rt.exec(new String[] { "/sbin/iwconfig", 
				    iface, 
				    "essid",
				    target.networkname,
				    "mode",
				    (target.managed == true ? "managed" : "ad-hoc"),
				    "channel",
				    new String(" " + target.channel)})).waitFor();
	    getAddress(target);
	} catch (Exception ioe) {ioe.printStackTrace();}
     }    

    public void getAddress(Network target) {
	String clientapp;
	clientapp = "/sbin/dhclient.orig";

	try {
	    (rt.exec("rm /var/state/dhcp/dhclient.leases")).waitFor();
 	    (rt.exec(clientapp + " " + iface)).waitFor();
	    (rt.exec("killall " + clientapp)).waitFor();
    	     } catch (Exception ioe) {ioe.printStackTrace();}
    }    

    public String getStrength() {
	InputStream is;
	BufferedReader br;
	Process p;
	String tmp = new String("unknown");
	try {
	String command[] = new String[] {"/sbin/iwconfig",iface};
//, "|", "cut", "-d':'", "-f","2","|","cut","-d' '","-f","1"};
        p = rt.exec(command);
	is = p.getInputStream();
	br = new BufferedReader(new InputStreamReader(is));
	p.waitFor();
	while(br.ready()){
	tmp = br.readLine();
	int i = tmp.indexOf("Link",0);
	if(i>=0) {return tmp.substring(i+13,i+19); }
       }   
	return tmp;
} catch (Exception e) {e.printStackTrace(); }
	return tmp;
}
    
    public static void main(String args[]) {
	WirelessConfig wc = new WirelessConfig(args[0]);
	wc.setESSID(args[1]);
	wc.setMode(Integer.parseInt(args[2]));
	
    }
    
    
}
