

/******************************************************
 * teh pcap fluff
 ******************************************************/

#include <net/ethernet.h>
#include <netinet/ether.h>
#include <netinet/ip.h>

#include "wificontroller.h"


/* pcap vars */
pcap_t *pcap_handle = NULL;
char pcap_filter_s[] = "";


/**
 * This is the pcap control loop
 */

void *pcapStart() {


  pthread_t pcapLoopThread;


  for ( ; ; ) {
   
    printf("Waiting to start pcap\n");
 
    /* START */
    if (pthread_mutex_lock(&start_pcap_mutex) != 0) {
      printf("Error locking start pcap mutext\n");
      exit(1);
    }
    printf("now waiting for start\n");
    while (start_pcap == 0)
      pthread_cond_wait(&start_pcap_cond, &start_pcap_mutex);
    printf("Got pcap start... initializing pcaploop()\n");
    /* start the thread that does the pcap loop call */
    if (pthread_create(&pcapLoopThread, NULL, pcapDoLoop, NULL) != 0) {
      printf("error creating pcap thread \n");
    }
    start_pcap = 0;
    if (pthread_mutex_unlock(&start_pcap_mutex) != 0) {
      printf("Error unlocking start pcap mutext\n");
      exit(1);
    }

    /*    printf("Checking for pcap quit\n"); */

    /* QUIT TEST */
    /*
			if (pthread_mutex_lock(&quit_pcap_mutex) != 0) {
      printf("Error locking quit pcap mutext\n");
      exit(1);
			}
			if (quit_pcapture == 1) { 
      pthread_mutex_unlock(quit_pcap_mutex);
      pcap_close(pcap_handle);
      sleep(1);
      pthread_exit(NULL);
			}
			if (pthread_mutex_unlock(quit_pcap_mutex) != 0) {
      printf("Error unlocking quit pcap mutext\n");
      exit(1);
			}
    */

    printf("Waiting for pcap stop\n");
    
    /* STOP */
    if (pthread_mutex_lock(&stop_pcap_mutex) != 0) {
      printf("Error locking stop pcap mutext\n");
      exit(1);
    }
    while (stop_pcap == 0)
      pthread_cond_wait(&stop_pcap_cond, &stop_pcap_mutex);
    /* will this work? */
    printf("Got pcap stop! Attempting to stop!\n");
    pcap_close(pcap_handle);
    stop_pcap = 0;
    pthread_join(pcapLoopThread, NULL);
    printf("joined pcapLoopThread\n");
    if (pthread_mutex_unlock(&stop_pcap_mutex) != 0) {
      printf("Error unlocking stop pcap mutext\n");
      exit(1);
    }


    printf("Checking for pcap quit\n");

    /* QUIT TEST */
    if (pthread_mutex_lock(&quit_pcap_mutex) != 0) {
      printf("Error locking quit pcap mutext\n");
      exit(1);
    }
    if (quit_pcap == 1) { /* messy... will it work? */
      printf("Got pcap quit! Attempting to shutdown\n");
      pthread_mutex_unlock(&quit_pcap_mutex);
      pcap_close(pcap_handle);
      pthread_exit(NULL);
    }
    if (pthread_mutex_unlock(&quit_pcap_mutex) != 0) {
      printf("Error unlocking quit pcap mutext\n");
      exit(1);
    }


  }

}


void * pcapDoLoop() {

  char pcap_errbuf[PCAP_ERRBUF_SIZE]; /* device and error string */
  struct bpf_program pcap_filter;     /* The compiled filter expression */
  bpf_u_int32 mask;                   /* The netmask of our sniff device */
  bpf_u_int32 net;                    /* The IP of our sniffing device */

  /* get the netmask */
  if (pcap_lookupnet(dev, &net, &mask, pcap_errbuf) == -1) {
    printf("pcap error lookingup netmaks:\n %s\n", pcap_errbuf);
    exit(1);
  }

  /* open the pcap handler, dev, BUFSIZE, promisc, timout, errbuf */
  pcap_handle = pcap_open_live(dev, BUFSIZ, 0, 0, pcap_errbuf);
  if (pcap_handle == NULL) {
    printf("pcap error opening device:\n %s\n", pcap_errbuf);
    exit(1);
  }

  /* compile */
  if (pcap_compile(pcap_handle, &pcap_filter, pcap_filter_s, 0, net) == -1) {
    printf("pcap error compipling filter\n %s\n:", pcap_geterr(pcap_handle));
    exit(1);
  }
  
  /* set filter */
  if (pcap_setfilter(pcap_handle, &pcap_filter) == -1) {
    printf("pcap error setting filter\n %s\n:", pcap_geterr(pcap_handle));
    exit(1);
  }

  /* LEAVE OFF HERE!!!!! */
  pcap_loop(pcap_handle, -1, got_packet, NULL);
  pcap_close(pcap_handle);

  pthread_exit(NULL);

}



/* testing stuff... remove later */
int pcounter = 0;


void got_packet(unsigned char *args,
								const struct pcap_pkthdr *header,
								const unsigned char *packet) {


  struct ether_header *eh;
  struct ip *ih;
  eh = (struct ether_header*) packet;
  ih = (struct ip*) (packet + sizeof(struct ether_header));

  pcounter++;
  printf("Got packet %i\n", pcounter);

  /*  printf("protocol: %x\n",ih->ip_p);
			printf("etype: %x\n",eh->ether_type);
  */

}
