package qed.exam;

/**
 * This is just a simple implementation of the abstract ClassLoader
 * class. It expects the be initialized with the bytes of the class
 * you wish to load... so it is your responsibility to obtain the
 * bytes from disk or from the network.
 *
 * @author panoply@lasr.ucla.edu
 */

public class ModuleLoader extends ClassLoader {

    byte[] _classBytes;

    /**
     * This creates the module loader object. Its requires that the
     * bytes for the class you wish to load be passed as a parameter
     *
     * @param by The byte array representation of a class
     */
    public ModuleLoader(byte[] b) {
	_classBytes = b;
    }

    /**
     * The is the method which should be called to load the class once
     * the ModuleLoader Object has be instantiated.
     *
     * @param name the class we wish to load
     *
     * @return Object ... an instance of the class we are loading
     *
     * @throws Exception if something goes wrong
     */
    public Object loadModule(String name) throws Exception {
	return loadClass("qed.exam.modules." + name,true).newInstance();
    }

    /**
     * Implementing the interface... see the java api. DO NOT CALL
     * THIS FROM OUTSIDE THIS CLASS
     */
    public Class findClass(String name) {
      //	System.out.println("Definind class: " + name);
	return defineClass(name, _classBytes, 0, _classBytes.length);
    }
    
}
