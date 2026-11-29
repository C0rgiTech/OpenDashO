package com.preemptive.dasho;

import com.preemptive.dasho.TaskStatus;
import java.util.Properties;

public interface AnnotationModel
extends Comparable,
TaskStatus {
    @Override
    public String getName();

    public String getValue();

    public Properties getProperties();
}

