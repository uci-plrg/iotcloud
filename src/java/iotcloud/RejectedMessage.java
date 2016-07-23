package iotcloud;
import java.nio.ByteBuffer;

class RejectedMessage extends Entry {
	private long machineid;
	private long seqnum;
	private boolean equalto;

	RejectedMessage(long _machineid, long _seqnum, boolean _equalto) {
		machineid=_machineid;
		seqnum=_seqnum;
		equalto=_equalto;
	}
	
	static Entry decode(ByteBuffer bb) {
		long machineid=bb.getLong();
		long seqnum=bb.getLong();
		byte equalto=bb.get();
		return new RejectedMessage(machineid, seqnum, equalto==1);
	}
	
	void encode(ByteBuffer bb) {
		bb.put(Entry.TypeRejectedMessage);
		bb.putLong(machineid);
		bb.putLong(seqnum);
		bb.put(equalto?(byte)1:(byte)0);
	}
	
	int getSize() {
		return 2*Long.BYTES + 2*Byte.BYTES;
	}
}
