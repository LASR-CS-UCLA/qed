
#include <errno.h>
#include <time.h>
#include <libnet.h>
#include "radiate/radiate.h"


//void do_ioctl(char *, radiate_t *r);
//void usage(char *);

/* IEEE 802.2 LLC SNAP header */
unsigned char llc_snap[8] = {0xaa, 0xaa, 0x03, 0x00, 0x00, 0x00, 0x08, 0x00};


struct dserver_pack
{
  radiate_t *r;              /* radiate context */
  libnet_t *l;                 /* libnet context */
  u_char protocol;       /* protocol */
  u_char *frame;         /* frame pointer */
  u_char *dst_mac;     /* destination MAC addresss */
  u_char *src_mac;     /* sourfce MAC address */
  u_char *bssid;          /* BSSID address */
  u_long dst_ip;          /* destination IP address */
  u_long src_ip;          /* source IP address */
  u_char *payload;     /* packet payload */
};

