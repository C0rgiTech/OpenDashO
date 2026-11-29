package com.preemptive.dasho.project.rules;

import com.preemptive.dasho.support.io.FileUtils;
import com.preemptive.dasho.app.PlatformUtils;
import java.io.File;
import java.util.ArrayList;
import java.util.List;
import java.util.regex.Pattern;

public class LibraryPathResolver {
    private final ArrayList<Pattern> patterns = new ArrayList();
    private final ArrayList<String> searchRoots = new ArrayList();
    private final ArrayList<String> libraryDirs = new ArrayList();
    private final ArrayList<String> searchNames = new ArrayList();

    public LibraryPathResolver() {
        this.addSearchRoot("SYSTEMROOT");
        this.addSearchRoot("WINDIR");
        this.addSearchRoot("PROGRAMFILES");
        this.addSearchRoot("HOME");
        this.addSearchRoot("USERPROFILE");
        this.addSearchRoot("JRE_HOME");
        this.addSearchRoot("JDK_HOME");
        this.addSearchRoot("JAVA_HOME");
        this.addSearchRoot("java.home");
        this.addSearchRoot("WTK_HOME");
        this.addSearchRoot("wtk.home");
        this.addSearchRoot("J2ME_HOME");
    }

    public void addPattern(String param1) {
        this.patterns.add(Pattern.compile(param1));
    }

    public List<String> getSearchRoots() {
        ArrayList<String> v1 = new ArrayList<String>();
        for (String v3 : this.searchRoots) {
            v1.add(this.toAbsolutePath(v3));
        }
        return v1;
    }

    public boolean isLibraryPath(String param1) {
        return this.matchesPathEntries(LibraryPathResolver.stripQuotes(param1));
    }

    public boolean matchesPathEntries(String param1) {
        boolean v2 = false;
        if (param1 != null && param1.length() != 0) {
            for (String v6 : param1.split(File.pathSeparator)) {
                File v7 = FileUtils.getCanonicalFile(new File(v6));
                if (v7.isDirectory()) {
                    v2 |= this.hasLibrarySubdirectory(v7);
                    if (v7.getName().equalsIgnoreCase("bin")) {
                        v7 = v7.getParentFile();
                    }
                    v2 |= this.matchesChild(v7, "[lL][iI][bB]");
                    v2 |= this.matchesChild(v7, "plugins");
                    continue;
                }
                if (!v7.isFile()) continue;
                v2 |= this.matchesLibraryDir(v7.getParentFile(), v7.getName());
            }
        }
        return v2;
    }

    public boolean containsPattern(String param1, String param2) {
        return this.isLibraryDirectory(this.resolveChild(this.addSearchRoot(param1), param2));
    }

    public boolean isSearchRoot(String param1) {
        return this.isLibraryDirectory(new File(param1));
    }

    public boolean isLibraryDirectory(File param1) {
        boolean v2 = false;
        if (param1 != null && param1.isDirectory()) {
            v2 = this.hasLibrarySubdirectory(param1);
        }
        return v2;
    }

    public boolean matchesChild(File param1, String param2) {
        boolean v3 = false;
        if (param1 != null && param1.isDirectory()) {
            Pattern v4 = Pattern.compile(param2);
            for (String v8 : param1.list()) {
                if (!v4.matcher(v8).matches()) continue;
                v3 |= this.hasLibrarySubdirectory(this.resolveChild(param1, v8));
            }
        }
        return v3;
    }

    public String resolveEnvValue(String param1) {
        String v2 = this.normalizePath(param1);
        if (v2 == null && (v2 = LibraryPathResolver.stripQuotes(param1)) != null) {
            this.libraryDirs.add(param1);
            this.searchNames.add(v2);
        }
        return v2;
    }

    public File addSearchRoot(String param1) {
        File v2 = null;
        String v3 = this.resolveEnvValue(param1);
        if (v3 != null) {
            v2 = new File(v3);
            v2 = v2.isDirectory() ? FileUtils.getCanonicalFile(v2) : null;
        }
        return v2;
    }

    public File resolveChild(File param1, String param2) {
        File v3 = null;
        if (param1 != null && param1.isDirectory()) {
            v3 = param1;
            if (param2 != null && param2.length() > 0) {
                v3 = new File(param1, param2);
                v3 = v3.isDirectory() ? FileUtils.getCanonicalFile(v3) : null;
            }
        }
        return v3;
    }

    private final boolean hasLibrarySubdirectory(File param1) {
        param1 = FileUtils.getCanonicalFile(param1);
        boolean v2 = false;
        for (String v6 : param1.list()) {
            v2 |= this.matchesLibraryDir(param1, v6);
        }
        return v2;
    }

    private final boolean matchesLibraryDir(File param1, String param2) {
        for (Pattern v4 : this.patterns) {
            if (!v4.matcher(param2).matches()) continue;
            String v5 = param1.getPath() + File.separator + param2;
            if (!this.searchRoots.contains(v5)) {
                this.searchRoots.add(v5);
            }
            return true;
        }
        return false;
    }

    private final String normalizePath(String param1) {
        int v2 = this.libraryDirs.indexOf(param1);
        return v2 >= 0 ? this.searchNames.get(v2) : null;
    }

    private static String stripQuotes(String param0) {
        String v1 = System.getProperty(param0);
        if (v1 == null || v1.length() == 0) {
            v1 = PlatformUtils.getInstance().getNativePath(param0);
        }
        return v1 == null || v1.length() == 0 ? null : v1;
    }

    private final String toAbsolutePath(String param1) {
        for (int v2 = this.searchNames.size() - 1; v2 >= 0; v2 += -1) {
            String v3 = this.searchNames.get(v2);
            if (!param1.startsWith(v3)) continue;
            return "${" + this.libraryDirs.get(v2) + "}" + param1.substring(v3.length());
        }
        return param1;
    }
}
