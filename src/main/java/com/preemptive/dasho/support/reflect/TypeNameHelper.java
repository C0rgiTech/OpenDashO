package com.preemptive.dasho.support.reflect;

import com.preemptive.dasho.support.logging.Logger;
import com.preemptive.dasho.support.http.server.ResourceLoader;
import com.preemptive.dasho.support.text.StringCache;
import java.io.IOException;
import java.lang.reflect.Method;
import java.net.URI;
import java.net.URISyntaxException;
import java.net.URL;
import java.security.AccessController;
import java.security.CodeSource;
import java.security.PrivilegedAction;
import java.security.ProtectionDomain;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.function.Function;

public class TypeNameHelper {
    private static final Logger packageNameCache;
    public static final Class<?>[] typeCodeMap;
    private static final HashMap<String, Class<?>> descriptorCache;
    private static final HashMap<Class<?>, String> typeNameCache;
    private static final HashMap<Class<?>, Method> hexChars;
    private static final List<Function<Class<?>, URI>> primitiveNames;
    private static final Function<Class<?>, URI> classNameCache;

    public static <T> List<T> arrayToList(T[] param0) {
        if (param0 == null) {
            return Collections.emptyList();
        }
        return Arrays.asList(param0);
    }

    public static String getClassName(Class<?> param0) {
        return TypeNameHelper.qualifyName(param0.getName());
    }

    public static String qualifyName(String param0) {
        return StringCache.replaceChar(param0, '.', '/').concat(".class");
    }

    public static int hashName(String param0, int param1, int param2, int param3) throws NumberFormatException {
        int v4 = 0;
        if (param2 < 0) {
            param2 = param0.length() - param1;
        }
        int v5 = 0;
        while (v5 < param2) {
            char v6 = param0.charAt(param1 + v5);
            int v7 = TypeNameHelper.byteToChar(v6);
            if (v7 < 0) throw new NumberFormatException(param0.substring(param1, param1 + param2));
            if (v7 >= param3) {
                throw new NumberFormatException(param0.substring(param1, param1 + param2));
            }
            v4 = v4 * param3 + v7;
            ++v5;
        }
        return v4;
    }

    public static byte toSignedByte(byte param0) {
        byte v1 = (byte)((param0 & 0x1F) + (param0 >> 6) * 25 - 16);
        if (v1 < 0 || v1 > 15) {
            throw new NumberFormatException("!hex " + param0);
        }
        return v1;
    }

    public static int charToByte(char param0) {
        int v1 = (param0 & 0x1F) + (param0 >> 6) * 25 - 16;
        if (v1 >= 0 && v1 <= 15) {
            return v1;
        }
        throw new NumberFormatException("!hex " + param0);
    }

    public static int byteToChar(int param0) {
        int v1 = (param0 & 0x1F) + (param0 >> 6) * 25 - 16;
        if (v1 >= 0 && v1 <= 15) {
            return v1;
        }
        throw new NumberFormatException("!hex " + param0);
    }

    public static void appendHexByte(byte param0, Appendable param1) {
        try {
            int v2 = 0xF & (0xF0 & param0) >> 4;
            param1.append((char)((v2 > 9 ? 55 : 48) + v2));
            v2 = 0xF & param0;
            param1.append((char)((v2 > 9 ? 55 : 48) + v2));
            return;
        }
        catch (IOException v2) {
            throw new RuntimeException(v2);
        }
    }

    public static String toHexString(byte param0) {
        return TypeNameHelper.toHexStringRange(new byte[]{param0}, 0, 1);
    }

    public static String toHexStringRange(byte[] param0, int param1, int param2) {
        StringBuilder v3 = new StringBuilder();
        int v4 = param1;
        while (true) {
            int v6;
            if (v4 < param1 + param2) {
                int v5 = 0xFF & param0[v4];
                v6 = 48 + v5 / 16 % 16;
                if (v6 > 57) {
                    v6 = 65 + (v6 - 48 - 10);
                }
                v3.append((char)v6);
                v6 = 48 + v5 % 16;
                if (v6 > 57) {
                    v6 = 97 + (v6 - 48 - 10);
                }
            } else {
                return v3.toString();
            }
            v3.append((char)v6);
            ++v4;
        }
    }

    public static URI getClassLoaderLocation(Class<?> param0) {
        return TypeNameHelper.getClassUri(param0, param0.getClassLoader());
    }

    public static URI getSystemClassLoaderLocation(Class<?> param0) {
        return TypeNameHelper.getClassUri(param0, ClassLoader.getSystemClassLoader());
    }

   public static URI getClassUri(Class<?> param0, ClassLoader param1) {
      if (param1 == null) {
         return null;
      } else {
         try {
            var v2 = getClassName(param0);
            if (param1 != null) {
               var v3 = param1.getResource(v2);
               if (v3 != null) {
                  var v4 = v3.toURI();
                  var v5 = v4.toASCIIString();
                  if (v5.startsWith("jar:file:")) {
                     v5 = v5.substring(4);
                     int v6 = v5.indexOf("!/");
                     if (v6 > 0) {
                        return URI.create(v5.substring(0, v6));
                     }
                  }

                  return v4;
               }
            }
         } catch (URISyntaxException var7) {
         }

         return null;
      }
   }

    public static URI getCodeSourceLocation(Class<?> param0) {
        try {
            ProtectionDomain v1 = (ProtectionDomain)AccessController.doPrivileged((PrivilegedAction<ProtectionDomain>)(() -> param0.getProtectionDomain()));
            if (v1 == null) return null;
            CodeSource v2 = v1.getCodeSource();
            if (v2 == null) return null;
            URL v3 = v2.getLocation();
            if (v3 == null) return null;
            return v3.toURI();
        }
        catch (URISyntaxException uRISyntaxException) {
            return null;
        }
    }

    public static URI getModuleLocation(Class<?> param0) {
        if (classNameCache != null) {
            return classNameCache.apply(param0);
        }
        return null;
    }

    static {
        Object v02;
        Function<Class<?>, URI> v02f;
        block5: {
            packageNameCache = ResourceLoader.getLogger(TypeNameHelper.class);
            typeCodeMap = new Class[0];
            descriptorCache = new HashMap();
            descriptorCache.put("boolean", Boolean.TYPE);
            descriptorCache.put("byte", Byte.TYPE);
            descriptorCache.put("char", Character.TYPE);
            descriptorCache.put("double", Double.TYPE);
            descriptorCache.put("float", Float.TYPE);
            descriptorCache.put("int", Integer.TYPE);
            descriptorCache.put("long", Long.TYPE);
            descriptorCache.put("short", Short.TYPE);
            descriptorCache.put("void", Void.TYPE);
            descriptorCache.put("java.lang.Boolean.TYPE", Boolean.TYPE);
            descriptorCache.put("java.lang.Byte.TYPE", Byte.TYPE);
            descriptorCache.put("java.lang.Character.TYPE", Character.TYPE);
            descriptorCache.put("java.lang.Double.TYPE", Double.TYPE);
            descriptorCache.put("java.lang.Float.TYPE", Float.TYPE);
            descriptorCache.put("java.lang.Integer.TYPE", Integer.TYPE);
            descriptorCache.put("java.lang.Long.TYPE", Long.TYPE);
            descriptorCache.put("java.lang.Short.TYPE", Short.TYPE);
            descriptorCache.put("java.lang.Void.TYPE", Void.TYPE);
            descriptorCache.put("java.lang.Boolean", Boolean.class);
            descriptorCache.put("java.lang.Byte", Byte.class);
            descriptorCache.put("java.lang.Character", Character.class);
            descriptorCache.put("java.lang.Double", Double.class);
            descriptorCache.put("java.lang.Float", Float.class);
            descriptorCache.put("java.lang.Integer", Integer.class);
            descriptorCache.put("java.lang.Long", Long.class);
            descriptorCache.put("java.lang.Short", Short.class);
            descriptorCache.put("Boolean", Boolean.class);
            descriptorCache.put("Byte", Byte.class);
            descriptorCache.put("Character", Character.class);
            descriptorCache.put("Double", Double.class);
            descriptorCache.put("Float", Float.class);
            descriptorCache.put("Integer", Integer.class);
            descriptorCache.put("Long", Long.class);
            descriptorCache.put("Short", Short.class);
            descriptorCache.put(null, Void.TYPE);
            descriptorCache.put("string", String.class);
            descriptorCache.put("String", String.class);
            descriptorCache.put("java.lang.String", String.class);
            typeNameCache = new HashMap();
            typeNameCache.put(Boolean.TYPE, "boolean");
            typeNameCache.put(Byte.TYPE, "byte");
            typeNameCache.put(Character.TYPE, "char");
            typeNameCache.put(Double.TYPE, "double");
            typeNameCache.put(Float.TYPE, "float");
            typeNameCache.put(Integer.TYPE, "int");
            typeNameCache.put(Long.TYPE, "long");
            typeNameCache.put(Short.TYPE, "short");
            typeNameCache.put(Void.TYPE, "void");
            typeNameCache.put(Boolean.class, "java.lang.Boolean");
            typeNameCache.put(Byte.class, "java.lang.Byte");
            typeNameCache.put(Character.class, "java.lang.Character");
            typeNameCache.put(Double.class, "java.lang.Double");
            typeNameCache.put(Float.class, "java.lang.Float");
            typeNameCache.put(Integer.class, "java.lang.Integer");
            typeNameCache.put(Long.class, "java.lang.Long");
            typeNameCache.put(Short.class, "java.lang.Short");
            typeNameCache.put(null, "void");
            typeNameCache.put(String.class, "java.lang.String");
            hexChars = new HashMap();
            try {
                v02 = new Class[]{String.class};
                hexChars.put(Boolean.TYPE, Boolean.class.getMethod("valueOf", (Class<?>)v02));
                hexChars.put(Byte.TYPE, Byte.class.getMethod("valueOf", (Class<?>)v02));
                hexChars.put(Double.TYPE, Double.class.getMethod("valueOf", (Class<?>)v02));
                hexChars.put(Float.TYPE, Float.class.getMethod("valueOf", (Class<?>)v02));
                hexChars.put(Integer.TYPE, Integer.class.getMethod("valueOf", (Class<?>)v02));
                hexChars.put(Long.TYPE, Long.class.getMethod("valueOf", (Class<?>)v02));
                hexChars.put(Short.TYPE, Short.class.getMethod("valueOf", (Class<?>)v02));
                hexChars.put(Boolean.class, Boolean.class.getMethod("valueOf", (Class<?>)v02));
                hexChars.put(Byte.class, Byte.class.getMethod("valueOf", (Class<?>)v02));
                hexChars.put(Double.class, Double.class.getMethod("valueOf", (Class<?>)v02));
                hexChars.put(Float.class, Float.class.getMethod("valueOf", (Class<?>)v02));
                hexChars.put(Integer.class, Integer.class.getMethod("valueOf", (Class<?>)v02));
                hexChars.put(Long.class, Long.class.getMethod("valueOf", (Class<?>)v02));
                hexChars.put(Short.class, Short.class.getMethod("valueOf", (Class<?>)v02));
                primitiveNames = new ArrayList();
                primitiveNames.add(TypeNameHelper::getCodeSourceLocation);
            }
            catch (Exception v02e) {
                throw new Error(v02e);
            }
            v02f = null;
            try {
                Class<?> v1 = TypeNameHelper.class.getClassLoader().loadClass(TypeNameHelper.class.getPackage().getName() + ".ModuleLocation");
                Object v2 = v1.getConstructor(new Class[0]).newInstance(new Object[0]);
                if (v2 instanceof Function) {
                    v02f = (Function<Class<?>, URI>)v2;
                    primitiveNames.add(v02f);
                }
            }
            catch (Throwable throwable) {
                packageNameCache.debug("This JVM Runtime does not support Modules, disabling Jetty internal support", new Object[0]);
            }
        }
        classNameCache = v02f;
        primitiveNames.add(TypeNameHelper::getClassLoaderLocation);
        primitiveNames.add(TypeNameHelper::getSystemClassLoaderLocation);
    }
}
