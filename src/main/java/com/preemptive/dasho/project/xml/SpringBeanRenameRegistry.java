package com.preemptive.dasho.project.xml;

import com.preemptive.dasho.bytecode.model.BytecodeMethodModel;
import com.preemptive.dasho.bytecode.model.ClassInfo;
import com.preemptive.dasho.project.rules.FeatureOptions;
import com.preemptive.dasho.support.logging.LogPrintStream;
import com.preemptive.dasho.project.rules.PropertyAccessorDescriptor;
import com.preemptive.dasho.support.reflect.ReflectiveMethodRegistry;
import com.preemptive.dasho.support.logging.UnsupportedFormatException;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.Map;
import java.util.Set;

public class SpringBeanRenameRegistry {
    private static Map<String, Set<String>> renamesByClass = new HashMap<String, Set<String>>();
    private static Set<String> ignoredNames = new HashSet<String>();
    private static Map<String, String> aliases = new HashMap<String, String>();
    private static Map<String, FeatureOptions> configs = new HashMap<String, FeatureOptions>();

    public static void reset() {
        Iterator<Set<String>> v0 = renamesByClass.values().iterator();
        while (true) {
            if (!v0.hasNext()) {
                renamesByClass.clear();
                ignoredNames.clear();
                aliases.clear();
                configs.clear();
                return;
            }
            Set<String> v1 = v0.next();
            v1.clear();
        }
    }

    private static Map<String, Set<String>> copyRenames() {
        HashMap<String, Set<String>> v0 = new HashMap<String, Set<String>>();
        Set<String> v1 = renamesByClass.keySet();
        for (String v3 : v1) {
            HashSet v4 = new HashSet();
            v0.put(v3, v4);
            v4.addAll(renamesByClass.get(v3));
        }
        return v0;
    }

    public static void addRename(String param0, String param1, boolean param2) {
        Set<String> v3 = renamesByClass.get(param0);
        if (v3 == null) {
            v3 = new HashSet<String>();
            renamesByClass.put(param0, v3);
        }
        v3.add(param1);
        if (param2) return;
        ignoredNames.add(param1);
    }

    public static FeatureOptions getOrCreateConfig(String param0, boolean param1, ReflectiveMethodRegistry param2, boolean param3, String param4, boolean param5, boolean param6) {
        FeatureOptions v7 = configs.get(param0);
        if (v7 != null && !param6) {
            return v7;
        }
        v7 = new FeatureOptions(param0, param1, param2, param3, param4, param5, param6);
        configs.put(param0, v7);
        return v7;
    }

    public static FeatureOptions getConfig(String param0) {
        return configs.get(param0);
    }

    public static Set<String> getConfiguredClasses() {
        return configs.keySet();
    }

   public static void validate(LogPrintStream param0) {
      var v1 = copyRenames();
      HashMap<FeatureOptions, Boolean> v2 = new HashMap<FeatureOptions, Boolean>();
      int v3 = 0;
      int v4 = 0;
      int v5 = 0;

      for (FeatureOptions v7 : configs.values()) {
         if (v7.isAllowAll()) {
            v3++;
         }

         if (v7.hasFeatures()) {
            v5++;
            if (v7.isIncludeHidden()) {
               v4++;
            }
         }

         v2.put(v7, false);

         for (String v9 : v1.keySet()) {
            Set<String> v10 = (Set<String>)v1.get(v9);
            HashSet v11 = new HashSet();
            var v12 = v7.getName();

            for (String v14 : v10) {
               boolean v15 = v12.equals(v14);
               if (v15) {
                  v11.add(v14);
               }
            }

            if (v11.size() > 0) {
               v2.put(v7, true);
            }

            v10.removeAll(v11);
         }
      }

      if (v3 > 0 && v3 < configs.size()) {
         param0.printMessage(
            new UnsupportedFormatException(
               "You have configured some Spring Beans to rename property methods, and some to not rename property methods. This can cause run-time failures when used in conjunction with Spring's bean inheritance features."
            )
         );
      }

      if (v4 > 0 && v4 < v5) {
         param0.printMessage(
            new UnsupportedFormatException(
               "You have configured some Spring Beans to rename entry points, and some to not rename entry points. This can cause run-time failures when used in conjunction with Spring's default-init-method and default-destroy-method atrributes."
            )
         );
      }

      for (Object var18 : v1.keySet()) {
         var var20 = (Set)v1.get(var18);
         var20.removeAll(ignoredNames);

         for (Object var22 : var20) {
            param0.printMessage(
               new UnsupportedFormatException(
                  "Found reference to Spring Bean '" + var22 + "' in '" + var18 + ",' but that class is not configured as a Spring Bean Special Class."
               )
            );
         }
      }

      for (FeatureOptions var19 : v2.keySet()) {
         if (!(Boolean)v2.get(var19) && var19.isRecursive()) {
            param0.printMessage(
               new UnsupportedFormatException("Configured Spring Bean class '" + var19.getName() + "' was not referenced in any Spring xml file.")
            );
         }
      }
   }

    public static String flipCase(String param0) {
        String v1 = aliases.get(param0);
        if (v1 != null) return v1;
        if (param0 == null) return v1;
        if (param0.length() <= 0) return v1;
        char v2 = param0.charAt(0);
        char v3 = Character.isUpperCase(v2) ? Character.toLowerCase(v2) : Character.toUpperCase(v2);
        return aliases.get(v3 + param0.substring(1));
    }

    public static void addAlias(String param0, String param1) {
        aliases.put(param0, param1);
    }

    public static boolean applyClassRename(BytecodeMethodModel param0, String param1, String param2, LogPrintStream param3) {
        boolean v4 = false;
        ClassInfo v5 = param0.getNestMember();
        if (configs.containsKey(v5.getSimpleName())) {
            v4 = SpringBeanRenameRegistry.applyMemberRename(param0, param1, param2, param3);
            v4 |= SpringBeanRenameRegistry.applyPropertyRename(v5, param1, param2, param3);
        }
        return v4;
    }

    public static boolean applyMemberRename(BytecodeMethodModel param0, String param1, String param2, LogPrintStream param3) {
        Object v5;
        PropertyAccessorDescriptor v4;
        block9: {
            block8: {
                v4 = null;
                if (param0 != null && (v5 = configs.get(param0.getNestMember().getSimpleName())) != null) {
                    v4 = ((FeatureOptions)v5).getProfile().findAccessor(param0);
                }
                if (v4 == null) {
                    v4 = PropertyAccessorDescriptor.parse(param1);
                }
                if (v4 == null) break block8;
                param1 = v4.getPropertyName();
                v5 = PropertyAccessorDescriptor.parse(param2);
                if (v5 != null) break block9;
            }
            return false;
        }
        param2 = ((PropertyAccessorDescriptor)v5).getPropertyName();
        String v6 = aliases.get(param1);
        if (v6 == null) {
            SpringBeanRenameRegistry.addAlias(param1, param2);
            return true;
        }
        if (v6.equals(param2)) {
            return true;
        }
        boolean v7 = v4.getAccessKind() == 1;
        String v8 = "Inconsistent naming found.  '" + param1 + "' renamed to both '" + v6 + "' and '" + param2 + ".'";
        if (v7) {
            v8 = v8 + "  Choosing '" + param2 + "' for the xml.";
            SpringBeanRenameRegistry.addAlias(param1, param2);
        }
        param3.printMessage(new UnsupportedFormatException(v8));
        return v7;
    }

    private static boolean applyPropertyRename(ClassInfo param0, String param1, String param2, LogPrintStream param3) {
        FeatureOptions v4 = configs.get(param0.getSimpleName());
        if (v4.hasFeature(param1)) {
            SpringBeanRenameRegistry.addAlias(param1, param2);
        }
        return false;
    }
}
