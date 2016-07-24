all: server

JAVAC = javac
JAVADOC = javadoc
BIN_DIR = bin
DOCS_DIR = docs

server:
	$(JAVAC) -d $(BIN_DIR) *.java

doc: server
	$(JAVADOC) -private -d $(DOCS_DIR) *.java

clean:
	rm -r bin/*
	rm -r docs/*
	rm *~
