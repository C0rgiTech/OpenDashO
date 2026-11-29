package com.preemptive.dasho.support.crypto;

import com.preemptive.dasho.support.http.server.AbstractResourceHandle;
import java.io.InputStream;
import java.security.KeyStore;
import java.security.cert.CRL;
import java.security.cert.CertificateFactory;
import java.util.Collection;
import java.util.Objects;

public class KeyStoreLoader {
    public static KeyStore loadKeyStore(AbstractResourceHandle param0, String param1, String param2, String param3) throws Exception {
        char[] cArray;
        KeyStore v4 = null;
        if (param0 == null) return v4;
        Objects.requireNonNull(param1, "storeType cannot be null");
        v4 = param2 != null ? KeyStore.getInstance(param1, param2) : KeyStore.getInstance(param1);
        if (!param0.exists()) {
            throw new IllegalStateException(param0.getName2() + " is not a valid keystore");
        }
        InputStream v5 = param0.openStream();
        cArray = param3 == null ? null : param3.toCharArray();
        v4.load(v5, cArray);
        if (v5 == null) return v4;
        v5.close();
        return v4;
    }

    public static Collection<? extends CRL> getAliases(String param0) throws Exception {
        Collection<? extends CRL> v1;
        block4: {
            v1 = null;
            if (param0 != null) {
                InputStream v2 = null;
                try {
                    v2 = AbstractResourceHandle.fromPath(param0).openStream();
                    v1 = CertificateFactory.getInstance("X.509").generateCRLs(v2);
                }
                finally {
                    if (v2 == null) break block4;
                }
                v2.close();
            }
        }
        return v1;
    }
}
