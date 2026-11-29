package com.preemptive.dasho;

import com.preemptive.dasho.AbstractRenameRule;
import com.preemptive.dasho.AnnotationExpression;
import com.preemptive.dasho.BytecodeMethodModel;
import com.preemptive.dasho.DescribedMethodType;

public final class SerializationMethodSpecs {
    private static final SerializationMethodSpec[] SPECS = new SerializationMethodSpec[]{new SerializationMethodSpec("private", "writeObject", "java.io.ObjectOutputStream"), new SerializationMethodSpec("private", "readObject", "java.io.ObjectInputStream"), new SerializationMethodSpec("private", "readObjectNoData", ""), new SerializationMethodSpec("", "writeReplace", ""), new SerializationMethodSpec("", "readResolve", "")};

    public static boolean matches(BytecodeMethodModel param0) {
        SerializationMethodSpec v4;
        SerializationMethodSpec[] v1 = SPECS;
        int v2 = v1.length;
        int v3 = 0;
        boolean bl = true;
        do {
            if (!bl || (bl = false) || !true) {
                ++v3;
            }
            if (v3 < v2) continue;
            return false;
        } while (!(v4 = v1[v3]).matchesMethod(false, param0));
        return true;
    }

    private static class SerializationMethodSpec
    extends AbstractRenameRule<DescribedMethodType> {
        public SerializationMethodSpec(String param1, String param2, String param3) {
            super(new DescribedMethodType(param2, param3, param1));
        }

        @Override
        public String getSignature() {
            return ((DescribedMethodType)this.javaType).getSignature();
        }

        @Override
        public AnnotationExpression getJavaType() {
            return null;
        }
    }
}

