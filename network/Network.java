package qed.network;


public class Network {

    int networktype = 0; //0 indicates Panoply sphere, 1 indicates legacy 802.11
    int channel = 0;
    String networkname = null;
    int managed = 0; //0 indicates ad-hoc, 1 indicates managed
    public Network(int type, String name) {
	networktype=type;
	networkname=name;
    }

    public Network(int type, String name, int chan) {
	networktype=type;
	networkname=name;
	channel=chan;
    }
    void setManaged(boolean ismanaged) {
	if(ismanaged) managed = 1;
	else managed = 0;
    }

    public String toString() {
	return (new String((networktype==0 ? "panoply" : "802.11") + " : " + networkname));
    }	
}
