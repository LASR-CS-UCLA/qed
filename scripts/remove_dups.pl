#!/usr/bin/perl

use strict;
use warnings;

if (@ARGV lt 2) {
  print "Usage: ./remove_dups.pl target_dir removesfile\n";
  print "\t target_dir is the directory with the rpms\n";
  print "\t removesfile is the file with the rpms we want to get rid of";
  exit 1;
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
    print "removing $rpms[$i]\n";
    system "mv $pathname/$rpms[$i] $pathname/moved/$rpms[$i]";
#    unlink "$pathname/$rpms[$i]";
  }
  elsif ($nameHash{$1}) {
      # there are lots of _wierd_ cases.
      my $index = $1;
    if (-M "$pathname/$rpms[$i]" == -M "$pathname/$nameHash{$index}") {
	if (($rpms[$i] =~ /i686/) && !($nameHash{$index} =~ /i686/)) {
	    print "deleting $nameHash{$index}\n";
	    system "mv $pathname/$nameHash{$index} $pathname/moved/$nameHash{$index}";
	    print "keeping $rpms[$i]\n";
	}
	elsif (!($rpms[$i] =~ /i686/) && ($nameHash{$index} =~ /i686/)) {
	    print "deleting $rpms[$i]\n";
	    system "mv $pathname/$rpms[$i] $pathname/moved/$rpms[$i]";
	    print "keeping $nameHash{$index}\n";
	}
	else {
	    print "deleting $rpms[$i]\n";
	    system "mv $pathname/$rpms[$i] $pathname/moved/$rpms[$i]";
	    print "keeping $nameHash{$index}\n";
	}
    }
    elsif (-M "$pathname/$rpms[$i]" < -M "$pathname/$nameHash{$index}") {
      print "deleting $nameHash{$index}\n";
      system "mv $pathname/$nameHash{$index} $pathname/moved/$nameHash{$index}";
      print "keeping $rpms[$i]\n";
    }
    else {
	#print "$rpms[$i] : " . (-M "$pathname/$rpms[$i]");
	#print " --  $nameHash{$index} : " . (-M "$pathname/$nameHash{$index}") . "\n";
      print "deleting $rpms[$i]\n";
      system "mv $pathname/$rpms[$i] $pathname/moved/$rpms[$i]";
      print "keeping $nameHash{$index}\n";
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
