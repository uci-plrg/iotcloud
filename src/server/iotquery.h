#ifndef IOTQUERY_H
#define IOTQUERY_H
#include <iostream>
#include "fcgio.h"
#include "fcgi_stdio.h"
#include <dirent.h>

class IoTQuery {
 public:
  IoTQuery(FCGX_Request * request);
  ~IoTQuery();
  void processQuery();
  
 private:
  void parseQuery();
  void getDirectory();
  void readData();
  int checkDirectory();
  int openMaxFile();

  FCGX_Request * request;
  char *data;
  char *directory;
  const char * uri;
  const char * query;
  const char * method;
  const char * iotcloudroot;
  DIR *dir;
  long length;
  int fd;
};
#endif
