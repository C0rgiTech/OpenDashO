package com.preemptive.dasho.support.http;

import java.util.Set;

public interface ServletMappingRegistry {
    public Set<String> getMappedPaths();

    public void addServletMapping(ServletSecurityInfo var1);
}
