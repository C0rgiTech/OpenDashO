package com.preemptive.dasho;

import com.preemptive.dasho.ServletSecurityInfo;
import java.util.Set;

public interface ServletMappingRegistry {
    public Set<String> getMappedPaths();

    public void addServletMapping(ServletSecurityInfo var1);
}

