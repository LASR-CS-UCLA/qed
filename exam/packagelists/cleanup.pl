#!/usr/bin/perl

use strict;

my $filename = shift @ARGV;
open(PACKAGELIST, '<', $filename);
my $line;
while ($line = <PACKAGELIST>) {
  $line =~ /(.+?)\-[0-9]+.*/;
  print $1 . "\n";
}
