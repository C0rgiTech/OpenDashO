package com.preemptive.dasho.support.io;

import com.preemptive.dasho.project.rules.GlobPatternNode;
import com.preemptive.dasho.project.rules.PathMapConfig;
import java.util.List;

public interface TreePathCollector {
    public List<GlobPatternNode> collectResources(PathMapConfig var1);
}
