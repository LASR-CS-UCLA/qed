package qed.exam.modules;

import qed.exam.EDInputStream;
import qed.exam.EDConsts;
import qed.exam.EDModule;
import java.io.*;
import java.util.*;

/*
 * This module performs an Nmap scan to find a list of active
 * ports on the target client. 
 * The arguments that should be passed to this module are as follows:
 * List of ports that the Security Manager wants scanned.
 */
public class NmapScanExaminer extends EDModule {

  // ALL CONSTS ARE IN EDConsts.java

  OutputStream os;
  EDInputStream is;
  String nmapQuery = "nmap ";
  String ports = "";
  Vector openTCP = new Vector(50,10);
  Vector openUDP = new Vector(50,10);
  Vector filTCP = new Vector(50,10);
  Vector filUDP = new Vector(50,10);

  public String start(EDInputStream _is, OutputStream _os, String args)
  {

    is = _is;
    os = _os;
   try{
    StringTokenizer stok = new StringTokenizer(args," ");
    if(stok.countTokens() < 2)
    	return EDConsts.mError + "Missing parameters for port scan";
    String host = stok.nextToken();
    String portFile = stok.nextToken();
    
    parseFile(portFile);
    runPortScan(host);

    while(true)
    {
  	String pres = listPorts();
	writeOut("PORTS "+pres+" \n \n");
    	String ret = is.readLine();
	//System.out.println(ret);
	if(ret.equals("DONE"))
	{
       	   /*ports = "";
	   openTCP.removeAllElements();
	   openUDP.removeAllElements();
	   filTCP.removeAllElements();
	   filUDP.removeAllElements();*/
	   boolean ch = checkScan(host);
	   if(ch)
	   {
		writeOut("OK\n");
		break;
	   }
	}
     }
   }
   catch(Exception e){}
    return EDConsts.mContinue;
  }


  /* Possible Protocol
   * I command the client to shut down all the services that I find "open"
   * and that I don't want it to run.
   * If certain ports are "filtered" and if I am interested in them, then I
   * will command it to shut down those services if it is running them.
   * Port scanning should be a continuous process if it is to be effective,
   * else a client might restart a forbidden service as soon as ED is over.
   */

  public void runPortScan(String host)
  throws Exception
  {
      Runtime rt = Runtime.getRuntime();
      if(!ports.equals(""))
      	ports = "-p " + ports + " ";
      String command = nmapQuery + ports + host;

      Process proc = rt.exec(command);
      BufferedReader in = new BufferedReader(new InputStreamReader(proc.getInputStream()));
	    
      String result = "";
      proc.waitFor();
      String input = in.readLine();
      while(input != null) {
        result += input + "\n";
	input = in.readLine();
      }
      in.close();
      StringTokenizer stok = new StringTokenizer(result,"\n");
      while(true)
      {
        String st = stok.nextToken();
        if(st.indexOf("completed") >= 0)
	    break;
	if(st.startsWith("Port"))
        {
	   while(true)
	   {
		String line = stok.nextToken();
		if(line.indexOf('/') < 0)
		    break;
		if(line.indexOf("open") >= 0)
		{
		    StringTokenizer stok1 = new StringTokenizer(line," ");
		    String inf = stok1.nextToken();
		    stok1 = new StringTokenizer(inf,"/");
		    String pnum = stok1.nextToken();
		    String prot = stok1.nextToken();
		    if(prot.equals("tcp"))
		    	openTCP.addElement(pnum);
		    if(prot.equals("udp"))
		    	openUDP.addElement(pnum);
		}
		if(line.indexOf("filtered") >= 0)
		{
		    StringTokenizer stok1 = new StringTokenizer(line," ");
		    String inf = stok1.nextToken();
		    stok1 = new StringTokenizer(inf,"/");
		    String pnum = stok1.nextToken();
		    String prot = stok1.nextToken();
		    if(prot.equals("tcp"))
		    	filTCP.addElement(pnum);
		    if(prot.equals("udp"))
		    	filUDP.addElement(pnum);
		}
	   }
	   break;
	}
     } 
  }

  /* Runs a port scan again to check if client has obeyed orders.
   * If not, ask client to filter ports once more.
   */

  public boolean checkScan(String host)
  throws Exception
  {
      Runtime rt = Runtime.getRuntime();
      //if(!ports.equals(""))
      //	ports = "-p " + ports + " ";
      String por = "";
      for(int i=0;i<openTCP.size();i++)
      	if(i==openTCP.size()-1)
      	  por = por + (openTCP.elementAt(i)).toString();
      	else
	  por = por + (openTCP.elementAt(i)).toString() + ",";
      for(int i=0;i<filTCP.size();i++)
      {
        if(i==0)
	  if(!por.equals(""))
	  	por = por + ",";
      	if(i==openTCP.size()-1)
	  por = por + (filTCP.elementAt(i)).toString();
      	else
	  por = por + (filTCP.elementAt(i)).toString() + ",";
      }
      String command = "nmap -sS -p " + por + " " + host;
      openTCP.removeAllElements();
      openUDP.removeAllElements();
      filTCP.removeAllElements();
      filUDP.removeAllElements();

      Process proc = rt.exec(command);
      BufferedReader in = new BufferedReader(new InputStreamReader(proc.getInputStream()));

      String result = "";
      proc.waitFor();
      String input = in.readLine();
      while(input != null) {
        result += input + "\n";
	input = in.readLine();
      }
      in.close();
      StringTokenizer stok = new StringTokenizer(result,"\n");
      while(true)
      {
        String st = stok.nextToken();
        if(st.indexOf("completed") >= 0)
	    break;
	if(st.startsWith("Port"))
        {
	   while(true)
	   {
		String line = stok.nextToken();
		if(line.indexOf('/') < 0)
		    break;
		if(line.indexOf("open") >= 0)
		{
		    StringTokenizer stok1 = new StringTokenizer(line," ");
		    String inf = stok1.nextToken();
		    stok1 = new StringTokenizer(inf,"/");
		    String pnum = stok1.nextToken();
		    String prot = stok1.nextToken();
		    if(prot.equals("tcp"))
		    	openTCP.addElement(pnum);
		    if(prot.equals("udp"))
		    	openUDP.addElement(pnum);
		}
	   }
	   break;
	}
     }
     if(openTCP.size() == 0)
     	return true;
     else
     	return false;
  }

  public String listPorts()
  {
      String res = "";
      for(int i=0;i<openTCP.size();i++)
      	res = res + "T:"+(openTCP.elementAt(i)).toString() + " ";
      for(int i=0;i<filTCP.size();i++)
      	res = res + "T:"+(filTCP.elementAt(i)).toString() + " ";
      for(int i=0;i<openUDP.size();i++)
      	res = res + "U:"+(openUDP.elementAt(i)).toString() + " ";
      for(int i=0;i<filUDP.size();i++)
      	res = res + "U:"+(filUDP.elementAt(i)).toString() + " ";
      return res;
   }

  /*
   * Parse the input file to extract all the scan input info.
   * Format:
   * [TCP]
   * [TCP-ports]
   * [UDP]
   * [UDP-ports]
   * [RPC]
   * May also add the OS detection option at some point of time (-O)
   * May also add the IP protocol detection option (-sO)
   */
  public void parseFile(String filename)
  throws Exception
  {
  	FileReader fr = new FileReader(filename);
	BufferedReader br = new BufferedReader(fr);

	while(true)
	{
		String s1 = br.readLine();
		if(s1 == null)
			break;
		String s2 = s1.trim();
		if(s2.equals("TCP"))
		{
			nmapQuery = nmapQuery + "-sS ";
			s1 = (br.readLine()).trim();
			if(!s1.equals("0"))
				ports = ports+"T:"+s1;
		}
		if(s2.equals("UDP"))
		{
			nmapQuery = nmapQuery + "-sU ";
			s1 = (br.readLine()).trim();
			if(!s1.equals("0"))
				if(ports.equals(""))
					ports = ports+"U:"+s1;
				else
					ports = ports+",U:"+s1;
		}
		if(s2.equals("RPC"))
		{
			// Do something. Don;t know what yet!
		}
	}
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
    return "Performs portscan and instructs client to firewall off certain ports on which vulnerable or prhibited services are running";

  }

}
