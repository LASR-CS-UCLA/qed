SUBDIRS = sphere \
	  discovery \
	  client \
	  edu \
      	  iface  \
          exam  \
	  heartbeat \
	  network \
  	  util    \
	  wificontroller \
 
TARGETS = ./.java_version

PROJECT_DIR = .

include Makefile.in

immaculate: clean
	rm -f ./javac
	rm -f ./java_home
