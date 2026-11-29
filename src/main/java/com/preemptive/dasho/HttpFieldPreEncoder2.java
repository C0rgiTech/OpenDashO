package com.preemptive.dasho;

import com.preemptive.dasho.HttpFieldPreEncoder;
import com.preemptive.dasho.HttpVersion;
import java.nio.charset.StandardCharsets;
import java.util.Arrays;
import org.eclipse.jetty.http.HttpHeader;

public class HttpFieldPreEncoder2
implements HttpFieldPreEncoder {
    @Override
    public HttpVersion getHttpVersion() {
        return HttpVersion.HTTP_1_0;
    }

    @Override
    public byte[] getEncodedField(HttpHeader param1, String param2, String param3) {
        if (param1 != null) {
            int v4 = param1.getBytesWithColon().length;
            byte[] v5 = Arrays.copyOf(param1.getBytesWithColon(), v4 + param3.length() + 2);
            System.arraycopy(param3.getBytes(StandardCharsets.ISO_8859_1), 0, v5, v4, param3.length());
            v5[v5.length - 2] = 13;
            v5[v5.length - 1] = 10;
            return v5;
        }
        byte[] v4 = param2.getBytes(StandardCharsets.ISO_8859_1);
        byte[] v5 = param3.getBytes(StandardCharsets.ISO_8859_1);
        byte[] v6 = Arrays.copyOf(v4, v4.length + 2 + v5.length + 2);
        v6[v4.length] = 58;
        v6[v4.length + 1] = 32;
        System.arraycopy(v5, 0, v6, v4.length + 2, v5.length);
        v6[v6.length - 2] = 13;
        v6[v6.length - 1] = 10;
        return v6;
    }
}

