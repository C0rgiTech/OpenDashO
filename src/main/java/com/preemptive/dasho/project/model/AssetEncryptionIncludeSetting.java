package com.preemptive.dasho.project.model;

import com.preemptive.dasho.gui.panels.AbstractMatchListPanel;
import com.preemptive.dasho.gui.controls.ClasspathInputProvider;
import com.preemptive.dasho.annotations.NonNull;
import com.preemptive.dasho.dox.model.ItemsMatchListType;
import com.preemptive.dasho.dox.model.ItemsMatchType;
import java.util.List;

public class AssetEncryptionIncludeSetting
extends AbstractMatchListPanel {
    public AssetEncryptionIncludeSetting() {
        super("AssetEncryptionIncl", "assetEncryptionInclude", new ClasspathInputProvider());
    }

    @Override
    public final boolean isEnabled(@NonNull Project param1) {
        return param1.isOptionForDefault() && param1.isOptionForDefault7();
    }

    @Override
    public final ItemsMatchListType getItems(@NonNull Project param1) {
        return param1.getRenamingIncludeList();
    }

    @Override
    public final void setItems(@NonNull Project param1, @NonNull List<ItemsMatchType> param2) {
        param1.setEmptyItemsIncludelistForList(param2);
    }
}
