
import java.io.*;


public final class test {


    public static void main(String Argv[]) throws Exception {

      String tmpRpmDir = "rpms/";
    try {
      File tempdir = new File(tmpRpmDir);
      //      if (!tempdir.exists()) {
      File[] allfiles = tempdir.listFiles();
      for (int i = 0; i < allfiles.length; ++i) {
	allfiles[i].delete();
      }
      if (!tempdir.delete()) {

	if (!tempdir.mkdir()) {
	  //	  throw new Exception("unable to create directory");
	}
      }

    }
    catch (Exception e) {
      e.printStackTrace();
      System.out.println("Error creating temp directory for download");
      return;
    }

      /*
	String _cacheDir = new String("cache/");
	String className = new String("EDNullModule");

	// first read in the file
	File classFile;
	try {
	    classFile = new File(_cacheDir + className + ".class");
	}
	catch (NullPointerException e) {
	    System.out.println("EDClientProcessor: Invalid path name: " + _cacheDir + className);
	    throw new FileNotFoundException("EDClientProcessor: Somethings wrong. Class was in the cache, but has disappeared");
	}

	int length = (int) classFile.length();
	FileInputStream inStream = new FileInputStream(classFile);
	byte[] classBytes = new byte[length];
	inStream.read(classBytes);
	
	// now instnatiate the module
	ModuleLoader ml = new ModuleLoader(classBytes);
	Object o = ml.loadModule(className);
	EDModule edm = (EDModule) o;

	System.out.println(edm.getInfo());
      */

	/*
	  File f;
	  try {
	  f = new File("cache/f");
	  }
	  catch (Exception e) {
	  f = null;
	  System.out.println("exception thrown");
	  }
	  if (f.exists()) {
	  System.out.println("file exists");
	  }
	  else {
	  System.out.println("file does not exist");
	  }
	*/

    }


}

