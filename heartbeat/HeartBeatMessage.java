package qed.heartbeat;

import java.net.*;

public class HeartBeatMessage {
    byte[] flags = new byte[2];
    byte[] seqNum = new byte[2];
    
    byte[] signature = new byte[128];

    byte packetRevoked;
    byte[] totalRevoked = new byte[3];

    byte packetAdded;
    byte[] totalAdded = new byte[3];

    byte[] revokedAddresses;
    byte[] addedAddresses;

    final int headerLength = 140;			   

    public HeartBeatMessage(HeartBeatMessageSpec spec,
			    HeartBeatMessageFactory factory) {

	byte[] specFlags = spec.getFlags();
	byte[] factoryFlags = factory.getFlags();

	for(int i = 0; i < flags.length; ++i) {
	    flags[i] = (byte) (specFlags[i] | factoryFlags[i]);
	}

	setSeqNum(factory.getSeqNum());

	signature = factory.getEmptySignature();
	
	setPacketRevoked(spec.getPacketRevoked());
	setTotalRevoked(factory.getTotalRevoked());

	setPacketAdded(spec.getPacketAdded());
	setTotalAdded(factory.getTotalAdded());

	revokedAddresses = spec.getRevokedAddresses();
	addedAddresses = spec.getAddedAddresses();
    }

    public HeartBeatMessage(byte[] message) {
	int offset = 0;

	for(int i = 0; i < flags.length; ++i) {
	    flags[i] = message[offset++];
	}

	for(int i = 0; i < seqNum.length; ++i) {
	    seqNum[i] = message[offset++];
	}

	for(int i = 0; i < signature.length; ++i) {
	    signature[i] = message[offset++];
	}

	packetRevoked = message[offset++];

	for(int i = 0; i < totalRevoked.length; ++i) {
	    totalRevoked[i] = message[offset++];
	}
	
	packetAdded = message[offset++];

	for(int i = 0; i < totalAdded.length; ++i) {
	    totalAdded[i] = message[offset++];
	}

	if(packetRevoked > 0) {
	    revokedAddresses = new byte[4 * packetRevoked];

	    for(int i = 0; i < revokedAddresses.length; ++i) {
		revokedAddresses[i] = message[offset++];
	    }
	}

	if(packetAdded > 0) {
	    addedAddresses = new byte[4 * packetAdded];

	    for(int i = 0; i < addedAddresses.length; ++i) {
		addedAddresses[i] = message[offset++];
	    }
	}
    }

    public int getSeqNum() {
	return (((((int)seqNum[0]) & 0xff) << 8) |
	        (((int)seqNum[1]) & 0xff) );
    }

    public void setSeqNum(int seqNumInt) {
	seqNum[0] = (byte) (seqNumInt >> 8);
	seqNum[1] = (byte) (seqNumInt & 0xff) ;
    }

    public byte[] getSignature() {
	return signature;
    }

    public void setSignature(byte[] sig) {
	signature = sig;
    }

    private int getPacketStat(byte packetStat) {
	return ((int)packetStat) & 0xff; 
    }
    
    private byte setPacketStat(int packetStat) {
	return (byte) (packetStat & 0xff);
    }

    private int getTotalStat(byte[] totalStat) {
	return (((((int)totalStat[0]) & 0xff) << 16) |
		((((int)totalStat[1]) & 0xff) << 8) | 
		((((int)totalStat[2]) & 0xff) ) );
    }

    private byte[] setTotalStat(int totalStatInt) {
	byte[] totalStat = new byte[3];

	totalStat[0] = (byte)  (totalStatInt >> 16);
	totalStat[1] = (byte) ((totalStatInt >> 8) & 0xff);
	totalStat[2] = (byte)  (totalStatInt & 0xff);
	
	return totalStat;
    }

    public int getPacketRevoked() {
	return getPacketStat(packetRevoked);
    }

    public void setPacketRevoked(int packetRevokedInt) {
	packetRevoked = setPacketStat(packetRevokedInt);
    }

    public int getTotalRevoked() {
	return getTotalStat(totalRevoked);
    }

    public void setTotalRevoked(int totalRevokedInt) {
	totalRevoked = setTotalStat(totalRevokedInt);
    }

    public int getPacketAdded() {
	return getPacketStat(packetAdded);
    }

    public void setPacketAdded(int packetAddedInt) {
	packetAdded = setPacketStat(packetAddedInt);
    }

    public int getTotalAdded() {
	return getTotalStat(totalAdded);
    }

    public void setTotalAdded(int totalAddedInt) {
	totalAdded = setTotalStat(totalAddedInt);
    }

    private InetAddress[] getAddresses(byte[] addressList, 
				       int addressListSize) {

	InetAddress[] addresses = new InetAddress[addressListSize];
	byte[] address = new byte[4];

	for(int i = 0; i < addressListSize; ++i) {
	    for(int j = 0; j < address.length; ++j) {
		address[j] = addressList[4 * i + j];
	    }
	    try {
		addresses[i] = 
		    InetAddress.getByAddress(null,address);
	    }
	    catch(UnknownHostException e) {
		e.printStackTrace();
		System.exit(-1);
	    }
	}
	return addresses;
    }

    public InetAddress[] getRevokedAddresses() {
	return getAddresses(revokedAddresses, getPacketRevoked());
    }

    public InetAddress[] getAddedAddresses() {
	return getAddresses(addedAddresses, getPacketAdded());
    }

    public byte[] toBytes() {
	int offset = flags.length + seqNum.length;

	byte[] message = toBytesZeroSignature();

	for(int i = 0; i < signature.length; ++i) {
	    message[offset++] = signature[i];
	}

	return message;
    }

    public byte[] toBytesZeroSignature() {
	byte[] message = new byte[headerLength +
				  getPacketAdded() * 4 + 
				  getPacketRevoked() * 4];
	int offset = 0;
	
	for(int i = 0; i < flags.length; ++i) {
	    message[offset++] = flags[i];
	}

	for(int i = 0; i < seqNum.length; ++i) {
	    message[offset++] = seqNum[i];
	}

	for(int i = 0; i < signature.length; ++i) {
	    message[offset++] = 0;
	}

	message[offset++] = packetRevoked;

	for(int i = 0; i < totalRevoked.length; ++i) {
	    message[offset++] = totalRevoked[i];
	}
	
	message[offset++] = packetAdded;

	for(int i = 0; i < totalAdded.length; ++i) {
	    message[offset++] = totalAdded[i];
	}

	for(int i = 0; i < getPacketRevoked() * 4; ++i) {
	    message[offset++] = revokedAddresses[i];
	}

	for(int i = 0; i < getPacketAdded() * 4; ++i) {
	    message[offset++] = addedAddresses[i];
	}

	return message;
    }

    public String toString() {
	String string = new String();
	byte[] address = new byte[4];
	InetAddress[] addresses;

	//flags...
	
	string += "Sequence Numer: " + getSeqNum() + '\n';
	
	//Signature...

	string += "Packet Revoked: " + getPacketRevoked() + '\n';
	string += "Total Revoked: " + getTotalRevoked() + '\n';

	string += "Packet Added: " + getPacketAdded() + '\n';
	string += "Total Added: " + getTotalAdded() + '\n';

	string += "Revoked Addresses: \n";

	addresses = getRevokedAddresses();

	for(int i = 0; i < getPacketRevoked(); ++i) {
	    string += addresses[i].getHostAddress() + '\n';
	}
	
	string += "Added Addresses: \n";
	
	addresses = getAddedAddresses();

	for(int i = 0; i < getPacketAdded(); ++i) {
	    string += addresses[i].getHostAddress() + '\n';
	}

	return string;
    }
}
