package qed.exam.modules;

import qed.exam.EDInputStream;
import java.io.InputStream;
import java.io.OutputStream;


/**
 *
 * The abstract class which the Examination and Decontamination client
 * and server modules should inherit from. The only method these
 * modules must implement is start. They should only require a socket
 * somewhere.
 *
 * Here is the idea so far. The ED server sends a module to the ED
 * client... if the ED client accepts the module, is responds to the
 * ED server, and then they both 'start' the modules. If the ED client
 * turns down the module, then ... ??? whatever policy takes
 * over. Maybe send another module, or just not do anythign for now.
 *
 * @author panoply@lasr.cs.ucla.edu
 */
public abstract class EDModule {

    /**
     * This will start the module code.
     *
     * @return String is the module specific return information
     */
    public abstract String start(EDInputStream is, OutputStream os, String args);
    
    
    /**
     * This method returns information about the module. Eventually
     * down the line this information should include stuff about how
     * invasive the module is... prehaps represented by some sort of
     * policy language? It might even give information about what
     * privliges are granted when the EDModule is passed or rejected.
     *
     * @return String which contains the information about the module
     */
    public abstract String getInfo();


}

