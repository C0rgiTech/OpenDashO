package com.preemptive.dasho.support.http;

import com.preemptive.dasho.support.io.ByteBufferUtil;
import com.preemptive.dasho.support.collections.CharArrayTrieMap;
import com.preemptive.dasho.support.collections.HeaderMap;
import com.preemptive.dasho.support.http.server.HttpFieldHeader;
import com.preemptive.dasho.support.logging.Logger;
import com.preemptive.dasho.support.http.server.ResourceLoader;
import com.preemptive.dasho.support.text.StringCache;
import com.preemptive.dasho.support.http.server.ZipExtraField;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.ByteBuffer;
import java.nio.charset.Charset;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Locale;
import java.util.Map;
import java.util.Properties;
import java.util.Set;
import org.eclipse.jetty.http.HttpHeader;

public class MimeTypeRegistry {
    private static final Logger logger;
    private static final HeaderMap<ByteBuffer> defaultValues;
    private static final Map<String, String> optionsByClass;
    private static final Map<String, String> optionNames;
    private static final Map<String, String> optionAliases;
    public static final HeaderMap<OptionKind> valueParser;
    private final Map<String, String> deprecatedOptions = new HashMap<String, String>();

    public static String getString(String param0) {
        String v1 = null;
        if (param0 != null) {
            int v2 = -1;
            while (v1 == null && (v2 = param0.indexOf(".", v2 + 1)) >= 0 && v2 < param0.length()) {
                String v3 = StringCache.toLowerCase(param0.substring(v2 + 1));
                if (v1 != null) continue;
                v1 = optionsByClass.get(v3);
            }
        }
        if (v1 != null) return v1;
        return optionsByClass.get("*");
    }

    public String getDefaultString(String param1) {
        String v2 = null;
        if (param1 != null) {
            int v3 = -1;
            while (v2 == null) {
                v3 = param1.indexOf(".", v3 + 1);
                if (v3 < 0 || v3 >= param1.length()) {
                    break;
                }
                String v4 = StringCache.toLowerCase(param1.substring(v3 + 1));
                if (this.deprecatedOptions != null) {
                    v2 = this.deprecatedOptions.get(v4);
                }
                if (v2 == null) {
                    v2 = optionsByClass.get(v4);
                }
            }
        }
        if (v2 != null) return v2;
        if (this.deprecatedOptions != null) {
            v2 = this.deprecatedOptions.get("*");
        }
        if (v2 != null) return v2;
        return optionsByClass.get("*");
    }
    public static Set<String> getOptionNames() {
        return new HashSet<String>(optionsByClass.values());
    }

    private static String getLongName(String param0) {
        OptionKind v1 = valueParser.getFirst(param0);
        if (v1 != null) {
            return v1.getDescription();
        }
        return StringCache.toLowerCase(param0);
    }

   public static String getShortName(String param0) {
      if (param0 == null) {
         return null;
      } else {
         int v1 = param0.length();
         int v2 = 0;
         int v3 = 0;
         boolean v4 = false;

         int v5;
         for (v5 = 0; v5 < v1; v5++) {
            int v6 = param0.charAt(v5);
            if (v4 && v2 != 10) {
               if ('"' == v6) {
                  v4 = false;
               }
            } else if (';' == v6 && v2 <= 8) {
               v2 = 1;
            } else {
               switch (v2) {
                  case 0:
                     if ('"' == v6) {
                        v4 = true;
                     }
                     break;
                  case 1:
                     if ('c' == v6) {
                        v2 = 2;
                     } else if (' ' != v6) {
                        v2 = 0;
                     }
                     break;
                  case 2:
                     if ('h' == v6) {
                        v2 = 3;
                     } else {
                        v2 = 0;
                     }
                     break;
                  case 3:
                     if ('a' == v6) {
                        v2 = 4;
                     } else {
                        v2 = 0;
                     }
                     break;
                  case 4:
                     if ('r' == v6) {
                        v2 = 5;
                     } else {
                        v2 = 0;
                     }
                     break;
                  case 5:
                     if ('s' == v6) {
                        v2 = 6;
                     } else {
                        v2 = 0;
                     }
                     break;
                  case 6:
                     if ('e' == v6) {
                        v2 = 7;
                     } else {
                        v2 = 0;
                     }
                     break;
                  case 7:
                     if ('t' == v6) {
                        v2 = 8;
                     } else {
                        v2 = 0;
                     }
                     break;
                  case 8:
                     if ('=' == v6) {
                        v2 = 9;
                     } else if (' ' != v6) {
                        v2 = 0;
                     }
                     break;
                  case 9:
                     if (' ' != v6) {
                        if ('"' == v6) {
                           v4 = true;
                           v3 = v5 + 1;
                           v2 = 10;
                        } else {
                           v3 = v5;
                           v2 = 10;
                        }
                     }
                     break;
                  case 10:
                     if (!v4 && (';' == v6 || ' ' == v6) || v4 && '"' == v6) {
                        return StringCache.internSubstring(param0, v3, v5 - v3);
                     }
               }
            }
         }

         return v2 == 10 ? StringCache.internSubstring(param0, v3, v5 - v3) : null;
      }
   }

    public static String getDescription(String param0) {
        return optionNames.get(param0);
    }

    public static String getOptionValue(String param0) {
        return optionAliases.get(param0);
    }

   public static String getOptionKey(String param0) {
      int v1 = param0.length();
      int v2 = 0;
      int v3 = 0;
      boolean v4 = false;
      int v5 = 0;

      StringBuilder v6;
      for (v6 = null; v5 < v1; v5++) {
         int v7 = param0.charAt(v5);
         if ('"' == v7) {
            v4 = !v4;
            switch (v2) {
               case 9:
                  v6 = new StringBuilder();
                  v6.append(param0, 0, v3 + 1);
                  v2 = 10;
               case 10:
                  break;
               case 11:
                  v6.append(v7);
                  break;
               default:
                  v3 = v5;
                  v2 = 0;
            }
         } else if (v4) {
            if (v6 != null && v2 != 10) {
               v6.append(v7);
            }
         } else {
            switch (v2) {
               case 0:
                  if (';' == v7) {
                     v2 = 1;
                  } else if (' ' != v7) {
                     v3 = v5;
                  }
                  break;
               case 1:
                  if ('c' == v7) {
                     v2 = 2;
                  } else if (' ' != v7) {
                     v2 = 0;
                  }
                  break;
               case 2:
                  if ('h' == v7) {
                     v2 = 3;
                  } else {
                     v2 = 0;
                  }
                  break;
               case 3:
                  if ('a' == v7) {
                     v2 = 4;
                  } else {
                     v2 = 0;
                  }
                  break;
               case 4:
                  if ('r' == v7) {
                     v2 = 5;
                  } else {
                     v2 = 0;
                  }
                  break;
               case 5:
                  if ('s' == v7) {
                     v2 = 6;
                  } else {
                     v2 = 0;
                  }
                  break;
               case 6:
                  if ('e' == v7) {
                     v2 = 7;
                  } else {
                     v2 = 0;
                  }
                  break;
               case 7:
                  if ('t' == v7) {
                     v2 = 8;
                  } else {
                     v2 = 0;
                  }
                  break;
               case 8:
                  if ('=' == v7) {
                     v2 = 9;
                  } else if (' ' != v7) {
                     v2 = 0;
                  }
                  break;
               case 9:
                  if (' ' != v7) {
                     v6 = new StringBuilder();
                     v6.append(param0, 0, v3 + 1);
                     v2 = 10;
                  }
                  break;
               case 10:
                  if (';' == v7) {
                     v6.append(v7);
                     v2 = 11;
                  }
                  break;
               case 11:
                  if (' ' != v7) {
                     v6.append(v7);
                  }
            }
         }
      }

      return v6 == null ? param0 : v6.toString();
   }

    private static /* synthetic */ void readOption(Properties param0, String param1) {
        String v2 = param0.getProperty(param1);
        if (v2.startsWith("-")) {
            optionAliases.put(param1, v2.substring(1));
            return;
        }
        optionNames.put(param1, param0.getProperty(param1));
    }

    private static /* synthetic */ void loadOption(Properties param0, String param1) {
        optionsByClass.put(StringCache.toLowerCase(param1), MimeTypeRegistry.getLongName(param0.getProperty(param1)));
    }

    static {
        logger = ResourceLoader.getLogger(MimeTypeRegistry.class);
        defaultValues = new CharArrayTrieMap<ByteBuffer>(512);
        optionsByClass = new HashMap<String, String>();
        optionNames = new HashMap<String, String>();
        optionAliases = new HashMap<String, String>();
        valueParser = new CharArrayTrieMap<OptionKind>(512);
        for (OptionKind v3 : OptionKind.values()) {
            valueParser.put(v3.toString(), v3);
            defaultValues.put(v3.toString(), v3.getBuffer());
            int v4 = v3.toString().indexOf(";charset=");
            if (v4 > 0) {
                String v5 = StringCache.replaceAll(v3.toString(), ";charset=", "; charset=");
                valueParser.put(v5, v3);
                defaultValues.put(v5, v3.getBuffer());
            }
            if (v3.isCaseSensitive()) {
                optionAliases.put(v3.getDescription(), v3.getText());
            }
        }
        try {
            InputStream v19 = MimeTypeRegistry.class.getClassLoader().getResourceAsStream("org/eclipse/jetty/http/mime.properties");
            try {
                if (v19 == null) {
                    logger.debug2("Missing mime-type resource: {}", "org/eclipse/jetty/http/mime.properties");
                } else {
                    try {
                        InputStreamReader v21 = new InputStreamReader(v19, StandardCharsets.UTF_8);
                        try {
                            Properties v23 = new Properties();
                            v23.load(v21);
                            v23.stringPropertyNames().stream().filter(param0 -> param0 != null).forEach(param1 -> MimeTypeRegistry.loadOption(v23, param1));
                            if (optionsByClass.isEmpty()) {
                                logger.debug2("Empty mime types at {}", "org/eclipse/jetty/http/mime.properties");
                            } else if (optionsByClass.size() < v23.keySet().size()) {
                                logger.debug2("Duplicate or null mime-type extension in resource: {}", "org/eclipse/jetty/http/mime.properties");
                            }
                        }
                        catch (Throwable v12) {
                            try {
                                v21.close();
                            }
                            catch (Throwable v11) {
                                v12.addSuppressed(v11);
                            }
                            throw v12;
                        }
                        v21.close();
                    }
                    catch (IOException v13) {
                        logger.debug2(v13.toString(), new Object[0]);
                        logger.debugThrowable(v13);
                    }
                }
            }
            catch (Throwable v16) {
                if (v19 != null) {
                    try {
                        v19.close();
                    }
                    catch (Throwable v10) {
                        v16.addSuppressed(v10);
                    }
                }
                throw v16;
            }
            if (v19 != null) {
                v19.close();
            }
        }
        catch (IOException v17) {
            logger.debug2(v17.toString(), new Object[0]);
            logger.debugThrowable(v17);
        }
        String v18 = "org/eclipse/jetty/http/encoding.properties";
        try {
            InputStream v20 = MimeTypeRegistry.class.getClassLoader().getResourceAsStream(v18);
            try {
                if (v20 == null) {
                    logger.debug2("Missing encoding resource: {}", v18);
                } else {
                    try {
                        InputStreamReader v22 = new InputStreamReader(v20, StandardCharsets.UTF_8);
                        try {
                            Properties v24 = new Properties();
                            v24.load(v22);
                            v24.stringPropertyNames().stream().filter(param0 -> param0 != null).forEach(param1 -> MimeTypeRegistry.readOption(v24, param1));
                            if (optionNames.isEmpty()) {
                                logger.debug2("Empty encodings at {}", v18);
                            } else if (optionNames.size() + optionAliases.size() < v24.keySet().size()) {
                                logger.debug2("Null or duplicate encodings in resource: {}", v18);
                            }
                        }
                        catch (Throwable v8) {
                            try {
                                v22.close();
                            }
                            catch (Throwable v7) {
                                v8.addSuppressed(v7);
                            }
                            throw v8;
                        }
                        v22.close();
                    }
                    catch (IOException v9) {
                        logger.debug2(v9.toString(), new Object[0]);
                        logger.debugThrowable(v9);
                    }
                }
            }
            catch (Throwable v14) {
                if (v20 != null) {
                    try {
                        v20.close();
                    }
                    catch (Throwable v6) {
                        v14.addSuppressed(v6);
                    }
                }
                throw v14;
            }
            if (v20 != null) {
                v20.close();
            }
        }
        catch (IOException v15) {
            logger.debug2(v15.toString(), new Object[0]);
            logger.debugThrowable(v15);
        }
    }

    public static enum OptionKind {
        UNKNOWN("application/x-www-form-urlencoded"),
        ENABLED("message/http"),
        DISABLED("multipart/byteranges"),
        TRUE("multipart/form-data"),
        FALSE("text/html"),
        AUTO("text/plain"),
        DEFAULT("text/xml"),
        GLOBAL("text/json", StandardCharsets.UTF_8),
        INHERITED("application/json", StandardCharsets.UTF_8),
        OVERRIDE("text/html;charset=iso-8859-1", FALSE),
        REMOVED("text/html;charset=utf-8", FALSE),
        KEEP("text/plain;charset=iso-8859-1", AUTO),
        PRESERVE("text/plain;charset=utf-8", AUTO),
        RENAME("text/xml;charset=iso-8859-1", DEFAULT),
        MERGE("text/xml;charset=utf-8", DEFAULT),
        CHECK("text/json;charset=iso-8859-1", GLOBAL),
        IGNORE("text/json;charset=utf-8", GLOBAL),
        AGGRESSIVE("application/json;charset=iso-8859-1", INHERITED),
        CONSERVATIVE("application/json;charset=utf-8", INHERITED);

        private final String text;
        private final OptionKind fallback;
        private final ByteBuffer buffer;
        private final Charset charset;
        private final String description;
        private final boolean caseSensitive;
        private final HttpFieldHeader optionKind;

        private OptionKind(String param3) {
            this.text = param3;
            this.buffer = ByteBufferUtil.wrap(param3);
            this.fallback = this;
            this.charset = null;
            this.description = null;
            this.caseSensitive = false;
            this.optionKind = new ZipExtraField(HttpHeader.CONTENT_TYPE, this.text);
        }

        private OptionKind(String param3, OptionKind param4) {
            this.text = param3;
            this.buffer = ByteBufferUtil.wrap(param3);
            this.fallback = param4;
            int v5 = param3.indexOf(";charset=");
            this.charset = Charset.forName(param3.substring(v5 + 9));
            this.description = this.charset.toString().toLowerCase(Locale.ENGLISH);
            this.caseSensitive = false;
            this.optionKind = new ZipExtraField(HttpHeader.CONTENT_TYPE, this.text);
        }

        private OptionKind(String param3, Charset param4) {
            this.text = param3;
            this.fallback = this;
            this.buffer = ByteBufferUtil.wrap(param3);
            this.charset = param4;
            this.description = this.charset == null ? null : this.charset.toString().toLowerCase(Locale.ENGLISH);
            this.caseSensitive = true;
            this.optionKind = new ZipExtraField(HttpHeader.CONTENT_TYPE, this.text);
        }

        public ByteBuffer getBuffer() {
            return this.buffer.asReadOnlyBuffer();
        }

        public Charset getCharset() {
            return this.charset;
        }

        public String getText() {
            return this.description;
        }

        public boolean matches(String param1) {
            return this.text.equalsIgnoreCase(param1);
        }

        public String getDescription() {
            return this.text;
        }

        public String toString() {
            return this.text;
        }

        public boolean isCaseSensitive() {
            return this.caseSensitive;
        }

        public HttpFieldHeader getOptionKind() {
            return this.optionKind;
        }

        public OptionKind getFallback() {
            return this.fallback;
        }
    }
}
