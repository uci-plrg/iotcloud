CPPFLAGS=-O0 -g

all: iotcloud.fcgi

iotcloud.fcgi: iotcloud.cpp
	g++ $(CPPFLAGS) -o iotcloud.fcgi iotcloud.cpp -lfcgi -lfcgi++
