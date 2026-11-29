package com.preemptive.dasho;

import com.preemptive.dasho.PathListCellRenderer;
import com.preemptive.dasho.Project;
import com.preemptive.dasho.StringUtils;
import com.preemptive.exception.PropertyException;
import java.io.File;
import java.lang.ref.WeakReference;

public class ProjectPropertySource
extends PathListCellRenderer {
    private boolean editable;
    public WeakReference<Project> project;

    public ProjectPropertySource() {
        this(false);
    }

    public ProjectPropertySource(boolean param1) {
        this.editable = param1;
    }

    public void setProject(Project param1) {
        this.project = param1 == null ? null : new WeakReference<Project>(param1);
    }

    @Override
    public String getDisplayValue(Object param1) {
        return param1 == null ? null : param1.toString();
    }

    @Override
    public String getTooltipValue(Object param1) {
        return param1 == null ? null : param1.toString();
    }

    @Override
    public PathListCellRenderer.PathStatus resolveProperty(String param1) {
        Project v2;
        if (param1 == null) {
            return PathListCellRenderer.PathStatus.withPath(null);
        }
        Project project = v2 = this.project == null ? null : (Project)this.project.get();
        if (v2 == null) {
            return PathListCellRenderer.PathStatus.withPath(null);
        }
        try {
            String v3 = v2.getPropertyResolver().getProperty(param1);
            v3 = StringUtils.isNumeric(v3) ? null : v3;
            return PathListCellRenderer.PathStatus.withPath(v3);
        }
        catch (PropertyException v3) {
            return PathListCellRenderer.PathStatus.withMessage(v3.getMessage());
        }
    }

    @Override
    public boolean isEditable() {
        return this.editable;
    }

    @Override
    public File getBaseDirectory() {
        Project v1;
        Project project = v1 = this.project == null ? null : (Project)this.project.get();
        if (v1 != null) {
            return v1.getDoxFile();
        }
        return null;
    }
}

