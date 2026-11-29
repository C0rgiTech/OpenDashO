package com.preemptive.dasho;

import com.preemptive.dasho.Project;
import com.preemptive.dasho.PropertyResolver;
import com.preemptive.dasho.PropertyTextProvider;

public class ProjectEnvironmentProperty
implements PropertyTextProvider {
    private final String propertyName;
    private final PropertyResolver propertyContext;
    private final Project project;

    public ProjectEnvironmentProperty(String param1, PropertyResolver param2, Project param3) {
        this.propertyName = param1;
        this.propertyContext = param2;
        this.project = param3;
    }

    @Override
    public String getText() {
        if (this.project.isUseJDKHome() && this.project.isSetJDKHomeProperties()) {
            return this.project.getSpringBootVersion();
        }
        return this.propertyContext.resolveProperty(this.propertyName, PropertyResolver.JDK_HOME_KEYS);
    }
}

