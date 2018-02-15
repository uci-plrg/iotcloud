#ifndef LIVENESS_H
#define LIVENESS_H

class Liveness {
 public:
	/**
	 * Returns a char encoding the type of the entry object.
	 */
	virtual char getType() = 0;
};

#endif
