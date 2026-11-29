package com.preemptive.dasho;

import com.preemptive.dasho.ArgumentAssertions;
import com.preemptive.dasho.AttributeValue;
import com.preemptive.dasho.FormattedHeader;
import com.preemptive.dasho.GrowableCharBuffer;
import com.preemptive.dasho.HttpLineFormatter;
import com.preemptive.dasho.HttpRequestLine;
import com.preemptive.dasho.HttpStatusLine;
import com.preemptive.dasho.ProtocolVersion;

public class HttpLineGenerator
implements HttpLineFormatter {
    @Deprecated
    public static final HttpLineGenerator LEGACY = new HttpLineGenerator();
    public static final HttpLineGenerator INSTANCE = new HttpLineGenerator();

    public GrowableCharBuffer recycle(GrowableCharBuffer param1) {
        GrowableCharBuffer v2 = param1;
        if (v2 == null) return new GrowableCharBuffer(64);
        v2.clear();
        return v2;
    }

    public GrowableCharBuffer generateVersion(GrowableCharBuffer param1, ProtocolVersion param2) {
        ArgumentAssertions.checkNotNull(param2, "Protocol version");
        GrowableCharBuffer v3 = param1;
        int v4 = this.getVersionLength(param2);
        if (v3 == null) {
            v3 = new GrowableCharBuffer(v4);
        } else {
            v3.setLength(v4);
        }
        v3.appendString(param2.getProtocolName());
        v3.appendChar('/');
        v3.appendString(Integer.toString(param2.getMajorVersion()));
        v3.appendChar('.');
        v3.appendString(Integer.toString(param2.getMinorVersion()));
        return v3;
    }

    public int getVersionLength(ProtocolVersion param1) {
        return param1.getProtocolName().length() + 4;
    }

    @Override
    public GrowableCharBuffer generateRequestLine(GrowableCharBuffer param1, HttpStatusLine param2) {
        ArgumentAssertions.checkNotNull(param2, "Request line");
        GrowableCharBuffer v3 = this.recycle(param1);
        this.generateRequest(v3, param2);
        return v3;
    }

    public void generateRequest(GrowableCharBuffer param1, HttpStatusLine param2) {
        String v3 = param2.getStatusLine();
        String v4 = param2.getReasonPhrase();
        int v5 = v3.length() + 1 + v4.length() + 1 + this.getVersionLength(param2.getProtocolVersion());
        param1.setLength(v5);
        param1.appendString(v3);
        param1.appendChar(' ');
        param1.appendString(v4);
        param1.appendChar(' ');
        this.generateVersion(param1, param2.getProtocolVersion());
    }

    public GrowableCharBuffer generateStatusLine(GrowableCharBuffer param1, HttpRequestLine param2) {
        ArgumentAssertions.checkNotNull(param2, "Status line");
        GrowableCharBuffer v3 = this.recycle(param1);
        this.generateResponse(v3, param2);
        return v3;
    }

    public void generateResponse(GrowableCharBuffer param1, HttpRequestLine param2) {
        int v3 = this.getVersionLength(param2.getProtocolVersion()) + 1 + 3 + 1;
        String v4 = param2.getReasonPhrase();
        if (v4 != null) {
            v3 += v4.length();
        }
        param1.setLength(v3);
        this.generateVersion(param1, param2.getProtocolVersion());
        param1.appendChar(' ');
        param1.appendString(Integer.toString(param2.getStatusCode()));
        param1.appendChar(' ');
        if (v4 != null) {
            param1.appendString(v4);
        }
    }

    @Override
    public GrowableCharBuffer generateHeader(GrowableCharBuffer param1, AttributeValue param2) {
        GrowableCharBuffer v3;
        ArgumentAssertions.checkNotNull(param2, "Header");
        if (param2 instanceof FormattedHeader) {
            v3 = ((FormattedHeader)param2).getBuffer();
        } else {
            v3 = this.recycle(param1);
            this.generateHeaderContent(v3, param2);
        }
        return v3;
    }

    public void generateHeaderContent(GrowableCharBuffer param1, AttributeValue param2) {
        String v3 = param2.getName();
        String v4 = param2.getValue();
        int v5 = v3.length() + 2;
        if (v4 != null) {
            v5 += v4.length();
        }
        param1.setLength(v5);
        param1.appendString(v3);
        param1.appendString(": ");
        if (v4 != null) {
            param1.setLength(param1.length() + v4.length());
            for (int v6 = 0; v6 < v4.length(); ++v6) {
                char v7 = v4.charAt(v6);
                if (v7 == '\r' || v7 == '\n' || v7 == '\f' || v7 == '\u000b') {
                    v7 = ' ';
                }
                param1.appendChar(v7);
            }
        }
    }
}

