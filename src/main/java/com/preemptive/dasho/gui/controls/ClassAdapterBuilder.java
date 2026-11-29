package com.preemptive.dasho.gui.controls;

import com.preemptive.dasho.project.model.ExcludeClass;
import com.preemptive.dasho.project.model.Project;
import java.util.List;

public class ClassAdapterBuilder
extends ModelTransferHandler<ExcludeClass> {
    public ClassAdapterBuilder() {
        super(new ProjectTree2.DisplayOptions().setMoveItems(true).setIncludeItems(true));
    }

    @Override
    public ExcludeClass importData(Project param1, List<ExcludeClass> param2, RuleSpecification param3) {
        return this.buildClassAdapter(param1, param2, param3);
    }

    public ExcludeClass buildClassAdapter(Project param1, List<ExcludeClass> param2, RuleSpecification param3) {
        ExcludeClass v4 = param1.createGlobalExclude(param3.getAnnotation(), param3.getMessage(), param3.getMessage(), param3.isEnabled(), param3.isApplicable());
        param2.add(v4);
        return v4;
    }
}
