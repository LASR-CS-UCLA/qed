#!/bin/sh
export HWADDR=`/sbin/ifconfig \`/sbin/iwconfig  2>&1 | grep IEEE | cut -d' ' -f1 \` | grep HWaddr | cut -d':' -f 2-9 | cut -d' ' -f4`
echo $HWADDR
export IFACE=`/sbin/iwconfig 2>&1 | grep IEEE | cut -d' ' -f1`
/sbin/ifconfig $IFACE 192.168.1.150 up 
case "$HWADDR" in

00:60:1D:*)
./wificontroller $IFACE 1
;;

00:09:*)
./wificontroller $IFACE 0
;;
esac
