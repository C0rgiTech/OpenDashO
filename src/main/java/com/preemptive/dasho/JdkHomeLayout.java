package com.preemptive.dasho;

import com.preemptive.dasho.FileUtils;
import com.preemptive.dasho.PathUtilities;
import java.io.File;
import java.io.FilenameFilter;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Locale;

public class JdkHomeLayout {
    private final boolean validJdk;
    private final boolean hasRuntimeJar;
    private final File homeDir;
    private final File jmodsDir;
    private final File binDir;
    private final File libDir;
    private static final List<String> BOOT_CLASS_PATH_ENTRIES = Collections.unmodifiableList(Arrays.asList("jre/lib/resources.jar", "jre/lib/rt.jar", "jre/lib/i18n.jar", "jre/lib/sunrsasign.jar", "jre/lib/jce.jar", "jre/lib/jsse.jar", "jre/lib/charsets.jar", "jre/lib/jfr.jar", "jre/lib/modules/jdk.boot.jar", "jre/classes"));

    public JdkHomeLayout(String param1) {
        this.homeDir = new File(param1);
        this.validJdk = JdkHomeLayout.isValidHome(this.homeDir);
        this.hasRuntimeJar = this.validJdk && new File(this.homeDir, "jre/lib/rt.jar").exists();
        this.jmodsDir = new File(this.homeDir, "jmods");
        File v2 = new File(this.homeDir, "jre/bin");
        this.binDir = v2.exists() ? v2 : new File(this.homeDir, "bin");
        File v3 = new File(this.homeDir, "jre/lib");
        this.libDir = v3.exists() ? v3 : new File(this.homeDir, "lib");
    }

    public boolean isValid() {
        return this.validJdk;
    }

    public boolean hasRuntimeJar() {
        return this.hasRuntimeJar;
    }

    public List<File> getBootClassPath() {
        ArrayList<File> v1 = new ArrayList<File>();
        for (String v3 : BOOT_CLASS_PATH_ENTRIES) {
            File v4 = new File(this.homeDir, v3);
            if (!v4.exists()) continue;
            v1.add(v4);
        }
        return v1;
    }

    public List<File> getExtensionJars() {
        File v1 = new File(this.homeDir, "jre/lib/ext");
        if (!v1.isDirectory()) {
            return new ArrayList<File>();
        }
        File[] v2 = FileUtils.nullSafe(v1.listFiles(new JarFilenameFilter()));
        return Arrays.asList(v2);
    }

    public boolean hasJmods() {
        if (!this.validJdk) return false;
        if (!this.jmodsDir.isDirectory()) return false;
        return true;
    }

    public File getHomeDirectory() {
        return this.jmodsDir;
    }

    public static boolean isJdkHome(String param0) {
        return param0 != null && JdkHomeLayout.isValidHome(new File(param0));
    }

    public static boolean isValidHome(File param0) {
        if (!param0.isDirectory()) {
            return false;
        }
        if (new File(param0, "bin/javac").canExecute()) return true;
        if (!new File(param0, "bin/javac.exe").canExecute()) return false;
        return true;
    }

    public static boolean hasJmodsIn(File param0) {
        if (param0 == null) {
            return false;
        }
        File v1 = param0.getParentFile();
        if (v1 == null) {
            return false;
        }
        return PathUtilities.getExtension(v1.toString().toLowerCase(Locale.ROOT)).endsWith("/jre/lib/ext");
    }

    private static class JarFilenameFilter
    implements FilenameFilter {
        private JarFilenameFilter() {
        }

        @Override
        public boolean accept(File param1, String param2) {
            return FileUtils.hasExtensionName(param2, ".jar") || FileUtils.hasExtensionName(param2, ".zip");
        }

    }
}

