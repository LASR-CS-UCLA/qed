import java.io.InputStream;
import java.io.IOException;

/**
 * This calls extends InputStream to provide a readLine() method.
 */

public class EDInputStream extends InputStream {

  /**
   * Reads the next byte of data from the input stream. The value byte
   * is returned as an int in the range 0 to 255. If no byte is
   * available because the end of the stream has been reached, the
   * value -1 is returned. This method blocks until input data is
   * available, the end of the stream is detected, or an exception is
   * thrown.
   *
   * @returns The byte read from the InputStream, or -1 if the end of
   * stream is reached.
   * @throws IOException if an I/O error occures
   */
  public int read() throws IOException {
    byte[] b = new byte[1];
    if (read(b) == -1) {
      return -1;
    }
    return b[0];
  }

  /**
   * Read a line of text. A line is considered to be terminated by any
   * one of a line feed ('\n'), a carriage return ('\r'), or a
   * carriage return followed immediately by a linefeed.
   *
   * @returns A String containing the contents of the line, not
   * including any line-termination characters, or null if the end of
   * the stream has been reached
   * @throws IOException if an I/O error occurs
   */
  public String readLine() throws IOException {
    char[] result = new char[200];
    byte[] b = new byte[1];
    int i = 0;
    while (read(b) > 0) {
      if ((char) b[0] == '\n') {
	break;
      }
      result[i] = (char) b[0];
      i++;
    }
    return new String(result);
  }

  /**
   * 
   */
  //  public void readFully(byte[] b) {
  //
  //}

}
