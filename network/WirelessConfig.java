package qed.network;

public class WirelessConfig {
    String iface;
    Runtime rt;
    public WirelessConfig(String device) {
	iface = device;
	rt = Runtime.getRuntime();
    }
    
    public void setESSID(String essid) {
	try {
	rt.exec("/sbin/iwconfig " + iface + " essid " + essid);
	} catch (Exception e){}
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
	} catch(Exception e) {}
    }
    
    public static void main(String args[]) {
	WirelessConfig wc = new WirelessConfig(args[0]);
	wc.setESSID(args[1]);
	wc.setMode(Integer.parseInt(args[2]));

    }
}
