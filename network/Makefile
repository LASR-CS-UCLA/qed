CC = gcc
CCOPT = -shared -fpic -I/usr/src/Linux/include/ -I/usr/local/java/include/
JNI = javah
JNFLAGS = -jni

SUBDIRS =

TARGETS = WirelessConfig.class \
	  Network.class \
	  NetworkDHCPProbe.class lib 

PROJECT_DIR = ../

jni: NetworkDHCPProbe.h

NetworkDHCPProbe.h :
	$(JNI) $(JNIFLAGS) NetworkDHCPProbe

lib: libhwaddr.so

libhwaddr.so: NetworkDHCPProbe.c NetworkDHCPProbe.h
	$(CC) $(CCOPT) NetworkDHCPProbe.c -o /usr/lib/libhwaddr.so

include $(PROJECT_DIR)/Build.in
