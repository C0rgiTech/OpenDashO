package com.preemptive.dasho.android.dex.instructions;

import com.preemptive.dasho.android.dex.ClassTypeInfo;
import com.preemptive.dasho.android.dex.DexFileReader;
import com.preemptive.dasho.android.dex.MutableDexPool;
import com.preemptive.dasho.android.dex.OpcodeMetadata;
import com.preemptive.dasho.support.io.RandomAccessDataStore;
import com.preemptive.dasho.support.io.RandomAccessFileStorage;
import java.io.File;
import java.io.IOException;
import java.util.HashSet;

public class AndroidClassPrefixMatcher {
    private static final String[] ANDROID_PREFIXES = new String[]{"Landroidx/", "Landroid/", "Ldalvik/", "Lcom/android/", "Lcom/google/android/", "Lkotlin/", "Lkotlinx/", "Ljava/", "Ljavax/", "Lsun/", "Ljdk/", "Lorg/jetbrains/", "Lorg/intellij/", "Lcom/google/common/", "Lcom/google/gson/", "Lcom/google/protobuf/", "Lcom/google/firebase/", "Lcom/google/crypto/", "Lcom/google/mlkit/", "Lcom/google/dagger/", "Lcom/google/errorprone/", "Lcom/google/j2objc/", "Lcom/google/thirdparty/", "Lokhttp3/", "Lcom/squareup/okhttp3/", "Lcom/squareup/okhttp/", "Lretrofit2/", "Lcom/squareup/retrofit2/", "Lcom/squareup/retrofit/", "Lcom/squareup/moshi/", "Lcom/squareup/wire/", "Lcom/squareup/picasso/", "Lcom/squareup/leakcanary/", "Lcom/squareup/javapoet/", "Lcom/squareup/okio/", "Lio/reactivex/", "Lio/reactivex/rxjava3/", "Lrx/", "Lorg/apache/", "Lcom/bumptech/glide/", "Lio/coil-kt/", "Lcom/nostra13/universalimageloader/", "Lio/grpc/", "Lio/netty/", "Lorg/eclipse/jetty/", "Ljavax/inject/", "Ldagger/", "Lorg/json/", "Lorg/w3c/", "Lorg/xml/", "Lcom/fasterxml/jackson/", "Lorg/junit/", "Lorg/hamcrest/", "Lorg/mockito/", "Lorg/robolectric/", "Lcom/facebook/", "Lio/realm/", "Lcom/jakewharton/", "Lcom/airbnb/", "Lorg/greenrobot/", "Lde/greenrobot/", "Lcom/github/bumptech/", "Lbolts/", "Lcom/parse/", "Lio/flutter/", "Lio/sentry/", "Lch/qos/logback/", "Lorg/slf4j/", "Ltimber/log/", "Lcom/crashlytics/", "Lcom/google/android/gms/", "Lcom/google/android/play/"};

    public static boolean isAndroidClass(String param0, String param1) {
        String string;
        if (param0 == null) {
            return false;
        }
        String v2 = param0;
        if (!v2.startsWith("L")) {
            v2 = "L" + v2;
        }
        if (!v2.endsWith(";")) {
            v2 = v2 + ";";
        }
        if (param1 != null && !param1.isEmpty() && v2.startsWith(string = "L" + param1.replace('.', '/') + "/")) {
            return false;
        }
        String[] stringArray = ANDROID_PREFIXES;
        int v4 = stringArray.length;
        int v5 = 0;
        while (v5 < v4) {
            String v6 = stringArray[v5];
            if (v2.startsWith(v6)) {
                return true;
            }
            ++v5;
        }
        return false;
    }

    public static ScanResult scanFile(File param0, File param1, String param2, String param3) throws IOException {
        ScanResult v4 = new ScanResult();
        if (!param1.exists() && !param1.mkdirs()) {
            throw new IOException("Failed to create output directory: " + param1);
        }
        DexFileReader v5 = ClassFileReader.readClassFile(param0, OpcodeMetadata.create(21));
        HashSet<ClassTypeInfo> v6 = new HashSet<ClassTypeInfo>();
        HashSet<ClassTypeInfo> v7 = new HashSet<ClassTypeInfo>();
        for (ClassTypeInfo v9 : v5.getClassItems()) {
            String v10 = v9.getName();
            if (AndroidClassPrefixMatcher.isAndroidClass(v10, param3)) {
                v7.add(v9);
            } else {
                v6.add(v9);
            }
        }
        v4.classCount = v6.size();
        v4.matchedCount = v7.size();
        if (!v6.isEmpty()) {
            File v12 = new File(param1, param2 + "-app.dex");
            MutableDexPool v13 = new MutableDexPool(OpcodeMetadata.create(21));
            for (ClassTypeInfo v14 : v6) {
                v13.resetClassSection(v14);
            }
            v13.writeTo(new RandomAccessFileStorage(v12));
            v4.sourceFile = v12;
        }
        if (v7.isEmpty()) {
            return v4;
        }
        File v15 = new File(param1, param2 + "-lib.dex");
        MutableDexPool v16 = new MutableDexPool(OpcodeMetadata.create(21));
        for (ClassTypeInfo v17 : v7) {
            v16.resetClassSection(v17);
        }
        v16.writeTo(new RandomAccessFileStorage(v15));
        v4.targetFile = v15;
        return v4;
    }

    public static class ScanResult {
        public File sourceFile;
        public File targetFile;
        public int classCount;
        public int matchedCount;

        public String toString() {
            return String.format("FilterResult[app=%d classes, lib=%d classes]", this.classCount, this.matchedCount);
        }
    }
}
