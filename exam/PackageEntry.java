import java.util.*;

public class PackageEntry {
	String name, version, release, md5;

	public PackageEntry(String aName, String aVersion, String aRelease, String aMd5) {
		name = aName;
		version = aVersion;
		release = aRelease;
		md5 = aMd5;
	}
	
	public PackageEntry(String aEntry) {
		StringTokenizer st = new StringTokenizer(aEntry, "|");
		name = st.nextToken();
		version = st.nextToken();
		release = st.nextToken();
		md5 = st.nextToken();
	}
	
	public void print() {
	  System.out.println("Name: " + name + ", Version: " + version + "-" + release + " (" + md5 + ")");
	}
	
	public static void main(String args[]) {
		PackageEntry pack = new PackageEntry(args[0]);
		pack.print();
	}
}
