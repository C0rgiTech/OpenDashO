package com.preemptive.dasho.support.io;
import com.preemptive.dasho.bytecode.model.ClassReference;


import com.preemptive.dasho.bytecode.model.BytecodeMethodModel;
import com.preemptive.dasho.bytecode.model.ClassInfo;
import com.preemptive.dasho.engine.ClassRepository;
import com.preemptive.dasho.support.logging.LogPrintStream;
import com.preemptive.dasho.bytecode.model.BytecodeFieldModel;
import java.io.InputStream;

public abstract class AbstractResourceRewriter {
    private final ClassRepository classDefinitionSource;
    public final LogPrintStream log;

    public AbstractResourceRewriter(ClassRepository param1, LogPrintStream param2) {
        this.classDefinitionSource = param1;
        this.log = param2;
    }

    public abstract InputStream rewrite(String var1, InputStream var2) throws Exception;

    public void logRewriting(String param1) {
        if (this.log.isVerboseEnabled()) {
            this.log.print("Rewriting ");
            this.log.println(param1);
        }
    }

    public static String getClassName(ClassInfo param0) {
        String v1 = param0.getPackageName();
        return v1 == null ? param0.getSimpleName() : v1;
    }

    public ClassInfo findClassDefinition(String param1) {
        if (param1 != null && param1.length() != 0) {
            return this.classDefinitionSource.getClassByName(param1.trim().replace('.', '/'));
        }
        return null;
    }

    public String getAttributeValue(ClassInfo param1, String param2, String param3) {
        return this.getAttributeValueOrDefault(param1, param2, param3, param2);
    }

    public String getAttributeValueOrDefault(ClassInfo param1, String param2, String param3, String param4) {
        BytecodeMethodModel v5 = this.findAttribute(param1, param2, param3);
        return v5 != null ? AbstractResourceRewriter.getDottedName(v5) : param4;
    }

    public static String getDottedName(BytecodeMethodModel param0) {
        String string;
        String v1 = param0.getRenamedName();
        if (v1 == null) {
            string = param0.getOriginalName();
            return string;
        }
        string = v1;
        return string;
    }

    public static String getDottedName(BytecodeFieldModel param0) {
        String string;
        String v1 = param0.getRenamedName();
        if (v1 == null) {
            string = param0.getOriginalName();
            return string;
        }
        string = v1;
        return string;
    }

    /*
     * Exception decompiling
     */
   private final BytecodeMethodModel findAttribute(ClassInfo param1, String param2, String param3) {
      while (param1 != null) {
         BytecodeMethodModel v4 = null;
         if ("**".equals(param3)) {
            java.util.List<BytecodeMethodModel> v5 = param1.findFieldsByName(param2);
            if (v5.size() > 0) {
               v4 = v5.get(0);
            }
         } else {
            v4 = param1.findField(param2, param3);
         }

         if (v4 != null) {
            return v4;
         }

         for (ClassReference v6 : param1.getAttributeList()) {
            var v7 = v6.getResolvedClass();
            if (v7 == null) {
               try {
                  v7 = this.classDefinitionSource.loadClassByType(v6.getOwnerClass());
               } catch (com.preemptive.exception.DashOException var8) {
                  v7 = null;
               }
            }

            v4 = this.findAttribute(v7, param2, param3);
            if (v4 != null) {
               return v4;
            }
         }

         param1 = param1.getSuperClass(this.classDefinitionSource);
      }

      return null;
   }
}
