package com.preemptive.dasho.engine.rename;

import com.preemptive.dasho.bytecode.model.ClassInfo;
import com.preemptive.dasho.bytecode.model.ClassNameMapper;
import com.preemptive.dasho.project.model.ProjectConfig;
import java.util.regex.Pattern;

public class NameEscaperFactory {
    private static final Pattern DOUBLE_SLASH_PATTERN = Pattern.compile("/{2,}");

    /*
     * WARNING - void declaration
     * Enabled aggressive block sorting
     */
   public static ClassNameMapper createEscaper(ProjectConfig param0) {
      Object v1;
      if (param0.isSigningEnabled()) {
         boolean v2 = param0.isDebugBuild();
         var v3 = param0.getApplicationPackage();
         if (v3.length() == 0) {
            if (v2) {
               v1 = new NameEscaperFactory.PlusEscaper();
            } else {
               v1 = new NameEscaperFactory.CharEscaper();
            }
         } else {
            v3 = DOUBLE_SLASH_PATTERN.matcher(v3.replace('.', '/')).replaceAll("/");
            if (v3.charAt(0) == '/') {
               v3 = v3.substring(1);
            }

            if (v2) {
               v1 = new NameEscaperFactory.DollarEscaper(v3);
            } else {
               v1 = new NameEscaperFactory.SlashEscaper(v3);
            }
         }
      } else {
         v1 = new NameEscaperFactory.PlainEscaper();
      }

      return (ClassNameMapper)v1;
   }

    private static class SlashEscaper
    implements ClassNameMapper {
        private final String pathPrefix;

        public SlashEscaper(String param1) {
            this.pathPrefix = param1;
        }

        @Override
        public String escapeIdentifier(ClassInfo param1, String param2) {
            return this.pathPrefix + param2;
        }

        @Override
        public String escapeQualifiedName(ClassInfo param1, String param2, String param3) {
            return param2 + "$" + param3;
        }

        @Override
        public boolean isIdentity() {
            return true;
        }
    }

    private static class CharEscaper
    implements ClassNameMapper {
        private CharEscaper() {
        }

        @Override
        public String escapeIdentifier(ClassInfo param1, String param2) {
            return param2;
        }

        @Override
        public String escapeQualifiedName(ClassInfo param1, String param2, String param3) {
            return param2 + "$" + param3;
        }

        @Override
        public boolean isIdentity() {
            return true;
        }

    }

    private static class DollarEscaper
    implements ClassNameMapper {
        private final String escapePrefix;

        public DollarEscaper(String param1) {
            this.escapePrefix = param1;
        }

        @Override
        public String escapeIdentifier(ClassInfo param1, String param2) {
            param2 = param1.getSignature().equals("+") ? this.escapePrefix + param2 : param1.getSignature() + "/" + this.escapePrefix + param2;
            return param2;
        }

        @Override
        public String escapeQualifiedName(ClassInfo param1, String param2, String param3) {
            return param2 + "$" + param3;
        }

        @Override
        public boolean isIdentity() {
            return false;
        }
    }

    private static class PlusEscaper
    implements ClassNameMapper {
        private PlusEscaper() {
        }

        @Override
        public String escapeIdentifier(ClassInfo param1, String param2) {
            if (!param1.getSignature().equals("+")) {
                param2 = param1.getSignature() + "/" + param2;
            }
            return param2;
        }

        @Override
        public String escapeQualifiedName(ClassInfo param1, String param2, String param3) {
            return param2 + "$" + param3;
        }

        @Override
        public boolean isIdentity() {
            return false;
        }

    }

    private static class PlainEscaper
    implements ClassNameMapper {
        private PlainEscaper() {
        }

        @Override
        public String escapeIdentifier(ClassInfo param1, String param2) {
            return param1.computeOriginalName();
        }

        @Override
        public String escapeQualifiedName(ClassInfo param1, String param2, String param3) {
            return param2 + "$" + param3;
        }

        @Override
        public boolean isIdentity() {
            return false;
        }

    }
}
