package qed.heartbeat;

public class HeartBeatMessageFactory {
    byte[] flags = new byte[2];
    int seqNum;

    int totalRevoked;
    int totalAdded;

    byte[] emptySignature = new byte[128];

    public HeartBeatMessageFactory() {
	for(int i = 0; i < flags.length; ++i) {
	    flags[i] = 0;
	}
	
	init(flags);
    }

    public HeartBeatMessageFactory(byte[] flags) {
	init(flags);
    }
    
    private void init(byte[] flags) {
	this.flags = flags;

	for(int i = 0; i < emptySignature.length; ++i) {
	    emptySignature[i] = 0;
	}

	seqNum = 0;

	totalRevoked = 0;
	totalAdded = 0;
    }

    public HeartBeatMessage getInstance(HeartBeatMessageSpec spec) {
	totalRevoked += spec.getPacketRevoked();
	totalAdded += spec.getPacketAdded();

	HeartBeatMessage message = new HeartBeatMessage(spec, this);

	++seqNum;

	return message;
    }

    public void reset() {
	seqNum = 0;
	
	totalRevoked = 0;
	totalAdded = 0;
    }

    public byte[] getFlags() {
	return flags;
    }

    public int getSeqNum() {
	return seqNum;
    }

    public byte[] getEmptySignature() {
	return emptySignature;
    }

    public int getTotalRevoked() {
	return totalRevoked;
    }

    public int getTotalAdded() {
	return totalAdded;
    }
}
