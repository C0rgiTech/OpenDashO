package com.preemptive.dasho;

import com.preemptive.dasho.ArgumentAssertions;
import com.preemptive.dasho.AttributeValue;
import com.preemptive.dasho.BasicHeader2;
import com.preemptive.dasho.BasicStatusLine;
import com.preemptive.dasho.BoundsCounter;
import com.preemptive.dasho.CharsetWhitespaceUtil;
import com.preemptive.dasho.GrowableCharBuffer;
import com.preemptive.dasho.HttpProtocolVersion;
import com.preemptive.dasho.HttpRequestLine;
import com.preemptive.dasho.ProtocolVersion;
import com.preemptive.dasho.ScanRuntimeException;
import com.preemptive.dasho.TextFragmentParser;

public class HttpVersionParser
implements TextFragmentParser {
    @Deprecated
    public static final HttpVersionParser INSTANCE_DEPRECATED = new HttpVersionParser();
    public static final HttpVersionParser INSTANCE = new HttpVersionParser();
    public final ProtocolVersion version;

    public HttpVersionParser(ProtocolVersion param1) {
        this.version = param1 != null ? param1 : HttpProtocolVersion.HTTP_1_1;
    }

    public HttpVersionParser() {
        this(null);
    }

   public ProtocolVersion parseVersion(GrowableCharBuffer param1, BoundsCounter param2) throws ScanRuntimeException {
      ArgumentAssertions.checkNotNull(param1, "Char array buffer");
      ArgumentAssertions.checkNotNull(param2, "Parser cursor");
      var v3 = this.version.getProtocolName();
      int v4 = v3.length();
      int v5 = param2.getLowerBound();
      int v6 = param2.getUpperBound();
      this.skipVersion(param1, param2);
      int v7 = param2.getLowerBound();
      if (v7 + v4 + 4 > v6) {
         throw new ScanRuntimeException("Not a valid protocol version: " + param1.substring(v5, v6));
      } else {
         boolean v8 = true;

         for (int v9 = 0; v8 && v9 < v4; v9++) {
            v8 = param1.charAt(v7 + v9) == v3.charAt(v9);
         }

         if (v8) {
            v8 = param1.charAt(v7 + v4) == '/';
         }

         if (!v8) {
            throw new ScanRuntimeException("Not a valid protocol version: " + param1.substring(v5, v6));
         } else {
            v7 += v4 + 1;
            int var17 = param1.indexOf(46, v7, v6);
            if (var17 == -1) {
               throw new ScanRuntimeException("Invalid protocol version number: " + param1.substring(v5, v6));
            } else {
               int v10;
               try {
                  v10 = Integer.parseInt(param1.subSequence(v7, var17));
               } catch (NumberFormatException var14) {
                  throw new ScanRuntimeException("Invalid protocol major version number: " + param1.substring(v5, v6));
               }

               v7 = var17 + 1;
               int v11 = param1.indexOf(32, v7, v6);
               if (v11 == -1) {
                  v11 = v6;
               }

               int v12;
               try {
                  v12 = Integer.parseInt(param1.subSequence(v7, v11));
               } catch (NumberFormatException var13) {
                  throw new ScanRuntimeException("Invalid protocol minor version number: " + param1.substring(v5, v6));
               }

               param2.setCurrent(v11);
               return this.createVersion(v10, v12);
            }
         }
      }
   }

    public ProtocolVersion createVersion(int param1, int param2) {
        return this.version.createVersion(param1, param2);
    }

    @Override
    public boolean isVersionPresent(GrowableCharBuffer param1, BoundsCounter param2) {
        int v3 = param2 == null ? -1 : param2.getLowerBound();
        ArgumentAssertions.checkNotNull(param1, "Char array buffer");
        ArgumentAssertions.checkNotNull(param2, "Parser cursor");
        String v4 = this.version.getProtocolName();
        int v5 = v4.length();
        if (param1.length() < v5 + 4) {
            return false;
        }
        if (v3 < 0) {
            v3 = param1.length() - 4 - v5;
        } else if (v3 == 0) {
            for (v3 = param2.getLowerBound(); v3 < param1.length() && CharsetWhitespaceUtil.isWhitespace(param1.charAt(v3)); ++v3) {
            }
        }
        if (v3 + v5 + 4 > param1.length()) {
            return false;
        }
        boolean v6 = true;
        int v7 = 0;
        while (v6 && v7 < v5) {
            if (param1.charAt(v3 + v7) != v4.charAt(v7)) {
                v6 = false;
            }
            ++v7;
        }
        if (!v6) return false;
        if (param1.charAt(v3 + v5) != '/') return false;
        return true;
    }

    @Override
    public HttpRequestLine parseRequestLine(GrowableCharBuffer param1, BoundsCounter param2) throws ScanRuntimeException {
        ArgumentAssertions.checkNotNull(param1, "Char array buffer");
        ArgumentAssertions.checkNotNull(param2, "Parser cursor");
        int v3 = param2.getLowerBound();
        int v4 = param2.getUpperBound();
        try {
            int v922 = 0;
            int v10;
            ProtocolVersion v5 = this.parseVersion(param1, param2);
            this.skipVersion(param1, param2);
            int v6 = param2.getLowerBound();
            int v7 = param1.indexOf(32, v6, v4);
            if (v7 < 0) {
                v7 = v4;
            }
            String v8 = param1.subSequence(v6, v7);
            while (v922 < v8.length()) {
                if (!Character.isDigit(v8.charAt(v922))) {
                    throw new ScanRuntimeException("Status line contains invalid status code: " + param1.substring(v3, v4));
                }
                ++v922;
            }
            try {
                v10 = Integer.parseInt(v8);
            }
            catch (NumberFormatException v9) {
                throw new ScanRuntimeException("Status line contains invalid status code: " + param1.substring(v3, v4));
            }
            v6 = v7;
            if (v6 >= v4) {
                return this.createRequestLine(v5, v10, "");
            }
            String v11 = param1.subSequence(v6, v4).toString();
            return this.createRequestLine(v5, v10, v11);
        }
        catch (IndexOutOfBoundsException indexOutOfBoundsException) {
            throw new ScanRuntimeException("Invalid status line: " + param1.substring(v3, v4));
        }
    }

    public HttpRequestLine createRequestLine(ProtocolVersion param1, int param2, String param3) {
        return new BasicStatusLine(param1, param2, param3);
    }

    @Override
    public AttributeValue getVersionCharSequence(GrowableCharBuffer param1) throws ScanRuntimeException {
        return new BasicHeader2(param1);
    }

    public void skipVersion(GrowableCharBuffer param1, BoundsCounter param2) {
        int v3;
        int v4 = param2.getUpperBound();
        for (v3 = param2.getLowerBound(); v3 < v4 && CharsetWhitespaceUtil.isWhitespace(param1.charAt(v3)); ++v3) {
        }
        param2.setCurrent(v3);
    }
}

