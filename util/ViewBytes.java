package qed.util;

public class ViewBytes {
    public ViewBytes() {};

    public static String viewBytes(byte buff[],int bytesperline) {
	StringBuffer output = new StringBuffer();
	StringBuffer hex = null;
	StringBuffer ascii = null;
	int k = 0;
	int b = 0;
	int lines = (buff.length/bytesperline);
	System.out.println(buff.length + " bytes ");
	System.out.println(lines + " full lines");
	for(int i=0;i<lines;i++) {
	    hex = new StringBuffer();
	    ascii = new StringBuffer();
	    for(int j=0;j<bytesperline;j++) {
		k++;
		b = buff[i*bytesperline+j] & 0xFF;
		if(b<16) hex.append("0");
                hex.append(Integer.toHexString(b) + " ");
	    }
		
	output.append(hex);
	//output.append("     " + new String(buff,i*bytesperline,bytesperline));
	output.append("\n");
 	
}
	if(k<buff.length) {
	    hex = new StringBuffer();
	    ascii = new StringBuffer();
	    for(int j=k;j<buff.length;j++) {
		b = buff[j] & 0xFF;
		hex.append(Integer.toHexString(b) + " ");
	    }
	}
	output.append(hex);
	output.append("\n");
	// output.append("     " + new String(buff,k,buff.length-k));
	return new String(output);
    }
}
    
    
    
