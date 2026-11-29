package com.preemptive.dasho.support.http;

import com.preemptive.dasho.app.ArgumentAssertions;
import java.net.InetAddress;
import java.net.InetSocketAddress;
import java.net.SocketAddress;

public final class SocketAddressFormatter {
    public static void appendAddress(StringBuilder param0, SocketAddress param1) {
        Object object;
        InetSocketAddress v2;
        block3: {
            block1: {
                InetAddress v3;
                block2: {
                    ArgumentAssertions.checkNotNull(param0, "Buffer");
                    ArgumentAssertions.checkNotNull(param1, "Socket address");
                    if (!(param1 instanceof InetSocketAddress)) break block1;
                    v2 = (InetSocketAddress)param1;
                    v3 = v2.getAddress();
                    if (v3 == null) break block2;
                    object = v3.getHostAddress();
                    break block3;
                }
                object = v3;
                break block3;
            }
            param0.append(param1);
            return;
        }
        param0.append(object).append(':').append(v2.getPort());
    }
}
