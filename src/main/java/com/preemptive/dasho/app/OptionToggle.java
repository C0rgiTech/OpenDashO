package com.preemptive.dasho.app;

import javax.annotation.Nullable;

public interface OptionToggle {
    public void setXIncludeAware(boolean var1);

    public boolean isExpandEntityReferences();

    public boolean isIgnoringComments();

    public boolean isDirectory();

    @Nullable
    public String getMessage();
}
