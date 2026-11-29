package com.preemptive.dasho.gui.controls;

import com.preemptive.dasho.gui.panels.AbstractRuleTreeView;
import com.preemptive.dasho.project.model.ClassModel;
import com.preemptive.dasho.engine.LibraryScanner;
import com.preemptive.dasho.bytecode.analysis.SupertypeResolver;

public abstract class NameResolvingAdapter<TClassAdapteeType extends ClassModel<?>>
extends AbstractRuleTreeView<LibraryScanner, ModelTransferHandler<TClassAdapteeType>> {
    private SupertypeResolver cachedName = null;

    public NameResolvingAdapter(ProjectTree<LibraryScanner> param1, ModelTransferHandler<TClassAdapteeType> param2) {
        super(param1, param2);
    }

    public void projectChanged(LibraryScanner param1) {
        super.setModel(param1);
        if (param1 != null) {
            this.cachedName = param1.getLibrary();
        }
    }

    @Override
    public SupertypeResolver getCachedName() {
        return this.cachedName;
    }
}
