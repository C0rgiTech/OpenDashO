package com.preemptive.dasho;

import com.preemptive.dasho.ExtensionFileFilter;
import com.preemptive.dasho.FileExtensionFilter;
import com.preemptive.dasho.VersionControlFileFilter;
import java.io.File;

public class DelegatingFileFilter
extends FileExtensionFilter {
    private ExtensionFileFilter delegate;

    public DelegatingFileFilter(ExtensionFileFilter param1) {
        this.delegate = param1;
    }

    @Override
    public boolean accept(File param1) {
        if (!VersionControlFileFilter.getInstance().accept(param1)) return false;
        if (param1.isDirectory()) return true;
        if (!this.delegate.accept(param1)) return false;
        return true;
    }

    @Override
    public String getDescription() {
        return this.delegate.getDescription();
    }
}

