package com.preemptive.dasho.gui.actions;

import com.preemptive.dasho.gui.controls.ModelTransferHandler;
import com.preemptive.dasho.engine.ObfuscationStep;
import com.preemptive.dasho.project.model.Project;
import com.preemptive.dasho.gui.controls.ProjectTree2;
import com.preemptive.dasho.gui.controls.RuleSpecification;
import com.preemptive.dasho.project.model.SupertypeClassesRow;
import java.util.List;

public class ProjectTaskAction
extends ModelTransferHandler<SupertypeClassesRow> {
    private final ObfuscationStep projectModel;

    public ProjectTaskAction(ObfuscationStep param1, boolean param2) {
        super(new ProjectTree2.DisplayOptions().setMoveItems(true).setCopyItems(true).setDeleteItems(param2).setIncludeItems(true).setIncludeItems(true).setShowResources(true));
        this.projectModel = param1;
    }

    public ProjectTaskAction(ObfuscationStep param1) {
        this.projectModel = param1;
    }

    public SupertypeClassesRow runTask(Project param1, List<SupertypeClassesRow> param2, RuleSpecification param3) {
        SupertypeClassesRow v4 = param1.createSupertypeClass(this.projectModel, param3.getAnnotation(), param3.getMessage(), param3.getMessage(), param3.getExpression(), param3.isEnabled(), param3.isMarked());
        param2.add(v4);
        return v4;
    }

    @Override
    public SupertypeClassesRow importData(Project param1, List<SupertypeClassesRow> param2, RuleSpecification param3) {
        return param2 == null || param2.isEmpty() ? null : param2.get(0);
    }

}
