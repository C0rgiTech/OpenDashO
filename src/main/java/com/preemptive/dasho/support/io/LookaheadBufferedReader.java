package com.preemptive.dasho.support.io;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.Reader;

public class LookaheadBufferedReader
extends BufferedReader {
    private StringBuilder lineBuffer = new StringBuilder();
    private int lookahead = -2;

    public LookaheadBufferedReader(Reader param1) {
        super(param1);
    }

    @Override
    public int read() throws IOException {
        if (this.lookahead == -2) {
            return super.read();
        }
        int v1 = this.lookahead;
        this.lookahead = -2;
        return v1;
    }

    private final void unread(int param1) throws IOException {
        if (this.lookahead != -2) {
            throw new IOException("Attempt to unread a second character, only one character look-ahead supported");
        }
        this.lookahead = param1;
    }

    @Override
   public String readLine() throws IOException {
      this.lineBuffer.setLength(0);

      int v1;
      while ((v1 = this.read()) != -1) {
         int v2 = (char)v1;
         this.lineBuffer.append(v2);
         if (v2 == '\r') {
            int v3 = this.read();
            int v4 = (char)v3;
            if (v4 == '\n') {
               this.lineBuffer.append(v4);
            } else {
               this.unread(v3);
            }
            break;
         }

         if (v2 == '\n') {
            break;
         }
      }

      return this.lineBuffer.length() == 0 ? null : this.lineBuffer.toString();
   }
}
