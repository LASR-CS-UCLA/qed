import java.io.*;
import java.util.*;

public class PackageList extends LinkedList {


  public void fromFile(String filename) {

    try {
      Runtime rt = Runtime.getRuntime();

      // more efficient way of doing this...
      Process proc = rt.exec("cat " + filename);

      BufferedReader in = new BufferedReader(new InputStreamReader(proc.getInputStream()));
      
      String line;
      while ((line = in.readLine()) != null) {
	PackageEntry pack = new PackageEntry(line);
	add(pack);
      }
    } catch(Exception e) {
      System.out.println(e);
      e.printStackTrace();
    }

  }

  public void fromSystem() {

    try {
      Runtime rt = Runtime.getRuntime();
      //      Process proc = rt.exec("cat " + filename);
            Process proc = rt.exec("/bin/rpm -qa --queryformat %{NAME}|%{VERSION}|%{RELEASE}|%{SIGMD5}|%{BUILDTIME}\\n");
      //      Process proc = rt.exec("/bin/rpm -qa --queryformat %{NAME}|%{VERSION}|%{RELEASE}|%{SIGMD5}|%{BUILDTIME}\\n");
      //      Process proc = rt.exec("/bin/rpm -qa --queryformat \"%{NAME}|%{VERSION}|%{RELEASE}|%{BUILDTIME}\n\"");

      BufferedReader in = new BufferedReader(new InputStreamReader(proc.getInputStream()));
      
      String line;
      while ((line = in.readLine()) != null) {
	PackageEntry pack = new PackageEntry(line);
	add(pack);
      }
    } catch(Exception e) {
      System.out.println(e);
      e.printStackTrace();
    }

  }


  public void add(String p) {
    PackageEntry pack = new PackageEntry(p);
    add(pack);
  }
  

  public void print() {
      ListIterator li = this.listIterator();
      while (li.hasNext()) {
	  ((PackageEntry)li.next()).print();
      }
  }

  public void write() {
    try {
      File f = new File("rpmoutput");
      FileOutputStream fs = new FileOutputStream(f);
      ListIterator li = this.listIterator();
      while (li.hasNext()) {
	fs.write( (((PackageEntry)li.next()).toString()).getBytes());
      }
      fs.close();
    }
    catch (Exception e) {
      e.printStackTrace();
    }
  }
  
  public static void main(String args[]) {
    PackageList pl = new PackageList();
    pl.print();
    pl.write();
  }

}
