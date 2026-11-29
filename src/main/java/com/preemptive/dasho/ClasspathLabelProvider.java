package com.preemptive.dasho;

import com.preemptive.dasho.PathListCellRenderer;
import com.preemptive.dasho.ProjectFileProvider;
import java.io.File;
import java.util.Set;

public class ClasspathLabelProvider
extends PathListCellRenderer {
    private File projectDirectory;

    public void setProjectDirectory(File param1) {
        this.projectDirectory = param1;
    }

    @Override
    public String getDisplayValue(Object param1) {
        if (param1 instanceof ProjectFileProvider) {
            Set<String> v4;
            ProjectFileProvider v2 = (ProjectFileProvider)param1;
            String v3 = v2.getDisplayName();
            if (v3 == null) {
                v3 = this.getTooltipValue(param1);
            }
            if ((v4 = v2.getLibraryTypes()) != null && v4.contains("PROJECT")) {
                v3 = "&lt;Project Classes&gt; " + v3;
            }
            return v3;
        }
        return null;
    }

    @Override
    public String getTooltipValue(Object param1) {
        if (param1 instanceof ProjectFileProvider) {
            ProjectFileProvider v2 = (ProjectFileProvider)param1;
            File v3 = v2.getLibraryFile();
            if (v3 == null) {
                return null;
            }
            return v3.getPath();
        }
        return null;
    }

    @Override
    public PathListCellRenderer.PathStatus resolveProperty(String param1) {
        return PathListCellRenderer.PathStatus.withPath(param1);
    }

    @Override
    public boolean isEditable() {
        return false;
    }

    @Override
    public File getBaseDirectory() {
        return this.projectDirectory;
    }
}

