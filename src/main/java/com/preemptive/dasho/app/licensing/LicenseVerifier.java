package com.preemptive.dasho.app.licensing;

import com.preemptive.dasho.support.crypto.PasswordGenerator;
import java.nio.charset.StandardCharsets;
import java.security.InvalidKeyException;
import java.security.KeyFactory;
import java.security.NoSuchAlgorithmException;
import java.security.PublicKey;
import java.security.Signature;
import java.security.SignatureException;
import java.security.spec.InvalidKeySpecException;
import java.security.spec.X509EncodedKeySpec;
import java.util.Arrays;
import java.util.Base64;
import java.util.Iterator;
import java.util.List;

public class LicenseVerifier {
    private static final Base64.Decoder base64Decoder = Base64.getDecoder();

    private final List<String> getSupportedAlgorithms() {
        return Arrays.asList("MIIBIDANBgkqhkiG9w0BAQEFAAOCAQ0AMIIBCAKCAQEAqQmu2yOavf44oGtpytB3WMjJSDqNDszLPmhMtAnggSgZwsbtZq/8Zl5u2DgP467Mb+TAmkkYLTAgYgTILi+QL4lFxUNKPLJeObZ0HdwVGmn3kV4IoXSGk/P3j9AgT9gpoHvKrQpyVerf7FwHWOtDLJRsQJ+X5I1Q43vbeOYdmbRmtlx4u85TIVberL02DkOYFjIDI9myIc6RVsPKBcgJF1yC/GJucBazavE11gdiISuYSEn1gz7GGfW4kB/cUwprJqmrrueTxyKYdh64zbYtjlXs7h/n7uRpv3QJ57fa+u+oCWZHTR1xSBR9OqylEO96oTx+B3ZUbBWjT8sezQpz2wIBJQ==", "MIIBIDANBgkqhkiG9w0BAQEFAAOCAQ0AMIIBCAKCAQEAnUROFvBVdMe6lbzi4B0x6twyvDlC1yCOYqN93VJsQ8zo7okdiWvvovfsPbgJnG6SSE/cigbpwRprU93KdPpHe16rJoA2CDYHZaBA3SrAJyRsbk8Z09E+PoKitMmN1S4TpdYZY2IKMQ9Wkkrgd/bTP/PGibqUqxEhmMYBcqf+btRnBkzJscQyfeeitGukypTj/p0IDyjgr+/yZj5N4TJoGKXgBCn/+X7Q84aCd307lC4+F0f+OwyeRC5d0UPMeECtQW1bCho11C9Z8mLDpiK4N6LV2zL7pAXpha5AwHedyzq44IhrESePrZlaPffGWB9zErdQJUaIcmuQUpB031jXuQIBJQ==");
    }

    public boolean verifySignature(String param1, String param2, String param3) {
        if (param3 == null) {
            return false;
        }
        try {
            KeyFactory v4 = KeyFactory.getInstance("RSA");
            Iterator<String> v5 = this.getSupportedAlgorithms().iterator();
            if (!v5.hasNext()) return false;
            String v6 = v5.next();
            return this.verifySignedToken(param1, param2, param3, v4.generatePublic(new X509EncodedKeySpec(base64Decoder.decode(v6))));
        }
        catch (NoSuchAlgorithmException | InvalidKeySpecException generalSecurityException) {
            return false;
        }
    }

    private final boolean verifySignedToken(String param1, String param2, String param3, PublicKey param4) {
        try {
            Signature v5 = Signature.getInstance("SHA256withRSA");
            v5.initVerify(param4);
            String v6 = param1 + param2;
            v5.update(v6.getBytes(StandardCharsets.UTF_8));
            return v5.verify(base64Decoder.decode(param3));
        }
        catch (IllegalArgumentException | InvalidKeyException | NoSuchAlgorithmException | SignatureException exception) {
            return false;
        }
    }

    public String getCertificateAlias() {
        return PasswordGenerator.generate(32);
    }
}
