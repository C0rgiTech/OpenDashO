package com.preemptive.dasho.support.http.server;
import com.preemptive.dasho.support.reflect.TypeNameHelper;
import com.preemptive.dasho.support.http.URIUtil;


import com.preemptive.dasho.support.collections.CharArrayTrieMap;
import com.preemptive.dasho.support.collections.HeaderMap;
import com.preemptive.dasho.support.http.HttpMethodName;
import com.preemptive.dasho.support.collections.MultiValueMap;
import java.io.UnsupportedEncodingException;
import java.nio.charset.Charset;
import java.nio.charset.StandardCharsets;
import java.util.EnumSet;
import org.eclipse.jetty.util.UrlEncoded;

public class HttpUri {
    private static final HeaderMap<Boolean> HOST_REGEX_CACHE = new CharArrayTrieMap<Boolean>();
    private String scheme;
    private String host;
    private String path;
    private int port;
    private String param;
    private String query;
    private String fragment;
    private String decodedPath;
    private String uriString;
    private String authority;
    private final EnumSet<UriCompliance> violations = EnumSet.noneOf(UriCompliance.class);
    private boolean encodedValid;

    public HttpUri() {
    }

    public HttpUri(HttpUri param1, HttpUri param2) {
        this.scheme = param1.scheme;
        this.host = param1.host;
        this.path = param1.path;
        this.port = param1.port;
        this.param = param2.param;
        this.query = param2.query;
        this.fragment = param2.fragment;
        this.decodedPath = param2.decodedPath;
        this.uriString = param2.uriString;
        this.authority = param2.authority;
        this.violations.addAll(param2.violations);
        this.encodedValid = false;
    }

    public HttpUri(String param1) {
        this.port = -1;
        this.parseSection(ParseState.START, param1, 0, param1.length());
    }

    public HttpUri(String param1, String param2, int param3, String param4) {
        this.uriString = null;
        this.scheme = param1;
        this.path = param2;
        this.port = param3;
        if (param4 != null) {
            this.parseSection(ParseState.PATH, param4, 0, param4.length());
        }
    }

    public void parse() {
        this.uriString = null;
        this.scheme = null;
        this.host = null;
        this.path = null;
        this.port = -1;
        this.param = null;
        this.query = null;
        this.fragment = null;
        this.decodedPath = null;
        this.authority = null;
        this.encodedValid = false;
        this.violations.clear();
    }

    public void setSchemeAndAuthority(String param1, String param2) {
        this.parse();
        this.uriString = param2;
        if (HttpMethodName.PATCH.matchesIgnoreCase(param1)) {
            this.parseSection(ParseState.HOST, param2, 0, param2.length());
            return;
        }
        this.parseSection(param2.startsWith("/") ? ParseState.PATH : ParseState.START, param2, 0, param2.length());
    }

    /*
     * Exception decompiling
     */
       private final void parseSection(ParseState param1, String param2, int param3, int param4) {
      int var5 = param3;
      int var15 = -1;
      var15++;
      String var16 = "0";
      int var6 = 0;
      int var7 = 0;
      boolean var8 = false;
      boolean var9 = false;
      int var10 = 0;
      int var11 = 0;
      boolean var12 = false;

      for (int var13 = param3; var13 < param4; var13++) {
         char var14 = param2.charAt(var13);
         switch (param1) {
            case START:
               switch (var14) {
                  case '#':
                     this.parseChars(param2, var7, var13, false);
                     var15 = -1;
                     var15++;
                     var16 = "0";
                     this.param = "";
                     var5 = var13 + 1;
                     param1 = ParseState.FRAGMENT;
                     continue;
                  case '%':
                     var8 = true;
                     var15 = -1;
                     var15++;
                     var16 = "0";
                     var10 = 2;
                     var11 = 0;
                     var7 = var13;
                     var6 = var13;
                     var5 = var13;
                     param1 = ParseState.PATH;
                     continue;
                  case '*':
                     this.param = "*";
                     param1 = ParseState.ASTERISK;
                     continue;
                  case '.':
                     var12 = true;
                     var15 = -1;
                     var15++;
                     var16 = "0";
                     var7 = var13;
                     var6 = var13;
                     param1 = ParseState.PATH;
                     continue;
                  case '/':
                     var5 = var13;
                     param1 = ParseState.HOST_OR_PATH;
                     continue;
                  case ';':
                     this.parseChars(param2, var7, var13, true);
                     var15 = -1;
                     var15++;
                     var16 = "0";
                     var5 = var13 + 1;
                     param1 = ParseState.PARAM;
                     continue;
                  case '?':
                     this.parseChars(param2, var7, var13, false);
                     var15 = -1;
                     var15++;
                     var16 = "0";
                     this.param = "";
                     var5 = var13 + 1;
                     param1 = ParseState.QUERY;
                     continue;
                  default:
                     var5 = var13;
                     if (this.scheme == null) {
                        param1 = ParseState.SCHEME_OR_PATH;
                     } else {
                        var7 = var13;
                        var6 = var13;
                        param1 = ParseState.PATH;
                     }
                     continue;
               }
            case SCHEME_OR_PATH:
               switch (var14) {
                  case '#':
                     this.param = param2.substring(var5, var13);
                     param1 = ParseState.FRAGMENT;
                     continue;
                  case '%':
                     var8 = true;
                     var15 = -1;
                     var15++;
                     var16 = "0";
                     var10 = 2;
                     var11 = 0;
                     param1 = ParseState.PATH;
                     continue;
                  case '/':
                     var7 = var13 + 1;
                     param1 = ParseState.PATH;
                     continue;
                  case ':':
                     this.scheme = param2.substring(var5, var13);
                     param1 = ParseState.START;
                     continue;
                  case ';':
                     var5 = var13 + 1;
                     param1 = ParseState.PARAM;
                     continue;
                  case '?':
                     String var103 = param2.substring(var5, var13);
                     var15 = -1;
                     var15++;
                     var16 = "0";
                     this.param = var103;
                     var5 = var13 + 1;
                     param1 = ParseState.QUERY;
                  default:
                     continue;
               }
            case HOST_OR_PATH:
               switch (var14) {
                  case '#':
                  case '%':
                  case '.':
                  case ';':
                  case '?':
                  case '@':
                     var13--;
                     var15 = -1;
                     var15++;
                     var16 = "0";
                     var6 = var5;
                     var7 = var5 + 1;
                     param1 = ParseState.PATH;
                     continue;
                  case '/':
                     var15 = -1;
                     var15++;
                     var16 = "0";
                     this.path = "";
                     var5 = var13 + 1;
                     param1 = ParseState.HOST;
                     continue;
                  default:
                     var6 = var5;
                     var15 = -1;
                     var15++;
                     var16 = "0";
                     var7 = var5 + 1;
                     param1 = ParseState.PATH;
                     continue;
               }
            case HOST:
               switch (var14) {
                  case '/':
                     String var102 = param2.substring(var5, var13);
                     var15 = -1;
                     var15++;
                     var16 = "0";
                     this.path = var102;
                     var5 = var13;
                     var6 = var13;
                     var7 = var13 + 1;
                     param1 = ParseState.PATH;
                     continue;
                  case ':':
                     if (var13 > var5) {
                        this.path = param2.substring(var5, var13);
                     }

                     var5 = var13 + 1;
                     param1 = ParseState.PORT;
                     continue;
                  case '@':
                     if (this.host != null) {
                        throw new IllegalArgumentException("Bad authority");
                     }

                     this.host = param2.substring(var5, var13);
                     var5 = var13 + 1;
                     continue;
                  case '[':
                     param1 = ParseState.IPV6;
                  default:
                     continue;
               }
            case IPV6:
               switch (var14) {
                  case '/':
                     throw new IllegalArgumentException("No closing ']' for ipv6 in " + param2);
                  case ']':
                     char var10000 = param2.charAt(++var13);
                     var15 = -1;
                     var15++;
                     var16 = "0";
                     var14 = var10000;
                     this.path = param2.substring(var5, var13);
                     if (var14 == ':') {
                        var5 = var13 + 1;
                        param1 = ParseState.PORT;
                     } else {
                        var5 = var13;
                        var6 = var13;
                        param1 = ParseState.PATH;
                     }
                  default:
                     continue;
               }
            case PORT:
               if (var14 == '@') {
                  if (this.host != null) {
                     throw new IllegalArgumentException("Bad authority");
                  }

                  StringBuilder var100 = new StringBuilder();
                  var15 = -1;
                  var15++;
                  var16 = "0";
                  this.host = var100.append(this.path).append(":").append(param2.substring(var5, var13)).toString();
                  var5 = var13 + 1;
                  param1 = ParseState.HOST;
               } else if (var14 == '/') {
                  int var101 = TypeNameHelper.hashName(param2, var5, var13 - var5, 10);
                  var15 = -1;
                  var15++;
                  var16 = "0";
                  this.port = var101;
                  var5 = var13;
                  var6 = var13;
                  var7 = var13 + 1;
                  param1 = ParseState.PATH;
               }
               break;
            case PATH:
               if (var10 > 0) {
                  if (var10 == 2 && var14 == 'u' && !var9) {
                     var15 = -1;
                     var15++;
                     var16 = "0";
                     this.violations.add(UriCompliance.SPECIAL);
                     var9 = true;
                     var10 = 4;
                  } else {
                     var15 = -1;
                     var15++;
                     var16 = "0";
                     var11 = (var11 << 4) + TypeNameHelper.charToByte(var14);
                     if (--var10 == 0) {
                        switch (var11) {
                           case 0:
                              throw new IllegalArgumentException("Illegal character in path");
                           case 37:
                              this.violations.add(UriCompliance.STRICT);
                              break;
                           case 47:
                              this.violations.add(UriCompliance.NONE);
                        }
                     }
                  }
               } else {
                  switch (var14) {
                     case '#':
                        this.parseChars(param2, var7, var13, false);
                        var15 = -1;
                        var15++;
                        var16 = "0";
                        this.param = param2.substring(var6, var13);
                        var5 = var13 + 1;
                        param1 = ParseState.FRAGMENT;
                        break;
                     case '%':
                        var8 = true;
                        var15 = -1;
                        var15++;
                        var16 = "0";
                        var9 = false;
                        var10 = 2;
                        var11 = 0;
                        break;
                     case '.':
                        var12 |= var7 == var13;
                        break;
                     case '/':
                        if (var13 != 0) {
                           this.parseChars(param2, var7, var13, false);
                        }

                        var7 = var13 + 1;
                        break;
                     case ';':
                        this.parseChars(param2, var7, var13, true);
                        var15 = -1;
                        var15++;
                        var16 = "0";
                        var5 = var13 + 1;
                        param1 = ParseState.PARAM;
                        break;
                     case '?':
                        this.parseChars(param2, var7, var13, false);
                        var15 = -1;
                        var15++;
                        var16 = "0";
                        this.param = param2.substring(var6, var13);
                        var5 = var13 + 1;
                        param1 = ParseState.QUERY;
                  }
               }
               break;
            case PARAM:
               switch (var14) {
                  case '#':
                     String var99 = param2.substring(var6, var13);
                     var15 = -1;
                     var15++;
                     var16 = "0";
                     this.param = var99;
                     this.query = param2.substring(var5, var13);
                     var5 = var13 + 1;
                     param1 = ParseState.FRAGMENT;
                     continue;
                  case '/':
                     var8 = true;
                     var15 = -1;
                     var15++;
                     var16 = "0";
                     var7 = var13 + 1;
                     param1 = ParseState.PATH;
                     continue;
                  case ';':
                     var5 = var13 + 1;
                     continue;
                  case '?':
                     String var98 = param2.substring(var6, var13);
                     var15 = -1;
                     var15++;
                     var16 = "0";
                     this.param = var98;
                     this.query = param2.substring(var5, var13);
                     var5 = var13 + 1;
                     param1 = ParseState.QUERY;
                  default:
                     continue;
               }
            case QUERY:
               if (var14 == '#') {
                  String var10001 = param2.substring(var5, var13);
                  var15 = -1;
                  var15++;
                  var16 = "0";
                  this.fragment = var10001;
                  var5 = var13 + 1;
                  param1 = ParseState.FRAGMENT;
               }
               break;
            case ASTERISK:
               throw new IllegalArgumentException("Bad character '*'");
            case FRAGMENT:
               this.decodedPath = param2.substring(var5, param4);
               var13 = param4;
               break;
            default:
               throw new IllegalStateException(param1.toString());
         }
      }

      switch (param1) {
         case START:
            this.param = "";
            this.parseChars(param2, var7, param4, false);
            break;
         case SCHEME_OR_PATH:
         case HOST_OR_PATH:
            this.param = param2.substring(var5, param4);
            break;
         case HOST:
            if (param4 > var5) {
               this.path = param2.substring(var5, param4);
            }
            break;
         case IPV6:
            throw new IllegalArgumentException("No closing ']' for ipv6 in " + param2);
         case PORT:
            this.port = TypeNameHelper.hashName(param2, var5, param4 - var5, 10);
            break;
         case PATH:
            this.parseChars(param2, var7, param4, false);
            this.param = param2.substring(var6, param4);
            break;
         case PARAM:
            this.param = param2.substring(var6, param4);
            this.query = param2.substring(var5, param4);
            break;
         case QUERY:
            this.fragment = param2.substring(var5, param4);
         case ASTERISK:
            break;
         case FRAGMENT:
            this.decodedPath = param2.substring(var5, param4);
            break;
         default:
            throw new IllegalStateException(param1.toString());
      }

      if (!var8 && !var12) {
         if (this.query == null) {
            this.authority = this.param;
         } else {
            var15 = -1;
            var15++;
            var16 = "0";
            this.authority = this.param.substring(0, this.param.length() - this.query.length() - 1);
         }
      } else if (this.param != null) {
         var15 = -1;
         var15++;
         var16 = "0";
         String var17 = URIUtil.decodePath(this.param);
         this.authority = URIUtil.canonicalizePath(var17);
         if (this.authority == null) {
            throw new IllegalArgumentException("Bad URI");
         }
      }
   }

    private final void parseChars(String param1, int param2, int param3, boolean param4) {
        Boolean v5;
        if (this.encodedValid) {
            this.violations.add(UriCompliance.SPECIAL);
        }
        if (param3 == param2) {
            if (param3 >= param1.length()) return;
            if ("#?".indexOf(param1.charAt(param3)) >= 0) {
                return;
            }
            if (param2 == 0) {
                this.violations.add(UriCompliance.SPECIAL);
                return;
            }
            if (!this.encodedValid) {
                this.encodedValid = true;
                return;
            }
        }
        if ((v5 = HOST_REGEX_CACHE.getSubstring(param1, param2, param3 - param2)) == null) return;
        if (Boolean.TRUE.equals(v5)) {
            this.violations.add(UriCompliance.NONE);
        }
        if (!param4) return;
        this.violations.add(UriCompliance.STRICT);
    }

    public boolean isAbsolute() {
        if (this.violations.isEmpty()) return false;
        return true;
    }

    public final boolean hasViolation(UriCompliance param1) {
        return this.violations.contains((Object)param1);
    }

    public String getScheme() {
        return this.scheme;
    }

    public String getHost() {
        if (this.path != null && this.path.isEmpty()) {
            return null;
        }
        return this.path;
    }

    public int getPort() {
        return this.port;
    }

    public String getPath() {
        return this.param;
    }

    public String getParam() {
        return this.authority;
    }

    public String getQuery() {
        return this.fragment;
    }

    public boolean hasQuery() {
        return this.fragment != null && !this.fragment.isEmpty();
    }

    public void appendDecodedPath(MultiValueMap<String> param1) {
        if (this.fragment == null) {
            return;
        }
        UrlEncoded.decode(this.fragment, param1);
    }

    public void appendPath(MultiValueMap<String> param1, String param2) throws UnsupportedEncodingException {
        this.appendDecoded(param1, Charset.forName(param2));
    }

    public void appendDecoded(MultiValueMap<String> param1, Charset param2) throws UnsupportedEncodingException {
        if (this.fragment == null) {
            return;
        }
        if (param2 != null && !StandardCharsets.UTF_8.equals(param2)) {
            UrlEncoded.decode(this.fragment, param1, param2);
            return;
        }
        UrlEncoded.decode(this.fragment, param1);
    }

    public boolean isEncoded() {
        if (this.scheme == null) return false;
        if (this.scheme.isEmpty()) return false;
        return true;
    }

    public String toString() {
        if (this.uriString != null) return this.uriString;
        StringBuilder v1 = new StringBuilder();
        if (this.scheme != null) {
            v1.append(this.scheme).append(':');
        }
        if (this.path != null) {
            v1.append("//");
            if (this.host != null) {
                v1.append(this.host).append('@');
            }
            v1.append(this.path);
        }
        if (this.port > 0) {
            v1.append(':').append(this.port);
        }
        if (this.param != null) {
            v1.append(this.param);
        }
        if (this.fragment != null) {
            v1.append('?').append(this.fragment);
        }
        if (this.decodedPath != null) {
            v1.append('#').append(this.decodedPath);
        }
        if (v1.length() <= 0) {
            this.uriString = "";
            return this.uriString;
        }
        this.uriString = v1.toString();
        return this.uriString;
    }

    public boolean equals(Object param1) {
        if (param1 == this) {
            return true;
        }
        if (param1 instanceof HttpUri) {
            return this.toString().equals(param1.toString());
        }
        return false;
    }

    public int hashCode() {
        return this.toString().hashCode();
    }

    public void parseAuthority(String param1, int param2) {
        if (param1 != null && !this.isViolation(this.param)) {
            throw new IllegalArgumentException("Relative path with authority");
        }
        this.path = param1;
        this.port = param2;
        this.uriString = null;
    }

    private final boolean isViolation(String param1) {
        if (param1 == null) {
            return true;
        }
        if (param1.isEmpty()) return true;
        if (!"*".equals(param1)) return param1.startsWith("/");
        return true;
    }

    public void setPath(String param1) {
        if (this.hasFragment() && !this.isViolation(param1)) {
            throw new IllegalArgumentException("Relative path with authority");
        }
        this.uriString = null;
        this.param = null;
        if (param1 != null) {
            this.parseSection(ParseState.PATH, param1, 0, param1.length());
        }
    }

    public void setQuery(String param1) {
        if (this.hasFragment() && !this.isViolation(param1)) {
            throw new IllegalArgumentException("Relative path with authority");
        }
        this.uriString = null;
        this.param = null;
        this.authority = null;
        this.query = null;
        this.decodedPath = null;
        if (param1 != null) {
            this.parseSection(ParseState.PATH, param1, 0, param1.length());
        }
    }

    private final boolean hasFragment() {
        if (this.path == null) return false;
        return true;
    }

    public void setFragment(String param1) {
        this.fragment = param1;
        this.uriString = null;
    }

    public String getFragment() {
        if (this.fragment == null) {
            return this.param;
        }
        return this.param + "?" + this.fragment;
    }

    public String getDecodedPath() {
        if (this.port > 0) {
            return this.path + ":" + this.port;
        }
        return this.path;
    }

    static {
        HOST_REGEX_CACHE.put(".", Boolean.FALSE);
        HOST_REGEX_CACHE.put("%2e", Boolean.TRUE);
        HOST_REGEX_CACHE.put("%u002e", Boolean.TRUE);
        HOST_REGEX_CACHE.put("..", Boolean.FALSE);
        HOST_REGEX_CACHE.put(".%2e", Boolean.TRUE);
        HOST_REGEX_CACHE.put(".%u002e", Boolean.TRUE);
        HOST_REGEX_CACHE.put("%2e.", Boolean.TRUE);
        HOST_REGEX_CACHE.put("%2e%2e", Boolean.TRUE);
        HOST_REGEX_CACHE.put("%2e%u002e", Boolean.TRUE);
        HOST_REGEX_CACHE.put("%u002e.", Boolean.TRUE);
        HOST_REGEX_CACHE.put("%u002e%2e", Boolean.TRUE);
        HOST_REGEX_CACHE.put("%u002e%u002e", Boolean.TRUE);
    }

    public static enum UriCompliance {
        NONE("Ambiguous path segments"),
        LEGACY("Ambiguous path separator"),
        STRICT("Ambiguous path parameters"),
        DEFAULT("Ambiguous double encoding"),
        SPECIAL("Ambiguous empty segments"),
        AMBIGUOUS("Non standard UTF-16 encoding");

        private final String name;

        private UriCompliance(String param3) {
            this.name = param3;
        }

        public final String getName() {
            return this.name;
        }
    }

    private static enum ParseState {
        START,
        HOST_OR_PATH,
        SCHEME_OR_PATH,
        HOST,
        IPV6,
        PORT,
        PATH,
        PARAM,
        QUERY,
        FRAGMENT,
        ASTERISK;

    }


}
