SUBDIRS = sphere \
	  discovery \
	  client \
          iface  \
          exam  \
	  heartbeat \
	  network \
  	  util        
          
TARGETS = ./.java_version

PROJECT_DIR = .

LD_LIBRARY_PATH := $(PROJECT_DIR)
CLASSPATH := $(PROJECT_DIR)
export LD_LIBRARY_PATH ClASSPATH

include Makefile.in

immaculate: clean
	rm -f ./javac
	rm -f ./java_home
