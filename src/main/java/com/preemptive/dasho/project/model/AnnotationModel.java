package com.preemptive.dasho.project.model;

import com.preemptive.dasho.engine.TaskStatus;
import java.util.Properties;

public interface AnnotationModel
extends Comparable,
TaskStatus {
    @Override
    public String getName();

    public String getValue();

    public Properties getProperties();
}
