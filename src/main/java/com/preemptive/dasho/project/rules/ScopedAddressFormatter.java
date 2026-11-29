package com.preemptive.dasho.project.rules;

import com.preemptive.dasho.support.http.InetAddresses;
import com.preemptive.dasho.annotations.NonNull;
import java.net.Inet6Address;

public class ScopedAddressFormatter {
    public static String formatScopedAddress(@NonNull Inet6Address param0) {
        String v1 = InetAddresses.toAddrString(param0);
        int v2 = param0.getScopeId();
        if (v2 != 0) {
            v1 = v1 + "%" + v2;
        }
        return v1;
    }
}
