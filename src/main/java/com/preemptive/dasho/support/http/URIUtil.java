package com.preemptive.dasho.support.http;

import com.preemptive.dasho.support.http.server.HostPort;
import com.preemptive.dasho.support.logging.Logger;
import com.preemptive.dasho.support.http.server.ResourceLoader;
import com.preemptive.dasho.support.io.StringBuilderWriter;
import com.preemptive.dasho.support.text.StringCache;
import com.preemptive.dasho.support.reflect.TypeNameHelper;
import com.preemptive.dasho.bytecode.constantpool.Utf8Encoder;
import java.net.URI;
import java.nio.charset.Charset;
import java.nio.charset.StandardCharsets;

public class URIUtil
implements Cloneable {
    private static final Logger LOG = ResourceLoader.getLogger(URIUtil.class);
    public static final Charset CHARSET = StandardCharsets.UTF_8;

    public static String encodePath(String param0) {
        String string;
        if (param0 == null) return param0;
        if (param0.length() == 0) {
            return param0;
        }
        StringBuilder v1 = URIUtil.encodePathFrom(null, param0, 0);
        if (v1 != null) {
            string = v1.toString();
            return string;
        }
        string = param0;
        return string;
    }

    public static StringBuilder encodePath(StringBuilder param0, String param1) {
        return URIUtil.encodePathFrom(param0, param1, 0);
    }

   private static StringBuilder encodePathFrom(StringBuilder param0, String param1, int param2) {
      byte[] v3 = null;
      if (param0 == null) {
         label108:
         for (int v4 = param2; v4 < param1.length(); v4++) {
            int v5 = param1.charAt(v4);
            switch (v5) {
               case ' ':
               case '"':
               case '#':
               case '%':
               case '\'':
               case ';':
               case '<':
               case '>':
               case '?':
               case '[':
               case '\\':
               case ']':
               case '^':
               case '`':
               case '{':
               case '|':
               case '}':
                  param0 = new StringBuilder(param1.length() << 1);
                  break label108;
            }

            if (v5 < ' ' || v5 >= 127) {
               v3 = param1.getBytes(CHARSET);
               param0 = new StringBuilder(param1.length() << 1);
               break;
            }
         }

         if (param0 == null) {
            return null;
         }
      }

      int var6;
      label94:
      for (var6 = param2; var6 < param1.length(); var6++) {
         int var7 = param1.charAt(var6);
         switch (var7) {
            case ' ':
               param0.append("%20");
               break;
            case '"':
               param0.append("%22");
               break;
            case '#':
               param0.append("%23");
               break;
            case '%':
               param0.append("%25");
               break;
            case '\'':
               param0.append("%27");
               break;
            case ';':
               param0.append("%3B");
               break;
            case '<':
               param0.append("%3C");
               break;
            case '>':
               param0.append("%3E");
               break;
            case '?':
               param0.append("%3F");
               break;
            case '[':
               param0.append("%5B");
               break;
            case '\\':
               param0.append("%5C");
               break;
            case ']':
               param0.append("%5D");
               break;
            case '^':
               param0.append("%5E");
               break;
            case '`':
               param0.append("%60");
               break;
            case '{':
               param0.append("%7B");
               break;
            case '|':
               param0.append("%7C");
               break;
            case '}':
               param0.append("%7D");
               break;
            default:
               if (var7 < ' ' || var7 >= 127) {
                  v3 = param1.getBytes(CHARSET);
                  break label94;
               }

               param0.append(var7);
         }
      }

      if (v3 != null) {
         for (; var6 < v3.length; var6++) {
            int var8 = v3[var6];
            switch (var8) {
               case 32:
                  param0.append("%20");
                  break;
               case 34:
                  param0.append("%22");
                  break;
               case 35:
                  param0.append("%23");
                  break;
               case 37:
                  param0.append("%25");
                  break;
               case 39:
                  param0.append("%27");
                  break;
               case 59:
                  param0.append("%3B");
                  break;
               case 60:
                  param0.append("%3C");
                  break;
               case 62:
                  param0.append("%3E");
                  break;
               case 63:
                  param0.append("%3F");
                  break;
               case 91:
                  param0.append("%5B");
                  break;
               case 92:
                  param0.append("%5C");
                  break;
               case 93:
                  param0.append("%5D");
                  break;
               case 94:
                  param0.append("%5E");
                  break;
               case 96:
                  param0.append("%60");
                  break;
               case 123:
                  param0.append("%7B");
                  break;
               case 124:
                  param0.append("%7C");
                  break;
               case 125:
                  param0.append("%7D");
                  break;
               default:
                  if (var8 >= 32 && var8 < 127) {
                     param0.append((char)var8);
                  } else {
                     param0.append('%');
                     TypeNameHelper.appendHexByte((byte)var8, param0);
                  }
            }
         }
      }

      return param0;
   }

    public static String decodePath(String param0) {
        return URIUtil.decodePathInternal(param0, 0, param0.length());
    }

    /*
     * WARNING - Removed back jump from a try to a catch block - possible behaviour change.
    public static String decodePath(String param0, int param1, int param2) {
        try {
            StringBuilderWriter v3 = null;
            int v4 = param1 + param2;
            for (int v5 = param1; v5 < v4; ++v5) {
                int v6 = param0.charAt(v5);
                switch (v6) {
                    case '%': {
                        if (v3 == null) {
                            v3 = new StringBuilderWriter(param0.length());
                            v3.p(param0, param1, v5 - param1);
                        }
                        if (v5 + 2 >= v4) {
                            throw new IllegalArgumentException("Bad URI % encoding");
                        }
                        int v7 = param0.charAt(v5 + 1);
                        if (v7 == 'u') {
                            v3.a((char)(65535 & TypeNameHelper.hashName(param0, v5 + 2, 4, 16)));
                            v5 += 5;
                            break;
                        }
                        v3.t((byte)(255 & (TypeNameHelper.charToByte((char)v7) << 4) + TypeNameHelper.charToByte(param0.charAt(v5 + 2))));
                        v5 += 2;
                        break;
                    }
                    case ';': {
                        if (v3 == null) {
                            v3 = new StringBuilderWriter(param0.length());
                            v3.p(param0, param1, v5 - param1);
                        }
                        while (++v5 < v4) {
                            if (param0.charAt(v5) != '/') continue;
                            v3.a('/');
                            break;
                        }
                        break;
                    }
                    default: {
                        if (v3 == null) break;
                        v3.a((char)v6);
                    }
                }
            }
            if (v3 != null) {
                return v3.toString();
            }
            if (param1 == 0 && param2 == param0.length()) {
                return param0;
            }
            return param0.substring(param1, v4);
        } catch (Utf8Encoder.InvalidUtf8Exception v8) {
            URIUtil.LOG.debug(param0.substring(param1, param1 + param2) + " " + v8, new Object[0]);
            return URIUtil.decodePathInternal(param0, param1, param2);
        } catch (IllegalArgumentException v9) {
            throw v9;
        } catch (Exception v10) {
            throw new IllegalArgumentException("cannot decode URI", v10);
        }
    }

    /*
     * Unable to fully structure code
     */
   private static String decodePathInternal(String param0, int param1, int param2) {
      StringBuilder v3 = null;
      int v4 = param1 + param2;

      for (int v5 = param1; v5 < v4; v5++) {
         int v6 = param0.charAt(v5);
         switch (v6) {
            case '%':
               if (v3 == null) {
                  v3 = new StringBuilder(param0.length());
                  v3.append(param0, param1, v5 - param1);
               }

               if (v5 + 2 >= v4) {
                  throw new IllegalArgumentException();
               }

               int v7 = param0.charAt(v5 + 1);
               if (v7 == 'u') {
                  v3.append((char)(65535 & TypeNameHelper.hashName(param0, v5 + 2, 4, 16)));
                  v5 += 5;
               } else {
                  int var9 = TypeNameHelper.charToByte((char)v7) << 4;
                  int var10 = TypeNameHelper.charToByte(param0.charAt(v5 + 2));
                  v3.append((char)(0xFF & (var9 + var10)));
                  v5 += 2;
               }
               break;
            case ';':
               if (v3 == null) {
                  v3 = new StringBuilder(param0.length());
                  v3.append(param0, param1, v5 - param1);
               }

               while (++v5 < v4) {
                  if (param0.charAt(v5) == '/') {
                     v3.append('/');
                     break;
                  }
               }
               break;
            default:
               if (v3 != null) {
                  v3.append(v6);
               }
         }
      }

      if (v3 != null) {
         return v3.toString();
      } else {
         return param1 == 0 && param2 == param0.length() ? param0 : param0.substring(param1, v4);
      }
   }

    public static String addPath(String param0, String param1) {
        if (param0 == null || param0.length() == 0) {
            if (param0 == null) return param1;
            if (param1 != null) return param1;
            return param0;
        }
        if (param1 == null) return param0;
        if (param1.length() == 0) {
            return param0;
        }
        int v2 = param0.indexOf(59);
        if (v2 < 0) {
            v2 = param0.indexOf(63);
        }
        if (v2 == 0) {
            return param1 + param0;
        }
        if (v2 < 0) {
            v2 = param0.length();
        }
        StringBuilder v3 = new StringBuilder(param0.length() + param1.length() + 2);
        v3.append(param0);
        if (v3.charAt(v2 - 1) == '/') {
            if (param1.startsWith("/")) {
                v3.deleteCharAt(v2 - 1);
                v3.insert(v2 - 1, param1);
                return v3.toString();
            }
            v3.insert(v2, param1);
            return v3.toString();
        }
        if (!param1.startsWith("/")) {
            v3.insert(v2, '/');
            v3.insert(v2 + 1, param1);
            return v3.toString();
        }
        v3.insert(v2, param1);
        return v3.toString();
    }

    public static String addPaths(String param0, String param1) {
        block8: {
            block9: {
                block7: {
                    if (param0 == null || param0.length() == 0) break block7;
                    if (param1 == null) return param0;
                    if (param1.length() == 0) {
                        return param0;
                    }
                    boolean v2 = param0.endsWith("/");
                    boolean v3 = param1.startsWith("/");
                    if (!v2 || !v3) break block8;
                    if (param1.length() == 1) {
                        return param0;
                    }
                    break block9;
                }
                if (param0 == null) return param1;
                if (param1 != null) return param1;
                return param0;
            }
            if (param0.length() == 1) {
                return param1;
            }
        }
        StringBuilder v4 = new StringBuilder(param0.length() + param1.length() + 2);
        v4.append(param0);
        if (param0.endsWith("/")) {
            if (param1.startsWith("/")) {
                v4.setLength(v4.length() - 1);
            }
        } else if (!param1.startsWith("/")) {
            v4.append("/");
        }
        v4.append(param1);
        return v4.toString();
    }

    public static String parentPath(String param0) {
        if (param0 == null || "/".equals(param0)) {
            return null;
        }
        int v1 = param0.lastIndexOf(47, param0.length() - 2);
        if (v1 >= 0) {
            return param0.substring(0, v1 + 1);
        }
        return null;
    }

   public static String canonicalPath(String param0) {
      if (param0 != null && !param0.isEmpty()) {
         boolean v1 = true;
         int v2 = param0.length();
         int v3 = 0;

         while (true) {
            label82: {
               if (v3 < v2) {
                  var v4 = param0.charAt(v3);
                  switch (v4) {
                     case '#':
                     case '?':
                        return param0;
                     case '.':
                        if (!v1) {
                           v1 = false;
                           break label82;
                        }
                        break;
                     case '/':
                        v1 = true;
                        break label82;
                     default:
                        v1 = false;
                        break label82;
                  }
               }

               if (v3 == v2) {
                  return param0;
               }

               StringBuilder var8 = new StringBuilder(param0.length());
               var8.append(param0, 0, v3);
               int v5 = 1;
               v3++;

               label67:
               for (; v3 < v2; v3++) {
                  int v6 = param0.charAt(v3);
                  switch (v6) {
                     case '#':
                     case '?':
                        break label67;
                     case '.':
                        if (v5 > 0) {
                           v5++;
                        } else if (v1) {
                           v5 = 1;
                        } else {
                           var8.append('.');
                        }

                        v1 = false;
                        continue;
                     case '/':
                        if (pushPath(var8, v5)) {
                           return null;
                        }

                        v1 = true;
                        v5 = 0;
                        continue;
                  }

                  while (true) {
                     int var10000 = v5;
                     v5 += -1;
                     if (var10000 <= 0) {
                        var8.append(v6);
                        v5 = 0;
                        v1 = false;
                        break;
                     }

                     var8.append('.');
                  }
               }

               if (popPath(var8, v5)) {
                  return null;
               }

               if (v3 < v2) {
                  var8.append(param0, v3, v2);
               }

               return var8.toString();
            }

            v3++;
         }
      } else {
         return param0;
      }
   }

   public static String canonicalizePath(String param0) {
      if (param0 != null && !param0.isEmpty()) {
         boolean v1 = true;
         int v2 = param0.length();

         int v3;
         label68:
         for (v3 = 0; v3 < v2; v3++) {
            var v4 = param0.charAt(v3);
            switch (v4) {
               case '.':
                  if (v1) {
                     break label68;
                  }

                  v1 = false;
                  break;
               case '/':
                  v1 = true;
                  break;
               default:
                  v1 = false;
            }
         }

         if (v3 == v2) {
            return param0;
         } else {
            StringBuilder var8 = new StringBuilder(param0.length());
            var8.append(param0, 0, v3);
            int v5 = 1;
            v3++;

            for (; v3 < v2; v3++) {
               int v6 = param0.charAt(v3);
               switch (v6) {
                  case '.':
                     if (v5 > 0) {
                        v5++;
                     } else if (v1) {
                        v5 = 1;
                     } else {
                        var8.append('.');
                     }

                     v1 = false;
                     continue;
                  case '/':
                     if (pushPath(var8, v5)) {
                        return null;
                     }

                     v1 = true;
                     v5 = 0;
                     continue;
               }

               while (true) {
                  int var10000 = v5;
                  v5 += -1;
                  if (var10000 <= 0) {
                     var8.append(v6);
                     v5 = 0;
                     v1 = false;
                     break;
                  }

                  var8.append('.');
               }
            }

            return popPath(var8, v5) ? null : var8.toString();
         }
      } else {
         return param0;
      }
   }

    private static boolean popPath(StringBuilder param0, int param1) {
        block7: {
            block0 : switch (param1) {
                case 0:
                case 1: {
                    return false;
                }
                default: {
                    while (true) {
                        int n = param1;
                        param1 += -1;
                        if (n <= 0) break block0;
                        param0.append('.');
                    }
                }
                case 2: {
                    if (param0.length() < 2) {
                        return true;
                    }
                    break block7;
                }
            }
            return false;
        }
        param0.setLength(param0.length() - 1);
        param0.setLength(param0.lastIndexOf("/") + 1);
        return false;
    }

    private static boolean pushPath(StringBuilder param0, int param1) {
        switch (param1) {
            case 1: {
                return false;
            }
            case 2: {
                if (param0.length() < 2) {
                    return true;
                }
                param0.setLength(param0.length() - 1);
                param0.setLength(param0.lastIndexOf("/") + 1);
                return false;
            }
            default: {
                break;
            }
            case 0: {
                param0.append('/');
                return false;
            }
        }
        while (true) {
            int n = param1;
            param1 += -1;
            if (n <= 0) {
                param0.append('/');
                return false;
            }
            param0.append('.');
        }
    }

   public static String collapseDuplicateSlashes(String param0) {
      if (param0 != null && param0.length() != 0) {
         int v1 = 0;
         int v2 = param0.length();
         int v3 = 0;

         while (true) {
            label52: {
               if (v3 < v2) {
                  var v4 = param0.charAt(v3);
                  switch (v4) {
                     case '/':
                        if (++v1 != 2) {
                           break label52;
                        }
                        break;
                     case '?':
                        return param0;
                     default:
                        v1 = 0;
                        break label52;
                  }
               }

               if (v1 < 2) {
                  return param0;
               }

               StringBuilder var6 = new StringBuilder(param0.length());
               var6.append(param0, 0, v3);

               for (; v3 < v2; v3++) {
                  int v5 = param0.charAt(v3);
                  switch (v5) {
                     case '/':
                        if (v1++ == 0) {
                           var6.append(v5);
                        }
                        break;
                     case '?':
                        var6.append(param0, v3, v2);
                        return var6.toString();
                     default:
                        v1 = 0;
                        var6.append(v5);
                  }
               }

               return var6.toString();
            }

            v3++;
         }
      } else {
         return param0;
      }
   }

    public static boolean hasScheme(String param0) {
        int v1 = 0;
        boolean bl = true;
        while (true) {
            if (!bl || (bl = false) || !true) {
                ++v1;
            }
            if (v1 >= param0.length()) return false;
            char v2 = param0.charAt(v1);
            if (v2 == ':') {
                return true;
            }
            if (v2 >= 'a' && v2 <= 'z' || v2 >= 'A' && v2 <= 'Z') continue;
            if (v1 <= 0) return false;
            if ((v2 < '0' || v2 > '9') && v2 != '.' && v2 != '+' && v2 != '-') break;
        }
        return false;
    }

    public static String newUriString(String param0, String param1, int param2, String param3, String param4) {
        StringBuilder v5 = URIUtil.newUriStringBuilder(param0, param1, param2);
        v5.append(param3);
        if (param4 != null && param4.length() > 0) {
            v5.append('?').append(param4);
        }
        return v5.toString();
    }

    public static StringBuilder newUriStringBuilder(String param0, String param1, int param2) {
        StringBuilder v3 = new StringBuilder();
        URIUtil.appendSchemeHostPort(v3, param0, param1, param2);
        return v3;
    }

   public static void appendSchemeHostPort(StringBuilder param0, String param1, String param2, int param3) {
      param0.append(param1).append("://").append(HostPort.normalizeHost(param2));
      if (param3 > 0) {
         switch (param1) {
            case "http":
               if (param3 != 80) {
                  param0.append(':').append(param3);
               }
               break;
            case "https":
               if (param3 != 443) {
                  param0.append(':').append(param3);
               }
               break;
            default:
               param0.append(':').append(param3);
         }
      }
   }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     * Enabled aggressive block sorting
     * Enabled unnecessary exception pruning
     * Enabled aggressive exception aggregation
     */
    public static void appendSchemeHostPortToBuffer(StringBuffer param0, String param1, String param2, int param3) {
        StringBuffer v4 = param0;
        synchronized (v4) {
            param0.append(param1).append("://").append(HostPort.normalizeHost(param2));
            if (param3 <= 0) return;
            switch (param1) {
                case "http": {
                    if (param3 == 80) return;
                    param0.append(':').append(param3);
                    break;
                }
                case "https": {
                    if (param3 == 443) return;
                    param0.append(':').append(param3);
                    break;
                }
                default: {
                    param0.append(':').append(param3);
                }
            }
            return;
        }
    }

    public static boolean equalsIgnoreEncodings(String param0, String param1) {
        int v9;
        int v7;
        int v2 = param0.length();
        int v3 = param1.length();
        int v4 = 0;
        int v5 = 0;
        do {
            int v8;
            int v6;
            if (v4 < v2 && v5 < v3) {
                if ((v7 = (v6 = param0.charAt(v4++))) == 37) {
                    v7 = URIUtil.convertHexDigit(param0, v4);
                    if (v7 == -1) {
                        v7 = 37;
                    } else {
                        v4 += 2;
                    }
                }
            } else {
                if (v4 != v2) return false;
                if (v5 == v3) return true;
                return false;
            }
            if ((v9 = (v8 = param1.charAt(v5++))) == 37) {
                v9 = URIUtil.convertHexDigit(param1, v5);
                if (v9 == -1) {
                    v9 = 37;
                } else {
                    v5 += 2;
                }
            }
            if (v7 != 47 || v6 == v8) continue;
            return false;
        } while (v7 == v9);
        return false;
    }

    private static int convertHexDigit(String param0, int param1) {
        if (param1 >= param0.length()) {
            return -1;
        }
        if (StringCache.isIdentifierRange(param0, param1, 2)) {
            return TypeNameHelper.hashName(param0, param1, 2, 16);
        }
        return -1;
    }

    public static boolean equalsIgnoreEncodings(URI param0, URI param1) {
        if (param0.equals(param1)) {
            return true;
        }
        if (param0.getScheme() == null ? param1.getScheme() != null : !param0.getScheme().equalsIgnoreCase(param1.getScheme())) {
            return false;
        }
        if ("jar".equalsIgnoreCase(param0.getScheme())) {
            URI v2 = URI.create(param0.getSchemeSpecificPart());
            URI v3 = URI.create(param1.getSchemeSpecificPart());
            return URIUtil.equalsIgnoreEncodings(v2, v3);
        }
        if (param0.getAuthority() == null) {
            if (param1.getAuthority() == null) return URIUtil.equalsIgnoreEncodings(param0.getPath(), param1.getPath());
            return false;
        }
        if (!param0.getAuthority().equals(param1.getAuthority())) return false;
        return URIUtil.equalsIgnoreEncodings(param0.getPath(), param1.getPath());
    }

    public static URI appendPathToUri(URI param0, String param1) {
        String v2 = param0.toASCIIString();
        StringBuilder v3 = new StringBuilder(v2.length() + param1.length() * 3);
        v3.append(v2);
        if (v3.charAt(v2.length() - 1) != '/') {
            v3.append('/');
        }
        int v4 = param1.charAt(0) != '/' ? 0 : 1;
        URIUtil.encodePathFrom(v3, param1, v4);
        return URI.create(v3.toString());
    }
}
