/*
 * Copyright (c) 2001 The Regents of the University of California.
 * All rights reserved.
 *
 * Redistribution and use in source and binary forms, with or without
 * modification, are permitted provided that the following conditions
 * are met:
 *
 * 1. Redistributions of source code must retain the above copyright
 *    notice, this list of conditions and the following disclaimer.
 * 2. Redistributions in binary form must reproduce the above copyright
 *    notice, this list of conditions and the following disclaimer in the
 *    documentation and/or other materials provided with the distribution.
 * 3. All advertising materials mentioning features or use of this software
 *    must display the following acknowledgement:
 *      This product includes software developed by the University of
 *      California, Los Angeles and its contributors.
 * 4. Neither the name of the University nor the names of its contributors
 *    may be used to endorse or promote products derived from this software
 *    without specific prior written permission.
 *
 * THIS SOFTWARE IS PROVIDED BY THE REGENTS AND CONTRIBUTORS ``AS IS'' AND
 * ANY EXPRESS OR IMPLIED WARRANTIES, INCLUDING, BUT NOT LIMITED TO, THE
 * IMPLIED WARRANTIES OF MERCHANTABILITY AND FITNESS FOR A PARTICULAR PURPOSE
 * ARE DISCLAIMED.  IN NO EVENT SHALL THE REGENTS OR CONTRIBUTORS BE LIABLE
 * FOR ANY DIRECT, INDIRECT, INCIDENTAL, SPECIAL, EXEMPLARY, OR CONSEQUENTIAL
 * DAMAGES (INCLUDING, BUT NOT LIMITED TO, PROCUREMENT OF SUBSTITUTE GOODS
 * OR SERVICES; LOSS OF USE, DATA, OR PROFITS; OR BUSINESS INTERRUPTION)
 * HOWEVER CAUSED AND ON ANY THEORY OF LIABILITY, WHETHER IN CONTRACT, STRICT
 * LIABILITY, OR TORT (INCLUDING NEGLIGENCE OR OTHERWISE) ARISING IN ANY WAY
 * OUT OF THE USE OF THIS SOFTWARE, EVEN IF ADVISED OF THE POSSIBILITY OF
 * SUCH DAMAGE.
 */

package qed.iface;

import java.io.*;
import java.util.*;

import java.awt.*;
import javax.swing.*;
import javax.swing.border.*;
import javax.swing.event.*;

import qed.*;
import qed.client.*;
import qed.discovery.*;

public class SwingInterface extends Interface implements EventListener {
    protected BufferedReader in;
    protected PrintStream out;
    protected JFrame mainUI;
    protected JTabbedPane jtabs;
    
  public SwingInterface() {
      this(System.in, System.out);
   }

   public SwingInterface(InputStream in, PrintStream out) {
      this.in = new BufferedReader(new InputStreamReader(in));
      this.out = out;
     
      System.out.println("SwingInterface initialized."); 
  }

   private void setupThread(Thread myThread) {
      myThread.setPriority(Thread.MIN_PRIORITY);
      QEDClient.dc.addDiscoveryListener(this);
      Thread discoveryThread = new Thread(QEDClient.dc);
      discoveryThread.start();
   }

    private void setupMainUI() {
	jtabs = new JTabbedPane(SwingConstants.TOP);
	JPanel jpanel = new JPanel();
	mainUI = new JFrame();
	mainUI.setSize(300,500);
	jpanel.setLayout(new BorderLayout());
	jtabs.setOpaque(true);
	createTab();
	createTab();
	jpanel.add("Center",jtabs);

	mainUI.getContentPane().add(jpanel);
	mainUI.repaint();
	mainUI.setVisible(true);
	
    }

    protected Interface runInterface() {
      setupThread(Thread.currentThread());
      try {
	  while(true) {
	      out.print("QED-Client> ");
	      out.flush();
	      String s = in.readLine();
	      if (s.equals("shutdown")) System.exit(0);
	      
	      else if (s.equals("threads")) {
		  
		  Thread[] tarray = new Thread[100];
		  int numThreads = Thread.enumerate(tarray);
		  
		  for (int i=0; i<numThreads; i++) {
		      out.println(">>>>> " + tarray[i].toString());
		  }
	      }
	 } 
	  
      } catch(Exception e){e.printStackTrace();}		
    return this; 
    }
    public void handleDiscoveryEvent(DiscoveryMessage dm)
        {
                try {
                        Vector allSeenSpheres = dm.get();
                        //
                        // Update local info about what networks are available
                        // currently.
                        //
                        for (int i = 0; i < allSeenSpheres.size(); i++) {
                            out.println("QEDClient available network: " +                                                                                
                                               allSeenSpheres.elementAt(i));
                        }
                        //
                        // Set which networks we are connected to... probably get this
                        // from some local information somewhere
                        //
                        Vector v = new Vector();
                        v.add("panapoly:MYUUIDGOESHERE"); // fake connection
                        dm.set(v);
                }
                catch (Exception e) {
                        e.printStackTrace();
                }
        }


public void createTab() {
    JLabel label = null;
    switch (jtabs.getTabCount()%4) {
      case 0:
        label = new JLabel("Tab #" + jtabs.getTabCount(), 
          null, SwingConstants.CENTER);
        break;
      case 1: 
        label = new JLabel("Tab #" + jtabs.getTabCount(), 
          null, SwingConstants.CENTER);
        break;
      case 2: 
        label = new JLabel("Tab #" + jtabs.getTabCount(), 
          null, SwingConstants.CENTER);
        break;
      case 3: 
        label = new JLabel("Tab #" + jtabs.getTabCount(), 
          null, SwingConstants.CENTER);
        break;
    }
    label.setVerticalTextPosition(SwingConstants.BOTTOM);
    label.setHorizontalTextPosition(SwingConstants.CENTER);
    label.setOpaque(true);
    label.setBackground(Color.white);
    jtabs.addTab("Tab #" + jtabs.getTabCount(), 
      null, label);
    jtabs.setBackgroundAt(jtabs.getTabCount()-1, 
      new Color(245,232,219));
    jtabs.setForegroundAt(jtabs.getTabCount()-1, 
      new Color(7,58,141));
    jtabs.setSelectedIndex(jtabs.getTabCount()-1);
    //setStatus(jtabs.getSelectedIndex());
  }

}
