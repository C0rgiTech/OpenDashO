package com.preemptive.dasho;

import com.preemptive.dasho.DiagnosticLocation;
import com.preemptive.dasho.IndexSection;

public interface CallSiteArrayLookup<CallSiteKey extends DiagnosticLocation, EncodedArrayKey>
extends IndexSection<CallSiteKey> {
    public EncodedArrayKey getEncodedArrayKey(CallSiteKey var1);
}

