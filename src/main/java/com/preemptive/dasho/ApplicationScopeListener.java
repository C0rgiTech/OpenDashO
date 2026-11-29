package com.preemptive.dasho;

import com.preemptive.dasho.ArchiveEntryType;
import java.util.EventListener;

public interface ApplicationScopeListener
extends EventListener {
    public void scopeChanged(ArchiveEntryType var1);
}

