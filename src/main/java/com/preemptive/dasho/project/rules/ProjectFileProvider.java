package com.preemptive.dasho.project.rules;

import java.io.File;
import java.util.Set;

public interface ProjectFileProvider {
    public File getLibraryFile();

    public String getDisplayName();

    public Set<String> getLibraryTypes();
}
