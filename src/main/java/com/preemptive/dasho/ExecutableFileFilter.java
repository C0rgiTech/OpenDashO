package com.preemptive.dasho;

import com.preemptive.dasho.FileExtensionFilter;
import com.preemptive.dasho.PlatformUtils;
import com.preemptive.dasho.VersionControlFileFilter;
import java.io.File;
import java.util.HashSet;
import java.util.Locale;
import java.util.Set;

public class ExecutableFileFilter
extends FileExtensionFilter {
    private static final ExecutableFileFilter INSTANCE = new ExecutableFileFilter();
    private static final Set<String> extensions = new HashSet<String>(){
        {
            this.add(".sh");
            this.add(".csh");
            if (PlatformUtils.getInstance().isWindows()) {
                this.add(".exe");
                this.add(".com");
                this.add(".bat");
                this.add(".cmd");
            }
        }
    };

    public static ExecutableFileFilter getInstance() {
        return INSTANCE;
    }

    private ExecutableFileFilter() {
    }

    @Override
    public boolean accept(File param1) {
        boolean v2 = VersionControlFileFilter.getInstance().accept(param1);
        if (v2 && !param1.isDirectory()) {
            String v3 = param1.getName();
            int v4 = v3.lastIndexOf(46);
            if (v4 >= 0) {
                v2 = extensions.contains(v3.substring(v4).toLowerCase(Locale.ROOT));
            } else {
                if (PlatformUtils.getInstance().isWindows()) return false;
                boolean bl = true;
                v2 = bl;
            }
        }
        if (!v2) return v2;
        return param1.canExecute();
    }

    @Override
    public String getDescription() {
        return "Executable files";
    }
}

