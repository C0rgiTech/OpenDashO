package com.preemptive.dasho;

import com.preemptive.dasho.FileAccessFactory;
import com.preemptive.dasho.JavaInstallationFactory;
import com.preemptive.dasho.JdkHomeLayout;
import com.preemptive.dasho.Platform;
import com.preemptive.dasho.StringUtils;
import java.io.File;
import java.io.FileFilter;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

public class JdkLocator {
    private Platform homeDirectory;
    private FileAccessFactory javaExecutable;
    private JavaInstallationFactory candidateRoots;
    private File jdkHome;

    public JdkLocator(Platform param1, FileAccessFactory param2, JavaInstallationFactory param3, File param4) {
        this.homeDirectory = param1;
        this.javaExecutable = param2;
        this.candidateRoots = param3;
        this.jdkHome = param4;
    }

    public File findJdkHome() {
        File[] v6;
        File v5;
        Iterator<File> v7;
        File v4;
        List<File> v3;
        Object v2;
        String v1 = this.homeDirectory.getAbsolutePath("JDK_HOME");
        if (!StringUtils.isBlank(v1) && ((File)(v2 = this.javaExecutable.getFile(v1))).exists()) {
            return this.findUnixJdk((File)v2);
        }
        v2 = this.candidateRoots.createInstallation(this.jdkHome.getPath());
        if (((JdkHomeLayout)v2).isValid()) {
            return this.findUnixJdk(this.jdkHome);
        }
        if (this.jdkHome.getParentFile() != null && ((JdkHomeLayout)(v2 = this.candidateRoots.createInstallation(this.jdkHome.getParent()))).isValid()) {
            return this.findUnixJdk(this.jdkHome.getParentFile());
        }
        if (this.homeDirectory.isWindows()) {
            v3 = new ArrayList<File>();
            v4 = this.resolveHome("ProgramFiles");
            if (v4 != null) {
                v3.add(v4);
            }
            if ((v5 = this.resolveHome("ProgramFiles(x86)")) != null) {
                v3.add(v5);
            }
        } else {
            v3 = this.homeDirectory.isMacOs() ? this.scanDirectories("/Library/Java/JavaVirtualMachines/") : this.scanDirectories("/usr/java", "/usr/lib/jvm");
        }
        v7 = v3.iterator();
        do {
            if (v7.hasNext()) continue;
            return this.findMacJdk(this.jdkHome);
        } while (!(v5 = (File)v7.next()).exists() || !v5.isDirectory() || (v6 = v5.listFiles(new FileFilter(){

            @Override
            public boolean accept(File param1) {
                return param1.isDirectory();
            }
        })) == null || v6.length <= 0);
        return v5;
    }

    private final File findMacJdk(File param1) {
        return param1.getParentFile() == null ? param1 : param1.getParentFile();
    }

    private final File findUnixJdk(File param1) {
        File v2;
        block5: {
            block4: {
                if (!this.homeDirectory.isMacOs() || (v2 = param1.getParentFile()) == null) break block4;
                if (param1.getName().equals("Home") && v2.getName().equals("Contents")) {
                    return this.findMacJdk(this.findMacJdk(v2));
                }
                if (param1.getName().equals("Contents")) break block5;
            }
            return this.findMacJdk(param1);
        }
        return this.findMacJdk(v2);
    }

    private final List<File> scanDirectories(String ... param1) {
        ArrayList<File> v2 = new ArrayList<File>();
        for (String v5 : param1) {
            v2.add(this.javaExecutable.getFile(v5));
        }
        return v2;
    }

    private final File resolveHome(String param1) {
        String v2 = this.homeDirectory.getAbsolutePath(param1);
        if (StringUtils.isBlank(v2)) {
            return null;
        }
        File v3 = this.javaExecutable.getFile(v2);
        if (!v3.exists()) {
            return null;
        }
        return this.javaExecutable.resolveChildFile(v3, "Java");
    }
}

