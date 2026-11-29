package com.preemptive.dasho.support.io;

import com.preemptive.dasho.support.text.StringComparison;
import java.io.File;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Objects;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class PathUtilities {
    private static final String[] EMPTY_ARRAY = new String[0];
    public static final String PACKAGE_SEPARATOR = ".";
    private static final char PLATFORM_SEPARATOR = File.separatorChar;
    private static final char NATIVE_SEPARATOR = PathUtilities.isWindows() ? (char)47 : (char)92;
    private static final Pattern IP_ADDRESS_PATTERN = Pattern.compile("^(\\d{1,3})\\.(\\d{1,3})\\.(\\d{1,3})\\.(\\d{1,3})$");
    private static final Pattern HOST_NAME_PATTERN = Pattern.compile("^[a-zA-Z0-9][a-zA-Z0-9-]*$");

    public static boolean isWindows() {
        return PLATFORM_SEPARATOR == '\\';
    }

    private static boolean isSeparator(char param0) {
        if (param0 == '/') return true;
        if (param0 != '\\') return false;
        return true;
    }

    public static String toNativePath(String param0) {
        return PathUtilities.normalizeSeparators(param0, PLATFORM_SEPARATOR, true);
    }

   private static String normalizeSeparators(String param0, char param1, boolean param2) {
      if (param0 == null) {
         return null;
      } else {
         validatePath(param0);
         int v3 = param0.length();
         if (v3 == 0) {
            return param0;
         } else {
            int v4 = indexOfExtension(param0);
            if (v4 < 0) {
               return null;
            } else {
               var v5 = new char[v3 + 2];
               param0.getChars(0, param0.length(), v5, 0);
               int v6 = param1 == PLATFORM_SEPARATOR ? NATIVE_SEPARATOR : PLATFORM_SEPARATOR;

               for (int v7 = 0; v7 < v5.length; v7++) {
                  if (v5[v7] == v6) {
                     v5[v7] = param1;
                  }
               }

               boolean var10 = true;
               if (v5[v3 - 1] != param1) {
                  v5[v3++] = param1;
                  var10 = false;
               }

               for (int v8 = v4 + 1; v8 < v3; v8++) {
                  if (v5[v8] == param1 && v5[v8 - 1] == param1) {
                     System.arraycopy(v5, v8, v5, v8 - 1, v3 - v8);
                     v3 += -1;
                     v8 += -1;
                  }
               }

               for (int var11 = v4 + 1; var11 < v3; var11++) {
                  if (v5[var11] == param1 && v5[var11 - 1] == '.' && (var11 == v4 + 1 || v5[var11 - 2] == param1)) {
                     if (var11 == v3 - 1) {
                        var10 = true;
                     }

                     System.arraycopy(v5, var11 + 1, v5, var11 - 1, v3 - var11);
                     v3 += -2;
                     var11 += -1;
                  }
               }

               label111:
               for (int var12 = v4 + 2; var12 < v3; var12++) {
                  if (v5[var12] == param1 && v5[var12 - 1] == '.' && v5[var12 - 2] == '.' && (var12 == v4 + 2 || v5[var12 - 3] == param1)) {
                     if (var12 == v4 + 2) {
                        return null;
                     }

                     if (var12 == v3 - 1) {
                        var10 = true;
                     }

                     for (int v9 = var12 - 4; v9 >= v4; v9 += -1) {
                        if (v5[v9] == param1) {
                           System.arraycopy(v5, var12 + 1, v5, v9 + 1, v3 - var12);
                           v3 -= var12 - v9;
                           var12 = v9 + 1;
                           continue label111;
                        }
                     }

                     System.arraycopy(v5, var12 + 1, v5, v4, v3 - var12);
                     v3 -= var12 + 1 - v4;
                     var12 = v4 + 1;
                  }
               }

               if (v3 <= 0) {
                  return "";
               } else if (v3 <= v4) {
                  return new String(v5, 0, v3);
               } else {
                  return var10 && param2 ? new String(v5, 0, v3) : new String(v5, 0, v3 - 1);
               }
            }
         }
      }
   }

    public static String getExtension(String param0) {
        if (param0 == null || param0.indexOf(92) == -1) {
            return param0;
        }
        return param0.replace('\\', '/');
    }

    public static int indexOfExtension(String param0) {
        int v42;
        int v32 = 0;
        if (param0 == null) {
            return -1;
        }
        int v1 = param0.length();
        if (v1 == 0) {
            return 0;
        }
        char v2 = param0.charAt(0);
        if (v2 == ':') {
            return -1;
        }
        if (v1 == 1) {
            if (v2 == '~') {
                return 2;
            }
            if (PathUtilities.isSeparator(v2)) return 1;
            return 0;
        }
        if (v2 == '~') {
            v32 = param0.indexOf(47, 1);
            v42 = param0.indexOf(92, 1);
            if (v32 == -1 && v42 == -1) {
                return v1 + 1;
            }
        } else {
            int v5;
            block15: {
                if (v32 == ':') {
                    if ((v2 = Character.toUpperCase(v2)) < 'A' || v2 > 'Z') {
                        if (v2 != '/') return -1;
                        return 1;
                    }
                } else if (PathUtilities.isSeparator((char)v2) && PathUtilities.isSeparator((char)v32)) {
                    v42 = param0.indexOf(47, 2);
                    v5 = param0.indexOf(92, 2);
                    if (v42 == -1) {
                        if (v5 == -1) return -1;
                    }
                    if (v42 == 2) return -1;
                    if (v5 == 2) {
                        return -1;
                    }
                    break block15;
                } else {
                    if (!PathUtilities.isSeparator(v2)) return 0;
                    return 1;
                }
                if (v1 == 2) return 2;
                if (PathUtilities.isSeparator(param0.charAt(2))) return 3;
                return 2;
            }
            v42 = v42 == -1 ? v5 : v42;
            int v6 = Math.min(v42, v5 = v5 == -1 ? v42 : v5) + 1;
            String v7 = param0.substring(2, v6 - 1);
            if (!PathUtilities.isAbsolutePath(v7)) return -1;
            int n = v6;
            return n;
        }
        v32 = v32 == -1 ? v42 : v32;
        v42 = v42 == -1 ? v32 : v42;
        return Math.min(v32, v42) + 1;
    }

    private static void validatePath(String param0) {
        int v1 = param0.length();
        int v2 = 0;
        boolean bl = true;
        do {
            if (!bl || (bl = false) || !true) {
                ++v2;
            }
            if (v2 < v1) continue;
            return;
        } while (param0.charAt(v2) != '\u0000');
        throw new IllegalArgumentException("Null byte present in file/path name. There are no known legitimate use cases for such data, but several injection attacks may use it");
    }

    public static boolean comparePaths(String param0, String param1, boolean param2, StringComparison param3) {
        if (param0 == null || param1 == null) {
            if (param0 != null) return false;
            if (param1 == null) return true;
            return false;
        }
        if (param2) {
            param0 = PathUtilities.toNativePath(param0);
            param1 = PathUtilities.toNativePath(param1);
            Objects.requireNonNull(param0, "Error normalizing one or both of the file names");
            Objects.requireNonNull(param1, "Error normalizing one or both of the file names");
        }
        if (param3 != null) return param3.matches(param0, param1);
        param3 = StringComparison.Sensitive;
        return param3.matches(param0, param1);
    }

    private static boolean isAbsolutePath(String param0) {
        return PathUtilities.isValidHostName(param0) || PathUtilities.isValidName(param0);
    }

    private static boolean isIpAddress(String param0) {
        String v3;
        Matcher v1 = IP_ADDRESS_PATTERN.matcher(param0);
        if (!v1.matches()) return false;
        if (v1.groupCount() != 4) {
            return false;
        }
        int v2 = 1;
        boolean bl = true;
        do {
            if (!bl || (bl = false) || !true) {
                ++v2;
            }
            if (v2 > 4) return true;
            v3 = v1.group(v2);
            int v4 = Integer.parseInt(v3);
            if (v4 <= 255) continue;
            return false;
        } while (v3.length() <= 1 || !v3.startsWith("0"));
        return false;
    }

   private static boolean isValidHostName(String param0) {
      boolean v1 = param0.contains("::");
      if (v1 && param0.indexOf("::") != param0.lastIndexOf("::")) {
         return false;
      } else if ((!param0.startsWith(":") || param0.startsWith("::")) && (!param0.endsWith(":") || param0.endsWith("::"))) {
         var v2 = param0.split(":");
         if (v1) {
            var v3 = new ArrayList<>(Arrays.asList(v2));
            if (param0.endsWith("::")) {
               v3.add("");
            } else if (param0.startsWith("::") && !v3.isEmpty()) {
               v3.remove(0);
            }

            v2 = v3.toArray(EMPTY_ARRAY);
         }

         if (v2.length > 8) {
            return false;
         } else {
            var var9 = 0;
            int v4 = 0;

            for (int v5 = 0; v5 < v2.length; v5++) {
               var v6 = v2[v5];
               if (v6.length() == 0) {
                  if (++v4 > 1) {
                     return false;
                  }
               } else {
                  v4 = 0;
                  if (v5 == v2.length - 1 && v6.contains(".")) {
                     if (!isIpAddress(v6)) {
                        return false;
                     }

                     var9 += 2;
                     continue;
                  }

                  if (v6.length() > 4) {
                     return false;
                  }

                  int v7;
                  try {
                     v7 = Integer.parseInt(v6, 16);
                  } catch (NumberFormatException var8) {
                     return false;
                  }

                  if (v7 < 0 || v7 > 65535) {
                     return false;
                  }
               }

               var9++;
            }

            return var9 <= 8 && (var9 >= 8 || v1);
         }
      } else {
         return false;
      }
   }

    private static boolean isValidName(String param0) {
        String[] v1 = param0.split("\\.", -1);
        int v2 = 0;
        boolean bl = true;
        do {
            if (!bl || (bl = false) || !true) {
                ++v2;
            }
            if (v2 >= v1.length) return true;
            if (v1[v2].length() != 0) continue;
            if (v2 == v1.length - 1) return true;
            return false;
        } while (HOST_NAME_PATTERN.matcher(v1[v2]).matches());
        return false;
    }
}
