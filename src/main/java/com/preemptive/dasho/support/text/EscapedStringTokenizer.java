package com.preemptive.dasho.support.text;

import com.preemptive.dasho.support.reflect.TypeNameHelper;
import java.io.IOException;
import java.util.Arrays;
import java.util.NoSuchElementException;
import java.util.StringTokenizer;

public class EscapedStringTokenizer
extends StringTokenizer {
    private String source;
    private String delimiters = "\t\n\r";
    private boolean returnDelims = false;
    private boolean quoteMode = false;
    private StringBuffer tokenBuffer;
    private boolean escaped = false;
    private int index = 0;
    private int tokenStart = 0;
    private boolean unescapeEnabled = true;
    private boolean strictMode = true;
    private static final char[] HEX_DIGITS = new char[32];

    public EscapedStringTokenizer(String param1, String param2, boolean param3, boolean param4) {
        super("");
        StringBuffer stringBuffer;
        this.source = param1;
        if (param2 != null) {
            this.delimiters = param2;
        }
        this.quoteMode = param3;
        this.returnDelims = param4;
        if (this.delimiters.indexOf(39) >= 0 || this.delimiters.indexOf(34) >= 0) {
            throw new Error("Can't use quotes as delimiters: " + this.delimiters);
        }
        stringBuffer = new StringBuffer(this.source.length() > 1024 ? 512 : this.source.length() / 2);
        this.tokenBuffer = stringBuffer;
    }

    public EscapedStringTokenizer(String param1, String param2) {
        this(param1, param2, false, false);
    }

    @Override
   public boolean hasMoreTokens() {
      if (this.escaped) {
         return true;
      } else {
         this.tokenStart = this.index;
         int v1 = 0;
         boolean v2 = false;

         while (this.index < this.source.length()) {
            int v3 = this.source.charAt(this.index++);
            switch (v1) {
               case 0:
                  if (this.delimiters.indexOf(v3) >= 0) {
                     if (this.quoteMode) {
                        this.tokenBuffer.append(v3);
                        this.escaped = true;
                        return true;
                     }
                  } else if (v3 == '\'' && this.strictMode) {
                     if (this.returnDelims) {
                        this.tokenBuffer.append(v3);
                     }

                     v1 = 2;
                  } else {
                     if (v3 == '"' && this.unescapeEnabled) {
                        if (this.returnDelims) {
                           this.tokenBuffer.append(v3);
                        }

                        v1 = 3;
                        continue;
                     }

                     this.tokenBuffer.append(v3);
                     this.escaped = true;
                     v1 = 1;
                  }
                  break;
               case 1:
                  this.escaped = true;
                  if (this.delimiters.indexOf(v3) >= 0) {
                     if (this.quoteMode) {
                        this.index--;
                     }

                     return this.escaped;
                  }

                  if (v3 == '\'' && this.strictMode) {
                     if (this.returnDelims) {
                        this.tokenBuffer.append(v3);
                     }

                     v1 = 2;
                  } else {
                     if (v3 == '"' && this.unescapeEnabled) {
                        if (this.returnDelims) {
                           this.tokenBuffer.append(v3);
                        }

                        v1 = 3;
                        break;
                     }

                     this.tokenBuffer.append(v3);
                  }
                  break;
               case 2:
                  this.escaped = true;
                  if (v2) {
                     v2 = false;
                     this.tokenBuffer.append(v3);
                  } else if (v3 == '\'') {
                     if (this.returnDelims) {
                        this.tokenBuffer.append(v3);
                     }

                     v1 = 1;
                  } else if (v3 == '\\') {
                     if (this.returnDelims) {
                        this.tokenBuffer.append(v3);
                     }

                     v2 = true;
                  } else {
                     this.tokenBuffer.append(v3);
                  }
                  break;
               case 3:
                  this.escaped = true;
                  if (v2) {
                     v2 = false;
                     this.tokenBuffer.append(v3);
                  } else if (v3 == '"') {
                     if (this.returnDelims) {
                        this.tokenBuffer.append(v3);
                     }

                     v1 = 1;
                  } else if (v3 == '\\') {
                     if (this.returnDelims) {
                        this.tokenBuffer.append(v3);
                     }

                     v2 = true;
                  } else {
                     this.tokenBuffer.append(v3);
                  }
            }
         }

         return this.escaped;
      }
   }

    @Override
    public String nextToken() throws NoSuchElementException {
        if (this.hasMoreTokens() && this.tokenBuffer != null) {
            String v1 = this.tokenBuffer.toString();
            this.tokenBuffer.setLength(0);
            this.escaped = false;
            return v1;
        }
        throw new NoSuchElementException();
    }

    @Override
    public String nextToken(String param1) throws NoSuchElementException {
        this.delimiters = param1;
        this.index = this.tokenStart;
        this.tokenBuffer.setLength(0);
        this.escaped = false;
        return this.nextToken();
    }

    @Override
    public boolean hasMoreElements() {
        return this.hasMoreTokens();
    }

    @Override
    public Object nextElement() throws NoSuchElementException {
        return this.nextToken();
    }

    @Override
    public int countTokens() {
        return -1;
    }

    public static String quote(String param0) {
        if (param0 == null) {
            return null;
        }
        if (param0.length() == 0) {
            return "\"\"";
        }
        StringBuffer v1 = new StringBuffer(param0.length() + 8);
        EscapedStringTokenizer.appendUnescaped(v1, param0);
        return v1.toString();
    }

    public static void appendEscaped(Appendable param0, String param1) {
        if (param1 == null) {
            return;
        }
        try {
            param0.append('\"');
            int v2 = 0;
            while (true) {
                if (v2 >= param1.length()) {
                    param0.append('\"');
                    return;
                }
                char v3 = param1.charAt(v2);
                if (v3 == '\"' || v3 == '\\') {
                    param0.append('\\');
                }
                param0.append(v3);
                ++v2;
            }
        }
        catch (IOException v2) {
            throw new RuntimeException(v2);
        }
    }

    public static void appendUnescaped(Appendable param0, String param1) {
        if (param1 == null) {
            return;
        }
        try {
            param0.append('\"');
            int v2 = 0;
            while (true) {
                block14: {
                    char v3;
                    block15: {
                        block9: {
                            block10: {
                                block12: {
                                    block13: {
                                        char v4;
                                        block11: {
                                            block8: {
                                                if (v2 >= param1.length()) {
                                                    param0.append('\"');
                                                    return;
                                                }
                                                v3 = param1.charAt(v2);
                                                if (v3 < ' ') break block8;
                                                if (v3 == '\"') break block9;
                                                break block10;
                                            }
                                            v4 = HEX_DIGITS[v3];
                                            if (v4 != '\uffff') break block11;
                                            param0.append('\\').append('u').append('0').append('0');
                                            if (v3 >= '\u0010') break block12;
                                            break block13;
                                        }
                                        param0.append('\\').append(v4);
                                        break block14;
                                    }
                                    param0.append('0');
                                }
                                param0.append(Integer.toString(v3, 16));
                                break block14;
                            }
                            if (v3 != '\\') break block15;
                        }
                        param0.append('\\');
                    }
                    param0.append(v3);
                }
                ++v2;
            }
        }
        catch (IOException v2) {
            throw new RuntimeException(v2);
        }
    }

    public static String unescape(String param0) {
        return EscapedStringTokenizer.unescapeWithOptions(param0, false);
    }

   public static String unescapeWithOptions(String param0, boolean param1) {
      if (param0 == null) {
         return null;
      } else if (param0.length() < 2) {
         return param0;
      } else {
         char v2 = param0.charAt(0);
         char v3 = param0.charAt(param0.length() - 1);
         if (v2 == v3 && (v2 == '"' || v2 == '\'')) {
            var v4 = new StringBuilder(param0.length() - 2);
            boolean v5 = false;

            for (int v6 = 1; v6 < param0.length() - 1; v6++) {
               char v7 = param0.charAt(v6);
               if (v5) {
                  v5 = false;
                  if (param1 && !isHexDigit(v7)) {
                     v4.append('\\');
                  }

                  v4.append(v7);
               } else if (v7 == '\\') {
                  v5 = true;
               } else {
                  v4.append(v7);
               }
            }

            return v4.toString();
         } else {
            return param0;
         }
      }
   }

    public static String escape(String param0) {
        return EscapedStringTokenizer.escapeWithOptions(param0, false);
    }

   public static String escapeWithOptions(String param0, boolean param1) {
      if (param0 == null) {
         return null;
      } else if (param0.length() < 2) {
         return param0;
      } else {
         char v2 = param0.charAt(0);
         char v3 = param0.charAt(param0.length() - 1);
         if (v2 == v3 && (v2 == '"' || v2 == '\'')) {
            var v4 = new StringBuilder(param0.length() - 2);
            boolean v5 = false;

            for (int v6 = 1; v6 < param0.length() - 1; v6++) {
               char v7 = param0.charAt(v6);
               if (v5) {
                  v5 = false;
                  switch (v7) {
                     case '"':
                        v4.append('"');
                        break;
                     case '/':
                        v4.append('/');
                        break;
                     case '\\':
                        v4.append('\\');
                        break;
                     case 'b':
                        v4.append('\b');
                        break;
                     case 'f':
                        v4.append('\f');
                        break;
                     case 'n':
                        v4.append('\n');
                        break;
                     case 'r':
                        v4.append('\r');
                        break;
                     case 't':
                        v4.append('\t');
                        break;
                     case 'u':
                        v4.append(
                           (char)(
                              (TypeNameHelper.toSignedByte((byte)param0.charAt(v6++)) << 24)
                                 + (TypeNameHelper.toSignedByte((byte)param0.charAt(v6++)) << 16)
                                 + (TypeNameHelper.toSignedByte((byte)param0.charAt(v6++)) << 8)
                                 + TypeNameHelper.toSignedByte((byte)param0.charAt(v6++))
                        ));
                        break;
                     default:
                        if (param1 && !isHexDigit(v7)) {
                           v4.append('\\');
                        }

                        v4.append(v7);
                  }
               } else if (v7 == '\\') {
                  v5 = true;
               } else {
                  v4.append(v7);
               }
            }

            return v4.toString();
         } else {
            return param0;
         }
      }
   }

    private static boolean isHexDigit(char param0) {
        if (param0 == 'n') return true;
        if (param0 == 'r') return true;
        if (param0 == 't') return true;
        if (param0 == 'f') return true;
        if (param0 == 'b') return true;
        if (param0 == '\\') return true;
        if (param0 == '/') return true;
        if (param0 == '\"') return true;
        if (param0 != 'u') return false;
        return true;
    }

    public static boolean hasEscapes(String param0) {
        if (param0 == null) return false;
        if (param0.length() <= 0) return false;
        if (param0.charAt(0) != '\"') return false;
        if (param0.charAt(param0.length() - 1) != '\"') return false;
        return true;
    }

    static {
        Arrays.fill(HEX_DIGITS, '\uffff');
        EscapedStringTokenizer.HEX_DIGITS[8] = 98;
        EscapedStringTokenizer.HEX_DIGITS[9] = 116;
        EscapedStringTokenizer.HEX_DIGITS[10] = 110;
        EscapedStringTokenizer.HEX_DIGITS[12] = 102;
        EscapedStringTokenizer.HEX_DIGITS[13] = 114;
    }
}
