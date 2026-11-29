package com.preemptive.dasho;

import com.preemptive.dasho.FileExtensionFilter;
import com.preemptive.dasho.PlatformUtils;
import java.io.File;

public class VersionControlFileFilter
extends FileExtensionFilter {
    private final String displayName = PlatformUtils.getInstance().isWindows() && PlatformUtils.getInstance().getNativePath("SVN_ASP_DOT_NET_HACK") != null ? "_svn" : ".svn";
    private static final VersionControlFileFilter INSTANCE = new VersionControlFileFilter();

    public static final VersionControlFileFilter getInstance() {
        return INSTANCE;
    }

    private VersionControlFileFilter() {
    }

    @Override
    public boolean accept(File param1) {
        String v2 = param1.getName();
        if (v2.endsWith("~")) return false;
        if (v2.startsWith(".#")) return false;
        if (v2.startsWith("._")) return false;
        if (v2.equals("CVS")) return false;
        if (v2.equals(".cvsignore")) return false;
        if (v2.equals("SCCS")) return false;
        if (v2.equals("vssver.scc")) return false;
        if (v2.equals(this.displayName)) return false;
        if (v2.equals(".DS_Store")) return false;
        if (v2.startsWith("#")) {
            if (v2.endsWith("#")) return false;
        }
        if (!v2.startsWith("%")) return true;
        if (v2.endsWith("%")) return false;
        return true;
    }

    @Override
    public String getDescription() {
        return "Files and Directories";
    }
}

