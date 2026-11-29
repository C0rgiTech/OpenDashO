package com.preemptive.dasho.android;

import com.preemptive.dasho.support.io.FileUtils;
import com.preemptive.dasho.app.PlatformUtils;
import com.preemptive.dasho.engine.protection.ShelfLifeConstants;
import java.io.File;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.Iterator;
import java.util.List;

public class AndroidSdkLocator {
    private static final int TARGET_API_LEVEL = 8;

    public static File findSdkHome() {
        File v0 = AndroidSdkLocator.fromEnvironment("ANDROID_HOME");
        if (v0 != null) {
            return v0;
        }
        v0 = AndroidSdkLocator.fromEnvironment("ANDROID_SDK_ROOT");
        if (v0 != null) {
            return v0;
        }
        if (PlatformUtils.getInstance().isMacOs()) {
            return AndroidSdkLocator.fromUserHome("Library/Android/sdk");
        }
        if (!PlatformUtils.getInstance().isWindows()) {
            return AndroidSdkLocator.fromUserHome("Android/Sdk");
        }
        return AndroidSdkLocator.fromUserHome("AppData/Local/Android/Sdk");
    }

    private static File fromEnvironment(String param0) {
        File v2;
        String v1 = System.getProperty(param0);
        if (v1 != null && AndroidSdkLocator.isSdkHome(v2 = new File(v1))) {
            return v2;
        }
        v1 = System.getenv(param0);
        if (v1 != null && AndroidSdkLocator.isSdkHome(v2 = new File(v1))) {
            return v2;
        }
        return null;
    }

    private static File fromUserHome(String param0) {
        File v1 = new File(ShelfLifeConstants.USER_HOME_DIR, param0);
        if (AndroidSdkLocator.isSdkHome(v1)) {
            return v1;
        }
        return null;
    }

    public static boolean isSdkHome(File param0) {
        if (param0 == null) return false;
        if (!param0.isDirectory()) return false;
        if (!new File(param0, "platforms").isDirectory()) return false;
        if (!new File(param0, "build-tools").isDirectory()) return false;
        return true;
    }

    public static List<String> listPlatforms(File param0) {
        ArrayList<String> v1 = new ArrayList<String>();
        if (!AndroidSdkLocator.isSdkHome(param0)) {
            return v1;
        }
        Iterator<File> v2 = FileUtils.listFiles(new File(param0, "platforms")).iterator();
        while (true) {
            if (!v2.hasNext()) {
                Collections.sort(v1, new Comparator<String>(){

                    @Override
                    public int compare(String param1, String param2) {
                        if (!param1.startsWith("android-")) return param1.compareTo(param2);
                        if (!param2.startsWith("android-")) return param1.compareTo(param2);
                        try {
                            int v3 = Integer.parseInt(param1.substring(8));
                            int v4 = Integer.parseInt(param2.substring(8));
                            return v4 - v3;
                        }
                        catch (NumberFormatException numberFormatException) {
                            return param1.compareTo(param2);
                        }
                    }
                });
                return v1;
            }
            File v3 = v2.next();
            if (!new File(v3, "android.jar").isFile()) continue;
            v1.add(v3.getName());
        }
    }

    public static /* synthetic */ int getTargetApiLevel() {
        return 8;
    }
}
