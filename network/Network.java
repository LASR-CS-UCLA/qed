package qed.network;


public class Network {

    int networktype = null; //0 indicates Panoply sphere, 1 indicates legacy 802.11
    int channel = null;
    String networkname = null;
    
    public Network(int type, String name) {
	networktype=type;
	networkname=name;
    }

    public Network(int type, String name, int chan) {
	networktype=type;
	networkname=name;
	channel=chan;
    }


    public String toString() {
	return (new String((networktype==0 ? "panoply" : "legacy") + " : " + networkname));
    }	
}
