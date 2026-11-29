package com.preemptive.dasho;

import com.preemptive.dasho.AbstractClassVisitor;
import com.preemptive.dasho.InnerClassNameBuilder;
import com.preemptive.dasho.InvokeDynamicEntry;
import com.preemptive.dasho.SignatureParser;
import com.preemptive.dasho.SignatureWriter;
import org.objectweb.asm.Handle;
import org.objectweb.asm.Type;

public abstract class AbstractNameRemapper {
    public final int classLoader;

    @Deprecated
    public AbstractNameRemapper() {
        this.classLoader = 0;
    }

    public String remapFieldName(String param1) {
        return this.remapType(Type.getType(param1)).getDescriptor();
    }

    private final Type remapType(Type param1) {
        switch (param1.getEffectiveSort()) {
            default: {
                return param1;
            }
            case 10: {
                Type type;
                String v3 = this.remapClassName(param1.getInternalName());
                if (v3 == null) {
                    type = param1;
                    return type;
                }
                type = Type.getObjectType(v3);
                return type;
            }
            case 11: {
                return Type.getMethodType(this.remapDescriptor(param1.getDescriptor()));
            }
            case 9: 
        }
        StringBuilder v2 = new StringBuilder();
        int v3 = 0;
        while (true) {
            if (v3 >= param1.getDimensions()) {
                v2.append(this.remapType(param1.getElementType()).getDescriptor());
                return Type.getType(v2.toString());
            }
            v2.append('[');
            ++v3;
        }
    }

    public String remapMethodName(String param1) {
        if (param1 == null) {
            return null;
        }
        return this.remapType(Type.getObjectType(param1)).getInternalName();
    }

   public String[] remapExceptions(String[] param1) {
      String[] v2 = null;

      for (int v3 = 0; v3 < param1.length; v3++) {
         var v4 = param1[v3];
         var v5 = this.remapMethodName(v4);
         if (v5 != null) {
            if (v2 == null) {
               v2 = (String[])param1.clone();
            }

            v2[v3] = v5;
         }
      }

      return v2 != null ? v2 : param1;
   }

    public String remapDescriptor(String param1) {
        if ("()V".equals(param1)) {
            return param1;
        }
        StringBuilder v2 = new StringBuilder("(");
        for (Type v6 : Type.getArgumentTypes(param1)) {
            v2.append(this.remapType(v6).getDescriptor());
        }
        Type type = Type.getReturnType(param1);
        if (type == Type.VOID_TYPE) {
            v2.append(")V");
            return v2.toString();
        }
        v2.append(')').append(this.remapType(type).getDescriptor());
        return v2.toString();
    }

    public Object remapValue(Object param1) {
        Object[] v8;
        Object[] v7;
        int v6;
        Handle v5;
        String v4;
        String v32;
        InvokeDynamicEntry v22;
        block4: {
            block3: {
                if (param1 instanceof Type) {
                    return this.remapType((Type)param1);
                }
                if (param1 instanceof Handle) {
                    Handle v23 = (Handle)param1;
                    return new Handle(v23.getTag(), this.remapMethodName(v23.getOwner()), v23.isInterface() ? this.remapHandle(v23.getOwner(), v23.getName(), v23.getDescriptor()) : this.remapFieldDescriptor(v23.getOwner(), v23.getName(), v23.getDescriptor()), v23.isInterface() ? this.remapMethodName(v23.getDescriptor()) : this.remapDescriptor(v23.getDescriptor()), v23.isInterface());
                }
                if (!(param1 instanceof InvokeDynamicEntry)) return param1;
                v22 = (InvokeDynamicEntry)param1;
                v32 = v22.getName();
                v4 = v22.getDescriptor();
                v5 = v22.getBootstrapMethod();
                v6 = v22.getBootstrapArgumentCount();
                v7 = new Object[v6];
                v8 = new Object[v6];
                break block4;
            }
        }
        for (int v9 = 0; v9 < v6; ++v9) {
            v7[v9] = v22.getBootstrapArgument(v9);
            v8[v9] = this.remapValue(v7[v9]);
        }
        if (this.classLoader == 0) {
            v32 = this.remapPackageName(v32, v4);
            return new InvokeDynamicEntry(v32, this.remapFieldName(v4), (Handle)this.remapValue(v5), v8);
        }
        v32 = this.remapInvokeDynamic(v32, v4, v5, v7);
        return new InvokeDynamicEntry(v32, this.remapFieldName(v4), (Handle)this.remapValue(v5), v8);
    }

    public String remapSignature(String param1, boolean param2) {
        if (param1 == null) {
            return null;
        }
        SignatureParser v3 = new SignatureParser(param1);
        SignatureWriter v4 = new SignatureWriter();
        AbstractClassVisitor v5 = this.remapNode(v4);
        if (!param2) {
            v3.parseSignature(v5);
            return v4.toString();
        }
        v3.parse(v5);
        return v4.toString();
    }

    public AbstractClassVisitor remapNode(AbstractClassVisitor param1) {
        return new InnerClassNameBuilder(param1, this);
    }

    public String remapInnerClassName(String param1, String param2) {
        return param2;
    }

    public String remapMethodDescriptor(String param1, String param2, String param3) {
        String v4 = this.remapMethodName(param1);
        if (v4.equals(param1)) {
            return param3;
        }
        int v5 = param1.lastIndexOf(47);
        int v6 = v4.lastIndexOf(47);
        if (v5 != -1 && v6 != -1 && param1.substring(v5).equals(v4.substring(v6))) {
            return param3;
        }
        if (!v4.contains("$")) {
            return param3;
        }
        v5 = v4.lastIndexOf(36) + 1;
        while (v5 < v4.length() && Character.isDigit(v4.charAt(v5))) {
            ++v5;
        }
        return v4.substring(v5);
    }

    public String remapFieldDescriptor(String param1, String param2, String param3) {
        return param2;
    }

    @Deprecated
    public String remapPackageName(String param1, String param2) {
        return param1;
    }

    public String remapInvokeDynamic(String param1, String param2, Handle param3, Object ... param4) {
        return param1;
    }

    public String remapAnnotationValue(String param1, String param2, String param3) {
        return param2;
    }

    public String remapHandle(String param1, String param2, String param3) {
        return param2;
    }

    public String remapSourceName(String param1) {
        return param1;
    }

    public String remapLocalVariable(String param1) {
        return param1;
    }

    public String remapClassName(String param1) {
        return param1;
    }
}

