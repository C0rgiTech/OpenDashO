package com.preemptive.dasho;

import com.preemptive.dasho.ByteStreams;
import com.preemptive.dasho.DexFileReader;
import com.preemptive.dasho.DexHeaderParser;
import com.preemptive.dasho.NonNull;
import com.preemptive.dasho.OpcodeMetadata;
import java.io.IOException;
import java.io.InputStream;

public class X509CertificateBinder
extends DexFileReader {
    private final byte[] certificateBytes;

    public X509CertificateBinder(@NonNull OpcodeMetadata param1, @NonNull byte[] param2, byte[] param3) {
        super(param1, param3);
        this.certificateBytes = param2;
    }

    @NonNull
    public static X509CertificateBinder fromStream(@NonNull OpcodeMetadata param0, @NonNull InputStream param1) throws IOException {
        DexHeaderParser.readHeader(param1);
        param1.reset();
        byte[] v2 = new byte[40];
        ByteStreams.readFully(param1, v2);
        byte[] v3 = ByteStreams.readAllBytes(param1);
        return new X509CertificateBinder(param0, v2, v3);
    }

    public static class CertificateParseException
    extends RuntimeException {
        public CertificateParseException() {
        }

        public CertificateParseException(String param1) {
            super(param1);
        }
    }
}

