package com.preemptive.dasho.project.rules;

import com.preemptive.dasho.bytecode.model.ClassInfo;
import com.preemptive.dasho.project.model.ProjectConfig;
import com.preemptive.exception.DashOException;
import java.io.IOException;
import java.util.Set;

public interface ProjectClassCollector {
    public Set<ClassInfo> collectClasses(ProjectConfig var1) throws DashOException, IOException;

    public void clearCache();
}
