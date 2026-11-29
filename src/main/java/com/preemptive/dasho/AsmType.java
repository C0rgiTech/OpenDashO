package com.preemptive.dasho;

import com.preemptive.dasho.BooleanType;
import com.preemptive.dasho.ByteType;
import com.preemptive.dasho.CharType;
import com.preemptive.dasho.ClassNameType;
import com.preemptive.dasho.DoubleType;
import com.preemptive.dasho.FloatType;
import com.preemptive.dasho.IntType;
import com.preemptive.dasho.LongType;
import com.preemptive.dasho.NullType;
import com.preemptive.dasho.ReturnAddressType;
import com.preemptive.dasho.ShortType;
import com.preemptive.dasho.StackValueArray;
import com.preemptive.dasho.StringType;
import com.preemptive.dasho.TypeSignatureFormatter;
import com.preemptive.dasho.VoidType;
import com.preemptive.dasho.WildcardTypeReference;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;

public abstract class AsmType {
    private static final Map<String, AsmType> DESCRIPTORS = new HashMap<String, AsmType>();
    private static final Map<AsmType, StackValueArray> SIZES = new HashMap<AsmType, StackValueArray>();
    private static final AsmType[] EMPTY_ARRAY = new AsmType[0];
    public static final WildcardTypeReference OBJECT_KIND = WildcardTypeReference.ANY;
    public static final WildcardTypeReference METHOD_KIND = WildcardTypeReference.IMMUTABLE_ANY;
    public static final StringType descriptorConverter = new StringType();
    public static final ClassNameType descriptorCache = new ClassNameType();
    public static final StackValueArray invalidSize = new StackValueArray(1, new WildcardTypeReference("?", true));
    public static final AsmType BOOLEAN_TYPE = AsmType.newPrimitiveType(BooleanType.INSTANCE);
    public static final AsmType BOOLEAN_ARRAY_TYPE = AsmType.getSize(BooleanType.INSTANCE);
    public static final AsmType BYTE_TYPE = AsmType.newPrimitiveType(ByteType.INSTANCE);
    public static final AsmType BYTE_ARRAY_TYPE = AsmType.getSize(ByteType.INSTANCE);
    public static final AsmType CHAR_TYPE = AsmType.newPrimitiveType(CharType.INSTANCE);
    public static final AsmType CHAR_ARRAY_TYPE = AsmType.getSize(CharType.INSTANCE);
    public static final AsmType DOUBLE_TYPE = AsmType.newPrimitiveType(DoubleType.INSTANCE);
    public static final AsmType DOUBLE_ARRAY_TYPE = AsmType.getSize(DoubleType.INSTANCE);
    public static final AsmType FLOAT_TYPE = AsmType.newPrimitiveType(FloatType.INSTANCE);
    public static final AsmType FLOAT_ARRAY_TYPE = AsmType.getSize(FloatType.INSTANCE);
    public static final AsmType INT_TYPE = AsmType.newPrimitiveType(IntType.INSTANCE);
    public static final AsmType INT_ARRAY_TYPE = AsmType.getSize(IntType.INSTANCE);
    public static final AsmType LONG_TYPE = AsmType.newPrimitiveType(LongType.INSTANCE);
    public static final AsmType LONG_ARRAY_TYPE = AsmType.getSize(LongType.INSTANCE);
    public static final AsmType SHORT_TYPE = AsmType.newPrimitiveType(ShortType.INSTANCE);
    public static final AsmType SHORT_ARRAY_TYPE = AsmType.getSize(ShortType.INSTANCE);
    public static final AsmType VOID_TYPE = AsmType.newPrimitiveType(VoidType.INSTANCE);
    public static final AsmType METHOD_TYPE = NullType.INSTANCE;
    public static final AsmType OBJECT_TYPE = ReturnAddressType.INSTANCE;

    public AsmType copy() {
        return this;
    }

    public static AsmType getType(String param0) {
        int v1 = 0;
        if (param0.length() == 1) {
            AsmType v2 = DESCRIPTORS.get(param0);
            if (v2 == null) throw new AssertionError();
            return v2;
        }
        while (param0.charAt(v1) == '[') {
            ++v1;
        }
        if (param0.charAt(v1) == 'L') return AsmType.newObjectType(v1, param0.substring(v1 + 1, param0.length() - 1));
        return AsmType.newArrayType(v1, DESCRIPTORS.get(param0.substring(v1)));
    }

    public abstract int getSortCode();

    public static AsmType newObjectType(int param0, String param1) {
        WildcardTypeReference wildcardTypeReference;
        if (param1.equals("java/lang/String")) {
            wildcardTypeReference = descriptorConverter;
            return AsmType.newArrayType(param0, wildcardTypeReference);
        }
        if (param1.equals("java/lang/Class")) {
            wildcardTypeReference = descriptorCache;
            return AsmType.newArrayType(param0, wildcardTypeReference);
        }
        wildcardTypeReference = new WildcardTypeReference(param1, true);
        return AsmType.newArrayType(param0, wildcardTypeReference);
    }

    private static AsmType newArrayType(int param0, AsmType param1) {
        assert (param0 >= 0);
        assert (param1 != null);
        switch (param0) {
            case 1: {
                AsmType v2 = SIZES.get(param1);
                if (v2 != null) return v2;
                return new StackValueArray(param0, param1);
            }
            default: {
                return new StackValueArray(param0, param1);
            }
            case 0: {
                return param1;
            }
        }
    }

    private static AsmType newPrimitiveType(AsmType param0) {
        assert (param0 != null);
        DESCRIPTORS.put(param0.toString(), param0);
        return param0;
    }

    private static StackValueArray getSize(AsmType param0) {
        assert (param0 != null);
        StackValueArray v1 = new StackValueArray(1, param0);
        SIZES.put(param0, v1);
        return v1;
    }

    public static AsmType[] getArgumentTypes(String param0) {
        if (param0.startsWith("()")) {
            return EMPTY_ARRAY;
        }
        ArrayList<AsmType> v1 = new ArrayList<AsmType>();
        int v2 = 1;
        boolean v3 = false;
        boolean bl = true;
        block4: while (true) {
            int v5;
            if (!bl || (bl = false) || !true) {
                if (v3) {
                    return v1.toArray(new AsmType[0]);
                }
            }
            int v4 = 0;
            while (param0.charAt(v2) == '[') {
                ++v4;
                ++v2;
            }
            switch (param0.charAt(v2)) {
                case 'L': {
                    v5 = ++v2;
                    break;
                }
                default: {
                    v1.add(AsmType.newArrayType(v4, DESCRIPTORS.get(param0.substring(v2, v2 + 1))));
                    ++v2;
                    continue block4;
                }
                case ')': {
                    v3 = true;
                    continue block4;
                }
            }
            while (param0.charAt(v2) != ';') {
                ++v2;
            }
            v1.add(AsmType.newObjectType(v4, param0.substring(v5, v2++)));
        }
    }

    public static AsmType getTypeByName(String param0) {
        if (param0.endsWith(")V")) {
            return VOID_TYPE;
        }
        return AsmType.getType(TypeSignatureFormatter.getReturnDescriptor(param0));
    }

    public abstract char getTypeChar();
}

