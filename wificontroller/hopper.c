

/******************************************************
 * teh hopper fluff
 ******************************************************/


/* The code below was adjusted and added to from the hopper provided
 * at http://airsnort.shmoo.org 
 */



/* orinoco_hopper.c
 * orinoco wireless nic channel scanning utility
 *
 * By Snax <snax@shmoo.com>
 * Copyright (c) 2002 Snax
 * 
 * This program is free software; you can redistribute it and/or
 * modify it under the terms of the GNU General Public License
 * as published by the Free Software Foundation; either version 2
 * of the License, or (at your option) any later version.
 * 
 * This program is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
 * GNU General Public License for more details.
 * 
 * For a copy of the GNU General Public License write to the Free Software
 * Foundation, Inc., 59 Temple Place - Suite 330, Boston, MA  02111-1307, USA.
 */


#include "wificontroller.h"


/* stuff for hopper */
#include <linux/wireless.h>
#include <sys/time.h>
#include <signal.h>
#include <sys/ioctl.h>


int max = 11;
int mode = 2;



void changeChannel(int x) {
	static int chan = 0;
	chan = (chan % max) + 1;
	if (setChannel(chan) < 0) {
		printf("Error hopping channels\n");
	}
}

int setChannel( unsigned char channel )
{
  int result = 0;
  int fd;
  struct iwreq ireq;  /* for Orinoco */
  int *ptr;
  
  /* get a socket */
  fd = socket(AF_INET, SOCK_STREAM, 0);
  
  if ( fd == -1 ) {
    printf("Error opening socket!\n");
    return -1;
  }
  ptr = (int *) ireq.u.name;
  ptr[0] = mode;
  ptr[1] = channel;
  strcpy(ireq.ifr_ifrn.ifrn_name, dev);
  result = ioctl(fd, SIOCIWFIRSTPRIV + 0x8, &ireq);
  close(fd);
  return result;
}

void *hop() {

  struct itimerval tval;

  //this will be the channel scanning interval, currently 0.2 sec
  struct timeval interval = {0, 200000};

  printf("Starting hopper!\n");

  //this sets up the kchannel scanning stuff
  signal(SIGALRM, changeChannel);
  tval.it_interval = interval;
  tval.it_value = interval;
  setitimer(ITIMER_REAL, &tval, NULL);

  for ( ; ; ) {
    /* do the wait cond thing */
    if (pthread_mutex_lock(&stop_hop_mutex) != 0) {
      printf("Error locking on stophop\n");
      exit(1);
    }
    while (stop_hop == 0)
      pthread_cond_wait(&stop_hop_cond, &stop_hop_mutex);
    printf("Stopping hopper!\n");
    stop_hop = 0;
    if (pthread_mutex_unlock(&stop_hop_mutex) != 0) {
      printf("Error unlocking on stophop\n");
      exit(1);
    }
    break;

  }

  pthread_exit(NULL);

}
