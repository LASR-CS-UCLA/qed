#!/usr/bin/perl

use strict;
use warnings;

if (@ARGV lt 2) {
  print "Usage: ./remove_dups.pl target_dir removesfile\n";
  print "\t target_dir is the directory with the rpms\n";
  print "\t removesfile is the file with the rpms we want to get rid of";
}

my $pathname = shift;
my $removes = shift;

open(REMOVES, '<', $removes);
my @removes;

while (my $input = <REMOVES>) {
  my @line = split ' ', $input;
  push @removes, @line;
}
close REMOVES;


opendir(DIR, $pathname) || die "cant opendir $pathname: $!";
my @rpms = grep { /.*\.rpm/ && -f "$pathname/$_"} readdir(DIR);
close DIR;


my %nameHash;
for (my $i = 0; $i < @rpms; $i++) {
  my $temp = $rpms[$i];
  $temp =~ /(.+?)\-[0-9]+\..*/;
  if (_remove($1)) {
    print "deleting $rpms[$i]\n";
    system "mv $pathname/$rpms[$i] $pathname/$rpms[$i]/moved/";
#    unlink "$pathname/$rpms[$i]";
  }
  elsif ($nameHash{$1}) {
    if (-M "$pathname/$rpms[$i]" gt -M "$pathname/$nameHash{$1}") {
      print "deleting $nameHash{$1}\n";
      system "mv $pathname/$nameHash{$1} $pathname/$nameHash{$1}/moved/";
#      unlink "$pathname/$nameHash{$1}";
      print "keeping $rpms[$i]\n";
    }
    else {
      print "deleting $rpms[$i]\n";
      system "mv $pathname/$rpms[$i] $pathname/$rpms[$i]/moved/";
#      unlink "$pathname/$rpms[$i]";
      print "keeping $nameHash{$1}\n";
    }
  }
  else {
    $nameHash{$1} = $rpms[$i]
  }
}


sub _remove {
  foreach my $package (@removes) {
    if ($package eq $_[0]) {
      return 1;
    }
  }
  return 0;
}
