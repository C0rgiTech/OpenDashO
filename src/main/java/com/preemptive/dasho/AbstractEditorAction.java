package com.preemptive.dasho;

import com.preemptive.dasho.AbstractRuleTreeView;
import com.preemptive.dasho.PathMapConfig;
import com.preemptive.dasho.ProjectTree;
import com.preemptive.dasho.ProjectTree2;
import com.preemptive.dasho.SupertypeResolver;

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

