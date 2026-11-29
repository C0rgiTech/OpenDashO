package com.preemptive.dasho;

import com.preemptive.dasho.BytecodeMethodModel;
import com.preemptive.dasho.ClassConstant2;
import com.preemptive.dasho.IntegerConstant;
import com.preemptive.dasho.MemberRefItem;
import com.preemptive.dasho.MethodrefConstant;
import com.preemptive.dasho.NameAndTypeConstant;
import com.preemptive.dasho.StringConstant;
import com.preemptive.dasho.Utf8Constant2;

public class ConstantFactory {
    public static Utf8Constant2 createUtf8(String param0) {
        return Utf8Constant2.intern(param0);
    }

    public static StringConstant createTypeConstant(String param0) {
        return (StringConstant)new StringConstant(ConstantFactory.createUtf8(param0)).canonicalize();
    }

    public static IntegerConstant createIntegerConstant(int param0) {
        return (IntegerConstant)new IntegerConstant(param0).canonicalize();
    }

    public static ClassConstant2 createClassConstant(String param0) {
        return (ClassConstant2)new ClassConstant2(ConstantFactory.createUtf8(param0)).canonicalize();
    }

    public static NameAndTypeConstant createNameAndTypeConstant(String param0, String param1) {
        return (NameAndTypeConstant)new NameAndTypeConstant(ConstantFactory.createUtf8(param0), ConstantFactory.createUtf8(param1)).canonicalize();
    }

    public static MethodrefConstant createMemberConstant(String param0, String param1, String param2) {
        return (MethodrefConstant)new MethodrefConstant(ConstantFactory.createClassConstant(param0), ConstantFactory.createNameAndTypeConstant(param1, param2)).canonicalize();
    }

    public static MemberRefItem createTypedConstant(int param0, BytecodeMethodModel param1) {
        MethodrefConstant v2 = ConstantFactory.createMemberConstant(param1.ownerClass.getResolvedRef().getInternalName(), param1.computeOriginalName(), param1.getDescriptorText());
        return (MemberRefItem)new MemberRefItem(param0, v2, param1).canonicalize();
    }
}

