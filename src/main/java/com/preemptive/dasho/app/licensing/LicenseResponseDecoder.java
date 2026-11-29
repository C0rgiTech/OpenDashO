package com.preemptive.dasho.app.licensing;

import com.preemptive.dasho.bytecode.model.BytecodeProcessingException;
import com.preemptive.dasho.support.io.EncryptedInputStream;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;

public class LicenseResponseDecoder {
    public static String decode(byte[] param0) throws IOException, BytecodeProcessingException {
        String v1 = new String(param0, StandardCharsets.UTF_8).trim();
        if (v1.startsWith("{")) {
            return v1;
        }
        ByteArrayInputStream v2 = new ByteArrayInputStream(param0);
        try {
            InputStream v4 = EncryptedInputStream.readRequired(v2, "AES/CBC/PKCS5Padding", LicenseKeyDeriver.getCachedKey());
            try {
                ByteArrayOutputStream v6 = new ByteArrayOutputStream();
                byte[] v7 = new byte[1024];
                int v8;
                while ((v8 = v4.read(v7)) != -1) {
                    v6.write(v7, 0, v8);
                }
                return v6.toString("UTF-8");
            }
            finally {
                if (v4 != null) {
                    v4.close();
                }
            }
        }
        finally {
            if (v2 != null) {
                v2.close();
            }
        }
    }
}
