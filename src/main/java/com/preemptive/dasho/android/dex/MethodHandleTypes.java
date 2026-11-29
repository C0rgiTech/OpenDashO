package com.preemptive.dasho.android.dex;

import com.preemptive.dasho.support.logging.MessageException;
import com.preemptive.dasho.annotations.NonNull;
import com.preemptive.dasho.support.collections.NullableMap;

public class MethodHandleTypes {
    private static final NullableMap<Integer, String> TYPE_NAMES = ((ImmutableBiMap.Builder)((ImmutableBiMap.Builder)((ImmutableBiMap.Builder)((ImmutableBiMap.Builder)((ImmutableBiMap.Builder)((ImmutableBiMap.Builder)((ImmutableBiMap.Builder)((ImmutableBiMap.Builder)((ImmutableBiMap.Builder)new ImmutableBiMap.Builder().put((Object)0, "static-put")).put((Object)1, "static-get")).put((Object)2, "instance-put")).put((Object)3, "instance-get")).put((Object)4, "invoke-static")).put((Object)5, "invoke-instance")).put((Object)6, "invoke-constructor")).put((Object)7, "invoke-direct")).put((Object)8, "invoke-interface")).build();

    @NonNull
    public static String getName(int param0) {
        String v1 = (String)TYPE_NAMES.get(param0);
        if (v1 == null) {
            throw new InvalidMethodHandleTypeException(param0);
        }
        return v1;
    }

    public static class InvalidMethodHandleTypeException
    extends MessageException {
        private final int typeCode;

        public InvalidMethodHandleTypeException(int param1) {
            super("Invalid method handle type: %d", param1);
            this.typeCode = param1;
        }
    }
}
