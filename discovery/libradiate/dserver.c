
#include "dserver.h"

int main(int argc, char **argv) {
  int c, unused;
  libnet_ptag_t ptag;
  struct dserver_pack *dp;
  u_char *ip_packet, *payload;
  u_long ip_packet_s, payload_s;
  char err_buf[LIBNET_ERRBUF_SIZE];
  //  char* bssid, dm, sm;

  printf("Dserver [QED Test code]\n");

  dp = malloc(sizeof (struct dserver_pack));
  if (dp == NULL) {

    fprintf(stderr, "malloc() %s\n", strerror(errno));
    return (EXIT_FAILURE);
  }
  memset(dp, 0, sizeof (struct dserver_pack));

  /* initialize our dummy libnet context, needed for packet construction */
  dp->l = libnet_init(
		      LIBNET_RAW4_ADV, /*injection type*/
		      "eth1", /*network interface */
		      err_buf); /* errbuf */

  
  /* set the BSSID */
  /* !!!!!!!!!!! convert to hex! or is this good the way it is? */
  
  //  bssid = malloc(7);
  //  *bssid = "panoply";
  unused = 7;
  dp->bssid = libnet_hex_aton("0000000", &unused);

  /* set the destination IP */
  if (!(dp->dst_ip = libnet_name2addr4(dp->l, "255.255.255.255",
				       LIBNET_RESOLVE))) {
    fprintf(stderr, "Bad destination IP address: %s\n", "255.255.255.255");
    return(EXIT_FAILURE);
  }

  /* set the destination MAC */
  unused = 12;
  dp->dst_mac = libnet_hex_aton("000000000000", &unused);

  /* set teh source IP address */
  if (!(dp->src_ip = libnet_name2addr4(dp->l, "131.179.187.11",
				       LIBNET_RESOLVE))) {
    fprintf(stderr, "Bad source IP address: %s\n", "131.179.187.11");
    return(EXIT_FAILURE);
  }

  /* set the source MACaddress */
  dp->src_mac = libnet_hex_aton("000000000000", &unused);

  if (dp->src_mac == NULL || dp->dst_mac == NULL | dp->bssid == NULL || dp->src_ip == 0 || dp->dst_ip == 0) {
  /* usage(argv[0]);*/
  if (dp->src_mac == NULL) {printf( "smac\n");}
  if (dp->dst_mac == NULL) {printf( "dmac\n");}
  if (dp->bssid == NULL) {printf( "bssid\n");}
  if (dp->src_ip == 0) {printf( "srcip\n");}
  if (dp->dst_ip == 0) {printf( "dstip\n");}

    fprintf(stderr, "someting went wrong\n");
    return (EXIT_FAILURE);
  }

  /* get our radiate context */
  dp->r = radiate_init(0, err_buf);
  if (dp->r == NULL) {
    fprintf(stderr, "radiate_int(): %s", err_buf);
    return (EXIT_FAILURE);
  }

  ptag = libnet_build_icmpv4_echo(
				  ICMP_ECHO,
				  0, 0, 0x0600, 0x0e00,
				  NULL, 0, dp->l, 0);
  if (ptag == -1) {
    fprintf(stderr, "Can't build IP header: %s\n",
	    libnet_geterror(dp->l));
    return (EXIT_FAILURE);
  }


  ptag = libnet_build_ipv4(
			   LIBNET_IPV4_H + LIBNET_ICMPV4_ECHO_H,
			   0, 0xfe, 0, 128, IPPROTO_ICMP,
			   0, dp->src_ip, dp->dst_ip, NULL,
			   0, dp->l, 0);
  
  if (ptag == -1) {
    fprintf(stderr, "Can't build IP header: %s\n",
	    libnet_geterror(dp->l));
    return (EXIT_FAILURE);
  }

  if (libnet_toggle_checksum(dp->l, ptag, LIBNET_ON) == -1) {
    fprintf(stderr, "Can't toggle checksum flag on for IP header %n\n",
	    libnet_geterror(dp->l));
    return (EXIT_FAILURE);
  }

  ip_packet = NULL;
  ip_packet_s = 0;
  libnet_adv_cull_packet(dp->l, &ip_packet, &ip_packet_s);

  /* build the payload */
  payload_s = LIBNET_IPV4_H + LIBNET_ICMPV4_ECHO_H + LIBNET_802_2SNAP_H;
  payload = malloc(payload_s);
  if (payload == NULL) {
    fprintf(stderr, "maloc() %s\n", strerror(errno));
    return (EXIT_FAILURE);
  }
  
  memcpy(payload, llc_snap, LIBNET_802_2SNAP_H);
  memcpy(payload + LIBNET_802_2SNAP_H, ip_packet, ip_packet_s);
  
  dp->frame = radiate_build_data_frame(
				       dp->bssid, dp->dst_mac,
				       dp->src_mac,
				       RADIATE_DATA_STYPE_DATA,
				       RADIATE_CTRL_TODS,
				       payload,
				       payload_s,
				       dp->r);

  c = radiate_write (dp->frame, sizeof (struct hfa384x_tx_frame) +
		     LIBNET_802_2SNAP_H + ip_packet_s, dp->r);
  if (c == -1) {
    fprintf(stderr, "radiate_write(): %s", radiate_geterror(dp->r));
  }
  else {
    fprintf(stderr, "radiate_write(): wrote %d bytes\n", c);
  }
  
  free(dp->frame);
  
  /* reset the card ... works??? */
  /* do_ioctl("0", dp->r); */
  /* do_ioctl("1", dp->r); */
 radiate_destroy(dp->r);

}
