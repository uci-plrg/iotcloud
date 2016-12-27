package iotcloud;

import java.nio.ByteBuffer;
import java.util.Set;
import java.util.HashSet;
import java.util.Iterator;

/**
 * This Entry records the commit of a transaction.
 * @author Ali Younis <ayounis@uci.edu>
 * @version 1.0
 */


class Commit extends Entry {
	private long seqnumtrans;
	private long transarbitrator;

	private Set<KeyValue> keyValueUpdateSet = null;


	public Commit(Slot slot, long _seqnumtrans, long _transarbitrator, Set<KeyValue> _keyValueUpdateSet) {
		super(slot);
		seqnumtrans = _seqnumtrans;
		transarbitrator = _transarbitrator;

		keyValueUpdateSet = new HashSet<KeyValue>();

		for (KeyValue kv : _keyValueUpdateSet) {
			KeyValue kvCopy = kv.getCopy();
			keyValueUpdateSet.add(kvCopy);
		}
	}

	public long getTransSequenceNumber() {
		return seqnumtrans;
	}

	public long getTransArbitrator() {
		return transarbitrator;
	}

	public Set<KeyValue> getkeyValueUpdateSet() {
		return keyValueUpdateSet;
	}

	public byte getType() {
		return Entry.TypeCommit;
	}

	public int getSize() {
		int size = 2 * Long.BYTES + Byte.BYTES; // seq id, entry type
		size += Integer.BYTES; // number of KV's

		// Size of each KV
		for (KeyValue kv : keyValueUpdateSet) {
			size += kv.getSize();
		}

		return size;
	}

	static Entry decode(Slot slot, ByteBuffer bb) {
		long seqnumtrans = bb.getLong();
		long transarbitrator = bb.getLong();
		int numberOfKeys = bb.getInt();

		Set<KeyValue> kvSet = new HashSet<KeyValue>();
		for (int i = 0; i < numberOfKeys; i++) {
			KeyValue kv = KeyValue.decode(bb);
			kvSet.add(kv);
		}

		return new Commit(slot, seqnumtrans, transarbitrator, kvSet);
	}

	public void encode(ByteBuffer bb) {
		bb.put(Entry.TypeCommit);
		bb.putLong(seqnumtrans);
		bb.putLong(transarbitrator);

		bb.putInt(keyValueUpdateSet.size());

		for (KeyValue kv : keyValueUpdateSet) {
			kv.encode(bb);
		}
	}

	public Entry getCopy(Slot s) {
		// System.out.println("Commit Rescued:  " + this);  // TODO remove
		return new Commit(s, seqnumtrans, transarbitrator, keyValueUpdateSet);
	}

	public Set<KeyValue> updateLiveKeys(Set<KeyValue> kvSet) {

		if (!this.isLive())
			return new HashSet<KeyValue>();

		Set<KeyValue> toDelete = new HashSet<KeyValue>();

		for (KeyValue kv1 : kvSet) {
			for (Iterator<KeyValue> i = keyValueUpdateSet.iterator(); i.hasNext();) {
				KeyValue kv2 = i.next();

				if (kv1.getKey().equals(kv2.getKey())) {
					// keyValueUpdateSet.remove(kv2);
					toDelete.add(kv2);
					i.remove();
					break;
				}
			}
		}

		if (keyValueUpdateSet.size() == 0) {
			// System.out.println("Killed Commit:  " + this); // TODO remove
			this.setDead();
		}

		return toDelete;
	}
}