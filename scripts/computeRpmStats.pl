#!/usr/bin/perl

use strict;
use warnings;


opendir(DIR, ".") || die "cant opendir .: $!";
my @rpms = grep {/.*\.rpm/ && -f "$_"} readdir(DIR);
close DIR;

my %rpmRatio;
my %rpmSize;
my %rpmNum;
my %revSize;
my $runningRatioSum = 0;
for (my $i = 0; $i < @rpms; $i++) {
  my $temp = $rpms[$i];
  my $size = -s $temp;
  my $output = `rpm -qpl $temp`;
  my @files = split('\n', $output);
  my $numfiles = @files;

  print "size: $size\n";
  $runningRatioSum += $numfiles/$size;
#  $rpmRatio{$numfiles/$size} = $temp;
#  $rpmSize{$numfiles/$size} = $size;
#  $rpmNum{$numfiles/$size} =$numfiles;
#  $revSize{$size} = $numfiles/$size;
}

print "\nTotal Ratio Sum: $runningRatioSum\nTotal files: " . @rpms . "\nAvg Density: ". $runningRatioSum/@rpms . "\n";

#foreach my $s (sort {$a <=> $b} (keys %rpmRatio)) {
#foreach my $s (sort {$a <=> $b} (keys %revSize)) {
#  my $r = $revSize{$s};
#  print "$s \t" . $rpmSize{$s} ."\t\t". $rpmNum{$s} . "\t\t". $rpmRatio{$s} ." \n";
#  print "$r \t" . $rpmSize{$r} ."\t\t". $rpmNum{$r} . "\t\t". $rpmRatio{$r} ." \n";
#}
