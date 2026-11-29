package com.preemptive.dasho;

import com.preemptive.dasho.ContinueExpectationChecker;
import com.preemptive.dasho.HttpContext;
import com.preemptive.dasho.HttpResponse;
import com.preemptive.dasho.HttpResponse3;

public class SuccessStrategy
implements ContinueExpectationChecker {
    public static final SuccessStrategy INSTANCE = new SuccessStrategy();

    @Override
    public boolean shouldContinue(HttpResponse param1, HttpContext param2) {
        ArgumentAssertions.checkNotNull(param1, "HTTP response");
        ArgumentAssertions.checkNotNull(param2, "HTTP context");
        if (param1.getStatusLine().getStatusCode() == 204) {
            AttributeValue v3 = param1.getFirstHeader("Content-Length");
            if (v3 != null) {
                try {
                    int v4 = Integer.parseInt(v3.getValue());
                    if (v4 > 0) {
                        return false;
                    }
                }
                catch (NumberFormatException var15) {
                    // empty catch block
                }
            }
            AttributeValue v19 = param1.getFirstHeader("Transfer-Encoding");
            if (v19 != null) {
                return false;
            }
        }
        HttpResponse3 v18 = (HttpResponse3)param2.getAttribute("http.request");
        if (v18 != null) {
            try {
                HttpTokenParser v20 = new HttpTokenParser(v18.getProtocolVersionByName("Connection"));
                while (v20.hasNext()) {
                    String v5 = v20.nextString();
                    if (!"Close".equalsIgnoreCase(v5)) continue;
                    return false;
                }
            }
            catch (ScanRuntimeException v17) {
                return false;
            }
        }
        ProtocolVersion v21 = param1.getStatusLine().getProtocolVersion();
        AttributeValue v22 = param1.getFirstHeader("Transfer-Encoding");
        if (v22 != null) {
            if (!"chunked".equalsIgnoreCase(v22.getValue())) {
                return false;
            }
        } else if (this.matches(v18, param1)) {
            AttributeValue[] v6 = param1.getHeaders("Content-Length");
            if (v6.length != 1) {
                return false;
            }
            AttributeValue v7 = v6[0];
            try {
                long v8 = Long.parseLong(v7.getValue());
                if (v8 < 0L) {
                    return false;
                }
            }
            catch (NumberFormatException var14) {
                return false;
            }
        }
        AttributeIterator v23 = param1.getProtocolVersionByName("Connection");
        if (!v23.hasNext()) {
            v23 = param1.getProtocolVersionByName("Proxy-Connection");
        }
        if (v23.hasNext()) {
            try {
                HttpTokenParser v24 = new HttpTokenParser(v23);
                boolean v10 = false;
                while (v24.hasNext()) {
                    String v11 = v24.nextString();
                    if ("Close".equalsIgnoreCase(v11)) {
                        return false;
                    }
                    if (!"Keep-Alive".equalsIgnoreCase(v11)) continue;
                    v10 = true;
                }
                if (v10) {
                    return true;
                }
            }
            catch (ScanRuntimeException v16) {
                return false;
            }
        }
        return !v21.isCompatibleWith(HttpProtocolVersion.HTTP_1_0);
    }

    private final boolean matches(HttpResponse3 param1, HttpResponse param2) {
        if (param1 != null && param1.getRequestLine().getStatusLine().equalsIgnoreCase("HEAD")) {
            return false;
        }
        int v3 = param2.getStatusLine().getStatusCode();
        if (v3 < 200) return false;
        if (v3 == 204) return false;
        if (v3 == 304) return false;
        if (v3 == 205) return false;
        return true;
    }
}

