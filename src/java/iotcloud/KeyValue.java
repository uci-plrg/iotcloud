package iotcloud;
import java.nio.ByteBuffer;

class KeyValue extends Entry {
	private IoTString key;
	private IoTString value;
	
	KeyValue(IoTString _key, IoTString _value) {
		key=_key;
		value=_value;
	}

	IoTString getKey() {
		return key;
	}

	IoTString getValue() {
		return value;
	}
	
	static Entry decode(ByteBuffer bb) {
		int keylength=bb.getInt();
		int valuelength=bb.getInt();
		byte[] key=new byte[keylength];
		byte[] value=new byte[valuelength];
		bb.get(key);
		bb.get(value);
		return new KeyValue(IoTString.shallow(key), IoTString.shallow(value));
	}

	void encode(ByteBuffer bb) {
		bb.put(Entry.TypeKeyValue);
		bb.putInt(key.length());
		bb.putInt(value.length());
		bb.put(key.internalBytes());
		bb.put(value.internalBytes());
	}

	int getSize() {
		return 2*Integer.BYTES+key.length()+value.length()+Byte.BYTES;
	}

	byte getType() {
		return Entry.TypeKeyValue;
	}
}
