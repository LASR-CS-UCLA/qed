package qed.heartbeat;

import java.security.*;
import java.security.interfaces.*;
import java.security.spec.*;
import java.math.BigInteger;
import java.io.*;

public class HeartBeatMessageNotary {
    Signature sig;

    PrivateKey privateKey;
    PublicKey publicKey;

    public HeartBeatMessageNotary() {
	init();
    }

    public HeartBeatMessageNotary(PrivateKey key) {
	privateKey = key;
	init();
    }

    public HeartBeatMessageNotary(PublicKey key) {
	publicKey = key;
	init();
    }

    private void init() {
	try {
	    sig = Signature.getInstance("SHA1withRSA");
	}
	catch(NoSuchAlgorithmException e) {
	    e.printStackTrace();
	    System.exit(-1);
	}
    }

    public HeartBeatMessage sign(HeartBeatMessage message) {
	try {
	    sig.initSign(privateKey);
	    sig.update(message.toBytes());
	    
	    message.setSignature(sig.sign());
	}
	catch(GeneralSecurityException e) {
	    e.printStackTrace();
	    System.exit(-1);
	}
	
	return message;
    }

    public boolean verify(HeartBeatMessage message) {
	try {
	    sig.initVerify(publicKey);
	    sig.update(message.toBytesZeroSignature());
	    
	    return sig.verify(message.getSignature());
	}
	catch(GeneralSecurityException e) {
	    e.printStackTrace();
	    System.exit(-1);
	    return false; //we'll never reach this
	}
    }


    public void loadPublicKey(String namePrefix) {
	File publicKeyFile = new File(namePrefix + "_public");
	File modulusFile = new File(namePrefix + "_modulus");

	FileInputStream publicKeyStream = null; 
	FileInputStream modulusStream = null;

	try {
	    publicKeyStream = new FileInputStream(publicKeyFile);
	    modulusStream = new FileInputStream(modulusFile);
	}
	catch(FileNotFoundException e) {
	    e.printStackTrace();
	    System.exit(-1);
	}

	int publicKeyLength = (int) publicKeyFile.length();
	int modulusLength = (int) modulusFile.length();

	byte[] publicKeyBytes = new byte[publicKeyLength];
	byte[] modulusBytes = new byte[modulusLength];

	try {
	    if(publicKeyStream.read(publicKeyBytes) != publicKeyLength) {
		System.err.println("Failed to fully read public key!");
		throw new IOException();
	    }
	    if(modulusStream.read(modulusBytes) != modulusLength) {
		System.err.println("Failed to fully read modulus!");
		throw new IOException();
	    }
	}
	catch(IOException e) {
	    e.printStackTrace();
	    System.exit(-1);
	}

	BigInteger publicExp = new BigInteger(new String(publicKeyBytes));
	BigInteger modulus = new BigInteger(new String(modulusBytes));
	
	RSAPublicKeySpec publicKeySpec;

	publicKeySpec = new RSAPublicKeySpec(modulus, publicExp);

	try {
	    publicKey = 
		KeyFactory.getInstance("RSA").generatePublic(publicKeySpec);
	}
	catch(GeneralSecurityException e) {
	    e.printStackTrace();
	    System.exit(-1);
	}
    }
}
