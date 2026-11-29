package com.preemptive.dasho.support.crypto;

import com.preemptive.dasho.support.logging.Logger;
import com.preemptive.dasho.support.http.server.ResourceLoader;
import java.security.GeneralSecurityException;
import java.security.InvalidParameterException;
import java.security.KeyStore;
import java.security.KeyStoreException;
import java.security.Security;
import java.security.cert.CRL;
import java.security.cert.CertPathBuilder;
import java.security.cert.CertPathBuilderResult;
import java.security.cert.CertPathValidator;
import java.security.cert.CertSelector;
import java.security.cert.CertStore;
import java.security.cert.Certificate;
import java.security.cert.CertificateException;
import java.security.cert.CollectionCertStoreParameters;
import java.security.cert.PKIXBuilderParameters;
import java.security.cert.X509CertSelector;
import java.security.cert.X509Certificate;
import java.util.ArrayList;
import java.util.Collection;
import java.util.concurrent.atomic.AtomicLong;

public class CertificateValidator {
    private static final Logger logger = ResourceLoader.getLogger(CertificateValidator.class);
    private static AtomicLong trustStorePath = new AtomicLong();
    private KeyStore keyStore;
    private Collection<? extends CRL> validateServer;
    private int validateClient = -1;
    private boolean handshakeTimeout = false;
    private boolean certificateAlias = false;
    private String trustStore;

    public CertificateValidator(KeyStore param1, Collection<? extends CRL> param2) {
        if (param1 == null) {
            throw new InvalidParameterException("TrustStore must be specified for CertificateValidator.");
        }
        this.keyStore = param1;
        this.validateServer = param2;
    }

    public void validateAlias(KeyStore param1, Certificate param2) throws CertificateException {
        Certificate[] v3;
        if (param2 == null) return;
        if (!(param2 instanceof X509Certificate)) return;
        ((X509Certificate)param2).checkValidity();
        String v4 = null;
        try {
            if (param1 == null) {
                throw new InvalidParameterException("Keystore cannot be null");
            }
            v4 = param1.getCertificateAlias(param2);
            if (v4 == null) {
                v4 = "JETTY" + String.format("%016X", trustStorePath.incrementAndGet());
                param1.setCertificateEntry(v4, param2);
            }
            if ((v3 = param1.getCertificateChain(v4)) == null) {
                throw new IllegalStateException("Unable to retrieve certificate chain");
            }
        }
        catch (KeyStoreException v52) {
            logger.debugThrowable(v52);
            StringBuilder stringBuilder = new StringBuilder().append("Unable to validate certificate");
            if (v4 != null) {
                stringBuilder.append(" for alias [").append(v4).append("]");
            }
            throw new CertificateException(stringBuilder.append(": ").append(v52.getMessage()).toString(), v52);
        }
        if (v3.length == 0) {
            throw new IllegalStateException("Unable to retrieve certificate chain");
        }
        this.validateChain(v3);
    }

    public void validateChain(Certificate[] param1) throws CertificateException {
        try {
            ArrayList<X509Certificate> v2 = new ArrayList<X509Certificate>();
            for (int v52 = 0; v52 < param1.length; ++v52) {
                Certificate v6 = param1[v52];
                if (v6 == null) continue;
                if (!(v6 instanceof X509Certificate)) {
                    throw new IllegalStateException("Invalid certificate type in chain");
                }
                v2.add((X509Certificate)v6);
            }
            if (v2.isEmpty()) {
                throw new IllegalStateException("Invalid certificate chain");
            }
            X509CertSelector v3 = new X509CertSelector();
            v3.setCertificate(v2.get(0));
            PKIXBuilderParameters v42 = new PKIXBuilderParameters(java.util.Collections.singleton(new java.security.cert.TrustAnchor(v2.get(0), null)), v3);
            v42.addCertStore(CertStore.getInstance("Collection", new CollectionCertStoreParameters(v2)));
            v42.setMaxPathLength(this.validateClient);
            v42.setRevocationEnabled(true);
            if (this.validateServer != null && !this.validateServer.isEmpty()) {
                v42.addCertStore(CertStore.getInstance("Collection", new CollectionCertStoreParameters(this.validateServer)));
            }
            if (this.certificateAlias) {
                Security.setProperty("ocsp.enable", "true");
            }
            if (this.handshakeTimeout) {
                System.setProperty("com.sun.security.enableCRLDP", "true");
            }
            CertPathBuilderResult v53 = CertPathBuilder.getInstance("PKIX").build(v42);
            CertPathValidator.getInstance("PKIX").validate(v53.getCertPath(), v42);
            return;
        }
        catch (GeneralSecurityException v2) {
            logger.debugThrowable(v2);
            throw new CertificateException("Unable to validate certificate: " + v2.getMessage(), v2);
        }
    }

    public void setHandshakeTimeout(int param1) {
        this.validateClient = param1;
    }

    public void setValidateServer(boolean param1) {
        this.handshakeTimeout = param1;
    }

    public void setValidateClient(boolean param1) {
        this.certificateAlias = param1;
    }

    public void setTrustStorePath(String param1) {
        this.trustStore = param1;
    }
}
