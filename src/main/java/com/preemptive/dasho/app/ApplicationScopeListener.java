package com.preemptive.dasho.app;

import com.preemptive.dasho.support.io.ArchiveEntryType;
import java.util.EventListener;

public interface ApplicationScopeListener
extends EventListener {
    public void scopeChanged(ArchiveEntryType var1);
}
