#include "Transaction.h"
#include "TransactionPart.h"
#include "KeyValue.h"
#include "ByteBuffer.h"
#include "IoTString.h"
#include "TransactionStatus.h"

Transaction::Transaction() :
	parts(new Hashtable<int32_t, TransactionPart *>()),
	missingParts(NULL),
	partsPendingSend(new Vector<int32_t>()),
	fldisComplete(false),
	hasLastPart(false),
	keyValueGuardSet(new Hashset<KeyValue *>()),
	keyValueUpdateSet(new Hashset<KeyValue *>()),
	isDead(false),
	sequenceNumber(-1),
	clientLocalSequenceNumber(-1),
	arbitratorId(-1),
	machineId(-1),
	transactionId(NULL),
	hadServerFailure(false) {
}

void Transaction::addPartEncode(TransactionPart *newPart) {
	parts->put(newPart->getPartNumber(), newPart);
	partsPendingSend->add(newPart->getPartNumber());

	sequenceNumber = newPart->getSequenceNumber();
	arbitratorId = newPart->getArbitratorId();
	transactionId = newPart->getTransactionId();
	clientLocalSequenceNumber = newPart->getClientLocalSequenceNumber();
	machineId = newPart->getMachineId();

	fldisComplete = true;
}

void Transaction::addPartDecode(TransactionPart *newPart) {
	if (isDead) {
		// If dead then just kill this part and move on
		newPart->setDead();
		return;
	}

	sequenceNumber = newPart->getSequenceNumber();
	arbitratorId = newPart->getArbitratorId();
	transactionId = newPart->getTransactionId();
	clientLocalSequenceNumber = newPart->getClientLocalSequenceNumber();
	machineId = newPart->getMachineId();

	TransactionPart * previoslySeenPart = parts->put(newPart->getPartNumber(), newPart);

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
			decodeTransactionData();
		}
	}
}

void Transaction::addUpdateKV(KeyValue *kv) {
	keyValueUpdateSet->add(kv);
}

void Transaction::addGuardKV(KeyValue *kv) {
	keyValueGuardSet->add(kv);
}


int64_t Transaction::getSequenceNumber() {
	return sequenceNumber;
}

void Transaction::setSequenceNumber(int64_t _sequenceNumber) {
	sequenceNumber = _sequenceNumber;

	for (int32_t i : parts->keySet()) {
		parts->get(i)->setSequenceNumber(sequenceNumber);
	}
}

int64_t Transaction::getClientLocalSequenceNumber() {
	return clientLocalSequenceNumber;
}

Hashtable<int32_t, TransactionPart *> *Transaction::getParts() {
	return parts;
}

bool Transaction::didSendAPartToServer() {
	return flddidSendAPartToServer;
}

void Transaction::resetNextPartToSend() {
	nextPartToSend = 0;
}

TransactionPart *Transaction::getNextPartToSend() {
	if ((partsPendingSend->size() == 0) || (partsPendingSend->size() == nextPartToSend)) {
		return NULL;
	}
	TransactionPart *part = parts->get(partsPendingSend->get(nextPartToSend));
	nextPartToSend++;
	return part;
}


void Transaction::setServerFailure() {
	hadServerFailure = true;
}

bool Transaction::getServerFailure() {
	return hadServerFailure;
}


void Transaction::resetServerFailure() {
	hadServerFailure = false;
}


void Transaction::setTransactionStatus(TransactionStatus *_transactionStatus) {
	transactionStatus = _transactionStatus;
}

TransactionStatus *Transaction::getTransactionStatus() {
	return transactionStatus;
}

void Transaction::removeSentParts(Vector<int32_t> *sentParts) {
	nextPartToSend = 0;
	if (partsPendingSend->removeAll(sentParts))
	{
		flddidSendAPartToServer = true;
		transactionStatus->setTransactionSequenceNumber(sequenceNumber);
	}
}

bool Transaction::didSendAllParts() {
	return partsPendingSend->isEmpty();
}

Hashset<KeyValue *> *Transaction::getKeyValueUpdateSet() {
	return keyValueUpdateSet;
}

int Transaction::getNumberOfParts() {
	return parts->size();
}

int64_t Transaction::getMachineId() {
	return machineId;
}

int64_t Transaction::getArbitrator() {
	return arbitratorId;
}

bool Transaction::isComplete() {
	return fldisComplete;
}

Pair<int64_t, int64_t> *Transaction::getId() {
	return transactionId;
}

void Transaction::setDead() {
	if (isDead) {
		// Already dead
		return;
	}

	// Set dead
	isDead = true;

	// Make all the parts of this transaction dead
	for (int32_t partNumber : parts->keySet()) {
		TransactionPart* part = parts->get(partNumber);
		part->setDead();
	}
}

TransactionPart *Transaction::getPart(int index) {
	return parts->get(index);
}

void Transaction::decodeTransactionData() {

	// Calculate the size of the data section
	int dataSize = 0;
	for (int i = 0; i < parts->keySet()->size(); i++) {
		TransactionPart *tp = parts->get(i);
		dataSize += tp->getDataSize();
	}

	Array<char> *combinedData = new Array<char>(dataSize);
	int currentPosition = 0;

	// Stitch all the data sections together
	for (int i = 0; i < parts->keySet()->size(); i++) {
		TransactionPart *tp = parts->get(i);
		System_arraycopy(tp->getData(), 0, combinedData, currentPosition, tp->getDataSize());
		currentPosition += tp->getDataSize();
	}

	// Decoder Object
	ByteBuffer* bbDecode = ByteBuffer_wrap(combinedData);

	// Decode how many key value pairs need to be decoded
	int numberOfKVGuards = bbDecode->getInt();
	int numberOfKVUpdates = bbDecode->getInt();

	// Decode all the guard key values
	for (int i = 0; i < numberOfKVGuards; i++) {
		KeyValue *kv = (KeyValue *)KeyValue_decode(bbDecode);
		keyValueGuardSet->add(kv);
	}

	// Decode all the updates key values
	for (int i = 0; i < numberOfKVUpdates; i++) {
		KeyValue *kv = (KeyValue *)KeyValue_decode(bbDecode);
		keyValueUpdateSet->add(kv);
	}
}

bool Transaction::evaluateGuard(Hashtable<IoTString *, KeyValue *> *committedKeyValueTable, Hashtable<IoTString *, KeyValue *> *speculatedKeyValueTable, Hashtable<IoTString *, KeyValue *> *pendingTransactionSpeculatedKeyValueTable) {
	for (KeyValue *kvGuard : keyValueGuardSet) {

		// First check if the key is in the speculative table, this is the value of the latest assumption
		KeyValue *kv = NULL;

		// If we have a speculation table then use it first
		if (pendingTransactionSpeculatedKeyValueTable != NULL) {
			kv = pendingTransactionSpeculatedKeyValueTable->get(kvGuard->getKey());
		}

		// If we have a speculation table then use it first
		if ((kv == NULL) && (speculatedKeyValueTable != NULL)) {
			kv = speculatedKeyValueTable->get(kvGuard->getKey());
		}

		if (kv == NULL) {
			// if it is not in the speculative table then check the committed table and use that
			// value as our latest assumption
			kv = committedKeyValueTable->get(kvGuard->getKey());
		}

		if (kvGuard->getValue() != NULL) {
			if ((kv == NULL) || (!kvGuard->getValue()->equals(kv->getValue()))) {


				if (kv != NULL) {
					printf("%s      %s\n", kvGuard->getKey()->internalBytes()->internalArray(), kv->getValue()->internalBytes()->internalArray());
				} else {
					printf("%s      null\n", kvGuard->getValue()->internalBytes()->internalArray());
				}

				return false;
			}
		} else {
			if (kv != NULL) {
				return false;
			}
		}
	}
	return true;
}

