#ifndef ARBITRATIONROUND_H
#define ARBITRATIONROUND_H

#define MAX_PARTS 10

class ArbitrationRound {
 private:
  Set<Abort *> * abortsBefore = NULL;
  List<Entry *> * parts = NULL;
  Commit commit = NULL;
  int currentSize = 0;
  bool didSendPart = false;
  bool didGenerateParts = false;

 public:
  ArbitrationRound(Commit * _commit, Set<Abort *> * _abortsBefore);
  void generateParts();
  List<Entry> * getParts();
  void removeParts(List<Entry> * removeParts);
  bool isDoneSending();
  void setCommit(Commit * _commit);
  void addAbort(Abort * abort);
  void addAborts(Set<Abort *> * aborts);
  Set<Abort *> * getAborts();
  int getAbortsCount();
  int getCurrentSize();
  bool isFull();
  bool didSendPart();
};

#endif
