package qed.network;

import java.io.*;

public class WirelessConfig {
    String iface;
    Runtime rt;
    boolean monitoring = false;
    public WirelessConfig(String device) {
	iface = device;
	rt = Runtime.getRuntime();
    }
    
    public void setESSID(String essid) {
	try {
	rt.exec("/sbin/iwconfig " + iface + " essid " + essid);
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
	rt.exec("/sbin/iwconfig " + iface + " mode " + (mode==1 ? "ad-hoc" : "managed"));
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
	    //rt.exec("/usr/bin/killall qedhopper");
            rt.exec("/sbin/iwpriv " + iface + " monitor 0 0");
 	    rt.exec("/sbin/iwpriv " + iface + " card_reset");
	} catch (Exception ioe){ioe.printStackTrace();}

    }
    
    public void monitorIface() {
	try {
	    rt.exec("/sbin/iwpriv " + iface + " monitor 2 2");
	    //rt.exec("/sbin/qedhopper " + iface + " -n 400");
	} catch (Exception ioe){ioe.printStackTrace();}
    }
    
    public static void main(String args[]) {
	WirelessConfig wc = new WirelessConfig(args[0]);
	wc.setESSID(args[1]);
	wc.setMode(Integer.parseInt(args[2]));
	
    }
    
    
}
