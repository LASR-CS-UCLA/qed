package qed.exam;
/**
 * Constants for the ED Framework and ED Modules
 *
 */
public final class EDConsts {

  // These should all be caps... but... whatever


  //
  // Directories and configuration constants
  //

  public static final String hashAlgorithm = "MD5";
  // other hash algorithms are MD2, MD5, SHA-1 ... see the following link
  // http://java.sun.com/j2se/1.4.1/docs/guide/security/CryptoSpec.html#AppA

  // Target
  public static final String cacheDir = "cache/";

  // Examiner
  public static final int EDTARGETPORT = 15001;
  public static final String CONFNAME = "exam.conf";
  public static final String modDir = "modules/";



  // PackageModule
  public static final String tmpRpmDir = "rpms/";


  
  //
  // FrameWork Comm Constants
  //


  // command constants
  public static final String cSCAN = "SCAN";
  public static final String cVRFY = "VRFY";
  public static final String cSEND = "SEND";
  public static final String cLOAD = "LOAD";
  public static final String cQUIT = "QUIT";
  
  // module return constants
  public static final String mContinue = "CONT";
  public static final String mExecute = "EXEC";
  public static final String mError = "MERR";
  
  // response constants
  public static final String rPlatform = "100"; // platform
  public static final String rSendYes = "200"; // yes send
  public static final String rSendNo = "201"; // no send
  public static final String rReceiveOK = "300"; // recieve ok
  public static final String rReceiveFailed = "301"; // recieve failed
  public static final String rModuleAccept = "400"; // accept module
  public static final String rModuleDeny = "401"; // deny module
  public static final String rErrorVerify = "900"; // error during verify parse
  public static final String rErrorSend1 = "901"; // error during send parse 1
  public static final String rErrorSend2 = "902"; // error during send parse 2
  public static final String rErrorLoad = "903"; // error during load parse
  public static final String rErrorUnknown = "904"; // error .. unknown command
  

  //
  // Module Comm Constants
  //

  // Package Examiner
  public static final String modID = "PKGC"; // package compare
  public static final String sendingAll = "SNDA";
  public static final String sendingNames = "SNDN";
  // Package Target 
  public static final String gotNamesOK = "GOTN";
  public static final String gotAllOK = "GOTA";
  public static final String targetUptoDate = "UP2D";
  public static final String targetOutofDate = "OUTD";

  // RpmUpdater 
  public static final String sendingFile = "FILE";
  public static final String updatedOK = "UPOK";
  public static final String doneSending = "DONE";



}
