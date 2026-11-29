package com.preemptive.dasho.support.http;

import com.preemptive.dasho.app.ArgumentAssertions;
import com.preemptive.dasho.support.logging.ProgressEventListener;
import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.io.InputStream;

public class Wire {
    private final ProgressEventListener log;
    private final String prefix;

    public Wire(ProgressEventListener param1, String param2) {
        this.log = param1;
        this.prefix = param2;
    }

   private final void dumpStream(String param1, InputStream param2) throws IOException {
      var v3 = new StringBuilder();

      int v4;
      while ((v4 = param2.read()) != -1) {
         if (v4 == 13) {
            v3.append("[\\r]");
         } else if (v4 == 10) {
            v3.append("[\\n]\"");
            v3.insert(0, "\"");
            v3.insert(0, param1);
            this.log.processData(this.prefix + " " + v3.toString());
            v3.setLength(0);
         } else if (v4 >= 32 && v4 <= 127) {
            v3.append((char)v4);
         } else {
            v3.append("[0x");
            v3.append(Integer.toHexString(v4));
            v3.append("]");
         }
      }

      if (v3.length() > 0) {
         v3.append('"');
         v3.insert(0, '"');
         v3.insert(0, param1);
         this.log.processData(this.prefix + " " + v3.toString());
      }
   }

    public boolean isEnabled() {
        return this.log.isProcessRunning();
    }

    public void output(byte[] param1, int param2, int param3) throws IOException {
        ArgumentAssertions.checkNotNull(param1, "Output");
        this.dumpStream(">> ", new ByteArrayInputStream(param1, param2, param3));
    }

    public void input(byte[] param1, int param2, int param3) throws IOException {
        ArgumentAssertions.checkNotNull(param1, "Input");
        this.dumpStream("<< ", new ByteArrayInputStream(param1, param2, param3));
    }

    public void outputBytes(byte[] param1) throws IOException {
        ArgumentAssertions.checkNotNull(param1, "Output");
        this.dumpStream(">> ", new ByteArrayInputStream(param1));
    }

    public void inputBytes(byte[] param1) throws IOException {
        ArgumentAssertions.checkNotNull(param1, "Input");
        this.dumpStream("<< ", new ByteArrayInputStream(param1));
    }

    public void outputByte(int param1) throws IOException {
        this.outputBytes(new byte[]{(byte)param1});
    }

    public void inputByte(int param1) throws IOException {
        this.inputBytes(new byte[]{(byte)param1});
    }

    public void outputString(String param1) throws IOException {
        ArgumentAssertions.checkNotNull(param1, "Output");
        this.outputBytes(param1.getBytes());
    }

    public void inputString(String param1) throws IOException {
        ArgumentAssertions.checkNotNull(param1, "Input");
        this.inputBytes(param1.getBytes());
    }
}
