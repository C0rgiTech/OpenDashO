package com.preemptive.dasho;

import com.preemptive.dasho.ShelfLifeKeyReader;
import com.preemptive.dasho.SignatureHelper;
import java.io.UnsupportedEncodingException;
import java.security.GeneralSecurityException;
import java.text.SimpleDateFormat;
import java.util.Base64;
import java.util.Date;
import java.util.Map;
import java.util.Properties;
import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;

public final class ShelfLifeToken {
    private static final SimpleDateFormat dateFormat = new SimpleDateFormat("MM/dd/yyyy");
    private static final byte[] shelfLifeId;
    private static final byte[] certificate;
    private static final byte[] signature;
    private static final byte[] userHmac;
    private static final byte[] hmacKey;
    private final ShelfLifeKeyReader certificateVerifier;
    private Date expirationDate;
    private Date warningDate;
    private int expirationPeriod = -1;
    private int warningPeriod = -1;
    private final Properties properties = new Properties();
    private static final Base64.Encoder base64Encoder;

    public ShelfLifeToken(ShelfLifeKeyReader param1) {
        if (param1 == null) {
            throw new IllegalArgumentException();
        }
        this.certificateVerifier = param1;
    }

    public boolean isExpired() {
        if (this.expirationDate != null) {
            return this.warningDate == null || this.warningDate.before(this.expirationDate);
        }
        return this.expirationPeriod >= 0;
    }

    public String toString() {
        StringBuilder v1 = new StringBuilder();
        StringBuilder v2 = new StringBuilder();
        String v3;
        if (this.expirationDate != null) {
            v3 = dateFormat.format(this.expirationDate);
            v2.append(v3);
            this.appendElement(v1, "ExpirationDate", v3);
        }
        if (this.expirationPeriod >= 0) {
            v3 = Integer.toString(this.expirationPeriod);
            v2.append(v3);
            this.appendElement(v1, "ExpirationPeriod", v3);
        }
        if (this.warningDate != null) {
            v3 = dateFormat.format(this.warningDate);
            v2.append(v3);
            this.appendElement(v1, "WarningDate", v3);
        }
        if (this.warningPeriod >= 0) {
            v3 = Integer.toString(this.warningPeriod);
            v2.append(v3);
            this.appendElement(v1, "WarningPeriod", v3);
        }
        if (!this.properties.isEmpty()) {
            for (Map.Entry<Object, Object> v5 : this.properties.entrySet()) {
                String v6 = v5.getKey().toString();
                String v7 = v5.getValue().toString();
                if (v6.length() <= 0) {
                    continue;
                }
                v1.append("<").append("Property").append(">\n");
                this.appendElement(v1, "Name", v6);
                this.appendElement(v1, "Value", v7);
                v1.append("</").append("Property").append(">\n");
                v2.append(v6).append(v7);
            }
        }
        try {
            Mac v42 = Mac.getInstance("HmacSHA1");
            v3 = base64Encoder.encodeToString(SignatureHelper.sign(true, SignatureHelper.hashWithKey(SignatureHelper.hmac(userHmac, 42), 32), SignatureHelper.hashWithKey(SignatureHelper.hmac(hmacKey, 81), 16), this.certificateVerifier.getShelfLifeId()));
            v2.append(v3);
            this.appendElement(v1, "ShelfLifeID", v3);
            v3 = base64Encoder.encodeToString(this.certificateVerifier.getCertificate());
            v2.append(v3);
            this.appendElement(v1, "PreEmptiveCertificate", v3);
            v3 = base64Encoder.encodeToString(this.certificateVerifier.getSignature());
            v2.append(v3);
            this.appendElement(v1, "PreEmptiveSignature", v3);
            v42.init(new SecretKeySpec(SignatureHelper.hashWithKey(SignatureHelper.hmac(signature, 81), 32), "HmacSHA1"));
            v3 = base64Encoder.encodeToString(v42.doFinal(v2.toString().getBytes("UTF-16LE")));
            StringBuilder v5 = new StringBuilder();
            this.appendElement(v5, "UserHMAC", v3);
            v1.insert(0, (CharSequence)v5);
        }
        catch (GeneralSecurityException v42) {
            throw new RuntimeException(v42);
        }
        catch (UnsupportedEncodingException v43) {
            throw new RuntimeException(v43);
        }
        v1.insert(0, "<ShelfLifeToken>\n").append("</").append("ShelfLifeToken").append(">\n");
        return v1.toString();
    }

    public String getShelfLifeId() {
        String string;
        try {
            string = base64Encoder.encodeToString(SignatureHelper.sign(true, SignatureHelper.hashWithKey(SignatureHelper.hmac(shelfLifeId, 42), 32), SignatureHelper.hashWithKey(SignatureHelper.hmac(certificate, 81), 16), this.toString().getBytes()));
        }
        catch (GeneralSecurityException v1) {
            throw new RuntimeException(v1);
        }
        return string;
    }

    public void setExpirationDate(Date param1) {
        this.expirationDate = param1;
        this.expirationPeriod = -1;
    }

    public void setWarningDate(Date param1) {
        this.warningDate = param1;
        this.warningPeriod = -1;
    }

    public void setExpirationPeriod(int param1) {
        this.expirationPeriod = param1;
        this.expirationDate = null;
    }

    public void setWarningPeriod(int param1) {
        this.warningPeriod = param1;
        this.warningDate = null;
    }

    public void setProperties(Properties param1) {
        this.properties.clear();
        if (param1 != null) {
            this.properties.putAll((Map<?, ?>)param1);
        }
    }

    private final void appendElement(StringBuilder param1, String param2, String param3) {
        param1.append("<").append(param2).append('>');
        int v4 = param3.length();
        block6: for (int v5 = 0; v5 < v4; ++v5) {
            char v6 = param3.charAt(v5);
            switch (v6) {
                case '>': {
                    param1.append("&gt;");
                    continue block6;
                }
                case '\"': {
                    param1.append("&quot;");
                    continue block6;
                }
                case '<': {
                    param1.append("&lt;");
                    continue block6;
                }
                default: {
                    if (v6 >= ' ' && v6 < '\u007f') {
                        param1.append(v6);
                        continue block6;
                    }
                    param1.append("&#x").append(Integer.toHexString(v6).toUpperCase()).append(';');
                    continue block6;
                }
                case '&': {
                    param1.append("&amp;");
                }
            }
        }
        param1.append("</").append(param2).append(">\n");
    }

    static {
        base64Encoder = Base64.getEncoder();
        try {
            shelfLifeId = "Dbj7+6wGataas3xWAm3#j61A!OwFq:".getBytes("UTF-16LE");
            certificate = "JtA>4h{vJ<lnhr-o8P+KFVgHQuD+R_".getBytes("UTF-16LE");
            userHmac = "Hx:Y.\\2.}^<N@.<dvoL\\h1W>[pQ$=#".getBytes("UTF-16LE");
            hmacKey = "P@)P02$c/jB%]64pKG?X$^@gQck<{5.".getBytes("UTF-16LE");
            signature = "mh$a4[hkV,T(vME(0tSVRncmO%0d%;".getBytes("UTF-16LE");
        }
        catch (UnsupportedEncodingException v0) {
            throw new Error(v0);
        }
    }
}

