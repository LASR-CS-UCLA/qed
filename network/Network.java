package qed.network;

import java.util.*;

public class Network {

    int networktype = 0; //0 indicates Panoply sphere, 1 indicates legacy 802.11
    int channel = 0;
    String networkname = null;
    boolean managed = false;
    boolean wep = false;
    long timeseen = 0;

    public Network(int type, String name) {
	networktype=type;
	networkname=name;
	touch();
    }

    public Network(int type, String name, int chan) {
	networktype=type;
	networkname=name;
	channel=chan;
	touch();
    }
    
    public void touch() {
	timeseen = (new Date()).getTime();
    }

    public long getTime() {
	return timeseen;
    }

    public boolean equals(Object o) {
	Network n = (Network) o;
	if(n.networktype==networktype && 
	   n.channel==channel &&
	   n.networkname.equals(networkname) &&
	   n.managed == managed &&
	   n.wep == wep) return true;
	return false;

    }
    
    public void setManaged(boolean ismanaged) {
    	managed=ismanaged;
	}

    public void setWEP(boolean haswep) {
    	wep=haswep;
	}
		
 
    public int networkType() { 
		return networktype;
	} 
    public String networkName() { 
		return networkname;
	} 

public String toString() {
	return (new String((networktype==0 ? "panoply" : "802.11") + " : " + networkname + " : channel " + channel + " : managed " + managed ));
    }	
}
