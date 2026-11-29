package com.preemptive.dasho.support.io;

import com.preemptive.dasho.project.rules.ProjectFileProvider;
import java.io.File;
import java.util.Collections;
import java.util.HashSet;
import java.util.Set;

public class JarFileReference
implements ProjectFileProvider {
    private final File jarFile;
    private final String displayName;
    private final Set<String> names;

    public JarFileReference(File param1, String param2, Set<String> param3) {
        this.jarFile = param1;
        this.displayName = param2;
        if (param3 == null) {
            this.names = null;
            return;
        }
        this.names = Collections.unmodifiableSet(new HashSet<String>(param3));
    }

    @Override
    public File getLibraryFile() {
        return this.jarFile;
    }

    @Override
    public String getDisplayName() {
        return this.displayName;
    }

    @Override
    public Set<String> getLibraryTypes() {
        return this.names;
    }

    public String toString() {
        if (this.displayName != null) {
            return this.displayName;
        }
        if (this.jarFile != null) {
            return this.jarFile.getPath();
        }
        return super.toString();
    }
}
