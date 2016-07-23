package iotcloud;
import java.nio.ByteBuffer;

abstract class Entry {
	static final byte TypeKeyValue = 1;
	static final byte TypeLastMessage = 2;
	static final byte TypeRejectedMessage = 3;
	static final byte TypeTableStatus = 4;
	boolean islive = true;
	
	static Entry decode(ByteBuffer bb) {
		byte type=bb.get();
		switch(type) {
		case TypeKeyValue:
			return KeyValue.decode(bb);
		case TypeLastMessage:
			return LastMessage.decode(bb);
		case TypeRejectedMessage:
			return RejectedMessage.decode(bb);
		case TypeTableStatus:
			return TableStatus.decode(bb);
		default:
			throw new Error("Unrecognized Entry Type: "+type);
		}
	}

	boolean isLive() {
		return islive;
	}

	void setDead() {
		islive = false;
	}
	
	abstract void encode(ByteBuffer bb);

	abstract int getSize();

	abstract byte getType();
}
