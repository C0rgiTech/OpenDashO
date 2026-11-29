package com.preemptive.dasho;

import com.preemptive.dasho.ArgumentAssertions;
import com.preemptive.dasho.AttributeIterator;
import com.preemptive.dasho.ScanRuntimeException;
import com.preemptive.dasho.StringIterator;
import java.util.NoSuchElementException;

public class HttpTokenParser
implements StringIterator {
    public final AttributeIterator tokenizer;
    public String searchIndex;
    public String finished;
    public int quoted;

    public HttpTokenParser(AttributeIterator param1) {
        this.tokenizer = ArgumentAssertions.checkNotNull(param1, "Header iterator");
        this.quoted = this.skipSpaces(-1);
    }

    @Override
    public boolean hasNext() {
        if (this.finished == null) return false;
        return true;
    }

    @Override
    public String nextString() throws NoSuchElementException, ScanRuntimeException {
        if (this.finished == null) {
            throw new NoSuchElementException("Iteration already finished.");
        }
        String v1 = this.finished;
        HttpTokenParser httpTokenParser = this;
        this.quoted = httpTokenParser.skipSpaces(httpTokenParser.quoted);
        return v1;
    }

    @Override
    public final Object next() throws NoSuchElementException, ScanRuntimeException {
        return this.nextString();
    }

    @Override
    public final void remove() throws UnsupportedOperationException {
        throw new UnsupportedOperationException("Removing tokens is not supported.");
    }

    public int skipSpaces(int param1) throws ScanRuntimeException {
        int v3;
        int v2;
        if (param1 >= 0) {
            v2 = this.findTokenEnd(param1);
        } else {
            if (!this.tokenizer.hasNext()) {
                return -1;
            }
            this.searchIndex = this.tokenizer.nextHeader().getValue();
            v2 = 0;
        }
        if ((v3 = this.findTokenStart(v2)) >= 0) {
            int v4 = this.findQuoteEnd(v3);
            HttpTokenParser httpTokenParser = this;
            httpTokenParser.finished = httpTokenParser.extractToken(httpTokenParser.searchIndex, v3, v4);
            return v4;
        }
        this.finished = null;
        return -1;
    }

    public String extractToken(String param1, int param2, int param3) {
        return param1.substring(param2, param3);
    }

   public int findTokenStart(int param1) {
      int v2 = ArgumentAssertions.checkNonNegativeInt(param1, "Search position");
      boolean v3 = false;

      while (!v3 && this.searchIndex != null) {
         int v4 = this.searchIndex.length();

         while (!v3 && v2 < v4) {
            char v5 = this.searchIndex.charAt(v2);
            if (!this.isTokenChar(v5) && !this.isDelimiter(v5)) {
               if (!this.isSeparator(this.searchIndex.charAt(v2))) {
                  throw new ScanRuntimeException("Invalid character before token (pos " + v2 + "): " + this.searchIndex);
               }

               v3 = true;
            } else {
               v2++;
            }
         }

         if (!v3) {
            if (this.tokenizer.hasNext()) {
               this.searchIndex = this.tokenizer.nextHeader().getValue();
               v2 = 0;
            } else {
               this.searchIndex = null;
            }
         }
      }

      return v3 ? v2 : -1;
   }

    public int findTokenEnd(int param1) {
        char v5;
        int v2 = ArgumentAssertions.checkNonNegativeInt(param1, "Search position");
        boolean v3 = false;
        int v4 = this.searchIndex.length();
        while (true) {
            if (!v3 && v2 < v4) {
                v5 = this.searchIndex.charAt(v2);
                if (this.isTokenChar(v5)) {
                    v3 = true;
                    continue;
                }
            } else {
                return v2;
            }
            if (!this.isDelimiter(v5)) break;
            ++v2;
        }
        if (this.isSeparator(v5)) {
            throw new ScanRuntimeException("Tokens without separator (pos " + v2 + "): " + this.searchIndex);
        }
        throw new ScanRuntimeException("Invalid character after token (pos " + v2 + "): " + this.searchIndex);
    }

    public int findQuoteEnd(int param1) {
        int v3;
        ArgumentAssertions.checkNonNegativeInt(param1, "Search position");
        int v2 = this.searchIndex.length();
        for (v3 = param1 + 1; v3 < v2 && this.isSeparator(this.searchIndex.charAt(v3)); ++v3) {
        }
        return v3;
    }

    public boolean isTokenChar(char param1) {
        if (param1 != ',') return false;
        return true;
    }

    public boolean isDelimiter(char param1) {
        if (param1 == '\t') return true;
        if (!Character.isSpaceChar(param1)) return false;
        return true;
    }

    public boolean isSeparator(char param1) {
        if (Character.isLetterOrDigit(param1)) {
            return true;
        }
        if (Character.isISOControl(param1)) {
            return false;
        }
        return !this.isQuoteChar(param1);
    }

    public boolean isQuoteChar(char param1) {
        return " ,;=()<>@:\\\"/[]?{}\t".indexOf(param1) >= 0;
    }
}

