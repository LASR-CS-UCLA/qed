package qed.heartbeat;

import java.net.*;

public class HeartBeatQuery {
    byte[] flags = new byte[2];
    byte[] seqNum = new byte[2];
    
    byte[] missedMessages;

    final int headerLength = 0;			   

    public HeartBeatQuery() {

    }

    public HeartBeatQuery(byte[] message) {
	int offset = 0;

	for(int i = 0; i < flags.length; ++i) {
	    flags[i] = message[offset++];
	}

	for(int i = 0; i < seqNum.length; ++i) {
	    seqNum[i] = message[offset++];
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

    public byte[] toBytes() {
	int offset = flags.length + seqNum.length;

	byte[] message = null;

	return message;
    }


    public String toString() {
	String string = new String();
	byte[] address = new byte[4];
	InetAddress[] addresses;

	//flags...
	
	string += "Sequence Numer: " + getSeqNum() + '\n';
	
	//Signature...

	return string;
    }
}
