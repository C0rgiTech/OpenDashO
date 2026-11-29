package com.preemptive.dasho.support.text;

import com.preemptive.dasho.support.collections.CharArrayTrieMap;
import com.preemptive.dasho.support.collections.HeaderMap;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;

public class StringCache {
    private static final HeaderMap<String> CACHE = new CharArrayTrieMap<String>(256);
    @Deprecated
    public static final String LINE_SEPARATOR = System.lineSeparator();
    public static final char[] CHAR_MAP;

    public static String intern(String param0) {
        String string;
        String v1 = CACHE.getFirst(param0);
        if (v1 == null) {
            string = param0;
            return string;
        }
        string = v1;
        return string;
    }

    public static String internSubstring(String param0, int param1, int param2) {
        String v3 = CACHE.getSubstring(param0, param1, param2);
        return v3 == null ? param0.substring(param1, param1 + param2) : v3;
    }

    public static String toLowerCase(String param0) {
        String string;
        int v2;
        char[] v1;
        block4: {
            char v4;
            char v3;
            if (param0 == null) {
                return null;
            }
            v1 = null;
            v2 = param0.length();
            do {
                int n = v2;
                v2 += -1;
                if (n <= 0) break block4;
            } while ((v3 = param0.charAt(v2)) > '\u007f' || v3 == (v4 = CHAR_MAP[v3]));
            v1 = param0.toCharArray();
            v1[v2] = v4;
        }
        while (true) {
            int n = v2;
            v2 += -1;
            if (n <= 0) break;
            if (v1[v2] > 127) continue;
            v1[v2] = CHAR_MAP[v1[v2]];
        }
        if (v1 != null) {
            string = new String(v1);
            return string;
        }
        string = param0;
        return string;
    }

    public static String toUpperCase(String param0) {
        if (param0 == null) {
            return null;
        }
        char[] v1 = param0.toCharArray();
        int v2 = v1.length;
        int v3 = 0;
        boolean bl = true;
        while (true) {
            if (!bl || (bl = false) || !true) {
                ++v3;
            }
            if (v3 >= v2) {
                return String.valueOf(v1);
            }
            char v4 = v1[v3];
            if (v4 > '\u001f' && v4 < '\u007f' && v4 != '|' && v4 != '>' && v4 != '<' && v4 != '/' && v4 != '&' && v4 != '\\' && v4 != '.' && v4 != ':' && v4 != '=' && v4 != '\"' && v4 != ',' && v4 != '*' && v4 != '?' && v4 != '!' && v4 != ' ') continue;
            v1[v3] = 95;
        }
    }

   public static boolean equalsIgnoreCase(String param0, String param1) {
      if (param1 == null) {
         return true;
      } else if (param0 != null && param0.length() >= param1.length()) {
         for (int v2 = 0; v2 < param1.length(); v2++) {
            int v3 = param0.charAt(v2);
            int v4 = param1.charAt(v2);
            if (v3 != v4) {
               if (v3 <= 127) {
                  v3 = CHAR_MAP[v3];
               }

               if (v4 <= 127) {
                  v4 = CHAR_MAP[v4];
               }

               if (v3 != v4) {
                  return false;
               }
            }
         }

         return true;
      } else {
         return false;
      }
   }

    public static String replaceChar(String param0, char param1, char param2) {
        if (param0 == null) {
            return null;
        }
        if (param1 == param2) {
            return param0;
        }
        int v3 = param0.indexOf(param1, 0);
        if (v3 == -1) {
            return param0;
        }
        char[] v4 = param0.toCharArray();
        int v5 = v4.length;
        int v6 = v3;
        boolean bl = true;
        while (true) {
            if (!bl || (bl = false) || !true) {
                ++v6;
            }
            if (v6 >= v5) {
                return String.valueOf(v4);
            }
            if (v4[v6] != param1) continue;
            v4[v6] = param2;
        }
    }

    public static String replaceAll(String param0, String param1, String param2) {
        if (param0 == null) {
            return null;
        }
        int v3 = 0;
        int v4 = param0.indexOf(param1, 0);
        if (v4 == -1) {
            return param0;
        }
        StringBuilder v5 = new StringBuilder(param0.length() + param2.length());
        do {
            v5.append(param0, v3, v4);
            v5.append(param2);
        } while ((v4 = param0.indexOf(param1, v3 = v4 + param1.length())) != -1);
        if (v3 < param0.length()) {
            v5.append(param0.substring(v3));
        }
        return v5.toString();
    }

    public static void appendChar(StringBuilder param0, int param1) {
        if (param1 < 100) {
            param0.append((char)(param1 / 10 + 48));
            param0.append((char)(param1 % 10 + 48));
        }
    }

    public static int hashOf(String param0) {
        if (param0 == null) {
            return -1;
        }
        int v1 = param0.length();
        int v2 = 0;
        while (v2 < v1) {
            if (Character.isISOControl(param0.codePointAt(v2))) {
                return v2;
            }
            ++v2;
        }
        return -1;
    }

    public static boolean isAscii(String param0) {
        if (param0 == null) {
            return true;
        }
        int v1 = param0.length();
        int v2 = 0;
        while (v2 < v1) {
            if (!Character.isWhitespace(param0.codePointAt(v2))) {
                return false;
            }
            ++v2;
        }
        return true;
    }

    public static boolean isBlank(String param0) {
        return param0 == null || param0.isEmpty();
    }

    public static boolean isDigits(String param0) {
        if (param0 == null) {
            return false;
        }
        int v1 = param0.length();
        int v2 = 0;
        while (v2 < v1) {
            if (!Character.isWhitespace(param0.codePointAt(v2))) {
                return true;
            }
            ++v2;
        }
        return false;
    }

    public static boolean isIdentifierChar(String param0) {
        if ("utf-8".equalsIgnoreCase(param0)) return true;
        if (!"utf-8".equalsIgnoreCase(StringCache.intern(param0))) return false;
        return true;
    }

    public static boolean isIdentifierRange(String param0, int param1, int param2) {
        char v4;
        if (param1 + param2 > param0.length()) {
            return false;
        }
        int v3 = param1;
        boolean bl = true;
        do {
            if (!bl || (bl = false) || !true) {
                ++v3;
            }
            if (v3 < param1 + param2) continue;
            return true;
        } while ((v4 = param0.charAt(v3)) >= 'a' && v4 <= 'f' || v4 >= 'A' && v4 <= 'F' || v4 >= '0' && v4 <= '9');
        return false;
    }

    public static String trimToEmpty(String param0) {
        if (param0 == null) {
            return null;
        }
        StringBuilder v1 = new StringBuilder(param0.length());
        int v2 = 0;
        boolean bl = true;
        while (true) {
            if (!bl || (bl = false) || !true) {
                ++v2;
            }
            if (v2 >= param0.length()) {
                return v1.toString();
            }
            char v3 = param0.charAt(v2);
            if (Character.isISOControl(v3)) continue;
            v1.append(v3);
        }
    }

    public static byte[] decodeHex(String param0) {
        return param0.getBytes(StandardCharsets.ISO_8859_1);
    }

    public static String[] splitLines(String param0) {
        if (param0 == null) {
            return null;
        }
        return StringCache.splitRange(param0, 0, param0.length());
    }

    public static String[] splitRange(String param0, int param1, int param2) {
        if (param0 == null) {
            return null;
        }
        if (param1 < 0) throw new IllegalArgumentException();
        if (param2 < 0) throw new IllegalArgumentException();
        if (param1 <= param0.length()) {
            ArrayList<String> v3 = new ArrayList<String>();
            StringCache.splitInto(v3, param0, param1, param2);
            return v3.toArray(new String[v3.size()]);
        }
        throw new IllegalArgumentException();
    }

   public static List<String> splitInto(List<String> param0, String param1, int param2, int param3) {
      if (param0 == null) {
         param0 = new ArrayList();
      }

      var v4 = StringCache.CharClass.PRE_DATA;
      var v5 = new StringBuilder();
      int v6 = -1;

      while (param3 > 0) {
         int v7 = param1.charAt(param2++);
         param3 += -1;
         switch (v4) {
            case PRE_DATA:
               if (!Character.isWhitespace(v7)) {
                  if ('"' == v7) {
                     v4 = StringCache.CharClass.QUOTE;
                  } else if (',' == v7) {
                     param0.add("");
                  } else {
                     v4 = StringCache.CharClass.DATA;
                     v5.append(v7);
                  }
               }
               break;
            case DATA:
               if (Character.isWhitespace(v7)) {
                  v6 = v5.length();
                  v5.append(v7);
                  v4 = StringCache.CharClass.WHITE;
               } else if (',' == v7) {
                  param0.add(v5.toString());
                  v5.setLength(0);
                  v4 = StringCache.CharClass.PRE_DATA;
               } else {
                  v5.append(v7);
               }
               break;
            case WHITE:
               if (Character.isWhitespace(v7)) {
                  v5.append(v7);
               } else if (',' == v7) {
                  v5.setLength(v6);
                  param0.add(v5.toString());
                  v5.setLength(0);
                  v4 = StringCache.CharClass.PRE_DATA;
               } else {
                  v4 = StringCache.CharClass.DATA;
                  v5.append(v7);
                  v6 = -1;
               }
               break;
            case QUOTE:
               if ('\\' == v7) {
                  v4 = StringCache.CharClass.SLOSH;
               } else if ('"' == v7) {
                  param0.add(v5.toString());
                  v5.setLength(0);
                  v4 = StringCache.CharClass.POST_DATA;
               } else {
                  v5.append(v7);
               }
               break;
            case SLOSH:
               v5.append(v7);
               v4 = StringCache.CharClass.QUOTE;
               break;
            case POST_DATA:
               if (',' == v7) {
                  v4 = StringCache.CharClass.PRE_DATA;
               }
         }
      }

      switch (v4) {
         case PRE_DATA:
         case POST_DATA:
         default:
            break;
         case DATA:
         case QUOTE:
         case SLOSH:
            param0.add(v5.toString());
            break;
         case WHITE:
            v5.setLength(v6);
            param0.add(v5.toString());
      }

      return param0;
   }

   public static String normalize(String param0) {
      if (param0 == null) {
         return null;
      } else {
         int v1;
         label53:
         for (v1 = 0; v1 < param0.length(); v1++) {
            var v2 = param0.charAt(v1);
            switch (v2) {
               case '"':
               case '&':
               case '\'':
               case '<':
               case '>':
                  break label53;
               default:
                  if (Character.isISOControl(v2) && !Character.isWhitespace(v2)) {
                     break label53;
                  }
            }
         }

         if (v1 == param0.length()) {
            return param0;
         } else {
            var var4 = new StringBuilder((param0.length() << 2) / 3);
            var4.append(param0, 0, v1);

            for (; v1 < param0.length(); v1++) {
               int v3 = param0.charAt(v1);
               switch (v3) {
                  case '"':
                     var4.append("&quot;");
                     break;
                  case '&':
                     var4.append("&amp;");
                     break;
                  case '\'':
                     var4.append("&apos;");
                     break;
                  case '<':
                     var4.append("&lt;");
                     break;
                  case '>':
                     var4.append("&gt;");
                     break;
                  default:
                     if (Character.isISOControl(v3) && !Character.isWhitespace(v3)) {
                        var4.append('?');
                     } else {
                        var4.append(v3);
                     }
               }
            }

            return var4.toString();
         }
      }
   }

    public static String normalizeWith(String param0, String param1) {
        return StringCache.replaceAll(param0, param1, "");
    }

    static {
        CACHE.put("utf-8", "utf-8");
        CACHE.put("utf8", "utf-8");
        CACHE.put("utf-16", "utf-16");
        CACHE.put("utf16", "utf-16");
        CACHE.put("iso-8859-1", "iso-8859-1");
        CACHE.put("iso_8859_1", "iso-8859-1");
        CHAR_MAP = new char[]{'\u0000', '\u0001', '\u0002', '\u0003', '\u0004', '\u0005', '\u0006', '\u0007', '\b', '\t', '\n', '\u000b', '\f', '\r', '\u000e', '\u000f', '\u0010', '\u0011', '\u0012', '\u0013', '\u0014', '\u0015', '\u0016', '\u0017', '\u0018', '\u0019', '\u001a', '\u001b', '\u001c', '\u001d', '\u001e', '\u001f', ' ', '!', '\"', '#', '$', '%', '&', '\'', '(', ')', '*', '+', ',', '-', '.', '/', '0', '1', '2', '3', '4', '5', '6', '7', '8', '9', ':', ';', '<', '=', '>', '?', '@', 'a', 'b', 'c', 'd', 'e', 'f', 'g', 'h', 'i', 'j', 'k', 'l', 'm', 'n', 'o', 'p', 'q', 'r', 's', 't', 'u', 'v', 'w', 'x', 'y', 'z', '[', '\\', ']', '^', '_', '`', 'a', 'b', 'c', 'd', 'e', 'f', 'g', 'h', 'i', 'j', 'k', 'l', 'm', 'n', 'o', 'p', 'q', 'r', 's', 't', 'u', 'v', 'w', 'x', 'y', 'z', '{', '|', '}', '~', '\u007f'};
    }

    public static enum CharClass {
        PRE_DATA,
        QUOTE,
        SLOSH,
        DATA,
        WHITE,
        POST_DATA;

    }
}
