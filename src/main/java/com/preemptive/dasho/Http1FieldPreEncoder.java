package com.preemptive.dasho;

import com.preemptive.dasho.ArgumentAssertions;
import com.preemptive.dasho.ArrayCodec;
import com.preemptive.dasho.GrowableCharBuffer;
import com.preemptive.dasho.NameValuePair2;

public class Http1FieldPreEncoder
implements ArrayCodec {
    @Deprecated
    public static final Http1FieldPreEncoder HTTP_1_0 = new Http1FieldPreEncoder();
    public static final Http1FieldPreEncoder HTTP_1_1 = new Http1FieldPreEncoder();

    public GrowableCharBuffer encodeFields(GrowableCharBuffer param1, NameValuePair2[] param2, boolean param3) {
        ArgumentAssertions.checkNotNull(param2, "Header parameter array");
        int v4 = this.getEncodedSize(param2);
        GrowableCharBuffer v5 = param1;
        if (v5 == null) {
            v5 = new GrowableCharBuffer(v4);
        } else {
            v5.setLength(v4);
        }
        int v6 = 0;
        while (v6 < param2.length) {
            if (v6 > 0) {
                v5.appendString("; ");
            }
            this.encodeField(v5, param2[v6], param3);
            ++v6;
        }
        return v5;
    }

    public int getEncodedSize(NameValuePair2[] param1) {
        if (param1 == null) return 0;
        if (param1.length < 1) {
            return 0;
        }
        int v2 = param1.length - 1 << 1;
        int v3 = param1.length;
        int v4 = 0;
        while (v4 < v3) {
            NameValuePair2 v5 = param1[v4];
            v2 += this.getEncodedFieldSize(v5);
            ++v4;
        }
        return v2;
    }

    public GrowableCharBuffer encodeField(GrowableCharBuffer param1, NameValuePair2 param2, boolean param3) {
        ArgumentAssertions.checkNotNull(param2, "Name / value pair");
        int v4 = this.getEncodedFieldSize(param2);
        GrowableCharBuffer v5 = param1;
        if (v5 == null) {
            v5 = new GrowableCharBuffer(v4);
        } else {
            v5.setLength(v4);
        }
        v5.appendString(param2.getName());
        String v6 = param2.getValue();
        if (v6 != null) {
            v5.appendChar('=');
            this.encodeValue(v5, v6, param3);
        }
        return v5;
    }

    public int getEncodedFieldSize(NameValuePair2 param1) {
        if (param1 == null) {
            return 0;
        }
        int v2 = param1.getName().length();
        String v3 = param1.getValue();
        if (v3 == null) return v2;
        return v2 += 3 + v3.length();
    }

    public void encodeValue(GrowableCharBuffer param1, String param2, boolean param3) {
        int v5;
        boolean v4 = param3;
        if (!v4) {
            for (v5 = 0; v5 < param2.length() && !v4; ++v5) {
                v4 = this.isQuotableChar(param2.charAt(v5));
            }
        }
        if (v4) {
            param1.appendChar('\"');
        }
        v5 = 0;
        boolean bl = true;
        while (true) {
            char v6 = '\0';
            if (!bl || (bl = false) || !true) {
                param1.appendChar(v6);
                ++v5;
            }
            if (v5 >= param2.length()) {
                if (!v4) return;
                param1.appendChar('\"');
                return;
            }
            v6 = param2.charAt(v5);
            if (!this.isEscapableChar(v6)) continue;
            param1.appendChar('\\');
        }
    }

    public boolean isQuotableChar(char param1) {
        if (" ;,:@()<>\\\"/[]?={}\t".indexOf(param1) < 0) return false;
        return true;
    }

    public boolean isEscapableChar(char param1) {
        return "\"\\".indexOf(param1) >= 0;
    }
}

