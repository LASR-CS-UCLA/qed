
#
# Makefile for the src directory
#


SOURCES = $(wildcard *.c)
OBJS = $(subst .c,.o,$(SOURCES))


INCLUDES = 
LIBS = -lpcap -lpthread

CFLAGS = -Wall -O3 #-ggdb -g3 # -DDEBUG #-Weffc++

VERSION = 0.0000001


all: $(OBJS)
	g++ $(CFLAGS) -o wificontroller $(LIBS) $(OBJS)

depend:
	touch .depend
	makedepend -f.depend -m -Y -- $(SOURCES)
#-I/usr/lib/gcc-lib/i686-pc-linux-gnu/3.2.3/include/g++-v3/ -- $(SOURCES)

clean:
	rm -f *.o
	rm -f *~
	rm -f Makefile.bak
	rm -f a.out

.cc.o:
	g++ -c $(CFLAGS) $(INCLUDES) $<


-include .depend
