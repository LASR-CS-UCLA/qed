import java.io.*;
import java.util.*;

public class PackageList extends LinkedList {
  public PackageList() {
    try {
      Runtime rt = Runtime.getRuntime();
      Process proc = rt.exec("cat rpmout");
      //		Process proc = rt.exec("rpm -qa --queryformat '%{NAME}|%{VERSION}|%{RELEASE}|%{SIGMD5}|%{BUILDTIME}\n'");
      
      BufferedReader in = new BufferedReader(new InputStreamReader(proc.getInputStream()));
      
      String line;
      while ((line = in.readLine()) != null) {
	PackageEntry pack = new PackageEntry(line);
	add(pack);
      }
    } catch(IOException e) {
      System.out.println(e);
    }
  }
  
  public void print() {
    ListIterator li = listIterator(0);
    while (li.hasNext()) {
      ((PackageEntry)li.next()).print();
    }
  }
  
  public static void main(String args[]) {
    PackageList pl = new PackageList();
    pl.print();
  }
}
