#!/usr/bin/perl

use strict;
use warnings;


if (@ARGV lt 2) {
  print "\n";
  print "Usage: ./updateintegirty.pl target_dir source_dir\n";# file_list\n";
  print "\t target_dir is the directory with the integrity files\n";
  print "\t source_dir is the directory we check for new files\n";
#  print "\t file_list is the new files we should look for\n";
  print "\n";
  exit 1;
}

my $target = shift;
my $source = shift;
# my $filelist = shift;


my %currentRPMS;

# get just the rpm names
opendir(DIR, $target) || die "cant opendir $target: $!";
my @exRPMS = grep { /.*\.rpm/ && -f "$target/$_"} readdir(DIR);
close DIR;
for (my $i = 0; $i < @exRPMS; ++$i) {
  my $temp = $exRPMS[$i];
  $temp =~ /(.+?)\-[0-9]+\..*/;
  $currentRPMS{$1} = $exRPMS[$i];
}



my %newRPMS;

opendir(DIR, $source) || die "cant opendir $source: $!";
my @uRPMS = grep { /.*\.rpm/ && -f "$source/$_"} readdir(DIR);
close DIR;

# get rid of duplicates
for (my $i = 0; $i < @uRPMS; ++$i) {
  my $temp = $uRPMS[$i];
  $temp =~ /(.+?)\-[0-9]+\..*/;
  if ($newRPMS{$1}) {
    my $index = $1;
    if (-M "$source/$uRPMS[$i]" == -M "$source/$newRPMS{$index}") {
      if (($uRPMS[$i] =~ /i686/) && !($newRPMS{$index} =~ /i686/)) {
	#	print "deleting $newRPMS{$index}\n";
	$newRPMS{$index} = $uRPMS[$i];
	#	print "keeping $uRPMS[$i]\n";
      }
    }
    elsif (-M "$source/$uRPMS[$i]" < -M "$source/$newRPMS{$index}") {
      #      print "deleting $newRPMS{$index}\n";
      $newRPMS{$index} = $uRPMS[$i];
      #      print "keeping $uRPMS[$i]\n";
    }
  }
  else {
    $newRPMS{$1} = $uRPMS[$i];
  }
}


# now copy over the newer files and delete the old ones
print "---------\n";
foreach my $rpm (keys %currentRPMS) {
  if ($newRPMS{$rpm}) {
    print "removing $currentRPMS{$rpm}\n";
    unlink "$target/$currentRPMS{$rpm}";
    system "cp $source/$newRPMS{$rpm} $target/";
    print "copying in $newRPMS{$rpm}\n";
  }
}









