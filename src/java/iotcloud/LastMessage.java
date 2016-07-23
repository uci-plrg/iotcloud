package iotcloud;

import java.nio.ByteBuffer;

class LastMessage extends Entry {
	private long machineid;
	private long seqnum;
	
	LastMessage(long _machineid, long _seqnum) {
		machineid=_machineid;
		seqnum=_seqnum;
	}

	long getMachineID() {
		return machineid;
	}

	long getSequenceNumber() {
		return seqnum;
	}
	
	static Entry decode(ByteBuffer bb) {
		long machineid=bb.getLong();
		long seqnum=bb.getLong();
		return new LastMessage(machineid, seqnum);
	}

	void encode(ByteBuffer bb) {
		bb.put(Entry.TypeLastMessage);
		bb.putLong(machineid);
		bb.putLong(seqnum);
	}
	
	int getSize() {
		return 2*Long.BYTES+Byte.BYTES;
	}

	byte getType() {
		return Entry.TypeLastMessage;
	}
}


