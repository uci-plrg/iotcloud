package iotcloud;
import java.util.HashMap;
import java.util.Map;
import java.util.Iterator;
import java.util.HashSet;
import java.util.Arrays;
import java.util.Vector;
import java.util.Random;
import java.util.Queue;
import java.util.LinkedList;
import java.util.List;
import java.util.Set;
import java.util.Collection;

/**
 * IoTTable data structure.  Provides client inferface.
 * @author Brian Demsky
 * @version 1.0
 */

final public class Table {
	private int numslots;	//number of slots stored in buffer

	//table of key-value pairs
	//private HashMap<IoTString, KeyValue> table = new HashMap<IoTString, KeyValue>();

	// machine id -> (sequence number, Slot or LastMessage); records last message by each client
	private HashMap<Long, Pair<Long, Liveness> > lastmessagetable = new HashMap<Long, Pair<Long, Liveness> >();
	// machine id -> ...
	private HashMap<Long, HashSet<RejectedMessage> > watchlist = new HashMap<Long, HashSet<RejectedMessage> >();
	private Vector<Long> rejectedmessagelist = new Vector<Long>();
	private SlotBuffer buffer;
	private CloudComm cloud;
	private long sequencenumber; //Largest sequence number a client has received
	private long localmachineid;
	private TableStatus lastTableStatus;
	static final int FREE_SLOTS = 10; //number of slots that should be kept free
	static final int SKIP_THRESHOLD = 10;
	private long liveslotcount = 0;
	private int chance;
	static final double RESIZE_MULTIPLE = 1.2;
	static final double RESIZE_THRESHOLD = 0.75;
	static final int REJECTED_THRESHOLD = 5;
	private int resizethreshold;
	private long lastliveslotseqn;	//smallest sequence number with a live entry
	private Random random = new Random();

	private PendingTransaction pendingTransBuild = null; // Pending Transaction used in building
	private Queue<PendingTransaction> pendingTransQueue = null; // Queue of pending transactions
	private List<Commit> commitList = null; // List of all the most recent live commits
	private Set<Abort> abortSet = null; // Set of the live aborts
	private Map<IoTString, KeyValue> commitedTable = null; // Table of committed KV
	private Map<IoTString, KeyValue> speculativeTable = null; // Table of speculative KV
	private List<Transaction> uncommittedTransactionsList = null; //
	private Map<IoTString, Long> arbitratorTable = null; // Table of arbitrators
	// private Set<Abort> arbitratorTable = null; // Table of arbitrators


	public Table(String baseurl, String password, long _localmachineid) {
		localmachineid = _localmachineid;
		buffer = new SlotBuffer();
		numslots = buffer.capacity();
		setResizeThreshold();
		sequencenumber = 0;
		cloud = new CloudComm(this, baseurl, password);
		lastliveslotseqn = 1;

		pendingTransQueue = new LinkedList<PendingTransaction>();
		commitList = new LinkedList<Commit>();
		abortSet = new HashSet<Abort>();
		commitedTable = new HashMap<IoTString, KeyValue>();
		speculativeTable = new HashMap<IoTString, KeyValue>();
		uncommittedTransactionsList = new LinkedList<Transaction>();
		arbitratorTable = new HashMap<IoTString, Long>();
	}

	public Table(CloudComm _cloud, long _localmachineid) {
		localmachineid = _localmachineid;
		buffer = new SlotBuffer();
		numslots = buffer.capacity();
		setResizeThreshold();
		sequencenumber = 0;
		cloud = _cloud;

		pendingTransQueue = new LinkedList<PendingTransaction>();
		commitList = new LinkedList<Commit>();
		abortSet = new HashSet<Abort>();
		commitedTable = new HashMap<IoTString, KeyValue>();
		speculativeTable = new HashMap<IoTString, KeyValue>();
		uncommittedTransactionsList = new LinkedList<Transaction>();
		arbitratorTable = new HashMap<IoTString, Long>();
	}

	public void rebuild() {
		Slot[] newslots = cloud.getSlots(sequencenumber + 1);
		validateandupdate(newslots, true);
	}



	public IoTString getCommitted(IoTString key) {
		KeyValue kv = commitedTable.get(key);
		if (kv != null) {
			return kv.getValue();
		} else {
			return null;
		}
	}

	public IoTString getSpeculative(IoTString key) {
		KeyValue kv = speculativeTable.get(key);
		if (kv != null) {
			return kv.getValue();
		} else {
			return null;
		}
	}


	public void initTable() {
		cloud.setSalt();//Set the salt
		Slot s = new Slot(this, 1, localmachineid);
		TableStatus status = new TableStatus(s, numslots);
		s.addEntry(status);
		Slot[] array = cloud.putSlot(s, numslots);
		if (array == null) {
			array = new Slot[] {s};
			/* update data structure */
			validateandupdate(array, true);
		} else {
			throw new Error("Error on initialization");
		}
	}

	public String toString() {


		String retString = " Committed Table: \n";
		retString += "---------------------------\n";
		retString += commitedTable.toString();

		retString += "\n\n";

		retString += " Speculative Table: \n";
		retString += "---------------------------\n";
		retString += speculativeTable.toString();

		return retString;
	}






	public void startTransaction() {
		// Create a new transaction, invalidates any old pending transactions.
		pendingTransBuild = new PendingTransaction();
	}

	public void commitTransaction() {

		if (pendingTransBuild.getKVUpdates().size() == 0) {
			// If no updates are made then there is no point inserting into the chain
			return;
		}

		// Add the pending transaction to the queue
		pendingTransQueue.add(pendingTransBuild);

		while (!pendingTransQueue.isEmpty()) {
			if (tryput( pendingTransQueue.peek(), false)) {
				pendingTransQueue.poll();
			}
		}
	}

	public void addKV(IoTString key, IoTString value) {

		// Make sure new key value pair matches the current arbitrator
		if (!pendingTransBuild.checkArbitrator(arbitratorTable.get(key))) {
			// TODO: Maybe not throw and error
			throw new Error("Not all Key Values match");
		}



		KeyValue kv = new KeyValue(key, value);
		pendingTransBuild.addKV(kv);
	}

	public void addGuard(Guard guard) {
		pendingTransBuild.addGuard(guard);
	}

	public void update() {
		Slot[] newslots = cloud.getSlots(sequencenumber + 1);

		validateandupdate(newslots, false);

		if (uncommittedTransactionsList.size() > 0) {
			List<Transaction> uncommittedTransArb = new LinkedList<Transaction>();

			for (Transaction ut : uncommittedTransactionsList) {
				KeyValue kv = (KeyValue)(ut.getkeyValueUpdateSet().toArray()[0]);
				long arb = arbitratorTable.get(kv.getKey());

				if (arb == localmachineid) {
					uncommittedTransArb.add(ut);
				}
			}


			boolean needResize = false;
			while (uncommittedTransArb.size() > 0) {
				boolean resize = needResize;
				needResize = false;

				Slot s = new Slot(this, sequencenumber + 1, localmachineid, buffer.getSlot(sequencenumber).getHMAC());
				int newsize = 0;
				if (liveslotcount > resizethreshold) {
					resize = true; //Resize is forced
				}

				if (resize) {
					newsize = (int) (numslots * RESIZE_MULTIPLE);
					TableStatus status = new TableStatus(s, newsize);
					s.addEntry(status);
				}

				if (! rejectedmessagelist.isEmpty()) {
					/* TODO: We should avoid generating a rejected message entry if
					 * there is already a sufficient entry in the queue (e.g.,
					 * equalsto value of true and same sequence number).  */

					long old_seqn = rejectedmessagelist.firstElement();
					if (rejectedmessagelist.size() > REJECTED_THRESHOLD) {
						long new_seqn = rejectedmessagelist.lastElement();
						RejectedMessage rm = new RejectedMessage(s, localmachineid, old_seqn, new_seqn, false);
						s.addEntry(rm);
					} else {
						long prev_seqn = -1;
						int i = 0;
						/* Go through list of missing messages */
						for (; i < rejectedmessagelist.size(); i++) {
							long curr_seqn = rejectedmessagelist.get(i);
							Slot s_msg = buffer.getSlot(curr_seqn);
							if (s_msg != null)
								break;
							prev_seqn = curr_seqn;
						}
						/* Generate rejected message entry for missing messages */
						if (prev_seqn != -1) {
							RejectedMessage rm = new RejectedMessage(s, localmachineid, old_seqn, prev_seqn, false);
							s.addEntry(rm);
						}
						/* Generate rejected message entries for present messages */
						for (; i < rejectedmessagelist.size(); i++) {
							long curr_seqn = rejectedmessagelist.get(i);
							Slot s_msg = buffer.getSlot(curr_seqn);
							long machineid = s_msg.getMachineID();
							RejectedMessage rm = new RejectedMessage(s, machineid, curr_seqn, curr_seqn, true);
							s.addEntry(rm);
						}
					}
				}

				long newestseqnum = buffer.getNewestSeqNum();
				long oldestseqnum = buffer.getOldestSeqNum();
				if (lastliveslotseqn < oldestseqnum) {
					lastliveslotseqn = oldestseqnum;
				}

				long seqn = lastliveslotseqn;
				boolean seenliveslot = false;
				long firstiffull = newestseqnum + 1 - numslots;	//smallest seq number in the buffer if it is full
				long threshold = firstiffull + FREE_SLOTS;	//we want the buffer to be clear of live entries up to this point

				boolean tryAgain = false;

				// Mandatory Rescue
				for (; seqn < threshold; seqn++) {
					Slot prevslot = buffer.getSlot(seqn);
					//Push slot number forward
					if (! seenliveslot)
						lastliveslotseqn = seqn;

					if (! prevslot.isLive())
						continue;
					seenliveslot = true;
					Vector<Entry> liveentries = prevslot.getLiveEntries(resize);
					for (Entry liveentry : liveentries) {
						if (s.hasSpace(liveentry)) {
							s.addEntry(liveentry);
						} else if (seqn == firstiffull) { //if there's no space but the entry is about to fall off the queue
							if (!resize) {
								System.out.print("B"); //?
								tryAgain = true;
								needResize = true;
							}
						}
					}
				}

				if (tryAgain) {
					continue;
				}

				// Arbitrate
				Map speculativeTableTmp = new HashMap<IoTString, KeyValue>(commitedTable);
				for (Iterator<Transaction> i = uncommittedTransArb.iterator(); i.hasNext();) {
					Transaction ut = i.next();

					KeyValue keyVal = (KeyValue)(ut.getkeyValueUpdateSet().toArray())[0];
					// Check if this machine arbitrates for this transaction
					if (arbitratorTable.get( keyVal.getKey() ) != localmachineid ) {
						continue;
					}

					Entry newEntry = null;

					try {
						if ( ut.getGuard().evaluate(new HashSet<KeyValue>(speculativeTableTmp.values()))) {
							// Guard evaluated as true

							// update the local tmp current key set
							for (KeyValue kv : ut.getkeyValueUpdateSet()) {
								speculativeTableTmp.put(kv.getKey(), kv);
							}

							// create the commit
							newEntry = new Commit(s, ut.getSequenceNumber(), ut.getkeyValueUpdateSet());
						} else {
							// Guard was false

							// create the abort
							newEntry = new Abort(s, ut.getSequenceNumber(), ut.getMachineID());
						}
					} catch (Exception e) {
						e.printStackTrace();
					}

					if ((newEntry != null) && s.hasSpace(newEntry)) {
						s.addEntry(newEntry);
						i.remove();

					} else {
						break;
					}
				}

				/* now go through live entries from least to greatest sequence number until
				 * either all live slots added, or the slot doesn't have enough room
				 * for SKIP_THRESHOLD consecutive entries*/
				int skipcount = 0;
				search:
				for (; seqn <= newestseqnum; seqn++) {
					Slot prevslot = buffer.getSlot(seqn);
					//Push slot number forward
					if (!seenliveslot)
						lastliveslotseqn = seqn;

					if (!prevslot.isLive())
						continue;
					seenliveslot = true;
					Vector<Entry> liveentries = prevslot.getLiveEntries(resize);
					for (Entry liveentry : liveentries) {
						if (s.hasSpace(liveentry))
							s.addEntry(liveentry);
						else {
							skipcount++;
							if (skipcount > SKIP_THRESHOLD)
								break search;
						}
					}
				}

				int max = 0;
				if (resize)
					max = newsize;
				Slot[] array = cloud.putSlot(s, max);
				if (array == null) {
					array = new Slot[] {s};
					rejectedmessagelist.clear();
				}	else {
					if (array.length == 0)
						throw new Error("Server Error: Did not send any slots");
					rejectedmessagelist.add(s.getSequenceNumber());
				}

				/* update data structure */
				validateandupdate(array, true);
			}


		}
	}

	public boolean createNewKey(IoTString keyName, long machineId) {

		while (true) {
			if (arbitratorTable.get(keyName) != null) {
				// There is already an arbitrator
				return false;
			}

			if (tryput(keyName, machineId, false)) {

				// If successfully inserted
				return true;
			}
		}
	}

	void decrementLiveCount() {
		liveslotcount--;
	}


	private void setResizeThreshold() {
		int resize_lower = (int) (RESIZE_THRESHOLD * numslots);
		resizethreshold = resize_lower - 1 + random.nextInt(numslots - resize_lower);
	}

	private boolean tryput(PendingTransaction pendingTrans, boolean resize) {
		Slot s = new Slot(this, sequencenumber + 1, localmachineid, buffer.getSlot(sequencenumber).getHMAC());
		int newsize = 0;
		if (liveslotcount > resizethreshold) {
			resize = true; //Resize is forced
		}

		if (resize) {
			newsize = (int) (numslots * RESIZE_MULTIPLE);
			TableStatus status = new TableStatus(s, newsize);
			s.addEntry(status);
		}

		if (! rejectedmessagelist.isEmpty()) {
			/* TODO: We should avoid generating a rejected message entry if
			 * there is already a sufficient entry in the queue (e.g.,
			 * equalsto value of true and same sequence number).  */

			long old_seqn = rejectedmessagelist.firstElement();
			if (rejectedmessagelist.size() > REJECTED_THRESHOLD) {
				long new_seqn = rejectedmessagelist.lastElement();
				RejectedMessage rm = new RejectedMessage(s, localmachineid, old_seqn, new_seqn, false);
				s.addEntry(rm);
			} else {
				long prev_seqn = -1;
				int i = 0;
				/* Go through list of missing messages */
				for (; i < rejectedmessagelist.size(); i++) {
					long curr_seqn = rejectedmessagelist.get(i);
					Slot s_msg = buffer.getSlot(curr_seqn);
					if (s_msg != null)
						break;
					prev_seqn = curr_seqn;
				}
				/* Generate rejected message entry for missing messages */
				if (prev_seqn != -1) {
					RejectedMessage rm = new RejectedMessage(s, localmachineid, old_seqn, prev_seqn, false);
					s.addEntry(rm);
				}
				/* Generate rejected message entries for present messages */
				for (; i < rejectedmessagelist.size(); i++) {
					long curr_seqn = rejectedmessagelist.get(i);
					Slot s_msg = buffer.getSlot(curr_seqn);
					long machineid = s_msg.getMachineID();
					RejectedMessage rm = new RejectedMessage(s, machineid, curr_seqn, curr_seqn, true);
					s.addEntry(rm);
				}
			}
		}

		long newestseqnum = buffer.getNewestSeqNum();
		long oldestseqnum = buffer.getOldestSeqNum();
		if (lastliveslotseqn < oldestseqnum)
			lastliveslotseqn = oldestseqnum;

		long seqn = lastliveslotseqn;
		boolean seenliveslot = false;
		long firstiffull = newestseqnum + 1 - numslots;	//smallest seq number in the buffer if it is full
		long threshold = firstiffull + FREE_SLOTS;	//we want the buffer to be clear of live entries up to this point


		// Mandatory Rescue
		for (; seqn < threshold; seqn++) {
			Slot prevslot = buffer.getSlot(seqn);
			//Push slot number forward
			if (! seenliveslot)
				lastliveslotseqn = seqn;

			if (! prevslot.isLive())
				continue;
			seenliveslot = true;
			Vector<Entry> liveentries = prevslot.getLiveEntries(resize);
			for (Entry liveentry : liveentries) {
				if (s.hasSpace(liveentry)) {
					s.addEntry(liveentry);
				} else if (seqn == firstiffull) { //if there's no space but the entry is about to fall off the queue
					if (!resize) {
						System.out.print("B"); //?
						return tryput(pendingTrans, true);
					}
				}
			}
		}


		// Arbitrate
		Map speculativeTableTmp = new HashMap<IoTString, KeyValue>(commitedTable);
		for (Transaction ut : uncommittedTransactionsList) {

			KeyValue keyVal = (KeyValue)(ut.getkeyValueUpdateSet().toArray())[0];
			// Check if this machine arbitrates for this transaction
			if (arbitratorTable.get( keyVal.getKey() ) != localmachineid ) {
				continue;
			}

			Entry newEntry = null;

			try {
				if ( ut.getGuard().evaluate(new HashSet<KeyValue>(speculativeTableTmp.values()))) {
					// Guard evaluated as true

					// update the local tmp current key set
					for (KeyValue kv : ut.getkeyValueUpdateSet()) {
						speculativeTableTmp.put(kv.getKey(), kv);
					}

					// create the commit
					newEntry = new Commit(s, ut.getSequenceNumber(), ut.getkeyValueUpdateSet());
				} else {
					// Guard was false

					// create the abort
					newEntry = new Abort(s, ut.getSequenceNumber(), ut.getMachineID());
				}
			} catch (Exception e) {
				e.printStackTrace();
			}

			if ((newEntry != null) && s.hasSpace(newEntry)) {
				s.addEntry(newEntry);
			} else {
				break;
			}
		}

		Transaction trans = new Transaction(s,
		                                    s.getSequenceNumber(),
		                                    localmachineid,
		                                    pendingTrans.getKVUpdates(),
		                                    pendingTrans.getGuard());
		boolean insertedTrans = false;
		if (s.hasSpace(trans)) {
			s.addEntry(trans);
			insertedTrans = true;
		}

		/* now go through live entries from least to greatest sequence number until
		 * either all live slots added, or the slot doesn't have enough room
		 * for SKIP_THRESHOLD consecutive entries*/
		int skipcount = 0;
		search:
		for (; seqn <= newestseqnum; seqn++) {
			Slot prevslot = buffer.getSlot(seqn);
			//Push slot number forward
			if (!seenliveslot)
				lastliveslotseqn = seqn;

			if (!prevslot.isLive())
				continue;
			seenliveslot = true;
			Vector<Entry> liveentries = prevslot.getLiveEntries(resize);
			for (Entry liveentry : liveentries) {
				if (s.hasSpace(liveentry))
					s.addEntry(liveentry);
				else {
					skipcount++;
					if (skipcount > SKIP_THRESHOLD)
						break search;
				}
			}
		}

		int max = 0;
		if (resize)
			max = newsize;
		Slot[] array = cloud.putSlot(s, max);
		if (array == null) {
			array = new Slot[] {s};
			rejectedmessagelist.clear();
		}	else {
			if (array.length == 0)
				throw new Error("Server Error: Did not send any slots");
			rejectedmessagelist.add(s.getSequenceNumber());
			insertedTrans = false;
		}

		/* update data structure */
		validateandupdate(array, true);

		return insertedTrans;
	}

	private boolean tryput(IoTString keyName, long arbMachineid, boolean resize) {
		Slot s = new Slot(this, sequencenumber + 1, localmachineid, buffer.getSlot(sequencenumber).getHMAC());
		int newsize = 0;
		if (liveslotcount > resizethreshold) {
			resize = true; //Resize is forced
		}

		if (resize) {
			newsize = (int) (numslots * RESIZE_MULTIPLE);
			TableStatus status = new TableStatus(s, newsize);
			s.addEntry(status);
		}

		if (! rejectedmessagelist.isEmpty()) {
			/* TODO: We should avoid generating a rejected message entry if
			 * there is already a sufficient entry in the queue (e.g.,
			 * equalsto value of true and same sequence number).  */

			long old_seqn = rejectedmessagelist.firstElement();
			if (rejectedmessagelist.size() > REJECTED_THRESHOLD) {
				long new_seqn = rejectedmessagelist.lastElement();
				RejectedMessage rm = new RejectedMessage(s, localmachineid, old_seqn, new_seqn, false);
				s.addEntry(rm);
			} else {
				long prev_seqn = -1;
				int i = 0;
				/* Go through list of missing messages */
				for (; i < rejectedmessagelist.size(); i++) {
					long curr_seqn = rejectedmessagelist.get(i);
					Slot s_msg = buffer.getSlot(curr_seqn);
					if (s_msg != null)
						break;
					prev_seqn = curr_seqn;
				}
				/* Generate rejected message entry for missing messages */
				if (prev_seqn != -1) {
					RejectedMessage rm = new RejectedMessage(s, localmachineid, old_seqn, prev_seqn, false);
					s.addEntry(rm);
				}
				/* Generate rejected message entries for present messages */
				for (; i < rejectedmessagelist.size(); i++) {
					long curr_seqn = rejectedmessagelist.get(i);
					Slot s_msg = buffer.getSlot(curr_seqn);
					long machineid = s_msg.getMachineID();
					RejectedMessage rm = new RejectedMessage(s, machineid, curr_seqn, curr_seqn, true);
					s.addEntry(rm);
				}
			}
		}

		long newestseqnum = buffer.getNewestSeqNum();
		long oldestseqnum = buffer.getOldestSeqNum();
		if (lastliveslotseqn < oldestseqnum)
			lastliveslotseqn = oldestseqnum;

		long seqn = lastliveslotseqn;
		boolean seenliveslot = false;
		long firstiffull = newestseqnum + 1 - numslots;	//smallest seq number in the buffer if it is full
		long threshold = firstiffull + FREE_SLOTS;	//we want the buffer to be clear of live entries up to this point


		// Mandatory Rescue
		for (; seqn < threshold; seqn++) {
			Slot prevslot = buffer.getSlot(seqn);
			//Push slot number forward
			if (! seenliveslot)
				lastliveslotseqn = seqn;

			if (! prevslot.isLive())
				continue;
			seenliveslot = true;
			Vector<Entry> liveentries = prevslot.getLiveEntries(resize);
			for (Entry liveentry : liveentries) {
				if (s.hasSpace(liveentry)) {
					s.addEntry(liveentry);
				} else if (seqn == firstiffull) { //if there's no space but the entry is about to fall off the queue
					if (!resize) {
						System.out.print("B"); //?
						return tryput(keyName, arbMachineid, true);
					}
				}
			}
		}


		// // Arbitrate
		// Map speculativeTableTmp = new HashMap<IoTString, KeyValue>(commitedTable);
		// for (Transaction ut : uncommittedTransactionsList) {

		// 	KeyValue keyVal = (KeyValue)(ut.getkeyValueUpdateSet().toArray())[0];
		// 	// Check if this machine arbitrates for this transaction
		// 	if (arbitratorTable.get( keyVal.getKey() ) != localmachineid ) {
		// 		continue;
		// 	}

		// 	Entry newEntry = null;

		// 	try {
		// 		if ( ut.getGuard().evaluate(new HashSet<KeyValue>(speculativeTableTmp.values()))) {
		// 			// Guard evaluated as true

		// 			// update the local tmp current key set
		// 			for (KeyValue kv : ut.getkeyValueUpdateSet()) {
		// 				speculativeTableTmp.put(kv.getKey(), kv);
		// 			}

		// 			// create the commit
		// 			newEntry = new Commit(s, ut.getSequenceNumber(), ut.getkeyValueUpdateSet());
		// 		} else {
		// 			// Guard was false

		// 			// create the abort
		// 			newEntry = new Abort(s, ut.getSequenceNumber(), ut.getMachineID());
		// 		}
		// 	} catch (Exception e) {
		// 		e.printStackTrace();
		// 	}

		// 	if ((newEntry != null) && s.hasSpace(newEntry)) {

		// 		// TODO: Remove print
		// 		System.out.println("Arbitrating...");
		// 		s.addEntry(newEntry);
		// 	} else {
		// 		break;
		// 	}
		// }


		NewKey newKey = new NewKey(s, keyName, arbMachineid);

		boolean insertedNewKey = false;
		if (s.hasSpace(newKey)) {
			s.addEntry(newKey);
			insertedNewKey = true;
		}

		/* now go through live entries from least to greatest sequence number until
		 * either all live slots added, or the slot doesn't have enough room
		 * for SKIP_THRESHOLD consecutive entries*/
		int skipcount = 0;
		search:
		for (; seqn <= newestseqnum; seqn++) {
			Slot prevslot = buffer.getSlot(seqn);
			//Push slot number forward
			if (!seenliveslot)
				lastliveslotseqn = seqn;

			if (!prevslot.isLive())
				continue;
			seenliveslot = true;
			Vector<Entry> liveentries = prevslot.getLiveEntries(resize);
			for (Entry liveentry : liveentries) {
				if (s.hasSpace(liveentry))
					s.addEntry(liveentry);
				else {
					skipcount++;
					if (skipcount > SKIP_THRESHOLD)
						break search;
				}
			}
		}

		int max = 0;
		if (resize)
			max = newsize;
		Slot[] array = cloud.putSlot(s, max);
		if (array == null) {
			array = new Slot[] {s};
			rejectedmessagelist.clear();
		}	else {
			if (array.length == 0)
				throw new Error("Server Error: Did not send any slots");
			rejectedmessagelist.add(s.getSequenceNumber());
			insertedNewKey = false;
		}

		/* update data structure */
		validateandupdate(array, true);

		return insertedNewKey;
	}

	private void validateandupdate(Slot[] newslots, boolean acceptupdatestolocal) {
		/* The cloud communication layer has checked slot HMACs already
		         before decoding */
		if (newslots.length == 0) return;

		long firstseqnum = newslots[0].getSequenceNumber();
		if (firstseqnum <= sequencenumber) {
			throw new Error("Server Error: Sent older slots!");
		}

		SlotIndexer indexer = new SlotIndexer(newslots, buffer);
		checkHMACChain(indexer, newslots);

		HashSet<Long> machineSet = new HashSet<Long>(lastmessagetable.keySet()); //

		initExpectedSize(firstseqnum);
		for (Slot slot : newslots) {
			processSlot(indexer, slot, acceptupdatestolocal, machineSet);
			updateExpectedSize();
		}

		/* If there is a gap, check to see if the server sent us everything. */
		if (firstseqnum != (sequencenumber + 1)) {

			// TODO: Check size
			checkNumSlots(newslots.length);
			if (!machineSet.isEmpty()) {
				throw new Error("Missing record for machines: " + machineSet);
			}
		}

		commitNewMaxSize();

		/* Commit new to slots. */
		for (Slot slot : newslots) {
			buffer.putSlot(slot);
			liveslotcount++;
		}
		sequencenumber = newslots[newslots.length - 1].getSequenceNumber();

		// Speculate on key value pairs
		createSpeculativeTable();
	}

	private void createSpeculativeTable() {
		Map speculativeTableTmp = new HashMap<IoTString, KeyValue>(commitedTable);

		for (Transaction trans : uncommittedTransactionsList) {

			try {
				if (trans.getGuard().evaluate(new HashSet<KeyValue>(speculativeTableTmp.values()))) {
					for (KeyValue kv : trans.getkeyValueUpdateSet()) {
						speculativeTableTmp.put(kv.getKey(), kv);
					}
				}

			} catch (Exception e) {
				e.printStackTrace();
			}
		}

		speculativeTable = speculativeTableTmp;
	}

	private int expectedsize, currmaxsize;

	private void checkNumSlots(int numslots) {
		if (numslots != expectedsize) {
			throw new Error("Server Error: Server did not send all slots.  Expected: " + expectedsize + " Received:" + numslots);
		}
	}

	private void initExpectedSize(long firstsequencenumber) {
		long prevslots = firstsequencenumber;
		expectedsize = (prevslots < ((long) numslots)) ? (int) prevslots : numslots;
		currmaxsize = numslots;
	}

	private void updateExpectedSize() {
		expectedsize++;
		if (expectedsize > currmaxsize) {
			expectedsize = currmaxsize;
		}
	}

	private void updateCurrMaxSize(int newmaxsize) {
		currmaxsize = newmaxsize;
	}

	private void commitNewMaxSize() {
		if (numslots != currmaxsize)
			buffer.resize(currmaxsize);

		numslots = currmaxsize;
		setResizeThreshold();
	}





	private void processEntry(LastMessage entry, HashSet<Long> machineSet) {
		updateLastMessage(entry.getMachineID(), entry.getSequenceNumber(), entry, false, machineSet);
	}

	private void processEntry(RejectedMessage entry, SlotIndexer indexer) {
		long oldseqnum = entry.getOldSeqNum();
		long newseqnum = entry.getNewSeqNum();
		boolean isequal = entry.getEqual();
		long machineid = entry.getMachineID();
		for (long seqnum = oldseqnum; seqnum <= newseqnum; seqnum++) {
			Slot slot = indexer.getSlot(seqnum);
			if (slot != null) {
				long slotmachineid = slot.getMachineID();
				if (isequal != (slotmachineid == machineid)) {
					throw new Error("Server Error: Trying to insert rejected message for slot " + seqnum);
				}
			}
		}

		HashSet<Long> watchset = new HashSet<Long>();
		for (Map.Entry<Long, Pair<Long, Liveness> > lastmsg_entry : lastmessagetable.entrySet()) {
			long entry_mid = lastmsg_entry.getKey();
			/* We've seen it, don't need to continue to watch.  Our next
			 * message will implicitly acknowledge it. */
			if (entry_mid == localmachineid)
				continue;
			Pair<Long, Liveness> v = lastmsg_entry.getValue();
			long entry_seqn = v.getFirst();
			if (entry_seqn < newseqnum) {
				addWatchList(entry_mid, entry);
				watchset.add(entry_mid);
			}
		}
		if (watchset.isEmpty())
			entry.setDead();
		else
			entry.setWatchSet(watchset);
	}

	private void processEntry(NewKey entry) {
		arbitratorTable.put(entry.getKey(), entry.getMachineID());
	}

	private void processEntry(Transaction entry) {
		uncommittedTransactionsList.add(entry);
	}

	private void processEntry(Abort entry) {


		if (lastmessagetable.get(entry.getMachineID()).getFirst() < entry.getTransSequenceNumber()) {
			// Abort has not been seen yet so we need to keep track of it
			abortSet.add(entry);
		} else {
			// The machine already saw this so it is dead
			entry.setDead();
		}

		for (Iterator<Transaction> i = uncommittedTransactionsList.iterator(); i.hasNext();) {
			Transaction prevtrans = i.next();
			if (prevtrans.getSequenceNumber() == entry.getTransSequenceNumber()) {
				uncommittedTransactionsList.remove(prevtrans);
				prevtrans.setDead();
				return;
			}
		}
	}

	private void processEntry(Commit entry) {

		for (Iterator<Commit> i = commitList.iterator(); i.hasNext();) {
			Commit prevcommit = i.next();
			prevcommit.updateLiveKeys(entry.getkeyValueUpdateSet());

			if (!prevcommit.isLive()) {
				//commitList.remove(prevcommit);
				i.remove();
			}
		}

		commitList.add(entry);

		// Update the committed table list
		for (KeyValue kv : entry.getkeyValueUpdateSet()) {
			IoTString key = kv.getKey();
			commitedTable.put(key, kv);
		}

		long committedTransSeq = entry.getTransSequenceNumber();

		// Make dead the transactions
		for (Iterator<Transaction> i = uncommittedTransactionsList.iterator(); i.hasNext();) {
			Transaction prevtrans = i.next();

			if (prevtrans.getSequenceNumber() <= committedTransSeq) {
				// uncommittedTransactionsList.remove(prevtrans);
				i.remove();
				prevtrans.setDead();
			}
		}
	}

	private void processEntry(TableStatus entry) {
		int newnumslots = entry.getMaxSlots();
		updateCurrMaxSize(newnumslots);
		if (lastTableStatus != null)
			lastTableStatus.setDead();
		lastTableStatus = entry;
	}


	private void addWatchList(long machineid, RejectedMessage entry) {
		HashSet<RejectedMessage> entries = watchlist.get(machineid);
		if (entries == null)
			watchlist.put(machineid, entries = new HashSet<RejectedMessage>());
		entries.add(entry);
	}

	private void updateLastMessage(long machineid, long seqnum, Liveness liveness, boolean acceptupdatestolocal, HashSet<Long> machineSet) {
		machineSet.remove(machineid);

		HashSet<RejectedMessage> watchset = watchlist.get(machineid);
		if (watchset != null) {
			for (Iterator<RejectedMessage> rmit = watchset.iterator(); rmit.hasNext(); ) {
				RejectedMessage rm = rmit.next();
				if (rm.getNewSeqNum() <= seqnum) {
					/* Remove it from our watchlist */
					rmit.remove();
					/* Decrement machines that need to see this notification */
					rm.removeWatcher(machineid);
				}
			}
		}

		if (machineid == localmachineid) {
			/* Our own messages are immediately dead. */
			if (liveness instanceof LastMessage) {
				((LastMessage)liveness).setDead();
			} else if (liveness instanceof Slot) {
				((Slot)liveness).setDead();
			} else {
				throw new Error("Unrecognized type");
			}
		}

		// Set dead the abort
		for (Iterator<Abort> ait = abortSet.iterator(); ait.hasNext(); ) {
			Abort abort = ait.next();

			if ((abort.getMachineID() == machineid) && (abort.getTransSequenceNumber() <= seqnum)) {
				abort.setDead();
				ait.remove();
			}
		}


		Pair<Long, Liveness> lastmsgentry = lastmessagetable.put(machineid, new Pair<Long, Liveness>(seqnum, liveness));
		if (lastmsgentry == null)
			return;

		long lastmsgseqnum = lastmsgentry.getFirst();
		Liveness lastentry = lastmsgentry.getSecond();
		if (machineid != localmachineid) {
			if (lastentry instanceof LastMessage) {
				((LastMessage)lastentry).setDead();
			} else if (lastentry instanceof Slot) {
				((Slot)lastentry).setDead();
			} else {
				throw new Error("Unrecognized type");
			}
		}

		if (machineid == localmachineid) {
			if (lastmsgseqnum != seqnum && !acceptupdatestolocal)
				throw new Error("Server Error: Mismatch on local machine sequence number");
		} else {
			if (lastmsgseqnum > seqnum)
				throw new Error("Server Error: Rollback on remote machine sequence number");
		}
	}

	private void processSlot(SlotIndexer indexer, Slot slot, boolean acceptupdatestolocal, HashSet<Long> machineSet) {
		updateLastMessage(slot.getMachineID(), slot.getSequenceNumber(), slot, acceptupdatestolocal, machineSet);
		for (Entry entry : slot.getEntries()) {
			switch (entry.getType()) {

			case Entry.TypeNewKey:
				processEntry((NewKey)entry);
				break;

			case Entry.TypeCommit:
				processEntry((Commit)entry);
				break;

			case Entry.TypeAbort:
				processEntry((Abort)entry);
				break;

			case Entry.TypeTransaction:
				processEntry((Transaction)entry);
				break;

			case Entry.TypeLastMessage:
				processEntry((LastMessage)entry, machineSet);
				break;

			case Entry.TypeRejectedMessage:
				processEntry((RejectedMessage)entry, indexer);
				break;

			case Entry.TypeTableStatus:
				processEntry((TableStatus)entry);
				break;

			default:
				throw new Error("Unrecognized type: " + entry.getType());
			}
		}
	}

	private void checkHMACChain(SlotIndexer indexer, Slot[] newslots) {
		for (int i = 0; i < newslots.length; i++) {
			Slot currslot = newslots[i];
			Slot prevslot = indexer.getSlot(currslot.getSequenceNumber() - 1);
			if (prevslot != null &&
			        !Arrays.equals(prevslot.getHMAC(), currslot.getPrevHMAC()))
				throw new Error("Server Error: Invalid HMAC Chain" + currslot + " " + prevslot);
		}
	}
}
