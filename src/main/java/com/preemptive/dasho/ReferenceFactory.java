package com.preemptive.dasho;

import com.preemptive.dasho.CallSiteItem;
import com.preemptive.dasho.DexFileReader;
import com.preemptive.dasho.DexMethodReference;
import com.preemptive.dasho.DexReference;
import com.preemptive.dasho.FieldNameEntry;
import com.preemptive.dasho.MessageException;
import com.preemptive.dasho.MethodHandleValue2;
import com.preemptive.dasho.MethodNameEntry;
import com.preemptive.dasho.NamedStringListMessage;
import com.preemptive.dasho.NonNull;
import com.preemptive.dasho.PooledNameEntry;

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

