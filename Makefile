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

include Makefile.in

immaculate: clean
	rm -f ./javac
	rm -f ./java_home
