package qed.sphere;

import java.io.*;
import java.util.*;

public class SphereState extends HashMap {
    
    public SphereState() {
	super();
    }
    
    public boolean isJoining() {
	Boolean b =  (Boolean) ((Value) get("JOINING")).val();
	return b.booleanValue();
	
    }
    
}


class Value {
    String s;
    Boolean b;
    
    public Value(String v) {
	s = v;
    }
    
    public Value (Boolean v) {
	b = v;
    }
    
    public Object val() {
	if(s == null) return b;
	else return s;
    }
    
    public boolean equals(Object o) { 
	if(b == null) return s.equals(o);
	else return b.equals(o);
    }
}	

	

