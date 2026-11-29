package com.preemptive.dasho.support.json;

import com.preemptive.dasho.bytecode.model.ClassName;
import com.preemptive.dasho.bytecode.model.ClassStreamProvider;
import com.preemptive.dasho.support.io.FileUtils;
import com.preemptive.dasho.support.io.StreamUtils;
import com.preemptive.exception.DashOClassNotFoundException;
import com.preemptive.exception.DashOException;
import java.io.IOException;
import java.io.InputStream;

public abstract class TypeAdapterCodec<ResolvedType> {
    private final ClassStreamProvider[] adapters;

    public TypeAdapterCodec(ClassStreamProvider ... param1) {
        this.adapters = param1;
    }

    public abstract ResolvedType resolveBytes(ClassName var1, byte[] var2) throws DashOException;

    public ResolvedType createAdapter(ClassName param1) throws DashOException {
        InputStream v2 = null;
        try {
            ClassStreamProvider[] classStreamProviderArray = this.adapters;
            int v4 = classStreamProviderArray.length;
            int v5 = 0;
            ClassStreamProvider v6;
            while (v5 < v4 && (v2 = (v6 = classStreamProviderArray[v5]).openStream(param1)) == null) {
                ++v5;
            }
            if (v2 == null) {
                throw new DashOClassNotFoundException(param1);
            }
            return this.resolveBytes(param1, StreamUtils.toByteArray(v2));
        }
        catch (IOException iOException) {
            throw new DashOException("Problem reading " + param1.getName(), iOException);
        }
        finally {
            FileUtils.closeQuietly(v2);
        }
    }
}
