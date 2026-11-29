package org.objectweb.asm.commons;

import java.util.HashMap;
import java.util.Map;
import org.objectweb.asm.Type;

public class Method {
    private final String name;
    private final String descriptor;
    private static final Map<String, String> PRIMITIVE_DESCRIPTORS;

    public Method(String param1, String param2) {
        this.name = param1;
        this.descriptor = param2;
    }

    public Method(String param1, Type param2, Type[] param3) {
        this(param1, Type.getMethodDescriptor(param2, param3));
    }

    public static Method getMethod(String param0) {
        return Method.parseMethod(param0, false);
    }

    public static Method parseMethod(String param0, boolean param1) {
        int v8;
        int v2 = param0.indexOf(32);
        int v3 = param0.indexOf(40, v2) + 1;
        int v4 = param0.indexOf(41, v3);
        if (v2 == -1 || v3 == 0 || v4 == -1) {
            throw new IllegalArgumentException();
        }
        String v5 = param0.substring(0, v2);
        String v6 = param0.substring(v2 + 1, v3 - 1).trim();
        StringBuilder v7 = new StringBuilder();
        v7.append('(');
        do {
            String v9;
            if ((v8 = param0.indexOf(44, v3)) == -1) {
                v9 = Method.buildDescriptor(param0.substring(v3, v4).trim(), param1);
            } else {
                v9 = Method.buildDescriptor(param0.substring(v3, v8).trim(), param1);
                v3 = v8 + 1;
            }
            v7.append(v9);
        } while (v8 != -1);
        v7.append(')').append(Method.buildDescriptor(v5, param1));
        return new Method(v6, v7.toString());
    }

    private static String buildDescriptor(String param0, boolean param1) {
        if ("".equals(param0)) {
            return param0;
        }
        StringBuilder v2 = new StringBuilder();
        int v3 = 0;
        while ((v3 = param0.indexOf("[]", v3) + 1) > 0) {
            v2.append('[');
        }
        String v4 = param0.substring(0, param0.length() - (v2.length() << 1));
        String v5 = PRIMITIVE_DESCRIPTORS.get(v4);
        if (v5 != null) {
            v2.append(v5);
            return v2.toString();
        }
        v2.append('L');
        if (v4.indexOf(46) >= 0) {
            v2.append(v4.replace('.', '/'));
        } else {
            if (!param1) {
                v2.append("java/lang/");
            }
            v2.append(v4);
        }
        v2.append(';');
        return v2.toString();
    }

    public String getName() {
        return this.name;
    }

    public String getDescriptor() {
        return this.descriptor;
    }

    public Type getReturnType() {
        return Type.getReturnType(this.descriptor);
    }

    public Type[] getArgumentTypes() {
        return Type.getArgumentTypes(this.descriptor);
    }

    public String toString() {
        return Method.concatSignature(this.name, this.descriptor);
    }

    private static /* synthetic */ String concatSignature(String param0, String param1) {
        return param0 + param1;
    }

    public boolean equals(Object param1) {
        if (!(param1 instanceof Method)) {
            return false;
        }
        Method v2 = (Method)param1;
        if (!this.name.equals(v2.name)) return false;
        if (!this.descriptor.equals(v2.descriptor)) return false;
        return true;
    }

    public int hashCode() {
        return this.name.hashCode() ^ this.descriptor.hashCode();
    }

    static {
        HashMap<String, String> v0 = new HashMap<String, String>();
        v0.put("void", "V");
        v0.put("byte", "B");
        v0.put("char", "C");
        v0.put("double", "D");
        v0.put("float", "F");
        v0.put("int", "I");
        v0.put("long", "J");
        v0.put("short", "S");
        v0.put("boolean", "Z");
        PRIMITIVE_DESCRIPTORS = v0;
    }
}

