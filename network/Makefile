CC = gcc
CCOPT = -shared -fpic -I/usr/src/Linux/include/ -I/usr/local/java/include/
JNI = javah
JNFLAGS = -jni

SUBDIRS =

TARGETS = WirelessConfig.class \
	  Network.class \
	  NetworkDHCPProbe.class

PROJECT_DIR = ../

all:: jni lib

jni: NetworkDHCPProbe.h

NetworkDHCPProbe.h :
	$(JNI) $(JNFLAGS) NetworkDHCPProbe

lib: ${PROJECT_DIR}/libhwaddr.so

${PROJECT_DIR}/libhwaddr.so: NetworkDHCPProbe.c NetworkDHCPProbe.h
	$(CC) $(CCOPT) NetworkDHCPProbe.c -o ${PROJECT_DIR}/libhwaddr.so

include $(PROJECT_DIR)/Build.in
