#include "Commit.h"
#include "CommitPart.h"
#include "ByteBuffer.h"
#include "KeyValue.h"

Commit::Commit() :
	parts(new Hashtable<int32_t, CommitPart *>()),
	missingParts(NULL),
	fldisComplete(false),
	hasLastPart(false),
	keyValueUpdateSet(new Hashset<KeyValue *>()),
	isDead(false),
	sequenceNumber(-1),
	machineId(-1),
	transactionSequenceNumber(-1),
	liveKeys(new Hashset<IoTString *>) {
}


Commit::Commit(int64_t _sequenceNumber, int64_t _machineId, int64_t _transactionSequenceNumber) :
	parts(new Hashtable<int32_t, CommitPart *>()),
	missingParts(NULL),
	fldisComplete(true),
	hasLastPart(false),
	keyValueUpdateSet(new Hashset<KeyValue *>()),
	isDead(false),
	sequenceNumber(_sequenceNumber),
	machineId(_machineId),
	transactionSequenceNumber(_transactionSequenceNumber),
	liveKeys(new Hashset<IoTString *>) {
}

void Commit::addPartDecode(CommitPart *newPart) {
	if (isDead) {
		// If dead then just kill this part and move on
		newPart->setDead();
		return;
	}

	CommitPart *previoslySeenPart = parts->put(newPart->getPartNumber(), newPart);

	if (previoslySeenPart != NULL) {
		// Set dead the old one since the new one is a rescued version of this part
		previoslySeenPart->setDead();
	} else if (newPart->isLastPart()) {
		missingParts = new Hashset<int32_t>();
		hasLastPart = true;

		for (int i = 0; i < newPart->getPartNumber(); i++) {
			if (parts->get(i) == NULL) {
				missingParts->add(i);
			}
		}
	}

	if (!fldisComplete && hasLastPart) {

		// We have seen this part so remove it from the set of missing parts
		missingParts->remove(newPart->getPartNumber());

		// Check if all the parts have been seen
		if (missingParts->size() == 0) {

			// We have all the parts
			fldisComplete = true;

			// Decode all the parts and create the key value guard and update sets
			decodeCommitData();

			// Get the sequence number and arbitrator of this transaction
			sequenceNumber = parts->get(0)->getSequenceNumber();
			machineId = parts->get(0)->getMachineId();
			transactionSequenceNumber = parts->get(0)->getTransactionSequenceNumber();
		}
	}
}

int64_t Commit::getSequenceNumber() {
	return sequenceNumber;
}

int64_t Commit::getTransactionSequenceNumber() {
	return transactionSequenceNumber;
}

Hashtable<int32_t, CommitPart *> *Commit::getParts() {
	return parts;
}

void Commit::addKV(KeyValue *kv) {
	keyValueUpdateSet->add(kv);
	liveKeys->add(kv->getKey());
}

void Commit::invalidateKey(IoTString *key) {
	liveKeys->remove(key);

	if (liveKeys->size() == 0) {
		setDead();
	}
}

Hashset<KeyValue *> *Commit::getKeyValueUpdateSet() {
	return keyValueUpdateSet;
}

int32_t Commit::getNumberOfParts() {
	return parts->size();
}

void Commit::setDead() {
	if (isDead) {
		// Already dead
		return;
	}

	// Set dead
	isDead = true;

	// Make all the parts of this transaction dead
	for (int32_t partNumber : parts->keySet()) {
		CommitPart *part = parts->get(partNumber);
		part->setDead();
	}
}

CommitPart *Commit::getPart(int index) {
	return parts->get(index);
}

void Commit::createCommitParts() {
	parts->clear();

	// Convert to chars
	Array<char> *charData = convertDataToBytes();


	int commitPartCount = 0;
	int currentPosition = 0;
	int remaining = charData->length();

	while (remaining > 0) {

		bool isLastPart = false;
		// determine how much to copy
		int copySize = CommitPart_MAX_NON_HEADER_SIZE;
		if (remaining <= CommitPart_MAX_NON_HEADER_SIZE) {
			copySize = remaining;
			isLastPart = true;// last bit of data so last part
		}

		// Copy to a smaller version
		Array<char> *partData = new Array<char>(copySize);
		System_arraycopy(charData, currentPosition, partData, 0, copySize);

		CommitPart part = new CommitPart(NULL, machineId, sequenceNumber, transactionSequenceNumber, commitPartCount, partData, isLastPart);
		parts->put(part->getPartNumber(), part);

		// Update position, count and remaining
		currentPosition += copySize;
		commitPartCount++;
		remaining -= copySize;
	}
}

void Commit::decodeCommitData() {

	// Calculate the size of the data section
	int dataSize = 0;
	for (int i = 0; i < parts->keySet()->size(); i++) {
		CommitPart *tp = parts->get(i);
		dataSize += tp->getDataSize();
	}

	Array<char> *combinedData = new Array<char>(dataSize);
	int currentPosition = 0;

	// Stitch all the data sections together
	for (int i = 0; i < parts->keySet()->size(); i++) {
		CommitPart *tp = parts->get(i);
		System_arraycopy(tp->getData(), 0, combinedData, currentPosition, tp->getDataSize());
		currentPosition += tp->getDataSize();
	}

	// Decoder Object
	ByteBuffer *bbDecode = ByteBuffer_wrap(combinedData);

	// Decode how many key value pairs need to be decoded
	int numberOfKVUpdates = bbDecode->getInt();

	// Decode all the updates key values
	for (int i = 0; i < numberOfKVUpdates; i++) {
		KeyValue *kv = (KeyValue *)KeyValue_decode(bbDecode);
		keyValueUpdateSet->add(kv);
		liveKeys->add(kv->getKey());
	}
}

Array<char> *convertDataToBytes() {

	// Calculate the size of the data
	int sizeOfData = sizeof(int32_t);	// Number of Update KV's
	for (KeyValue *kv : keyValueUpdateSet) {
		sizeOfData += kv->getSize();
	}

	// Data handlers and storage
	Array<char> *dataArray = new Array<char>(sizeOfData);
	ByteBuffer *bbEncode = ByteBuffer_wrap(dataArray);

	// Encode the size of the updates and guard sets
	bbEncode->putInt(keyValueUpdateSet->size());

	// Encode all the updates
	for (KeyValue *kv : keyValueUpdateSet) {
		kv->encode(bbEncode);
	}

	return bbEncode->array();
}

void Commit::setKVsMap(Hashtable<IoTString *, KeyValue *> *newKVs) {
	keyValueUpdateSet->clear();
	liveKeys->clear();

	keyValueUpdateSet->addAll(newKVs->values());
	liveKeys->addAll(newKVs->keySet());
}

Commit *Commit_merge(Commit *newer, Commit *older, int64_t newSequenceNumber) {

	if (older == NULL) {
		return newer;
	} else if (newer == NULL) {
		return older;
	}

	Hashtable<IoTString *, KeyValue *> *kvSet = new Hashtable<IoTString *, KeyValue *>();
	for (KeyValue *kv : older->getKeyValueUpdateSet()) {
		kvSet->put(kv->getKey(), kv);
	}

	for (KeyValue *kv : newer->getKeyValueUpdateSet()) {
		kvSet->put(kv->getKey(), kv);
	}

	int64_t transactionSequenceNumber = newer->getTransactionSequenceNumber();

	if (transactionSequenceNumber == -1) {
		transactionSequenceNumber = older->getTransactionSequenceNumber();
	}

	Commit *newCommit = new Commit(newSequenceNumber, newer->getMachineId(), transactionSequenceNumber);

	newCommit->setKVsMap(kvSet);

	return newCommit;
}
