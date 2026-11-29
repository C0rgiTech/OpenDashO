package com.preemptive.dasho;

import com.preemptive.dasho.ClassInfo;
import com.preemptive.dasho.ProjectConfig;
import com.preemptive.exception.DashOException;
import java.io.IOException;
import java.util.Set;

public interface ProjectClassCollector {
    public Set<ClassInfo> collectClasses(ProjectConfig var1) throws DashOException, IOException;

    public void clearCache();
}

