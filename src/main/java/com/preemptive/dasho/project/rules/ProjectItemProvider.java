package com.preemptive.dasho.project.rules;

import com.preemptive.dasho.project.model.AnnotationModel;
import java.util.List;

public interface ProjectItemProvider {
    public List<? extends AnnotationModel> getAnnotations();
}
