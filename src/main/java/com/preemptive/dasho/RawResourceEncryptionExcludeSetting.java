package com.preemptive.dasho;

import com.preemptive.dasho.AbstractMatchListPanel;
import com.preemptive.dasho.NonNull;
import com.preemptive.dasho.Project;
import com.preemptive.dasho.RawAssetCollector;
import com.preemptive.dasho.dox.model.ItemsMatchListType;
import com.preemptive.dasho.dox.model.ItemsMatchType;
import java.util.List;

public class RawResourceEncryptionExcludeSetting
extends AbstractMatchListPanel {
    public RawResourceEncryptionExcludeSetting() {
        super("RawResourceEncryptionExcl", "rawResourceEncryptionExclude", new RawAssetCollector());
    }

    @Override
    public final boolean isEnabled(@NonNull Project param1) {
        return param1.isOptionForDefault() && param1.isOptionForDefault2();
    }

    @Override
    public final ItemsMatchListType getItems(@NonNull Project param1) {
        return param1.getStringEncryptExcludeList();
    }

    @Override
    public final void setItems(@NonNull Project param1, @NonNull List<ItemsMatchType> param2) {
        param1.setEmptyForList(param2);
    }
}

