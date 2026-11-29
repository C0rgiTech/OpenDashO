package com.preemptive.dasho.bytecode.constantpool;

import com.preemptive.dasho.android.dex.BooleanValue;
import com.preemptive.dasho.android.dex.BooleanValue2;
import com.preemptive.dasho.android.dex.ByteCodeKey;
import com.preemptive.dasho.android.dex.ByteConstant;
import com.preemptive.dasho.support.text.CharCodeKey;
import com.preemptive.dasho.android.dex.CharConstant;
import com.preemptive.dasho.android.dex.ClassRuleSettings;
import com.preemptive.dasho.bytecode.model.ClassTypeInfo2;
import com.preemptive.dasho.android.dex.DefaultPriority;
import com.preemptive.dasho.android.dex.DelegateProvider;
import com.preemptive.dasho.android.dex.DoubleConstant;
import com.preemptive.dasho.android.dex.DoubleValue;
import com.preemptive.dasho.android.dex.EncodedValue;
import com.preemptive.dasho.android.dex.FieldHandleValue;
import com.preemptive.dasho.android.dex.FieldNameTypeConstant;
import com.preemptive.dasho.bytecode.model.FieldRefHolder;
import com.preemptive.dasho.bytecode.model.FieldRefValue;
import com.preemptive.dasho.android.dex.FieldReferenceValue;
import com.preemptive.dasho.android.dex.FloatCodeKey;
import com.preemptive.dasho.android.dex.FloatConstant2;
import com.preemptive.dasho.support.collections.FunctionConverter;
import com.preemptive.dasho.android.dex.ImmutableList;
import com.preemptive.dasho.android.dex.IntCodeKey;
import com.preemptive.dasho.android.dex.IntConstant;
import com.preemptive.dasho.support.collections.ListValue;
import com.preemptive.dasho.android.dex.LongCodeKey;
import com.preemptive.dasho.android.dex.LongConstant2;
import com.preemptive.dasho.support.logging.MessageException;
import com.preemptive.dasho.android.dex.MethodHandleValue;
import com.preemptive.dasho.android.dex.MethodNameTypeConstant;
import com.preemptive.dasho.bytecode.model.MethodRefValue;
import com.preemptive.dasho.android.dex.MethodReferenceValue;
import com.preemptive.dasho.annotations.NonNull;
import com.preemptive.dasho.support.validation.Preconditions;
import com.preemptive.dasho.support.collections.PriorityValue;
import com.preemptive.dasho.android.dex.PrototypeValue;
import com.preemptive.dasho.android.dex.ProviderList;
import com.preemptive.dasho.android.dex.ShortCodeKey;
import com.preemptive.dasho.android.dex.ShortConstant;
import com.preemptive.dasho.support.text.StringValue;
import com.preemptive.dasho.support.text.TextValue;
import com.preemptive.dasho.android.dex.ValueProvider;
import javax.annotation.Nullable;

public class ConstantValueFactory {
    private static final FunctionConverter<EncodedValue, PriorityValue> TYPE_FILTER = new FunctionConverter<EncodedValue, PriorityValue>(){

        @Override
        public boolean test(@NonNull PriorityValue param1) {
            return param1 instanceof EncodedValue;
        }

        @Override
        @NonNull
        public EncodedValue apply(@NonNull PriorityValue param1) {
            return ConstantValueFactory.toTypedValue(param1);
        }
    };

    @NonNull
    public static EncodedValue toTypedValue(@NonNull PriorityValue param0) {
        switch (param0.getTypeId()) {
            case 29: {
                return ClassRuleSettings.copyWith((ClassTypeInfo2)param0);
            }
            case 21: {
                return ValueProvider.createhf9((PrototypeValue)param0);
            }
            case 2: {
                return ShortConstant.valueOf((ShortCodeKey)param0);
            }
            case 28: {
                return ProviderList.createmx0((ListValue)param0);
            }
            case 22: {
                return DelegateProvider.createlx6((MethodHandleValue)param0);
            }
            case 26: {
                return MethodReferenceValue.fromMethodReference((MethodRefValue)param0);
            }
            case 31: {
                return BooleanValue2.fromType((BooleanValue)param0);
            }
            case 30: {
                return DefaultPriority.INSTANCE;
            }
            case 27: {
                return FieldHandleValue.fromFieldHandle((FieldRefHolder)param0);
            }
            case 6: {
                return LongConstant2.valueOf((LongCodeKey)param0);
            }
            case 23: {
                return MethodNameTypeConstant.valueOf((TextValue)param0);
            }
            case 17: {
                return DoubleConstant.valueOf((DoubleValue)param0);
            }
            default: {
                Preconditions.checkArgument(false);
                return null;
            }
            case 16: {
                return FloatConstant2.valueOf((FloatCodeKey)param0);
            }
            case 3: {
                return CharConstant.valueOf((CharCodeKey)param0);
            }
            case 0: {
                return ByteConstant.valueOf((ByteCodeKey)param0);
            }
            case 25: {
                return FieldReferenceValue.fromFieldReference((FieldRefValue)param0);
            }
            case 24: {
                return FieldNameTypeConstant.valueOf((StringValue)param0);
            }
            case 4:
        }
        return IntConstant.valueOf((IntCodeKey)param0);
    }

    @NonNull
    public static PriorityValue parseValue(String param0) {
        switch (param0.charAt(0)) {
            case 'I': {
                return new IntConstant(0);
            }
            case 'C': {
                return new CharConstant('\u0000');
            }
            case 'J': {
                return new LongConstant2(0L);
            }
            case 'L':
            case '[': {
                return DefaultPriority.INSTANCE;
            }
            case 'F': {
                return new FloatConstant2(0.0f);
            }
            case 'Z': {
                return BooleanValue2.FALSE;
            }
            case 'S': {
                return new ShortConstant((short)0);
            }
            default: {
                throw new MessageException("Unrecognized type: %s", param0);
            }
            case 'B': {
                return new ByteConstant((byte)0);
            }
            case 'D':
        }
        return new DoubleConstant(0.0);
    }

    @NonNull
    public static ImmutableList<EncodedValue> filterValues(@Nullable Iterable<? extends PriorityValue> param0) {
        return TYPE_FILTER.transformIterator(param0);
    }
}
