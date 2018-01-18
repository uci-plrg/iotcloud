#include"ArbitrationRound.h"

ArbitrationRound::ArbitrationRound(Commit * _commit, Set<Abort *> * _abortsBefore) {
  parts = new ArrayList<Entry>();
  commit = _commit;
  abortsBefore = _abortsBefore;
  
  if (commit != NULL) {
    commit.createCommitParts();
    currentSize += commit.getNumberOfParts();
    }
  
  currentSize += abortsBefore.size();
}

void ArbitrationRound::generateParts() {
  if (didGenerateParts) {
    return;
  }
  parts = new ArrayList<Entry>(abortsBefore);
  if (commit != NULL) {
    parts.addAll(commit.getParts().values());
  }
}

List<Entry *> * ArbitrationRound::getParts() {
  return parts;
}

void ArbitrationRound::removeParts(List<Entry *> * removeParts) {
  parts.removeAll(removeParts);
  didSendPart = true;
}

bool ArbitrationRound::isDoneSending() {
  if ((commit == NULL) && abortsBefore.isEmpty()) {
    return true;
  }
  
  return parts.isEmpty();
}

Commit * ArbitrationRound::getCommit() {
  return commit;
}
  
void ArbitrationRound::setCommit(Commit * _commit) {
  if (commit != NULL) {
    currentSize -= commit.getNumberOfParts();
  }
  commit = _commit;
  
  if (commit != NULL) {
    currentSize += commit.getNumberOfParts();
  }
}

void ArbitrationRound::addAbort(Abort * abort) {
  abortsBefore.add(abort);
  currentSize++;
}
  
void ArbitrationRound::addAborts(Set<Abort *> * aborts) {
  abortsBefore.addAll(aborts);
  currentSize += aborts.size();
}
  
Set<Abort> ArbitrationRound::getAborts() {
  return abortsBefore;
}

int ArbitrationRound::getAbortsCount() {
  return abortsBefore.size();
}

int ArbitrationRound::getCurrentSize() {
  return currentSize;
}

bool ArbitrationRound::isFull() {
  return currentSize >= MAX_PARTS;
}
  
bool ArbitrationRound::didSendPart() {
  return didSendPart;
}

