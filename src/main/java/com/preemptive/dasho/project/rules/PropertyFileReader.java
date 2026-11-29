package com.preemptive.dasho.project.rules;

import com.preemptive.dasho.support.logging.ReportDocumentWriter;
import java.io.BufferedReader;
import java.io.File;
import java.io.FileReader;
import java.io.IOException;
import java.io.Reader;

public class PropertyFileReader {
    private boolean strict;

    public void readFile(File param1, ReportDocumentWriter param2) throws IOException {
        if (param1 == null) {
            throw new IllegalArgumentException("file cannot be null");
        }
        this.readReader(new BufferedReader(new FileReader(param1)), param2);
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     * Unable to fully structure code
     */
   public void readReader(Reader param1, ReportDocumentWriter param2) throws IOException {
      if (param1 == null) {
         throw new IllegalArgumentException("reader cannot be null");
      } else if (param2 == null) {
         throw new IllegalArgumentException("handler cannot be null");
      } else {
         this.strict = false;

         try {
            param2.startDocument();
            int v5 = 0;

            while ((v5 = param1.read()) != -1) {
               switch (v5) {
                  case 43:
                     if (!this.strict) {
                        throw new IOException("Format error");
                     }

                     var var14 = readLine(param1, '+');
                     if (var14 == null) {
                        throw new IOException("Format error");
                     }

                     var var15 = readLine(param1, '+');
                     if (var15 == null) {
                        throw new IOException("Format error");
                     }

                     param2.writeElementWithAttributes(var14, var15, readLine(param1, '+'));
                     break;
                  case 61:
                     if (!this.strict) {
                        throw new IOException("Format error");
                     }

                     var var13 = readLine(param1, '=');
                     if (var13 == null) {
                        throw new IOException("Format error");
                     }

                     var v4 = readLine(param1, '=');
                     if (v4 == null) {
                        throw new IOException("Format error");
                     }

                     param2.writeElementWithValue(var13, v4, readLine(param1, '='));
                     break;
                  case 124:
                     var v3 = readLine(param1, '|');
                     if (v3 == null) {
                        throw new IOException("Format error");
                     }

                     var v6 = readLine(param1, '|');
                     if (v6 != null && v6.equals("null")) {
                        v6 = null;
                     }

                     this.handleProperty(param2, v3, v6);
                     break;
                  default:
                     if (!Character.isWhitespace((char)v5)) {
                        throw new IOException("Format error");
                     }
               }
            }

            this.finish(param2);
            param2.closeDocument();
         } finally {
            try {
               param1.close();
            } catch (IOException var11) {
            }
         }
      }
   }

    private final void handleProperty(ReportDocumentWriter param1, String param2, String param3) throws IOException {
        this.finish(param1);
        param1.writeClassMapping(param2, param3);
        this.strict = true;
    }

    private final void finish(ReportDocumentWriter param1) throws IOException {
        if (this.strict) {
            param1.endElement();
            this.strict = false;
        }
    }

    private static String readLine(Reader param0, char param1) throws IOException {
        StringBuilder v2 = new StringBuilder();
        int v3 = 0;
        while ((v3 = param0.read()) != param1) {
            v2.append((char)v3);
        }
        if (v2.length() == 0) {
            return null;
        }
        String string = v2.toString();
        return string;
    }
}
