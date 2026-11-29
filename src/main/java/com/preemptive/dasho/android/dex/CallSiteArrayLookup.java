package com.preemptive.dasho.android.dex;


public interface CallSiteArrayLookup<CallSiteKey extends DiagnosticLocation, EncodedArrayKey>
extends IndexSection<CallSiteKey> {
    public EncodedArrayKey getEncodedArrayKey(CallSiteKey var1);
}
