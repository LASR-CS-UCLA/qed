package qed.heartbeat;
import java.net.InetAddress;

public class HeartBeatMessageSpec {
    byte[] flags = new byte[2];
    
    int packetRevoked;
    int packetAdded;

    byte[] revokedAddresses;
    byte[] addedAddresses;

    public HeartBeatMessageSpec() {
	for(int i = 0; i < flags.length; ++i) {
	    flags[i] = 0;
	}
	
	packetRevoked = 0;
	packetAdded = 0;
    }

    public HeartBeatMessageSpec(InetAddress[] added, InetAddress[] revoked) {
	for(int i = 0; i < flags.length; ++i) {
	    flags[i] = 0;
	}

	packetRevoked = (revoked == null) ? 0 : revoked.length;
	packetAdded = (added == null) ? 0 : added.length;

	revokedAddresses = new byte[packetRevoked * 4];
	addedAddresses = new byte[packetAdded * 4];

	setAddressArrays(added, revoked);
    }

    private void setAddressArrays(InetAddress[] added, InetAddress[] revoked) {
	byte[] address;

	for(int i = 0; i < packetAdded; ++i) {
	    address = added[i].getAddress();

	    for(int j = 0; j < address.length; ++j) {
		addedAddresses[4 * i + j] = address[j];
	    }
	}
	for(int i = 0; i < packetRevoked; ++i) {
	    address = revoked[i].getAddress();

	    for(int j = 0; j < address.length; ++j) {
		revokedAddresses[4 * i + j] = address[j];
	    }
	}
    }

    public byte[] getFlags() {
	return flags;
    }

    public int getPacketRevoked() {
	return packetRevoked;
    }

    public int getPacketAdded() {
	return packetAdded;
    }

    public byte[] getRevokedAddresses() {
	return revokedAddresses;
    }

    public byte[] getAddedAddresses() {
	return addedAddresses;
    }
}
