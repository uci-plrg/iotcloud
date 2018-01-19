#ifndef SLOTINDEXER_H
#define SLOTINDEXER_H
#include "common.h"
/**
 * Slot indexer allows slots in both the slot buffer and the new
 * server response to looked up in a consistent fashion.
 * @author Brian Demsky
 * @version 1.0
 */

class SlotIndexer {
 private:
	Array<Slot*> * updates;
	SlotBuffer * buffer;
	int64_t firstslotseqnum;

 public:
	SlotIndexer(Array<Slot*> * _updates, SlotBuffer * _buffer);
	Slot* getSlot(int64_t seqnum);
};
#endif;
