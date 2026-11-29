package org.objectweb.asm;

/*
 * This class specifies class file version 49.0 but uses Java 6 signatures.  Assumed Java 6.
 */
public final class Type {
    public static final Type VOID_TYPE = new Type(0, "VZCBSIFJD", 0, 1);
    public static final Type BOOLEAN_TYPE = new Type(1, "VZCBSIFJD", 1, 2);
    public static final Type CHAR_TYPE = new Type(2, "VZCBSIFJD", 2, 3);
    public static final Type BYTE_TYPE = new Type(3, "VZCBSIFJD", 3, 4);
    public static final Type SHORT_TYPE = new Type(4, "VZCBSIFJD", 4, 5);
    public static final Type INT_TYPE = new Type(5, "VZCBSIFJD", 5, 6);
    public static final Type FLOAT_TYPE = new Type(6, "VZCBSIFJD", 6, 7);
    public static final Type LONG_TYPE = new Type(7, "VZCBSIFJD", 7, 8);
    public static final Type DOUBLE_TYPE = new Type(8, "VZCBSIFJD", 8, 9);
    private final int sort;
    private final String valueBuffer;
    private final int valueBegin;
    private final int valueEnd;

    private Type(int param1, String param2, int param3, int param4) {
        this.sort = param1;
        this.valueBuffer = param2;
        this.valueBegin = param3;
        this.valueEnd = param4;
    }

    public static Type getType(String param0) {
        return Type.getTypeInternal(param0, 0, param0.length());
    }

    public static Type getTypeFromClass(Class<?> param0) {
        if (!param0.isPrimitive()) {
            return Type.getType(Type.getDescriptorFromClass(param0));
        }
        if (param0 == Integer.TYPE) {
            return INT_TYPE;
        }
        if (param0 == Void.TYPE) {
            return VOID_TYPE;
        }
        if (param0 == Boolean.TYPE) {
            return BOOLEAN_TYPE;
        }
        if (param0 == Byte.TYPE) {
            return BYTE_TYPE;
        }
        if (param0 == Character.TYPE) {
            return CHAR_TYPE;
        }
        if (param0 == Short.TYPE) {
            return SHORT_TYPE;
        }
        if (param0 == Double.TYPE) {
            return DOUBLE_TYPE;
        }
        if (param0 == Float.TYPE) {
            return FLOAT_TYPE;
        }
        if (param0 == Long.TYPE) {
            return LONG_TYPE;
        }
        throw new AssertionError();
    }

    public Type getElementType() {
        int v1 = this.getDimensions();
        return Type.getTypeInternal(this.valueBuffer, this.valueBegin + v1, this.valueEnd);
    }

    public static Type getObjectType(String param0) {
        int n;
        if (param0.charAt(0) == '[') {
            n = 9;
            return new Type(n, param0, 0, param0.length());
        }
        n = 12;
        return new Type(n, param0, 0, param0.length());
    }

    public static Type getMethodType(String param0) {
        return new Type(11, param0, 0, param0.length());
    }

    public static Type[] getArgumentTypes(String param0) {
        int v1 = Type.getArgumentCount(param0);
        Type[] v2 = new Type[v1];
        // NOTE(deobf): the flattened decompilation dropped the zero-argument case,
        // so "()V" fell through into the parse loop and threw "Invalid descriptor".
        if (v1 == 0) {
            return v2;
        }
        int v3 = 1;
        int v4 = 0;
        while (true) {
            int v5 = v3;
            while (param0.charAt(v3) == '[') {
                ++v3;
            }
            if (param0.charAt(v3++) == 'L') {
                int v6 = param0.indexOf(59, v3);
                v3 = Math.max(v3, v6 + 1);
            }
            v2[v4++] = Type.getTypeInternal(param0, v5, v3);
            if (v4 == v1) {
                return v2;
            }
        }
   }

    public static Type getReturnType(String param0) {
        return Type.getTypeInternal(param0, Type.CHAR_TYPE(param0), param0.length());
    }

    public static int CHAR_TYPE(String param0) {
        int v1 = 1;
        while (param0.charAt(v1) != ')') {
            while (param0.charAt(v1) == '[') {
                ++v1;
            }
            if (param0.charAt(v1++) != 'L') continue;
            int v2 = param0.indexOf(59, v1);
            v1 = Math.max(v1, v2 + 1);
        }
        return v1 + 1;
    }

    private static Type getTypeInternal(String param0, int param1, int param2) {
        switch (param0.charAt(param1)) {
            case '[': {
                return new Type(9, param0, param1, param2);
            }
            default: {
                throw new IllegalArgumentException(Type.buildInvalidDescriptorMessage(param0));
            }
            case 'Z': {
                return BOOLEAN_TYPE;
            }
            case 'J': {
                return LONG_TYPE;
            }
            case 'I': {
                return INT_TYPE;
            }
            case '(': {
                return new Type(11, param0, param1, param2);
            }
            case 'S': {
                return SHORT_TYPE;
            }
            case 'C': {
                return CHAR_TYPE;
            }
            case 'L': {
                return new Type(10, param0, param1 + 1, param2 - 1);
            }
            case 'V': {
                return VOID_TYPE;
            }
            case 'F': {
                return FLOAT_TYPE;
            }
            case 'D': {
                return DOUBLE_TYPE;
            }
            case 'B': 
        }
        return BYTE_TYPE;
    }

    private static /* synthetic */ String buildInvalidDescriptorMessage(String param0) {
        return "Invalid descriptor: " + param0;
    }

   public String getClassName() {
      switch (this.sort) {
         case 0:
            return "void";
         case 1:
            return "boolean";
         case 2:
            return "char";
         case 3:
            return "byte";
         case 4:
            return "short";
         case 5:
            return "int";
         case 6:
            return "float";
         case 7:
            return "long";
         case 8:
            return "double";
         case 9:
            var v1 = new StringBuilder(this.getElementType().getClassName());

            for (int v2 = this.getDimensions(); v2 > 0; v2 += -1) {
               v1.append("[]");
            }

            return v1.toString();
         case 10:
         case 12:
            return this.valueBuffer.substring(this.valueBegin, this.valueEnd).replace('/', '.');
         case 11:
         default:
            throw new AssertionError();
      }
   }

    public String getInternalName() {
        return this.valueBuffer.substring(this.valueBegin, this.valueEnd);
    }

    public static String VOID_TYPE(Class<?> param0) {
        return param0.getName().replace('.', '/');
    }

    public String getDescriptor() {
        if (this.sort == 10) {
            return this.valueBuffer.substring(this.valueBegin - 1, this.valueEnd + 1);
        }
        if (this.sort == 12) {
            return Type.wrapObjectDescriptor(this.valueBuffer.substring(this.valueBegin, this.valueEnd));
        }
        return this.valueBuffer.substring(this.valueBegin, this.valueEnd);
    }

    private static /* synthetic */ String wrapObjectDescriptor(String param0) {
        return "L" + param0 + ";";
    }

    public static String getDescriptorFromClass(Class<?> param0) {
        StringBuilder v1 = new StringBuilder();
        Type.appendDescriptor(param0, v1);
        return v1.toString();
    }

    public static String getMethodDescriptor(Type param0, Type ... param1) {
        StringBuilder v2 = new StringBuilder();
        v2.append('(');
        int v3 = param1.length;
        int v4 = 0;
        while (true) {
            if (v4 >= v3) {
                v2.append(')');
                param0.appendDescriptor(v2);
                return v2.toString();
            }
            Type v5 = param1[v4];
            v5.appendDescriptor(v2);
            ++v4;
        }
    }

    private final void appendDescriptor(StringBuilder param1) {
        if (this.sort == 10) {
            param1.append(this.valueBuffer, this.valueBegin - 1, this.valueEnd + 1);
            return;
        }
        if (this.sort == 12) {
            param1.append('L').append(this.valueBuffer, this.valueBegin, this.valueEnd).append(';');
            return;
        }
        param1.append(this.valueBuffer, this.valueBegin, this.valueEnd);
    }

    private static void appendDescriptor(Class<?> param0, StringBuilder param1) {
        int v3;
        Class<?> v2 = param0;
        while (v2.isArray()) {
            param1.append('[');
            v2 = v2.getComponentType();
        }
        if (!v2.isPrimitive()) {
            param1.append('L').append(Type.VOID_TYPE(v2)).append(';');
            return;
        }
        if (v2 == Integer.TYPE) {
            v3 = 73;
        } else if (v2 == Void.TYPE) {
            v3 = 86;
        } else if (v2 == Boolean.TYPE) {
            v3 = 90;
        } else if (v2 == Byte.TYPE) {
            v3 = 66;
        } else if (v2 == Character.TYPE) {
            v3 = 67;
        } else if (v2 == Short.TYPE) {
            v3 = 83;
        } else if (v2 == Double.TYPE) {
            v3 = 68;
        } else if (v2 == Float.TYPE) {
            v3 = 70;
        } else {
            if (v2 != Long.TYPE) throw new AssertionError();
            v3 = 74;
        }
        param1.append((char)v3);
    }

    public int getEffectiveSort() {
        return this.sort == 12 ? 10 : this.sort;
    }

    public int getDimensions() {
        int v1 = 1;
        while (this.valueBuffer.charAt(this.valueBegin + v1) == '[') {
            ++v1;
        }
        return v1;
    }

    public int BYTE_TYPE() {
        switch (this.sort) {
            case 1: 
            case 2: 
            case 3: 
            case 4: 
            case 5: 
            case 6: 
            case 9: 
            case 10: 
            case 12: {
                return 1;
            }
            case 7: 
            case 8: {
                return 2;
            }
            case 0: {
                return 0;
            }
        }
        throw new AssertionError();
    }

    public static int getArgumentCount(String param0) {
        int v1 = 0;
        int v2 = 1;
        while (param0.charAt(v2) != ')') {
            while (param0.charAt(v2) == '[') {
                ++v2;
            }
            if (param0.charAt(v2++) == 'L') {
                int v3 = param0.indexOf(59, v2);
                v2 = Math.max(v2, v3 + 1);
            }
            ++v1;
        }
        return v1;
    }

    public static int getArgumentsAndReturnSizes(String param0) {
        int v4;
        int v1 = 1;
        int v2 = 1;
        char v3 = param0.charAt(1);
        while (true) {
            block6: {
                block5: {
                    block3: {
                        block4: {
                            if (v3 == ')') break block3;
                            if (v3 == 'J' || v3 == 'D') break block4;
                            while (param0.charAt(v2) == '[') {
                                ++v2;
                            }
                            if (param0.charAt(v2++) == 'L') {
                                v4 = param0.indexOf(59, v2);
                                v2 = Math.max(v2, v4 + 1);
                            }
                            break block5;
                        }
                        ++v2;
                        v1 += 2;
                        break block6;
                    }
                    v3 = param0.charAt(v2 + 1);
                    if (v3 != 'V') break;
                    return v1 << 2;
                }
                ++v1;
            }
            v3 = param0.charAt(v2);
        }
        v4 = v3 != 'J' && v3 != 'D' ? 1 : 2;
        return v1 << 2 | v4;
    }

    public int getOpcode(int param1) {
        if (param1 == 46 || param1 == 79) {
            switch (this.sort) {
                case 6: {
                    return param1 + 2;
                }
                case 9: 
                case 10: 
                case 12: {
                    return param1 + 4;
                }
                case 4: {
                    return param1 + 7;
                }
                case 1: 
                case 3: {
                    return param1 + 5;
                }
                case 5: {
                    return param1;
                }
                case 8: {
                    return param1 + 3;
                }
                case 2: {
                    return param1 + 6;
                }
                case 0: 
                case 11: {
                    throw new UnsupportedOperationException();
                }
                case 7: {
                    return param1 + 1;
                }
                default: {
                    throw new AssertionError();
                }
            }
        }
        switch (this.sort) {
            case 6: {
                return param1 + 2;
            }
            default: {
                throw new AssertionError();
            }
            case 1: 
            case 2: 
            case 3: 
            case 4: 
            case 5: {
                return param1;
            }
            case 11: {
                throw new UnsupportedOperationException();
            }
            case 8: {
                return param1 + 3;
            }
            case 9: 
            case 10: 
            case 12: {
                if (param1 == 21) return param1 + 4;
                if (param1 == 54) return param1 + 4;
                if (param1 == 172) return param1 + 4;
                throw new UnsupportedOperationException();
            }
            case 7: {
                return param1 + 1;
            }
            case 0: 
        }
        if (param1 == 172) return 177;
        throw new UnsupportedOperationException();
    }

    public boolean equals(Object param1) {
        if (this == param1) {
            return true;
        }
        if (!(param1 instanceof Type)) {
            return false;
        }
        Type v2 = (Type)param1;
        if ((this.sort == 12 ? 10 : this.sort) != (v2.sort == 12 ? 10 : v2.sort)) {
            return false;
        }
        int v4 = this.valueEnd;
        int v3 = this.valueBegin;
        int v6 = v2.valueEnd;
        int v5 = v2.valueBegin;
        if (v4 - v3 != v6 - v5) {
            return false;
        }
        int v7 = v3;
        int v8 = v5;
        while (v7 < v4) {
            if (this.valueBuffer.charAt(v7) != v2.valueBuffer.charAt(v8)) {
                return false;
            }
            ++v7;
            ++v8;
        }
        return true;
    }

    public int hashCode() {
        int v1 = 13 * (this.sort == 12 ? 10 : this.sort);
        if (this.sort >= 9) {
            int v3 = this.valueEnd;
            for (int v2 = this.valueBegin; v2 < v3; ++v2) {
                v1 = 17 * (v1 + this.valueBuffer.charAt(v2));
            }
        }
        return v1;
    }

    public String toString() {
        return this.getDescriptor();
    }
}

