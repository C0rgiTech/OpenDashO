package com.preemptive.dasho;

import com.preemptive.dasho.GlobPatternNode;
import com.preemptive.dasho.PathMapConfig;
import java.util.List;

public interface TreePathCollector {
    public List<GlobPatternNode> collectResources(PathMapConfig var1);
}

