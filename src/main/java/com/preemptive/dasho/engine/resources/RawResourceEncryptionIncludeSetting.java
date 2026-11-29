package com.preemptive.dasho.engine.resources;

import com.preemptive.dasho.gui.panels.AbstractMatchListPanel;
import com.preemptive.dasho.annotations.NonNull;
import com.preemptive.dasho.project.model.Project;
import com.preemptive.dasho.support.io.RawAssetCollector;
import com.preemptive.dasho.dox.model.ItemsMatchListType;
import com.preemptive.dasho.dox.model.ItemsMatchType;
import java.util.List;

public class RawResourceEncryptionIncludeSetting
extends AbstractMatchListPanel {
    public RawResourceEncryptionIncludeSetting() {
        super("RawResourceEncryptionIncl", "rawResourceEncryptionInclude", new RawAssetCollector());
    }

    @Override
    public final boolean isEnabled(@NonNull Project param1) {
        return param1.isOptionForDefault() && param1.isOptionForDefault2();
    }

    @Override
    public final ItemsMatchListType getItems(@NonNull Project param1) {
        return param1.getStringEncryptIncludeList();
    }

    @Override
    public final void setItems(@NonNull Project param1, @NonNull List<ItemsMatchType> param2) {
        param1.setEmptyItemsIncludelist(param2);
    }
}
