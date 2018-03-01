#ifndef ERROR_H
#define ERROR_H
class Error {
public:
	Error(const char *msg) {}
};

class Exception {
public:
	Exception(const char *msg) {}
};

#define ServerException_TypeInputTimeout 1
#define ServerException_TypeConnectTimeout 2

class ServerException {
public:
 ServerException(const char *msg, char _type) : type(_type) {}
	char getType();
	char type;
};
#endif
