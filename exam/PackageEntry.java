import java.io.*;
import java.util.*;

public class PackageEntry {
  String name;/*--, version, release, md5;*/
  int bd;
  
  /*
  public PackageEntry(String aName, String aVersion, String aRelease, String aMd5, String buildD) {
    name = aName;
        version = aVersion;
    release = aRelease;
    md5 = aMd5;
    bd = Integer.valueOf(buildD).intValue();
    }*/

  public PackageEntry(String aName, String buildD) {
    name = aName;
    bd = Integer.valueOf(buildD).intValue();
  }
  
  public PackageEntry(String aEntry) {
    StringTokenizer st = new StringTokenizer(aEntry, "|");
    name = st.nextToken();
//    version = st.nextToken();
//    release = st.nextToken();
//    md5 = st.nextToken();
    bd = Integer.valueOf(st.nextToken()).intValue();
  }


  public String toString() {
    return name+"|"+bd+"\n";
      /* +"|"+version+"|"+release+"|"+md5+*/
  }
  
  public void print() {
      System.out.println("Name: " + name + "\t\t\t bd: " + bd );
      //      System.out.println("Name: " + name + " Version: " + version + "-" + release + " (" + md5 + ") bd: " + bd );
  }
  
  public static void main(String args[]) {
    PackageEntry pack = new PackageEntry(args[0]);
    pack.print();
  }
}
