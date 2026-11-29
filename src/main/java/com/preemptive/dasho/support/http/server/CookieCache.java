package com.preemptive.dasho.support.http.server;

import com.preemptive.dasho.support.http.CookieSpec;
import com.preemptive.dasho.support.logging.Logger;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import javax.servlet.http.Cookie;

public class CookieCache {
    private static final Logger LOG = ResourceLoader.getLogger(CookieCache.class);
    private final CookieSpec compliance;
    private Cookie[] cookies;
    private Cookie[] previousCookies;
    private final List<String> cookieStrings = new ArrayList<String>();
    public int scanIndex;

    public CookieCache() {
        this(CookieSpec.RFC6265);
    }

    public CookieCache(CookieSpec param1) {
        this.compliance = param1;
    }

    public Cookie[] getCookies() {
        if (this.cookies != null) {
            return this.cookies;
        }
        if (this.previousCookies != null && this.scanIndex == this.cookieStrings.size()) {
            this.cookies = this.previousCookies;
        } else {
            this.parseCookies();
        }
        this.previousCookies = this.cookies;
        return this.cookies;
    }

    public void reset() {
        this.cookies = null;
        this.scanIndex = 0;
    }

    public void addCookieString(String param1) {
        if (param1 == null) {
            return;
        }
        if ((param1 = param1.trim()).length() == 0) {
            return;
        }
        if (this.cookieStrings.size() > this.scanIndex) {
            if (param1.equals(this.cookieStrings.get(this.scanIndex))) {
                ++this.scanIndex;
                return;
            }
            while (this.cookieStrings.size() > this.scanIndex) {
                this.cookieStrings.remove(this.scanIndex);
            }
        }
        this.cookies = null;
        this.previousCookies = null;
        this.cookieStrings.add(this.scanIndex++, param1);
    }

    /*
     * Exception decompiling
     */
   public void parseCookies() {
      this.previousCookies = null;
      this.cookies = null;
      ArrayList<Cookie> v1 = new ArrayList<Cookie>();
      int v2 = 0;

      while (this.cookieStrings.size() > this.scanIndex) {
         this.cookieStrings.remove(this.scanIndex);
      }

      StringBuilder v3 = null;

      for (String v5 : this.cookieStrings) {
         String v6 = null;
         Cookie v7 = null;
         boolean v8 = false;
         boolean v9 = false;
         boolean v10 = false;
         boolean v11 = false;
         boolean v12 = false;
         int v13 = -1;
         int v14 = -1;
         int v15 = 0;

         for (int v16 = v5.length(); v15 <= v16; v15++) {
            char v17 = v15 == v16 ? (char)0 : v5.charAt(v15);
            if (v9) {
               if (v11) {
                  v11 = false;
                  if (v17 > 0) {
                     v3.append(v17);
                  } else {
                     v3.setLength(0);
                     v9 = false;
                     v15 += -1;
                  }
               } else {
                  switch (v17) {
                     case '\u0000':
                        v3.setLength(0);
                        v9 = false;
                        v15 += -1;
                        break;
                     case '"':
                        v9 = false;
                        v10 = true;
                        v13 = v15;
                        v14 = -1;
                        break;
                     case '\\':
                        v11 = true;
                        break;
                     default:
                        v3.append(v17);
                  }
               }
            } else if (v8) {
               switch (v17) {
                  case '\t':
                  case ' ':
                     break;
                  case '"':
                     if (v13 < 0) {
                        v13 = v15;
                        v9 = true;
                        if (v3 == null) {
                           v3 = new StringBuilder();
                        }
                        break;
                     }
                  default:
                     if (v10) {
                        int var22 = v15;
                        v15 += -1;
                        v3.append(v5, v13, var22);
                        v9 = true;
                        v10 = false;
                     } else {
                        if (this.compliance == CookieSpec.RFC6265 && this.isInvalidNameChar(v9, v17)) {
                           v12 = true;
                        }

                        if (v13 < 0) {
                           v13 = v15;
                        }

                        v14 = v15;
                     }
                     break;
                  case ',':
                     if (this.compliance != CookieSpec.RFC2965) {
                        if (v10) {
                           int var10003 = v15;
                           v15 += -1;
                           v3.append(v5, v13, var10003);
                           v9 = true;
                           v10 = false;
                        } else {
                           if (v13 < 0) {
                              v13 = v15;
                           }

                           v14 = v15;
                        }
                        break;
                     }
                  case '\u0000':
                  case ';':
                     String v18;
                     if (v10) {
                        v18 = v3.toString();
                        v3.setLength(0);
                        v10 = false;
                     } else if (v13 >= 0) {
                        v18 = v14 >= v13 ? v5.substring(v13, v14 + 1) : v5.substring(v13);
                     } else {
                        v18 = "";
                     }

                     try {
                        if (v6.startsWith("$")) {
                           if (this.compliance == CookieSpec.RFC2965) {
                              String v19 = v6.toLowerCase(Locale.ENGLISH);
                              switch (v19) {
                                 case "$path":
                                    if (v7 != null) {
                                       v7.setPath(v18);
                                    }
                                    break;
                                 case "$domain":
                                    if (v7 != null) {
                                       v7.setDomain(v18);
                                    }
                                    break;
                                 case "$port":
                                    if (v7 != null) {
                                       v7.setComment("$port=" + v18);
                                    }
                                    break;
                                 case "$version":
                                    v2 = Integer.parseInt(v18);
                              }
                           }
                        } else {
                           v7 = new javax.servlet.http.Cookie(v6, v18);
                           if (v2 > 0) {
                              v7.setVersion(v2);
                           }

                           if (!v12) {
                              v1.add(v7);
                           }
                        }
                     } catch (Exception var21) {
                        LOG.debugThrowable(var21);
                     }

                     v6 = null;
                     v13 = -1;
                     v8 = false;
                     v12 = false;
               }
            } else {
               switch (v17) {
                  case '\t':
                  case ' ':
                     break;
                  case ';':
                     v13 = -1;
                     v8 = false;
                     v12 = false;
                     break;
                  case '=':
                     if (v10) {
                        v6 = v3.toString();
                        v3.setLength(0);
                        v10 = false;
                     } else if (v13 >= 0) {
                        v6 = v14 >= v13 ? v5.substring(v13, v14 + 1) : v5.substring(v13);
                     }

                     v13 = -1;
                     v8 = true;
                     break;
                  default:
                     if (v10) {
                        int var23 = v15;
                        v15 += -1;
                        v3.append(v5, v13, var23);
                        v9 = true;
                        v10 = false;
                     } else {
                        if (this.compliance == CookieSpec.RFC6265 && this.isInvalidNameChar(v9, v17)) {
                           v12 = true;
                        }

                        if (v13 < 0) {
                           v13 = v15;
                        }

                        v14 = v15;
                     }
               }
            }
         }
      }

      this.cookies = v1.toArray(new javax.servlet.http.Cookie[0]);
      this.previousCookies = this.cookies;
   }

    public boolean isInvalidNameChar(boolean param1, char param2) {
        if (param1) {
            if (!Character.isISOControl(param2)) return false;
            return true;
        }
        if (Character.isISOControl(param2)) return true;
        if (param2 > '\u007f') return true;
        if (param2 == ',') return true;
        if (param2 != ';') return false;
        return true;
    }
}
