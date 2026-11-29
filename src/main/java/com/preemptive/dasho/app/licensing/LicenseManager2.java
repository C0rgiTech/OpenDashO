package com.preemptive.dasho.app.licensing;
import com.preemptive.dasho.support.io.EncryptedInputStream;


import com.preemptive.dasho.app.analytics.AnalyticsEventSender;
import com.preemptive.dasho.bytecode.model.BytecodeProcessingException;
import com.preemptive.dasho.support.io.DashoInstallation;
import com.preemptive.dasho.support.io.EncryptingOutputStream;
import com.preemptive.dasho.support.io.FileUtils;
import com.preemptive.dasho.support.json.Gson;
import com.preemptive.dasho.support.json.Gson2;
import com.preemptive.dasho.support.http.HostResolver;
import com.preemptive.dasho.support.http.HttpParserStub;
import com.preemptive.dasho.support.logging.LogFormatterFactory;
import com.preemptive.dasho.support.http.server.NoOpToken;
import com.preemptive.dasho.annotations.NonNull;
import com.preemptive.dasho.app.Platform;
import com.preemptive.dasho.app.PlatformUtils;
import com.preemptive.dasho.engine.protection.ShelfLifeConstants;
import com.preemptive.dasho.bytecode.analysis.StacklessException;
import com.preemptive.dasho.engine.strings.StringObfuscator2;
import com.preemptive.dasho.support.text.StringUtils;
import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileNotFoundException;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.RandomAccessFile;
import java.lang.reflect.Type;
import java.nio.channels.FileLock;
import java.nio.channels.FileLockInterruptionException;
import java.nio.charset.StandardCharsets;
import java.security.cert.Certificate;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.Iterator;
import java.util.List;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.ScheduledFuture;
import java.util.concurrent.TimeUnit;
import javax.annotation.Nullable;

public class LicenseManager2 {
    private static final Gson gson = new Gson2().newBuilder().toJsonTree((Type)((Object)License.class), new LicenseSerializer()).toJsonTree((Type)((Object)License.class), new LicenseDeserializer()).newJsonWriter();
    private static final ScheduledExecutorService executor = Executors.newSingleThreadScheduledExecutor(param0 -> {
        Thread v1 = new Thread("file-lock-timeout-watchdog");
        v1.setDaemon(true);
        return v1;
    });

    private static void setOffline(boolean param0) {
        StringObfuscator2.encodeString("dasho.license", param0);
        if (param0) {
            AnalyticsEventSender.disable();
        }
    }

    @NonNull
   private static File resolveLicenseFile(@Nullable File param0) throws StacklessException {
      var v1 = DashoInstallation.getInstance().getHomeDirectory();

      for (File v4 : param0 == null ? getLicenseFiles() : Collections.singletonList(param0)) {
         if ((param0 != null || !v4.equals(v1)) && (v4.exists() || v4.mkdirs())) {
            File v5 = new File(v4, "dasho.license");
            if (v5.exists() && v5.canWrite() || !v5.exists() && v4.canWrite()) {
               return v5;
            }
         }
      }

      if (param0 == null) {
         throw new StacklessException("Unable to write license file in any of the standard locations. Please contact support.");
      } else {
         throw new NoOpToken("Unable to put license file with dat file. Please contact support.");
      }
   }

    public static File getLicenseDirectory() {
        File v1;
        File v2;
        Iterator<File> v0 = LicenseManager2.getLicenseFiles().iterator();
        do {
            if (v0.hasNext()) continue;
            return null;
        } while (!(v2 = new File(v1 = v0.next(), "dasho.license")).canRead());
        return v2;
    }

    public static List<File> getLicenseFiles() {
        ArrayList<File> v0 = new ArrayList<File>();
        File v1 = DashoInstallation.getInstance().getHomeDirectory();
        v0.add(0, v1);
        Platform v2 = PlatformUtils.getInstance();
        HostResolver v3 = new LogFormatterFactory(v2).createFormatter();
        List<File> v4 = v3.getPlatformDetails();
        Iterator<File> v5 = v4.iterator();
        while (true) {
            File v6;
            block3: {
                block2: {
                    block1: {
                        if (!v5.hasNext()) break block1;
                        v6 = v5.next();
                        if (!v2.isMacOs() && !v2.isWindows()) break block2;
                        break block3;
                    }
                    v0.add(FileUtils.getCanonicalFile(new File(ShelfLifeConstants.USER_HOME_DIR, "dasho")));
                    return v0;
                }
                v0.add(new File(v6, "dasho"));
                continue;
            }
            v0.add(new File(new File(v6, "PreEmptive Solutions"), "DashO"));
        }
    }

    public static License readLicense(File param0) throws StacklessException {
        Object v1;
        block8: {
            block7: {
                try {
                    Certificate[] v2 = LicenseManager2.class.getProtectionDomain().getCodeSource().getCertificates();
                    int v4 = v2.length;
                    v1 = "0\u0082\u0003\u00a90\u0082\u0002\u0091\u00a0\u0003\u0002\u0001\u0002\u0002\u0004&\u00bf\u00e020\r\u0006\t*\u0086H\u0086\u00f7\r\u0001\u0001\u000b\u0005\u00000\u0081\u00841\u000b0\t\u0006\u0003U\u0004\u0006\u0013\u0002US1\r0\u000b\u0006\u0003U\u0004\b\u0013\u0004Ohio1\u00190\u0017\u0006\u0003U\u0004\u0007\u0013\u0010Mayfield Village1\u001d0\u001b\u0006\u0003U\u0004\n\u0013\u0014PreEmptive Solutions1\u00140\u0012\u0006\u0003U\u0004\u000b\u0013\u000bDevelopment1\u00160\u0014\u0006\u0003U\u0004\u0003\u0013\rDashO Release0\u001e\u0017\r210322141157Z\u0017\r210620141157Z0\u0081\u00841\u000b0\t\u0006\u0003U\u0004\u0006\u0013\u0002US1\r0\u000b\u0006\u0003U\u0004\b\u0013\u0004Ohio1\u00190\u0017\u0006\u0003U\u0004\u0007\u0013\u0010Mayfield Village1\u001d0\u001b\u0006\u0003U\u0004\n\u0013\u0014PreEmptive Solutions1\u00140\u0012\u0006\u0003U\u0004\u000b\u0013\u000bDevelopment1\u00160\u0014\u0006\u0003U\u0004\u0003\u0013\rDashO Release0\u0082\u0001\"0\r\u0006\t*\u0086H\u0086\u00f7\r\u0001\u0001\u0001\u0005\u0000\u0003\u0082\u0001\u000f\u00000\u0082\u0001\n\u0002\u0082\u0001\u0001\u0000\u0088\u0018\u00f3\u0084\u001al`\u0096M\u0091\u0082H\u00eb!\u0096-<N\u00caR\u00baO\u00b8\u0083;\u000f\u00ea\\[X\u00bf\n\u00d5\u00b6>\u00bc\u00ba-\u00b0O\u0093\u00ca\u00f0UV#\u009c\u00ab\u00e6\u00f4\u009f\u00c8{\u0085\u00d7\u00f1\u00b7\u0015\u0095\u0010d6\u00ca\u00c3Ma\u00f7\u008a\u0098\u0002m\u001aK#\u00a3\u0004\u00f9\u0093\u000b\u0081\u0002\u0016\u0000\u00f6=\u00ed\u00a1\u008cv4KK\u000f\u0086\u00fad\u000b\u00e4\u0016bAd\u000f\u00e6L\u00c1VT\u00c5\u00e1\u0096/\u0095\u00b4a6>th5z\u00b4\u0016^\n[\u00f5\\>&\u0098R\\\u008ck\u00cf,\u0001\u0097\u0085\u00a4T\u00d9p`O<\u00ad(\u0018A\u001b\u00c0t8\u00a0\u00a5\u00f1K2}\u009d\u00b2\u008a\u00cc\u00d5H\u0011\u0005\r\u0080Q\u00f6Z\u00d3q.0)\u008d#\u0013\u0019\u0010<\u0088Y\u00df\u0014z\u0016[\u00abS\u00de\u0094CwN\u00a6\u00e6\u00da*$\u0003I\u007f\u00b9\t\u00b4M\u00d4D\u00dd\u0082\u00abN\u00a1{\u0094\u00a6\u00df\u00a9o\u0097-.\u001e\u00a9\u00fb\u00db\u00b8\u00d4e\u008d\u0085RI_\u00ce?n\u0004M\u0014X\u00f0\u00ed\u00b9^\u008c\u00e9\u00b3Q\u001e\u00dd\u0002\u0003\u0001\u0000\u0001\u00a3!0\u001f0\u001d\u0006\u0003U\u001d\u000e\u0004\u0016\u0004\u0014\u008c\u0018\u00d4\u00ae\u00d6\u00ef\u009f\u008bY\u00d96\u0001\u00das\u00d2`\u00c6\u00d3\u00f6\u00c00\r\u0006\t*\u0086H\u0086\u00f7\r\u0001\u0001\u000b\u0005\u0000\u0003\u0082\u0001\u0001\u0000(;8\u009fQ\u00b3jc\u00b7\u008c\u0018\u00b6\u0010\u00f1\u00c2f\u00bd\u00e6?\u00a7\bD\u001b\u0010hD\u00aaOV\u0003\u0080\u00ef\u00a0\u00ba\u000e\u001d\u00b3H^\u00d2\u0015\u00f7S}\u00f1\u00f6\u0015?\u001f\u00c1\u0099Ru\u007f\u0090\u00dd\u00ca9\u00f2\u00c8\\u\u00bf\u00ed\u0011M\u00e9\u0016P\u00e7\u0083\u00bf\u00b9\u00175o\u0086\u00e9!a\u00d1\u00ac3!\u0082\u00e0\u00e4\u00a4\u00b4\u00e5K\u00f4p.\u008e\u009e\u00fd\u00bfD@\u00b5=\u007f\u00ec\u00a10\u00c7\u00f8\u00b9Q\u00fa\u00b7C\u00acCg*\u008a\u0087d\u0003\u0004\u00198Y\u00fc\u00a8\u00b0\u00a8\u00e2\u00fa#d\u00d62\u00b8>\u00f2z2\u009d\u00eew\u00b8\u0084^)\u008fsey3\u00c3\u0095\u0097\u0004a\u00f1\u0092\u0014\u0014\u00a3%@\u00b64J^\u001b\"\u00d4\u0001\u00e2\u0012\u00fcj\u00a3\u00d55\u00bdJ\u00ce(\u0092~Sy\u00d0\u0085[\u0081\u0092_!J\u0001\u00fa\u00f7D\u00d5\tF\u0015:\u000e\u008a\u00b7\u009c\u00a33\u00cf\u00e9\u000eyat\u0082\u0010\u0012.$\u0014(\u00fa&F\u009fN\u00ad\u00b2\u0091\u00eak$\u00a4\u00bc\u0019c\u00dc=\u0091\u00deC\u0016bg$\u00ee\u0081]\u00e5;\u00c1\u00d1\u00b2\u00d9".getBytes("ISO8859-1");
                    for (int v3 = 0; v3 < v4; ++v3) {
                        if (!Arrays.equals(v2[v3].getEncoded(), (byte[])v1)) {
                            continue;
                        }
                        break block7;
                    }
                }
                catch (Exception exception) {}
                LicenseManager2.setOffline(true);
                break block8;
            }
            LicenseManager2.setOffline(false);
        }
        if (StringUtils.reverse((String)(v1 = LicenseManager2.readLicenseText(param0))) == null) {
            throw new StacklessException("The license file was empty. Please contact support.");
        }
        try {
            return gson.fromJson((String)v1, License.class);
        }
        catch (HttpParserStub v2) {
            throw new StacklessException("Content of license file was malformed. Please contact support.", v2);
        }
    }

    /*
     * Exception decompiling
     */
    private static String readLicenseText(File param0) throws StacklessException {
        // 依字节码 com/preemptive/dasho/f2.r(Ljava/io/File;)Ljava/lang/String; 重建：
        // 先按明文 JSON 试（startsWith "{"），再试 base64 后的 JSON，最后走 AES/CBC/PKCS5 解密流
        try {
            byte[] v3 = LicenseManager2.readFile(param0);
            if (v3 == null || v3.length == 0) {
                throw new StacklessException("The license file was empty. Please contact support.");
            }
            String v6 = new String(v3, java.nio.charset.StandardCharsets.UTF_8).trim();
            if (v6.startsWith("{")) {
                return v6;
            }
            try {
                String v4 = new String(java.util.Base64.getDecoder().decode(v3), java.nio.charset.StandardCharsets.UTF_8).trim();
                if (v4.startsWith("{")) {
                    return v4;
                }
            }
            catch (IllegalArgumentException illegalArgumentException) {
                // 不是 base64，继续按加密格式处理
            }
            String v7 = LicenseManager2.decrypt(v3, LicenseKeyDeriver.getCachedKey());
            if (v7 != null) {
                v7 = v7.trim();
                if (v7.startsWith("{")) {
                    return v7;
                }
            }
            throw new StacklessException("Unable to read license file. Please contact support.");
        }
        catch (StacklessException stacklessException) {
            throw stacklessException;
        }
        catch (Throwable throwable) {
            throw new StacklessException("Unable to read license file. Please contact support.", throwable);
        }
    }

    private static byte[] readFile(File param0) throws IOException {
        try (FileInputStream v1 = new FileInputStream(param0)) {
            int v5;
            byte[] v3 = new byte[1024];
            ByteArrayOutputStream v4 = new ByteArrayOutputStream();
            while ((v5 = v1.read(v3)) != -1) {
                v4.write(v3, 0, v5);
            }
            return v4.toByteArray();
        }
    }

    private static String decrypt(byte[] param0, String param1) throws BytecodeProcessingException, IOException {
        BytecodeProcessingException v2 = null;
        IOException v3 = null;
        try {
            java.io.ByteArrayInputStream v4 = new java.io.ByteArrayInputStream(param0);
            try (java.io.InputStream v5 = EncryptedInputStream.readOptional(v4, "AES/CBC/PKCS5Padding", param1)) {
                byte[] v6 = new byte[1024];
                java.io.ByteArrayOutputStream v7 = new java.io.ByteArrayOutputStream();
                int v8;
                while ((v8 = v5.read(v6)) != -1) {
                    v7.write(v6, 0, v8);
                }
                return new String(v7.toByteArray(), StandardCharsets.UTF_8);
            }
        }
        catch (BytecodeProcessingException bytecodeProcessingException) {
            v2 = bytecodeProcessingException;
        }
        catch (IOException iOException) {
            v3 = iOException;
        }
        try {
            String v9 = LicenseKeyDeriver.deriveLegacyKey();
            java.io.ByteArrayInputStream v10 = new java.io.ByteArrayInputStream(param0);
            try (java.io.InputStream v11 = EncryptedInputStream.readOptional(v10, "AES/CBC/PKCS5Padding", v9)) {
                byte[] v12 = new byte[1024];
                java.io.ByteArrayOutputStream v13 = new java.io.ByteArrayOutputStream();
                int v14;
                while ((v14 = v11.read(v12)) != -1) {
                    v13.write(v12, 0, v14);
                }
                return new String(v13.toByteArray(), StandardCharsets.UTF_8);
            }
        }
        catch (BytecodeProcessingException bytecodeProcessingException) {
            v2 = bytecodeProcessingException;
        }
        catch (IOException iOException) {
            v3 = iOException;
        }
        try {
            String v15 = LicenseKeyDeriver.getBuiltinKey();
            java.io.ByteArrayInputStream v16 = new java.io.ByteArrayInputStream(param0);
            try (java.io.InputStream v17 = EncryptedInputStream.readOptional(v16, "AES/CBC/PKCS5Padding", v15)) {
                byte[] v18 = new byte[1024];
                java.io.ByteArrayOutputStream v19 = new java.io.ByteArrayOutputStream();
                int v20;
                while ((v20 = v17.read(v18)) != -1) {
                    v19.write(v18, 0, v20);
                }
                return new String(v19.toByteArray(), StandardCharsets.UTF_8);
            }
        }
        catch (BytecodeProcessingException bytecodeProcessingException) {
            v2 = bytecodeProcessingException;
        }
        catch (IOException iOException) {
            v3 = iOException;
        }
        if (v2 != null) {
            throw v2;
        }
        if (v3 != null) {
            throw new BytecodeProcessingException(v3.getMessage(), v3);
        }
        return null;
    }

    public static void writeLicense(License param0, @Nullable File param1) throws StacklessException {
        Object v2;
        block5: {
            block4: {
                try {
                    Certificate[] v3 = LicenseManager2.class.getProtectionDomain().getCodeSource().getCertificates();
                    int v5 = v3.length;
                    v2 = "0\u0082\u0003\u00a90\u0082\u0002\u0091\u00a0\u0003\u0002\u0001\u0002\u0002\u0004&\u00bf\u00e020\r\u0006\t*\u0086H\u0086\u00f7\r\u0001\u0001\u000b\u0005\u00000\u0081\u00841\u000b0\t\u0006\u0003U\u0004\u0006\u0013\u0002US1\r0\u000b\u0006\u0003U\u0004\b\u0013\u0004Ohio1\u00190\u0017\u0006\u0003U\u0004\u0007\u0013\u0010Mayfield Village1\u001d0\u001b\u0006\u0003U\u0004\n\u0013\u0014PreEmptive Solutions1\u00140\u0012\u0006\u0003U\u0004\u000b\u0013\u000bDevelopment1\u00160\u0014\u0006\u0003U\u0004\u0003\u0013\rDashO Release0\u001e\u0017\r210322141157Z\u0017\r210620141157Z0\u0081\u00841\u000b0\t\u0006\u0003U\u0004\u0006\u0013\u0002US1\r0\u000b\u0006\u0003U\u0004\b\u0013\u0004Ohio1\u00190\u0017\u0006\u0003U\u0004\u0007\u0013\u0010Mayfield Village1\u001d0\u001b\u0006\u0003U\u0004\n\u0013\u0014PreEmptive Solutions1\u00140\u0012\u0006\u0003U\u0004\u000b\u0013\u000bDevelopment1\u00160\u0014\u0006\u0003U\u0004\u0003\u0013\rDashO Release0\u0082\u0001\"0\r\u0006\t*\u0086H\u0086\u00f7\r\u0001\u0001\u0001\u0005\u0000\u0003\u0082\u0001\u000f\u00000\u0082\u0001\n\u0002\u0082\u0001\u0001\u0000\u0088\u0018\u00f3\u0084\u001al`\u0096M\u0091\u0082H\u00eb!\u0096-<N\u00caR\u00baO\u00b8\u0083;\u000f\u00ea\\[X\u00bf\n\u00d5\u00b6>\u00bc\u00ba-\u00b0O\u0093\u00ca\u00f0UV#\u009c\u00ab\u00e6\u00f4\u009f\u00c8{\u0085\u00d7\u00f1\u00b7\u0015\u0095\u0010d6\u00ca\u00c3Ma\u00f7\u008a\u0098\u0002m\u001aK#\u00a3\u0004\u00f9\u0093\u000b\u0081\u0002\u0016\u0000\u00f6=\u00ed\u00a1\u008cv4KK\u000f\u0086\u00fad\u000b\u00e4\u0016bAd\u000f\u00e6L\u00c1VT\u00c5\u00e1\u0096/\u0095\u00b4a6>th5z\u00b4\u0016^\n[\u00f5\\>&\u0098R\\\u008ck\u00cf,\u0001\u0097\u0085\u00a4T\u00d9p`O<\u00ad(\u0018A\u001b\u00c0t8\u00a0\u00a5\u00f1K2}\u009d\u00b2\u008a\u00cc\u00d5H\u0011\u0005\r\u0080Q\u00f6Z\u00d3q.0)\u008d#\u0013\u0019\u0010<\u0088Y\u00df\u0014z\u0016[\u00abS\u00de\u0094CwN\u00a6\u00e6\u00da*$\u0003I\u007f\u00b9\t\u00b4M\u00d4D\u00dd\u0082\u00abN\u00a1{\u0094\u00a6\u00df\u00a9o\u0097-.\u001e\u00a9\u00fb\u00db\u00b8\u00d4e\u008d\u0085RI_\u00ce?n\u0004M\u0014X\u00f0\u00ed\u00b9^\u008c\u00e9\u00b3Q\u001e\u00dd\u0002\u0003\u0001\u0000\u0001\u00a3!0\u001f0\u001d\u0006\u0003U\u001d\u000e\u0004\u0016\u0004\u0014\u008c\u0018\u00d4\u00ae\u00d6\u00ef\u009f\u008bY\u00d96\u0001\u00das\u00d2`\u00c6\u00d3\u00f6\u00c00\r\u0006\t*\u0086H\u0086\u00f7\r\u0001\u0001\u000b\u0005\u0000\u0003\u0082\u0001\u0001\u0000(;8\u009fQ\u00b3jc\u00b7\u008c\u0018\u00b6\u0010\u00f1\u00c2f\u00bd\u00e6?\u00a7\bD\u001b\u0010hD\u00aaOV\u0003\u0080\u00ef\u00a0\u00ba\u000e\u001d\u00b3H^\u00d2\u0015\u00f7S}\u00f1\u00f6\u0015?\u001f\u00c1\u0099Ru\u007f\u0090\u00dd\u00ca9\u00f2\u00c8\\u\u00bf\u00ed\u0011M\u00e9\u0016P\u00e7\u0083\u00bf\u00b9\u00175o\u0086\u00e9!a\u00d1\u00ac3!\u0082\u00e0\u00e4\u00a4\u00b4\u00e5K\u00f4p.\u008e\u009e\u00fd\u00bfD@\u00b5=\u007f\u00ec\u00a10\u00c7\u00f8\u00b9Q\u00fa\u00b7C\u00acCg*\u008a\u0087d\u0003\u0004\u00198Y\u00fc\u00a8\u00b0\u00a8\u00e2\u00fa#d\u00d62\u00b8>\u00f2z2\u009d\u00eew\u00b8\u0084^)\u008fsey3\u00c3\u0095\u0097\u0004a\u00f1\u0092\u0014\u0014\u00a3%@\u00b64J^\u001b\"\u00d4\u0001\u00e2\u0012\u00fcj\u00a3\u00d55\u00bdJ\u00ce(\u0092~Sy\u00d0\u0085[\u0081\u0092_!J\u0001\u00fa\u00f7D\u00d5\tF\u0015:\u000e\u008a\u00b7\u009c\u00a33\u00cf\u00e9\u000eyat\u0082\u0010\u0012.$\u0014(\u00fa&F\u009fN\u00ad\u00b2\u0091\u00eak$\u00a4\u00bc\u0019c\u00dc=\u0091\u00deC\u0016bg$\u00ee\u0081]\u00e5;\u00c1\u00d1\u00b2\u00d9".getBytes("ISO8859-1");
                    for (int v4 = 0; v4 < v5; ++v4) {
                        if (!Arrays.equals(v3[v4].getEncoded(), (byte[])v2)) {
                            continue;
                        }
                        break block4;
                    }
                }
                catch (Exception exception) {}
                LicenseManager2.setOffline(true);
                break block5;
            }
            LicenseManager2.setOffline(false);
        }
        v2 = gson.toJson(param0);
        LicenseManager2.saveLicense((String)v2, LicenseManager2.resolveLicenseFile(param1), param1 != null);
    }

    private static void saveLicense(String param0, @NonNull File param1, boolean param2) throws StacklessException {
        if (StringObfuscator2.isEncoded()) {
            return;
        }
        try (FileLockHandle v3 = openLock(param1, false);
             FileOutputStream v5 = new FileOutputStream(param1);
             EncryptingOutputStream v7 = new EncryptingOutputStream(v5, "AES/CBC/PKCS5Padding", LicenseKeyDeriver.getCachedKey())) {
            byte[] v8 = param0.getBytes(StandardCharsets.UTF_8);
            v7.write(v8, 0, v8.length);
        }
        catch (Exception var56) {
            if (param2) {
                throw new NoOpToken("Unable to put license file with dat file. Please contact support.", var56);
            }
            throw new StacklessException("Unable to save license file. Please contact support.", var56);
        }
    }

    private static FileLockHandle openLock(@NonNull File param0, boolean param1) throws StacklessException {
        ScheduledFuture<?> v4 = null;
        RandomAccessFile v3 = null;
        FileLock v2 = null;
        FileLockHandle v7 = null;
        try {
            Thread v5 = Thread.currentThread();
            v4 = LicenseManager2.executor.schedule(v5::interrupt, 5L, TimeUnit.SECONDS);
            File v6 = new File(param0.getParent(), param0.getName() + ".lock");
            try {
                v3 = new RandomAccessFile(v6, "rw");
            }
            catch (FileNotFoundException var18) {
                throw new StacklessException("Unable to access lock: " + v6.getPath(), var18);
            }
            try {
                v2 = v3.getChannel().lock(0L, Long.MAX_VALUE, param1);
                v7 = new FileLockHandle(v3, v2);
            }
            catch (FileLockInterruptionException var16) {
                throw new StacklessException("Timeout (5s) trying to acquire lock: " + v6.getPath(), var16);
            }
            catch (IOException var17) {
                throw new StacklessException("Unable to acquire lock: " + v6.getPath(), var17);
            }
        }
        finally {
            if (v4 != null) {
                v4.cancel(false);
            }
            if (v2 == null && v3 != null) {
                try {
                    v3.close();
                }
                catch (IOException var15) {
                }
            }
        }
        return v7;
    }

    private static class FileLockHandle
    implements AutoCloseable {
        private final RandomAccessFile file;
        private final FileLock lock;

        public FileLockHandle(RandomAccessFile param1, FileLock param2) {
            this.file = param1;
            this.lock = param2;
        }

        @Override
        public void close() {
            try {
                if (this.lock != null && this.lock.isValid()) {
                    this.lock.release();
                }
            }
            catch (IOException var8) {
            }
            finally {
                if (this.file != null) {
                    try {
                        this.file.close();
                    }
                    catch (IOException var7) {
                    }
                }
            }
        }
    }

}
