package com.preemptive.dasho;

import com.preemptive.dasho.FileUtils;
import com.preemptive.dasho.GlobPatternNode;
import com.preemptive.dasho.PathMapConfig;
import com.preemptive.dasho.TreePathCollector;
import java.io.File;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class RawAssetCollector
implements TreePathCollector {
    @Override
    public List<GlobPatternNode> collectResources(PathMapConfig param1) {
        if (param1 == null) {
            return new ArrayList<GlobPatternNode>();
        }
        HashMap<String, GlobPatternNode> v2 = new HashMap<String, GlobPatternNode>();
        for (File v4 : param1.getDependencyPaths()) {
            this.scanDirectory(v2, new File(v4, "raw"));
        }
        return new ArrayList<GlobPatternNode>(v2.values());
    }

    private final void scanDirectory(Map<String, GlobPatternNode> param1, File param2) {
        for (File v6 : FileUtils.nullSafe(param2.listFiles())) {
            GlobPatternNode v8;
            String v7;
            if (v6.isDirectory() || (v7 = v6.getName()).startsWith(".") || (v8 = param1.get(v7)) != null) continue;
            v8 = new GlobPatternNode(v7);
            param1.put(v7, v8);
        }
    }
}

