package com.preemptive.dasho.gui.actions;

import com.preemptive.dasho.gui.panels.AbstractRuleTreeView;
import com.preemptive.dasho.project.rules.PathMapConfig;
import com.preemptive.dasho.gui.controls.ProjectTree;
import com.preemptive.dasho.gui.controls.ProjectTree2;
import com.preemptive.dasho.bytecode.analysis.SupertypeResolver;

public abstract class AbstractEditorAction
extends AbstractRuleTreeView<PathMapConfig, ProjectTree2> {
    public AbstractEditorAction(ProjectTree<PathMapConfig> param1, ProjectTree2 param2) {
        super(param1, param2);
    }

    @Override
    public SupertypeResolver getCachedName() {
        return null;
    }
}
