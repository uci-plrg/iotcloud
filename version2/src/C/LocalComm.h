#ifndef LOCALCOMM_H
#define LOCALCOMM_H
#include "common.h"

class LocalComm {
private:
	Table *t1;
	Table *t2;

public:
	LocalComm(Table *_t1, Table *_t2) :
		t1(_t1),
		t2(_t2) {
	}

	public Array<char> *sendDataToLocalDevice(int64_t deviceId, Array<char> *data);
};
#endif
