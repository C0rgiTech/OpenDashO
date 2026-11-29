package com.preemptive.dasho;

import com.preemptive.dasho.Platform;
import com.preemptive.dasho.PropertyTextProvider;
import com.preemptive.dasho.StringKeyMapper;
import com.preemptive.exception.PropertyException;
import com.preemptive.exception.UnsupportedPropertyException;
import java.text.DateFormat;
import java.text.SimpleDateFormat;
import java.util.Arrays;
import java.util.Collections;
import java.util.Date;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Properties;
import java.util.Set;
import java.util.regex.Pattern;
import java.util.regex.PatternSyntaxException;

public class PropertyResolver
implements StringKeyMapper {
    private final PropertyResolver parent;
    private final HashMap<String, PropertyTextProvider> customProperties = new HashMap();
    private final Platform environment;
    public static final Set<String> JDK_HOME_KEYS = Collections.unmodifiableSet(new HashSet<String>(Arrays.asList("JDK_HOME", "JAVA_HOME")));
    private final Properties properties = new Properties();

    public PropertyResolver(Platform param1) {
        this(null, null, param1);
    }

    public PropertyResolver(PropertyResolver param1, Platform param2) {
        this(param1, null, param2);
    }

    public PropertyResolver(PropertyResolver param1, PropertyResolver param2, Platform param3) {
        this.parent = param1;
        if (param2 != null) {
            this.setProperties(param2.properties);
            this.customProperties.putAll(param2.customProperties);
        }
        this.environment = param3;
    }

    public void setCustomProperty(String param1, PropertyTextProvider param2) {
        if (param1 != null && param1.length() != 0 && param2 != null) {
            this.customProperties.put(param1, param2);
            return;
        }
        throw new IllegalArgumentException();
    }

    public void setProperties(Properties param1) {
        this.properties.clear();
        if (param1 != null) {
            this.properties.putAll((Map<?, ?>)param1);
        }
    }

    public void setProperty(String param1, String param2) {
        this.properties.setProperty(param1, param2);
    }

    public String resolve(String param1) {
        return this.resolveProperty(param1, Collections.emptySet());
    }

    public String resolveProperty(String param1, Set<String> param2) {
        return this.resolveReference(param1, null, 0, param1, new HashSet<String>(), param2);
    }

    @Override
    public String getProperty(String param1) {
        return this.expandRecursively(param1, new HashSet<String>(), Collections.emptySet());
    }

    public String getProperty(String param1, Set<String> param2) {
        return this.expandRecursively(param1, new HashSet<String>(), param2);
    }

   private final String expandRecursively(String param1, Set<String> param2, Set<String> param3) {
      if (param1 != null && param1.length() != 0 && param1.contains("${")) {
         var v4 = new StringBuilder();
         var v5 = new StringBuilder();
         int v6 = param1.length();
         int v7 = -1;
         int v8 = 0;
         int v9 = 0;

         while (v9 >= 0) {
            switch (v9) {
               case 0:
                  if (v8 >= v6) {
                     v9 = -1;
                  } else {
                     int var12 = param1.charAt(v8++);
                     if (var12 == '$') {
                        v7 = v8;
                        v9 = 10;
                     } else {
                        v4.append(var12);
                     }
                  }
                  break;
               case 10:
                  if (v8 >= v6) {
                     v4.append('$');
                     v9 = -1;
                  } else {
                     v5.delete(0, v5.length());
                     int var11 = param1.charAt(v8++);
                     if (var11 == '{') {
                        v9 = 11;
                     } else {
                        v4.append('$');
                        v4.append(var11);
                        v9 = 0;
                     }
                  }
                  break;
               case 11:
                  if (v8 >= v6) {
                     throw new PropertyException("Unclosed variable reference", v7, param1);
                  }

                  int v10 = param1.charAt(v8++);
                  switch (v10) {
                     case '\\':
                        if (v8 >= v6) {
                           throw new PropertyException("Dangling \\", v8 - 1, param1);
                        }

                        if (param1.charAt(v8) == '}') {
                           v5.append('}');
                           v8++;
                        } else {
                           v5.append(v10);
                        }
                        continue;
                     case '}':
                        v4.append(this.expandVariable(v5.toString(), v7 + 1, param1, param2, param3));
                        v9 = 0;
                        continue;
                     default:
                        v5.append(v10);
                        continue;
                  }
               default:
                  assert false : v9;
            }
         }

         return v4.toString();
      } else {
         return param1;
      }
    }

   private final String expandVariable(String param1, int param2, String param3, Set<String> param4, Set<String> param5) {
      assert param1 != null;

      assert param2 >= 0;

      int v6 = 0;
      var v7 = param1;
      String v8 = null;
      String v9 = null;
      int v10 = -1;
      String v11 = null;
      int v12 = findModifierIndex(param1);
      if (v12 >= 0) {
         label100:
         switch (param1.charAt(v12)) {
            case '#':
            case '%':
               v6 = param1.charAt(v12) + 2560;
               v10 = v12 + 1;
               v9 = param1.substring(v10);
               v10 += param2;
               v7 = param1.substring(0, v12);
               v11 = "";
               break;
            case '/':
               v10 = v12 + 1;
               var v13 = param1.substring(v10);
               if (v13.isEmpty()) {
                  throw new PropertyException("Missing pattern", param2 + v12, param3);
               }

               v7 = param1.substring(0, v12);
               int v14 = v13.charAt(0);
               switch (v14) {
                  case '#':
                  case '%':
                  case '/':
                     v6 = v14 + 2560;
                     v13 = v13.substring(1);
                     v10++;
                     break;
                  default:
                     v6 = 2351;
               }

               int v15 = v13.indexOf(47);
               if (v15 < 0) {
                  throw new PropertyException("Missing replacement pattern", param2 + v12, param3);
               }

               v9 = v13.substring(0, v15);
               v11 = v13.substring(v15 + 1);
               v10 += param2;
               break;
            case ':':
               if (param1.length() > 1 && v12 >= param1.length() - 1) {
                  throw new PropertyException("Missing modifier following :", param2 + v12, param3);
               }

               int var16 = param1.charAt(v12 + 1);
               switch (var16) {
                  case '+':
                  case '-':
                  case '=':
                  case '?':
                     v6 = var16 + 2048;
                     v8 = param1.substring(v12 + 2);
                     v7 = param1.substring(0, v12);
                     break label100;
                  default:
                     throw new PropertyException("Invalid modifier following :", param2 + v12 + 1, param3);
               }
            default:
               assert false : param1.charAt(v12);
         }
      }

      if (v7.length() < 1) {
         throw new PropertyException("Blank variable name", param2, param3);
      } else {
         String var21;
         if (v7.charAt(0) == '!') {
            v7 = v7.substring(1);
            var21 = this.resolveReference(v7, "", param2, param3, param4, param5);
            var21 = var21.length() == 0 ? null : this.resolveReference(var21, null, param2, param3, param4, param5);
         } else {
            var21 = this.resolveReference(v7, null, param2, param3, param4, param5);
         }

         switch (v6) {
            case 0:
               if (isEmpty(var21)) {
                  var21 = "${" + param1 + "}";
               }
               break;
            case 2091:
               if (!isEmpty(var21)) {
                  var21 = v8;
               }
               break;
            case 2093:
            case 2109:
               if (isEmpty(var21)) {
                  var21 = v8;
               }
               break;
            case 2111:
               if (isEmpty(var21)) {
                  throw new RuntimeException(v8);
               }
               break;
            case 2351:
               if (isEmpty(var21)) {
                  var21 = "${" + param1 + "}";
               } else if (v9 != null && v9.length() > 0) {
                  var21 = compilePattern(v6, v9, v10, param3).matcher(var21).replaceFirst(v11);
               }
               break;
            case 2595:
            case 2597:
               if (isEmpty(var21)) {
                  var21 = "${" + param1 + "}";
               } else if (v9 != null) {
                  var21 = compilePattern(v6, v9, v10, param3).matcher(var21).replaceFirst(v11);
               }
               break;
            case 2607:
               if (isEmpty(var21)) {
                  var21 = "${" + param1 + "}";
               } else if (v9 != null && v9.length() > 0) {
                  var21 = compilePattern(v6, v9, v10, param3).matcher(var21).replaceAll(v11);
               }
               break;
            default:
               assert false : v6;
         }

         return var21 == null ? "" : var21;
      }
   }

    private final String resolveReference(String param1, String param2, int param3, String param4, Set<String> param5, Set<String> param6) {
        if (param5.contains(param1)) {
            throw new PropertyException("Recursive definition", param3, param4);
        }
        String v7;
        try {
            param5.add(param1);
            v7 = this.expandRecursively(this.lookupValue(param1, param2, param3, param4, param6), param5, param6);
        }
        catch (RuntimeException | Error v82) {
            param5.remove(param1);
            throw v82;
        }
        param5.remove(param1);
        return v7;
    }

    private static boolean isEmpty(String param0) {
        if (param0 == null) return true;
        if (param0.length() != 0) return false;
        return true;
    }

   private static int findModifierIndex(String param0) {
      boolean v1 = false;

      for (int v2 = 0; v2 < param0.length(); v2++) {
         int v3 = param0.charAt(v2);
         if (v1) {
            if (v3 == ']') {
               v1 = false;
            }
         } else if (v3 == '[') {
            v1 = true;
         } else if (v3 == '/' || v3 == ':' || v3 == '#' || v3 == '%') {
            return v2;
         }
      }

      return -1;
   }

    private static Pattern compilePattern(int param0, String param1, int param2, String param3) {
        String v4 = param0 == 2595 ? "^" : "";
        String v5 = param0 == 2597 ? "$" : "";
        try {
            return Pattern.compile(v4 + param1 + v5);
        }
        catch (PatternSyntaxException v6) {
            throw new PropertyException(v6.getDescription(), param2 + -v4.length() + Math.max(0, v6.getIndex()), param3);
        }
    }

    private final String lookupValue(String param1, String param2, int param3, String param4, Set<String> param5) {
        String string;
        String v6;
        if (param1.startsWith("tstamp[") && param1.endsWith("]")) {
            v6 = this.formatTimestamp(param1.substring(7, param1.length() - 1), param3 + 7, param4);
        } else if (param1.equals("tstamp")) {
            v6 = this.formatTimestamp(null, param3, param4);
        } else if (param1.startsWith("env.") && param1.length() > 4) {
            v6 = this.environment.getNativePath(param1.substring(4));
        } else if (param1.startsWith("sys.") && param1.length() > 4) {
            v6 = this.environment.resolvePath(param1.substring(4));
        } else {
            PropertyTextProvider v7 = param5.contains(param1) ? null : this.customProperties.get(param1);
            if (v7 != null) {
                try {
                    v6 = v7.getText();
                }
                catch (UnsupportedPropertyException v8) {
                    throw new PropertyException(v8, v8.getDetailedMessage(), param3, param4);
                }
            } else {
                v6 = this.environment.resolvePath(param1);
                if (v6 == null && (v6 = this.environment.getNativePath(param1)) == null && (v6 = this.properties.getProperty(param1)) == null && this.parent != null) {
                    v6 = this.parent.lookupValue(param1, param2, param3, param4, param5);
                }
            }
        }
        if (v6 != null) {
            string = v6;
            return string;
        }
        string = param2;
        return string;
    }

    private final String formatTimestamp(String param1, int param2, String param3) {
        if (param1 == null || param1.length() == 0) {
            return DateFormat.getDateInstance().format(new Date());
        }
        try {
            return new SimpleDateFormat(param1).format(new Date());
        }
        catch (IllegalArgumentException v4) {
            throw new PropertyException(v4, param2, param3);
        }
    }

    public static String escapeBraces(String param0) {
        return param0 == null ? null : param0.replace("}", "\\}");
    }
}

