package com.preemptive.dasho;

import com.preemptive.dasho.AnnotationModel;
import java.util.List;

public interface ProjectItemProvider {
    public List<? extends AnnotationModel> getAnnotations();
}

