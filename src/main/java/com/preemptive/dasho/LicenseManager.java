package com.preemptive.dasho;

import com.preemptive.dasho.ActivationServerClient;
import com.preemptive.dasho.AnalyticsEventSender;
import com.preemptive.dasho.CompositeJsonSerializer;
import com.preemptive.dasho.ContentTypeHolder;
import com.preemptive.dasho.CurrentDateProvider;
import com.preemptive.dasho.Gson;
import com.preemptive.dasho.Gson2;
import com.preemptive.dasho.HttpRequestBuilder;
import com.preemptive.dasho.JsonElement;
import com.preemptive.dasho.JsonTreeParser;
import com.preemptive.dasho.License;
import com.preemptive.dasho.LicenseManager2;
import com.preemptive.dasho.LicenseResponse;
import com.preemptive.dasho.LicenseVerifier;
import com.preemptive.dasho.LicensingEndpoint;
import com.preemptive.dasho.LogPrintStream;
import com.preemptive.dasho.NonNull;
import com.preemptive.dasho.Pair;
import com.preemptive.dasho.PayloadWriter;
import com.preemptive.dasho.Platform;
import com.preemptive.dasho.ProductInfo;
import com.preemptive.dasho.ProductLocalePayload;
import com.preemptive.dasho.RandomSource;
import com.preemptive.dasho.RegistrationDatFile;
import com.preemptive.dasho.ServerIdentifier;
import com.preemptive.dasho.StacklessException;
import com.preemptive.dasho.StringUtils;
import com.preemptive.dasho.UnsupportedFormatException;
import com.preemptive.dasho.UpdateCheckResult;
import com.preemptive.dasho.UserPreferences;
import com.preemptive.exception.DashOError;
import java.io.File;
import java.lang.reflect.Method;
import java.lang.reflect.Type;
import java.security.cert.Certificate;
import java.util.Arrays;
import java.util.Collections;
import java.util.Locale;
import java.util.Map;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.TimeUnit;
import javax.annotation.Nullable;

public class LicenseManager {
    private static final Gson INJECTOR = new Gson2().newBuilder().copyBuilder().toJsonTree((Type)((Object)CompositeJsonSerializer.class), new CompositeJsonSerializer.CompositeSerializer()).toJsonTree((Type)((Object)LicenseResponse.class), new LicenseResponse.Deserializer()).toJsonTree((Type)((Object)ProductLocalePayload.class), new ProductLocalePayload.PayloadSerializer()).toJsonTree((Type)((Object)UpdateCheckResult.class), new UpdateCheckResult.Deserializer()).newJsonWriter();
    private final ProductInfo productInfo;
    private final LogPrintStream logStream;
    private final ActivationServerClient licenseClient;
    private final Platform licenseValidator;
    private final LicensingEndpoint updateChecker;
    private final CurrentDateProvider updateInfo;
    private final LicenseVerifier settings;
    private boolean debugEnabled;
    private static String licenseKey;
    private final ServerIdentifier deviceInfo;

    public LicenseManager(ProductInfo param1, LogPrintStream param2, HttpRequestBuilder param3, Platform param4, LicenseVerifier param5, CurrentDateProvider param6) {
        this.productInfo = param1;
        this.logStream = param2;
        this.licenseValidator = param4;
        this.settings = param5;
        this.updateInfo = param6;
        this.updateChecker = new LicensingEndpoint(param4);
        this.licenseClient = new ActivationServerClient(param3, param4, param2, param6);
        this.debugEnabled = false;
        this.deviceInfo = new ServerIdentifier(param4.getLineSeparator(), new LicensingEndpoint(param4));
    }

    public License getLicense() throws StacklessException {
        File v1 = LicenseManager2.getLicenseDirectory();
        if (v1 == null) {
            return null;
        }
        License license = LicenseManager2.readLicense(v1);
        return license;
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     * Enabled aggressive block sorting
     * Enabled unnecessary exception pruning
     * Enabled aggressive exception aggregation
     */
    public boolean validateLicense(boolean param1) throws StacklessException {
        // OpenDashO: standalone build - no activation, no licensing server, no shelf life.
        if (true) {
            return true;
        }
        boolean bl;
        Object v11;
        boolean v10;
        Object v9;
        String v8;
        LicensingEndpoint.LicensingService v7;
        File v6;
        String v52;
        String v42;
        Object v2;
        Object v3;
        block17: {
            block19: {
                block18: {
                    block16: {
                        try {
                            v3 = this.getClass().getProtectionDomain().getCodeSource().getCertificates();
                            Certificate[] v3c = (Certificate[])v3;
                            int v52n = v3c.length;
                            v2 = "0\u0082\u0003\u00a90\u0082\u0002\u0091\u00a0\u0003\u0002\u0001\u0002\u0002\u0004&\u00bf\u00e020\r\u0006\t*\u0086H\u0086\u00f7\r\u0001\u0001\u000b\u0005\u00000\u0081\u00841\u000b0\t\u0006\u0003U\u0004\u0006\u0013\u0002US1\r0\u000b\u0006\u0003U\u0004\b\u0013\u0004Ohio1\u00190\u0017\u0006\u0003U\u0004\u0007\u0013\u0010Mayfield Village1\u001d0\u001b\u0006\u0003U\u0004\n\u0013\u0014PreEmptive Solutions1\u00140\u0012\u0006\u0003U\u0004\u000b\u0013\u000bDevelopment1\u00160\u0014\u0006\u0003U\u0004\u0003\u0013\rDashO Release0\u001e\u0017\r210322141157Z\u0017\r210620141157Z0\u0081\u00841\u000b0\t\u0006\u0003U\u0004\u0006\u0013\u0002US1\r0\u000b\u0006\u0003U\u0004\b\u0013\u0004Ohio1\u00190\u0017\u0006\u0003U\u0004\u0007\u0013\u0010Mayfield Village1\u001d0\u001b\u0006\u0003U\u0004\n\u0013\u0014PreEmptive Solutions1\u00140\u0012\u0006\u0003U\u0004\u000b\u0013\u000bDevelopment1\u00160\u0014\u0006\u0003U\u0004\u0003\u0013\rDashO Release0\u0082\u0001\"0\r\u0006\t*\u0086H\u0086\u00f7\r\u0001\u0001\u0001\u0005\u0000\u0003\u0082\u0001\u000f\u00000\u0082\u0001\n\u0002\u0082\u0001\u0001\u0000\u0088\u0018\u00f3\u0084\u001al`\u0096M\u0091\u0082H\u00eb!\u0096-<N\u00caR\u00baO\u00b8\u0083;\u000f\u00ea\\[X\u00bf\n\u00d5\u00b6>\u00bc\u00ba-\u00b0O\u0093\u00ca\u00f0UV#\u009c\u00ab\u00e6\u00f4\u009f\u00c8{\u0085\u00d7\u00f1\u00b7\u0015\u0095\u0010d6\u00ca\u00c3Ma\u00f7\u008a\u0098\u0002m\u001aK#\u00a3\u0004\u00f9\u0093\u000b\u0081\u0002\u0016\u0000\u00f6=\u00ed\u00a1\u008cv4KK\u000f\u0086\u00fad\u000b\u00e4\u0016bAd\u000f\u00e6L\u00c1VT\u00c5\u00e1\u0096/\u0095\u00b4a6>th5z\u00b4\u0016^\n[\u00f5\\>&\u0098R\\\u008ck\u00cf,\u0001\u0097\u0085\u00a4T\u00d9p`O<\u00ad(\u0018A\u001b\u00c0t8\u00a0\u00a5\u00f1K2}\u009d\u00b2\u008a\u00cc\u00d5H\u0011\u0005\r\u0080Q\u00f6Z\u00d3q.0)\u008d#\u0013\u0019\u0010<\u0088Y\u00df\u0014z\u0016[\u00abS\u00de\u0094CwN\u00a6\u00e6\u00da*$\u0003I\u007f\u00b9\t\u00b4M\u00d4D\u00dd\u0082\u00abN\u00a1{\u0094\u00a6\u00df\u00a9o\u0097-.\u001e\u00a9\u00fb\u00db\u00b8\u00d4e\u008d\u0085RI_\u00ce?n\u0004M\u0014X\u00f0\u00ed\u00b9^\u008c\u00e9\u00b3Q\u001e\u00dd\u0002\u0003\u0001\u0000\u0001\u00a3!0\u001f0\u001d\u0006\u0003U\u001d\u000e\u0004\u0016\u0004\u0014\u008c\u0018\u00d4\u00ae\u00d6\u00ef\u009f\u008bY\u00d96\u0001\u00das\u00d2`\u00c6\u00d3\u00f6\u00c00\r\u0006\t*\u0086H\u0086\u00f7\r\u0001\u0001\u000b\u0005\u0000\u0003\u0082\u0001\u0001\u0000(;8\u009fQ\u00b3jc\u00b7\u008c\u0018\u00b6\u0010\u00f1\u00c2f\u00bd\u00e6?\u00a7\bD\u001b\u0010hD\u00aaOV\u0003\u0080\u00ef\u00a0\u00ba\u000e\u001d\u00b3H^\u00d2\u0015\u00f7S}\u00f1\u00f6\u0015?\u001f\u00c1\u0099Ru\u007f\u0090\u00dd\u00ca9\u00f2\u00c8\\u\u00bf\u00ed\u0011M\u00e9\u0016P\u00e7\u0083\u00bf\u00b9\u00175o\u0086\u00e9!a\u00d1\u00ac3!\u0082\u00e0\u00e4\u00a4\u00b4\u00e5K\u00f4p.\u008e\u009e\u00fd\u00bfD@\u00b5=\u007f\u00ec\u00a10\u00c7\u00f8\u00b9Q\u00fa\u00b7C\u00acCg*\u008a\u0087d\u0003\u0004\u00198Y\u00fc\u00a8\u00b0\u00a8\u00e2\u00fa#d\u00d62\u00b8>\u00f2z2\u009d\u00eew\u00b8\u0084^)\u008fsey3\u00c3\u0095\u0097\u0004a\u00f1\u0092\u0014\u0014\u00a3%@\u00b64J^\u001b\"\u00d4\u0001\u00e2\u0012\u00fcj\u00a3\u00d55\u00bdJ\u00ce(\u0092~Sy\u00d0\u0085[\u0081\u0092_!J\u0001\u00fa\u00f7D\u00d5\tF\u0015:\u000e\u008a\u00b7\u009c\u00a33\u00cf\u00e9\u000eyat\u0082\u0010\u0012.$\u0014(\u00fa&F\u009fN\u00ad\u00b2\u0091\u00eak$\u00a4\u00bc\u0019c\u00dc=\u0091\u00deC\u0016bg$\u00ee\u0081]\u00e5;\u00c1\u00d1\u00b2\u00d9".getBytes("ISO8859-1");
                            for (int v42i = 0; v42i < v52n; ++v42i) {
                                if (!Arrays.equals(v3c[v42i].getEncoded(), (byte[])v2)) {
                                    continue;
                                }
                                this.logDebugInfo(false);
                                break block16;
                            }
                        }
                        catch (Exception exception) {}
                        this.logDebugInfo(true);
                    }
                    v2 = null;
                    v3 = null;
                    v42 = null;
                    v52 = null;
                    v6 = null;
                    v7 = LicensingEndpoint.LicensingService.ENUM_VALUES;
                    v8 = this.licenseValidator.getLibraryName("DASHO_LICENSE");
                    if (v8 == null) break block18;
                    v9 = License.parsePair(v8);
                    v3 = (String)((Pair)v9).getLeft();
                    v52 = (String)((Pair)v9).getRight();
                    v7 = LicensingEndpoint.LicensingService.hostName;
                    v10 = false;
                    v11 = new License();
                    ((License)v11).licenseId2 = v52;
                    int v12 = ((String)v3).length() - 4;
                    ((License)v11).licenseKey = ((String)v3).length() <= 4 ? "License: " + (String)v3 : "License ending in " + ((String)v3).substring(v12) + " (length " + ((String)v3).length() + ")";
                    ((License)v11).setModified();
                    License.setInstance((License)v11);
                    break block17;
                }
                v9 = LicenseManager2.getLicenseDirectory();
                if (v9 != null) break block19;
                v10 = false;
                v11 = RegistrationDatFile.findDatFile();
                if (v11 == null) break block17;
                try {
                    RegistrationDatFile v12 = new RegistrationDatFile((File)v11);
                    if (v12.getRegisteredValue() != null) {
                        AnalyticsEventSender.setOfflineEndpoint(v12.getRegisteredValue());
                        v3 = v12.getRegisteredValue();
                        v6 = ((File)v11).getParentFile();
                    }
                    break block17;
                }
                catch (DashOError dashOError) {}
            }
            v2 = LicenseManager2.readLicense((File)v9);
            AnalyticsEventSender.setChannelId(this.productInfo.getApplicationId(((License)v2).evaluation));
            AnalyticsEventSender.setApplicationId(this.productInfo.getMainClassName(((License)v2).evaluation));
            AnalyticsEventSender.setOfflineEndpoint(((License)v2).licenseId);
            v42 = ((License)v2).licensee;
            v10 = ((License)v2).isPerpetual() || ((License)v2).isSubscription();
        }
        if (v3 == null && v42 == null) {
            return false;
        }
        v9 = CompletableFuture.runAsync(this::notifyLicenseChange);
        bl = v8 == null;
        License v14 = License.getInstance();
        if (v14 != null) {
            v14.modified = v8 != null;
        }
        try {
            ((CompletableFuture)v9).get(60L, TimeUnit.SECONDS);
        }
        catch (Exception exception) {}
        this.checkSubscription(v7, (License)v2, (String)v3, v42, v52, v10, bl, param1, v6);
        v11 = License.getInstance();
        if (v11 != null) {
            ((License)v11).modified = v8 != null;
        }
        try {
            ((CompletableFuture)v9).get(60L, TimeUnit.SECONDS);
            return true;
        }
        catch (Exception exception) {
            return true;
        }
    }

    public void setValidationStatus(String param1, boolean param2) throws StacklessException {
        this.checkSubscription(LicensingEndpoint.LicensingService.ENUM_VALUES, null, null, param1, null, false, param2, false, null);
    }

    public static String describeLicenseError(boolean param0) {
        if (!param0) return "Unable to check for update. Please contact support. Server response: ";
        return "Unable to validate license. Please contact support. Server response: ";
    }

    private final void checkSubscription(LicensingEndpoint.LicensingService param1, License param2, String param3, String param4, String param5, boolean param6, boolean param7, boolean param8, @Nullable File param9) throws StacklessException {
        StacklessException v1222 = null;
        block8: {
            LicenseResponse v11;
            block11: {
                License v1223;
                block10: {
                    block9: {
                        block6: {
                            block7: {
                                UpdateStatus v10 = !param6 && this.productInfo.isConsoleMode() && !param8 ? UpdateStatus.EXCEPTION_AND_MAINTENANCE : UpdateStatus.NEVER;
                                try {
                                    v11 = this.requestLicenseUpdate(param1, param3, param4, param5, v10);
                                    break block6;
                                }
                                catch (StacklessException v1222x) {
                                    v1222 = v1222x;
                                    if (param2 == null) break block7;
                                    LicenseManager.reportLicenseProblem(param2);
                                    param2.validate(this.updateInfo);
                                    License.setInstance(param2);
                                }
                            }
                            if (!param6) throw v1222;
                            if (param2 == null) {
                                throw v1222;
                            }
                            break block8;
                        }
                        if (v11.license == null) break block9;
                        v1223 = new License(v11);
                        break block10;
                    }
                    if (param2 != null) {
                        License license = param2;
                        license.setValid(license.licenseVersion != 0);
                        License.setInstance(param2);
                    }
                    break block11;
                }
                v1223.setValid(v1223.licenseVersion != 0);
                v1223.setDirty();
                License.setInstance(v1223);
                if (param7 && !v1223.equals(param2)) {
                    LicenseManager2.writeLicense(v1223, param9);
                }
            }
            if (v11.result.code == 0) return;
            throw new StacklessException(v11.result.message);
        }
        if (param2.licenseVersion == 0) {
            this.setLicenseKey(v1222.getMessage());
            if (param2.isPerpetual()) return;
            if (!param2.hasExpiration()) return;
            param2.licenseVersion = 1;
            param2.customMessage = param2.getExpirationMessage(this.updateInfo);
            return;
        }
    }

    private final LicenseResponse requestLicenseUpdate(LicensingEndpoint.LicensingService param1, String param2, String param3, String param4, UpdateStatus param5) throws StacklessException {
        StacklessException stacklessException;
        LicenseResponse v6;
        try {
            v6 = this.processUpdateResponse(param1, this.createUpdateRequest(param2, param3, param4), param5);
            if (v6.httpStatus == 200) return LicenseManager.wrapLicenseException(v6);
        }
        catch (StacklessException v7s) {
            throw v7s;
        }
        catch (Exception v7) {
            throw new StacklessException("Unable to validate license. Please contact support. Server response: " + v7.getMessage(), v7);
        }
        stacklessException = new StacklessException("Unable to validate license. Please contact support. Server response: Licensing communication issue (" + v6.httpStatus + ")");
        throw stacklessException;
    }

    private final void notifyLicenseChange() {
        if (!UserPreferences.isAutoUpdate()) {
            return;
        }
        try {
            this.getUpdateMessage();
            return;
        }
        catch (StacklessException stacklessException) {
            return;
        }
    }

    private final void setLicenseKey(String param1) {
        if (this.logStream != null) {
            this.logStream.printMessage(new UnsupportedFormatException(param1));
        }
    }

    private final CompositeJsonSerializer createUpdateRequest(String param1, String param2, String param3) {
        Object v4c;
        block2: {
            try {
                v4c = Class.forName("java.lang.management.ManagementFactory");
                Method v5 = ((Class)v4c).getMethod("getRuntimeMXBean", new Class[0]);
                var v6 = v5.invoke(null, new Object[0]);
                Class<?> v7 = Class.forName("java.lang.management.RuntimeMXBean");
                Method v8 = v7.getMethod("getInputArguments", new Class[0]);
                var v9 = v8.invoke(v6, new Object[0]);
                Class<?> v10 = Class.forName("java.lang.Object");
                Method v11 = v10.getMethod("toString", new Class[0]);
                String v12 = (String)v11.invoke(v9, new Object[0]);
                if (v12.indexOf("-agentlib:jdwp") >= 0 || v12.indexOf("-Xrunjdwp") >= 0) break block2;
                this.setDebugEnabled(false);
            }
            catch (Exception exception) {}
        }
        this.setDebugEnabled(true);
        CompositeJsonSerializer v4 = new CompositeJsonSerializer();
        v4.firstSerializer.key = param1;
        v4.firstSerializer.token = param2;
        v4.firstSerializer.email = param3;
        v4.secondSerializer.code = this.productInfo.getMaxJavaVersion();
        v4.secondSerializer.version = this.productInfo.getFullVersionNumber();
        v4.thirdSerializer.stringField = this.deviceInfo.getServerIdentifier();
        v4.thirdSerializer.features.featureName = this.deviceInfo.getHost();
        v4.thirdSerializer.features.featureList = this.deviceInfo.getAddresses(v4.thirdSerializer.features.featureName);
        v4.thirdSerializer.product = System.getProperty("user.name");
        v4.thirdSerializer.edition = Locale.getDefault().toLanguageTag();
        return v4;
    }

    private final LicenseResponse processUpdateResponse(LicensingEndpoint.LicensingService param1, CompositeJsonSerializer param2, UpdateStatus param3) throws StacklessException {
        Pair<LicenseResponse, Integer> v4 = this.handleUpdateResult(param1, param2, param3);
        LicenseResponse v5 = v4.getLeft();
        if (v4.getRight() == 200) {
            if (v5.license != null) {
                boolean v6 = v5.license.isEval;
                AnalyticsEventSender.setChannelId(this.productInfo.getApplicationId(v6));
                AnalyticsEventSender.setApplicationId(this.productInfo.getMainClassName(v6));
            }
        } else {
            v5 = new LicenseResponse();
        }
        v5.httpStatus = v4.getRight();
        this.printDebug("[" + v5.result.code + ":" + v5.result.message + "][" + (v5.license == null ? null : v5.license.token) + "]");
        return v5;
    }

    public String getUpdateMessage() throws StacklessException {
        String v1 = "No update available at this time.";
        UpdateCheckResult v2 = this.getUpdateInfo();
        String v3 = this.productInfo.getFullVersionNumber();
        if (v2.isNewVersionAvailable()) {
            v1 = v2.getMessage();
            UserPreferences.setUpdateAvailable(v3, true);
            UserPreferences.setUpdateMessage(v3, v1);
            return v1;
        }
        UserPreferences.setUpdateAvailable(v3, false);
        UserPreferences.setUpdateMessage(v3, null);
        return v1;
    }

    private final UpdateCheckResult getUpdateInfo() throws StacklessException {
        return this.handleManifestResult(LicensingEndpoint.LicensingService.pathPrefix, new ProductLocalePayload(this.productInfo), UpdateCheckResult.class, UpdateStatus.NEVER, true).getLeft();
    }

    private final Pair<LicenseResponse, Integer> handleUpdateResult(LicensingEndpoint.LicensingService param1, PayloadWriter param2, UpdateStatus param3) throws StacklessException {
        return this.handleManifestResult(param1, param2, LicenseResponse.class, param3, false);
    }

    private final <T> Pair<T, Integer> handleManifestResult(LicensingEndpoint.LicensingService param1, PayloadWriter param2, Class<T> param3, UpdateStatus param4, boolean param5) throws StacklessException {
        block3: {
            int v12;
            T v8;
            block4: {
                block1: {
                    String v13;
                    block2: {
                        String v6 = this.updateChecker.buildUrl(param1);
                        this.printDebug("server[" + v6 + "]");
                        String v7 = INJECTOR.toJsonWithType(param2, param2.getClass());
                        v8 = null;
                        String v9 = this.settings.getCertificateAlias();
                        this.printDebug("Request X-PREEMPTIVE-LICENSING-NONCE: " + v9);
                        this.printDebug("request[" + v7 + "]");
                        Map<String, String> v10 = Collections.singletonMap("X-PREEMPTIVE-LICENSING-NONCE", v9);
                        ContentTypeHolder v11 = this.licenseClient.activate(v6, v7, v10, LicenseManager.describeLicenseError(param1.checkPath), param4);
                        v12 = v11.mediaTypeFlags;
                        v13 = v11.mediaTypeName;
                        if (v12 != 200) break block1;
                        String v14 = v11.mediaType.getHeader("X-PREEMPTIVE-LICENSING-SIGNATURE");
                        this.printDebug("Response X-PREEMPTIVE-LICENSING-SIGNATURE: " + v14);
                        this.printDebug("Raw response body:[" + v13 + "]");
                        if (this.settings.verifySignature(v13, v9, v14)) break block2;
                        if (!LicenseResponse.class.equals(param3)) break block3;
                        v8 = param3.cast(LicenseManager.getLicenseException());
                        break block4;
                    }
                    JsonElement v15 = JsonTreeParser.parseString(v13);
                    v8 = INJECTOR.fromJsonTree(v15, param3);
                    break block4;
                }
                if (param5) {
                    throw new StacklessException(LicenseManager.describeLicenseError(param1.checkPath) + "Licensing communication issue (" + v12 + ")");
                }
            }
            return Pair.createc9y(v8, v12);
        }
        throw new StacklessException("Unable to check for updates. Please contact support. Error code: 24");
    }

    private static LicenseResponse getLicenseException() {
        LicenseResponse v0 = new LicenseResponse();
        v0.result.code = 24;
        v0.result.message = "Unable to validate license. Please contact support. Error code: 24";
        return v0;
    }

    private final void setDebugEnabled(boolean param1) {
        if (param1) {
            AnalyticsEventSender.trackError("com.preemptive.annotation.instrumentation.DebugEnabledCheck", "Debugging was enabled.", 1);
        }
    }

    private static LicenseResponse wrapLicenseException(LicenseResponse param0) throws StacklessException {
        if (param0.result.code != 0 && param0.result.message == null) {
            throw new StacklessException("Unable to validate license. Please contact support. Server response: inconsistent");
        }
        LicenseResponse.LicenseInfo v1 = param0.license;
        if (v1 == null) {
            return param0;
        }
        boolean v2 = "Perpetual".equals(v1.type);
        if (StringUtils.containsAny(v1.instanceId)) throw new StacklessException("Unable to validate license. Please contact support. Server response: unexpected");
        if (StringUtils.containsAny(v1.token)) throw new StacklessException("Unable to validate license. Please contact support. Server response: unexpected");
        if (!LicenseManager.matchesLicenseScope(v1.flavor)) throw new StacklessException("Unable to validate license. Please contact support. Server response: unexpected");
        if (!LicenseManager.matchesLicenseScope(v1.type)) throw new StacklessException("Unable to validate license. Please contact support. Server response: unexpected");
        if (v2) {
            if (v1.isEval) throw new StacklessException("Unable to validate license. Please contact support. Server response: unexpected");
        }
        if (v2) return param0;
        if (v1.expiration != null) return param0;
        throw new StacklessException("Unable to validate license. Please contact support. Server response: unexpected");
    }

    private static void reportLicenseProblem(@NonNull License param0) {
        boolean v1 = param0.isPerpetual();
        boolean c1 = StringUtils.containsAny(param0.licenseId);
        boolean c2 = !LicenseManager.matchesLicenseScope(param0.licenseUsage);
        boolean c3 = param0.licenseVersion != 0 && param0.customMessage == null;
        boolean c4 = StringUtils.containsAny(param0.licensee);
        boolean c5 = !LicenseManager.matchesLicenseScope(param0.licenseKind);
        boolean c6 = v1 && param0.evaluation;
        boolean c7 = !v1 && param0.expirationDate == null;
        if (c1 || c2 || c3 || c4 || c5 || c6 || c7) {
            param0.licenseVersion = -1;
            param0.customMessage = "There is a problem with your license. Please contact support.";
        }
    }

    private static boolean matchesLicenseScope(String param0) {
        if (StringUtils.containsAny(param0)) {
            return false;
        }
        int v1 = -1;
        switch (param0.hashCode()) {
            case 2645995: {
                if (!param0.equals("User")) break;
                v1 = 3;
                break;
            }
            default: {
                break;
            }
            case -1532735202: {
                if (!param0.equals("Perpetual")) break;
                v1 = 0;
                break;
            }
            case 64542286: {
                if (!param0.equals("Build")) break;
                v1 = 4;
                break;
            }
            case 505523517: {
                if (!param0.equals("Subscription")) break;
                v1 = 1;
                break;
            }
            case 2074766374: {
                if (!param0.equals("Floating")) break;
                v1 = 2;
            }
        }
        switch (v1) {
            case 0: 
            case 1: 
            case 2: {
                if (!LicenseManager.verifyDebugCheck(true)) return true;
                return false;
            }
            default: {
                return false;
            }
            case 3: 
            case 4: 
        }
        return true;
    }

    private final void logDebugInfo(boolean param1) {
        block1: {
            block0: {
                licenseKey = this.licenseClient.toString();
                if (licenseKey.indexOf(46) > 0) break block0;
                licenseKey = licenseKey + (!param1 ? "_" : "&") + System.currentTimeMillis();
                break block1;
            }
            licenseKey = licenseKey.replace('.', !param1 ? (char)'_' : '&');
        }
        if (!param1) return;
        AnalyticsEventSender.disable();
    }

    private final void printDebug(@NonNull String param1) {
        if (this.debugEnabled) {
            System.out.println(param1);
        }
    }

    public static boolean verifyDebugCheck(boolean param0) {
        // NOTE(deobf): original sets a '&'-tainted marker in logDebugInfo() when the running code
        // is not the signed jar, then randomly (1 in 4) flags the license as untrusted. Our tree is
        // by definition unsigned, so report "not tampered" instead of rolling the dice.
        return false;
    }

    public static enum UpdateStatus {
        NEVER,
        EXCEPTION_AND_MAINTENANCE;

    }
}

