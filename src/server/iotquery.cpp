#include "iotquery.h"
#include <string.h>
#include <sys/stat.h>
#include <sys/types.h>
#include <sys/file.h>
#include <fcntl.h>
#include <unistd.h>
#include <stdlib.h>

using namespace std;

const char * query_str="QUERY_STRING";
const char * uri_str="REQUEST_URI";
const char * method_str="REQUEST_METHOD";
const char * iotcloudroot_str="IOTCLOUD_ROOT";
const char * length_str="CONTENT_LENGTH";

IoTQuery::IoTQuery(FCGX_Request *request) :
  request(request),
  data(NULL),
  directory(NULL),
  uri(NULL),
  query(NULL),
  method(NULL),
  iotcloudroot(NULL),
  dir(NULL),
  length(0),
  firstentry(0),
  lastentry(0),
  numqueueentries(DEFAULT_SIZE),
  fd(-1)
{
}

IoTQuery::~IoTQuery() {
  if (fd >= 0)
    close(fd);
  if (directory)
    delete directory;
  if (data)
    delete data;
  if (dir != NULL)
    closedir(dir);
}

int IoTQuery::checkDirectory() {
  struct stat s;
  int err=stat(directory, &s);
  if (-1 == err)
    return 0;
  return S_ISDIR(s.st_mode);
}

void IoTQuery::processQuery() {
  parseQuery();
  getDirectory();
  readData();

  if (strncmp(method, "POST", 4) != 0)
    return;
  
  if (directory == NULL ||
      checkDirectory())
    return;
  
  if (openStatusFile() < 0)
    return;

  flock(fd, LOCK_EX);
  
  cout << "Content-type: text/html\r\n"
       << "\r\n"
       << "<html>\n"
       << "  <head>\n"
       << "    <title>Hello, World!</title>\n"
       << "  </head>\n"
       << "  <body>\n"
       << "    <h1>Hello, World!</h1>\n"
       << "  </body>\n";
  
  cout << uri_str << " " << uri << "\n";
  cout << query_str << " " << query << "\n";
  cout << method_str << " " << method << "\n";
  cout << iotcloudroot_str << " " << iotcloudroot << "\n";
  if (data)
    cout << "[" << data << "]";      
  
  
  
  cout << "</html>\n";
}


void IoTQuery::readData() {
  if (length) {
    data = new char[length+1];
    memset(data, 0, length+1);
    cin.read(data, length);
  }
  do {
    char dummy;
    cin >> dummy;
  } while (!cin.eof());
}

void IoTQuery::parseQuery() {
  uri = FCGX_GetParam(uri_str, request->envp);
  query = FCGX_GetParam(query_str, request->envp);
  method = FCGX_GetParam(method_str, request->envp);
  iotcloudroot = FCGX_GetParam(iotcloudroot_str, request->envp);

  char * reqlength = FCGX_GetParam(length_str, request->envp);
  if (length) {
    length=strtol(reqlength, NULL, 10);
  } else {
    length=0;
  }
}

void IoTQuery::getDirectory() {
  char * split = strchr((char *)uri, '?');
  if (split == NULL)
    return;
  int split_len = (int) (split-uri);
  int rootdir_len = strlen(iotcloudroot);
  int directory_len = split_len + rootdir_len + 1;
  directory = new char[directory_len];
  memcpy(directory, iotcloudroot, rootdir_len);
  memcpy(directory + rootdir_len, uri, split_len);
  directory[directory_len]=0;
}

int doread(int fd, void *ptr, size_t count, off_t offset) {
  do {
    size_t bytesread=pread(fd, ptr, count, offset);
    if (bytesread==count) {
      return 1;
    } else if (bytesread==0) {
      return 0;
    }
  } while(1);  
}

void IoTQuery::updateStatusFile() {
  pwrite(fd, &numqueueentries, sizeof(numqueueentries), OFFSET_MAX);
  pwrite(fd, &firstentry, sizeof(firstentry), OFFSET_FIRST);
  pwrite(fd, &lastentry, sizeof(lastentry), OFFSET_LAST);
}

int IoTQuery::openStatusFile() {
  char statusfile[]="queuestatus";
  int len=strlen(directory);

  char * filename=new char[len+sizeof(statusfile)+2];
  memcpy(filename, directory, len);
  filename[len]='/';
  memcpy(filename+len+1, statusfile, sizeof(statusfile));
  filename[len+sizeof(statusfile)+1]=0;
  fd=open(filename, O_CREAT| O_RDWR, S_IRUSR| S_IWUSR);
  delete filename;

  if (fd < 0)
    return fd;
  
  int size;
  int needwrite=0;
  if (doread(fd, &size, sizeof(size), OFFSET_MAX))
    numqueueentries=size;
  else
    needwrite=1;

  long entry;
  if (doread(fd, &entry, sizeof(entry), OFFSET_FIRST))
    firstentry=entry;
  else
    needwrite=1;

  if (doread(fd, &entry, sizeof(entry), OFFSET_LAST))
    lastentry=entry;
  else
    needwrite=1;
      
  if (needwrite)
    updateStatusFile();
  
  return fd;
}

						   
