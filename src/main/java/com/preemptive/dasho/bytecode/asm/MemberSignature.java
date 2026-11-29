package com.preemptive.dasho.bytecode.asm;

import com.preemptive.dasho.bytecode.model.AccessFlags;
import com.preemptive.dasho.support.logging.DashoLogger;
import com.preemptive.dasho.bytecode.model.FieldInfo;
import com.preemptive.dasho.bytecode.model.MethodSignatureRef;
import com.preemptive.dasho.bytecode.model.ParsedClass;
import com.preemptive.exception.DashOError;
import java.util.Arrays;
import org.objectweb.asm.Type;

public final class MemberSignature {
    private static final Type[] EMPTY_TYPES = new Type[0];
    private final String owner;
    private final MemberKind kind;
    private final Type returnType;
    private final Type type;
    private final Type[] argumentTypes;
    private final boolean staticFlag;
    private final boolean varArgsFlag;
    private final Type erasedType;
    private final String name;
    private boolean deprecatedFlag;
    private boolean syntheticFlag;

    public MemberSignature(String param1, MemberKind param2, Type param3) {
        this(param1, param2, param3, param2 == MemberKind.SETTER ? Type.VOID_TYPE : param3, param2 == MemberKind.GETTER ? EMPTY_TYPES : new Type[]{param3});
    }

    private MemberSignature(String param1, MemberKind param2, Type param3, Type param4, Type[] param5) {
        boolean v9;
        this.owner = param1;
        this.kind = param2;
        this.returnType = param3;
        this.type = param4;
        this.argumentTypes = param5 == null ? EMPTY_TYPES : param5;
        boolean v6 = false;
        Type v7 = null;
        String v8 = null;
        if (!this.isStatic()) {
            v9 = false;
        } else {
            int v10;
            v9 = true;
            if (param1.charAt(0) == '@') {
                this.syntheticFlag = true;
                param1 = param1.substring(1);
            }
            if (param1.endsWith("()")) {
                v6 = true;
                param1 = param1.substring(0, param1.length() - 2);
            }
            if (!this.syntheticFlag && (v10 = param1.lastIndexOf(46)) > 0) {
                this.syntheticFlag = true;
                String v11 = param1.substring(0, v10);
                param1 = param1.substring(v10 + 1);
                if (MemberSignature.hasParameterAnnotation(v11)) {
                    v7 = Type.getType("L" + v11.replace('.', '/') + ";");
                } else {
                    v9 = false;
                }
            }
            v8 = param1;
            v9 &= MemberSignature.hasAnnotation(v8);
        }
        this.staticFlag = v9;
        this.varArgsFlag = v6;
        this.erasedType = v7;
        this.name = v8;
    }

    public final boolean isStatic() {
        return this.owner != null && this.owner.length() > 0;
    }

    public final boolean isVarArgs() {
        return this.staticFlag;
    }

    public boolean matches(ParsedClass param1, boolean param2) {
        if (param1 == null) {
            return true;
        }
        AccessFlags v3 = null;
        if (this.isSynthetic()) {
            String v4 = this.kind == MemberKind.GETTER ? "" : this.returnType.getDescriptor();
            String v5 = this.type.getDescriptor();
            for (MethodSignatureRef v7 : param1.getMethods()) {
                if (!v7.getName().equals(this.name) || !v7.getMethodName().equals(v4) || !v7.getDescriptor().equals(v5)) continue;
                v3 = v7;
                this.deprecatedFlag = v7.isPrivate();
                if (this.isAbstract() && !v7.isStatic()) {
                    if (!param2) return false;
                    throw new DashOError("Expected " + param1.getName() + "." + v7.getName() + "() to be static.");
                }
                break;
            }
        } else {
            for (FieldInfo v5 : param1.getFields()) {
                if (!v5.getName().equals(this.name) || !v5.getFieldName().equals(this.returnType.getDescriptor())) continue;
                v3 = v5;
                if (!v5.isFinal()) break;
                if (this.kind != MemberKind.GETTER) {
                    if (!param2) return false;
                    throw new DashOError(String.format("Field '%s' on class %s is final and cannot be used as an action.", v5.getName(), param1.getName()));
                }
                if (!param2) break;
                DashoLogger.getInstance().warning(String.format("Field '%s' on class %s is final and cannot be written to by a check action. It is unlikely to work well as a response source.", v5.getName(), param1.getName()));
                break;
            }
        }
        if (v3 == null) {
            return false;
        }
        if (this.isAbstract()) return true;
        if (!v3.isStatic()) return true;
        this.syntheticFlag = true;
        return true;
    }

    public boolean isDeprecated() {
        return this.deprecatedFlag;
    }

    public boolean isSynthetic() {
        return this.varArgsFlag;
    }

    public boolean isAbstract() {
        return this.syntheticFlag;
    }

    public Type getReturnType() {
        return this.erasedType;
    }

    public String getName() {
        return this.name;
    }

    public Type getOwnerType() {
        return this.returnType;
    }

    public Type getType() {
        return this.type;
    }

    public Type[] getArgumentTypes() {
        return (Type[])this.argumentTypes.clone();
    }

    public String getDescriptor() {
        return TypeDescriptorScanner.toDescriptor(this.argumentTypes, this.type);
    }

    public MemberKind getKind() {
        return this.kind;
    }

    public String toString() {
        return this.owner;
    }

    private static boolean hasAnnotation(String param0) {
        boolean v1 = false;
        if (param0 != null && param0.length() > 0) {
            v1 = Character.isJavaIdentifierStart(param0.charAt(0));
            int v2 = 1;
            while (v1 && v2 < param0.length()) {
                v1 = Character.isJavaIdentifierPart(param0.charAt(v2++));
            }
        }
        return v1;
    }

   private static boolean hasParameterAnnotation(String param0) {
      boolean v1 = false;
      if (param0 != null) {
         int v2 = param0.length();
         v1 = true;
         if (v2 > 0) {
            boolean v3 = false;
            boolean v4 = true;
            int v5 = 0;

            while (v1 && !v3) {
               if (v4) {
                  v1 = v5 < v2 && Character.isJavaIdentifierStart(param0.charAt(v5++));
                  v4 = false;
               } else if (v5 >= v2) {
                  v3 = true;
               } else {
                  int v6 = param0.charAt(v5++);
                  if (v6 == '.') {
                     v4 = true;
                  } else {
                     v1 = Character.isJavaIdentifierPart(v6);
                  }
               }
            }
         }
      }

      return v1;
   }

    public boolean equals(Object param1) {
        if (this == param1) {
            return true;
        }
        if (param1 == null) return false;
        if (this.getClass() != param1.getClass()) {
            return false;
        }
        MemberSignature v2 = (MemberSignature)param1;
        if (this.owner != null ? !this.owner.equals(v2.owner) : v2.owner != null) {
            return false;
        }
        if (this.returnType != null ? !this.returnType.equals(v2.returnType) : v2.returnType != null) {
            return false;
        }
        if (this.type != null ? !this.type.equals(v2.type) : v2.type != null) {
            return false;
        }
        if (!Arrays.equals(this.argumentTypes, v2.argumentTypes)) {
            return false;
        }
        if (this.kind != v2.kind) return false;
        return true;
    }

    public int hashCode() {
        int v1 = this.owner != null ? this.owner.hashCode() : 0;
        v1 = 31 * v1 + (this.returnType != null ? this.returnType.hashCode() : 0);
        v1 = 31 * v1 + (this.type != null ? this.type.hashCode() : 0);
        v1 = 31 * v1 + Arrays.hashCode(this.argumentTypes);
        return 31 * v1 + (this.kind != null ? this.kind.hashCode() : 0);
    }

    public static enum MemberKind {
        SETTER,
        GETTER,
        CALL;

    }
}
