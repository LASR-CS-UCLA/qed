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

    String res = runPortScan(host);
    System.out.println(res);
    writeOut(EDConsts.mContinue + " " + res);
   }
   catch(Exception e){}
    return EDConsts.mContinue;
  }

  public String runPortScan(String host)
  throws Exception
  {
      Runtime rt = Runtime.getRuntime();
      if(!ports.equals(""))
      	ports = "-p " + ports + " ";
      String command = nmapQuery + ports + host;

      System.out.println(command);
      Process proc = rt.exec(command);
      BufferedReader in = new BufferedReader(new InputStreamReader(proc.getInputStream()));
	    
      String returnResult =  "";
      proc.waitFor();
      String input = in.readLine();
      while(input != null) {
	returnResult += input + " ";
	input = in.readLine();
      }
      in.close();
      return returnResult;
  }

  /*
   * Parse the input file to extract all the scan input info.
   * Format:
   * [TCP]
   * [TCP-ports]
   * [UDP]
   * [UDP-ports]
   * [RPC]
   * [FTP
   * FTP-info]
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
			nmapQuery = nmapQuery + "-sT ";
			s1 = (br.readLine()).trim();
			if(!s1.equals("0"))
				ports = ports+"T:"+s1;
		}
		if(s2.equals("UDP"))
		{
			nmapQuery = nmapQuery + "-sU ";
			s1 = (br.readLine()).trim();
			if(!s1.equals("0"))
				ports = ports+"U:"+s1;
		}
		if(s2.equals("RPC"))
		{
			// Do something. Don;t know what yet!
		}
		if(s2.equals("FTP"))
		{
			// Do something. Don;t know what yet!
		}
	}
  }

  /*public Vector[] openPorts()
  {
  }

  public Vector[] filteredPorts()
  {
  }

  public Vector[] unfliteredPorts()
  {
  }

  public Vector[] rpcPorts()
  {
  }

  public boolean ftpRelay()
  {
  }*/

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
    return "This will list all the active ports on which the client is listening";

  }


  public static void main(String args[]) {
    EDModule te = new NmapScanExaminer();
    String arg;
    
    if (args.length > 0)
      arg = args[0];
    else
      arg = "";
    System.out.println(te.start(new EDInputStream(System.in), System.out, arg));
  }

}
