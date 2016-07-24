package iotcloud;

class SlotBuffer {
	static final int DEFAULT_SIZE = 128;

	private Slot[] array;
	private int head;
	private int tail;
	private long oldestseqn;

	SlotBuffer() {
		array=new Slot[DEFAULT_SIZE+1];
		head=tail=0;
		oldestseqn=0;
	}

	int size() {
		if (head >= tail)
			return head - tail;
		return (array.length + head) - tail;
	}

	int capacity() {
		return array.length - 1;
	}
	
	void resize(int newsize) {
		if (newsize == (array.length-1))
			return;
		Slot[] newarray = new Slot[newsize+1];
		int currsize = size();
		int index = tail;
		for(int i=0; i < currsize; i++) {
			newarray[i] = array[index];
			if ((++index) == array.length)
				index = 0;
		}
		array = newarray;
		tail = currsize;
		head = 0;
	}

	void putSlot(Slot s) {
		array[head]=s;
		head++;
		if (head >= array.length)
			head=0;
		
		if (oldestseqn==0)
			oldestseqn = s.getSequenceNumber();

		if (head==tail) {
			tail++;
			if (tail >= array.length)
				tail=0;
			
			oldestseqn++;
		}
	}

	Slot getSlot(long seqnum) {
		int diff=(int) (seqnum-oldestseqn);
		int index=diff + tail;
		if (index > array.length) {
			if (head >= tail)
				return null;
			index-= array.length;
		}

		if (index >= array.length ||
				index >= head)
			return null;
		if (index < 0) {
			System.out.println("seqnum="+seqnum);
			System.out.println("olestseqn="+oldestseqn);
			System.out.println("diff="+diff);
			System.out.println("tail="+tail);


		}
		
		return array[index];
	}

	long getOldestSeqNum() {
		return oldestseqn;
	}

	long getNewestSeqNum() {
		return oldestseqn + size() - 1;
	}
}
