package qed.network;


public class Network {

int networktype; //0 indicates Panoply sphere, 1 indicates legacy 802.11
String networkname;

public Network(int type, String name) {
networktype=type;
networkname=name;
}

public String toString() {
	return (new String((networktype==0 ? "panoply" : "legacy") + " : " + networkname));
	}	
}
