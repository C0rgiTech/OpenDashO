package com.preemptive.dasho.android.dex.instructions;

import com.preemptive.dasho.android.dex.CallSiteItem;
import com.preemptive.dasho.android.dex.DexFileReader;
import com.preemptive.dasho.android.dex.DexMethodReference;
import com.preemptive.dasho.android.dex.DexReference;
import com.preemptive.dasho.android.dex.FieldNameEntry;
import com.preemptive.dasho.support.logging.MessageException;
import com.preemptive.dasho.android.dex.MethodHandleValue2;
import com.preemptive.dasho.android.dex.MethodNameEntry;
import com.preemptive.dasho.android.dex.NamedStringListMessage;
import com.preemptive.dasho.annotations.NonNull;
import com.preemptive.dasho.android.dex.PooledNameEntry;

public abstract class ReferenceFactory {
    public static DexReference create(@NonNull DexFileReader param0, int param1, int param2) {
        switch (param1) {
            case 0: {
                return new MethodNameEntry(param0, param2);
            }
            case 6: {
                return new MethodHandleValue2(param0, param2);
            }
            case 3: {
                return new DexMethodReference(param0, param2);
            }
            case 1: {
                return new FieldNameEntry(param0, param2);
            }
            case 5: {
                return new CallSiteItem(param0, param2);
            }
            case 4: {
                return new NamedStringListMessage(param0, param2);
            }
            case 2: {
                return new PooledNameEntry(param0, param2);
            }
        }
        throw new MessageException("Invalid reference type: %d", param1);
    }
}
