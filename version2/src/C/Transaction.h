#ifndef TRANSACTION_H
#define TRANSACTION_H
#include "common.h"

class Transaction {
private:
	Hashtable<int32_t, TransactionPart *> *parts = NULL;
	Hashset<int32_t> *missingParts = NULL;
	Vector<int32_t> *partsPendingSend = NULL;
	bool isComplete = false;
	bool hasLastPart = false;
	Hashset<KeyValue *> *keyValueGuardSet = NULL;
	Hashset<KeyValue *> *keyValueUpdateSet = NULL;
	bool isDead = false;
	int64_t sequenceNumber = -1;
	int64_t clientLocalSequenceNumber = -1;
	int64_t arbitratorId = -1;
	int64_t machineId = -1;
	Pair<uint64_t, uint64_t> *transactionId = NULL;
	int nextPartToSend = 0;
	bool didSendAPartToServer = false;
	TransactionStatus *transactionStatus = NULL;
	bool hadServerFailure = false;
	void decodeTransactionData();

public:
	Transaction();
	void addPartEncode(TransactionPart *newPart);
	void addPartDecode(TransactionPart *newPart);
	void addUpdateKV(KeyValue *kv);
	void addGuardKV(KeyValue *kv);
	int64_t getSequenceNumber();
	void setSequenceNumber(int64_t _sequenceNumber);
	int64_t getClientLocalSequenceNumber();
	Hashtable<int32_t, TransactionPart *> *getParts();
	bool didSendAPartToServer();
	void resetNextPartToSend();
	TransactionPart *getNextPartToSend();
	void setServerFailure();
	bool getServerFailure();
	void resetServerFailure();
	void setTransactionStatus(TransactionStatus *_transactionStatus);
	TransactionStatus *getTransactionStatus();
	void removeSentParts(Vector<int32_t> *sentParts);
	bool didSendAllParts();
	Hashset<KeyValue *> *getKeyValueUpdateSet();
	int getNumberOfParts();
	int64_t getMachineId();
	int64_t getArbitrator();
	bool isComplete();
	Pair<int64_t, int64_t> *getId();
	void setDead();
	TransactionPart *getPart(int32_t index);
	bool evaluateGuard(Hashtable<IoTString *, KeyValue *> *committedKeyValueTable, Hashtable<IoTString *, KeyValue *> *speculatedKeyValueTable, Hashtable<IoTString *, KeyValue *> *pendingTransactionSpeculatedKeyValueTable);
};
#endif
