package qed.exam.modules;

import qed.exam.EDInputStream;
import qed.exam.EDConsts;
import qed.exam.EDModule;
import java.io.*;
import java.util.*;
import java.net.*;

/*
 * This module performs an Nmap scan to find a list of active
 * ports on the target client. 
 * The arguments that should be passed to this module are as follows:
 * List of ports that the Security Manager wants scanned.
 */
public class NmapScanTarget extends EDModule {

  // ALL CONSTS ARE IN EDConsts.java

  OutputStream os;
  EDInputStream is;
  Vector inf = new Vector(50,10);

  public String start(EDInputStream _is, OutputStream _os, String args)
  {

        System.out.flush();
    is = _is;
    os = _os;
	
   try{
  
    while(true)
    {
      String scanRes = is.readLine();
      if(scanRes.startsWith("OK"))
	break;
      if(scanRes.startsWith("PORTS"))
	shutPorts(scanRes);
    }
   }
   catch(Exception e){System.out.println(e);}
    
   return EDConsts.mContinue;
  }

  public void getInterfaces()
  throws Exception
  {
  	  Enumeration e = NetworkInterface.getNetworkInterfaces();
	  while(e.hasMoreElements())
	  {
	  	String s = (e.nextElement()).toString();
		StringTokenizer sto = new StringTokenizer(s," ");
		String st = sto.nextToken();
		sto = new StringTokenizer(st,":");
		sto.nextToken();
		st = sto.nextToken();
		if(st.equals("lo"))
			continue;
		sto = new StringTokenizer(s,"/");
		String ss = sto.nextToken();
		ss = sto.nextToken();
		ss = ss.substring(0,ss.length()-2);
		inf.addElement(ss);
	  }
  }

  public void shutPorts(String portList)
  throws Exception
  {
      getInterfaces();
	  for(int i=0;i<inf.size();i++)
	  {
	  	String add = (String)(inf.elementAt(i));
		StringTokenizer stok = new StringTokenizer(portList," ");
		while(stok.hasMoreTokens())
		{
			String s = stok.nextToken();
			if(s.indexOf(":") < 0)
				continue;
			StringTokenizer sto = new StringTokenizer(s,":");
			String prot = sto.nextToken();
			if(prot.equals("T"))
				prot = "tcp";
			if(prot.equals("U"))
				prot = "udp";
			String port = sto.nextToken();
	  		Runtime rt = Runtime.getRuntime();
		    	//add = "localhost";
			String command = "iptables -A INPUT -p "+prot+" -d "+add+" --destination-port "+port+" -j DROP";
			Process proc = rt.exec(command);
	  	    	proc.waitFor();
		}
	}
	writeOut("DONE\n");
  }


  /**
   * This simple writes the string we want to the output
   * stream. This is here to make the code look a little cleaner. We
   * can also change how we are writing to the stream.
   *
   * @param string is the string we want to write
   *
   * @throws IOException if something goes wrong
   */
  private final void writeOut(String s) throws IOException {
    os.write(s.getBytes());
  }


  public String getInfo() {
    return "Firewall off certain ports on the local machine as instructed by the Security manager";

  }

}
