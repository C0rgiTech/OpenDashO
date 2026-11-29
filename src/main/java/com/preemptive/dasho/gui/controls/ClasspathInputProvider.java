package com.preemptive.dasho.gui.controls;

import com.preemptive.dasho.support.io.FileUtils;
import com.preemptive.dasho.project.rules.GlobPatternNode;
import com.preemptive.dasho.project.rules.PathMapConfig;
import com.preemptive.dasho.support.io.TreePathCollector;
import java.io.File;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class ClasspathInputProvider
implements TreePathCollector {
    @Override
    public List<GlobPatternNode> collectResources(PathMapConfig param1) {
        if (param1 == null) {
            return new ArrayList<GlobPatternNode>();
        }
        HashMap<String, GlobPatternNode> v2 = new HashMap<String, GlobPatternNode>();
        for (File v4 : param1.getClassPaths()) {
            this.addClasspathEntries(v2, v4);
        }
        return new ArrayList<GlobPatternNode>(v2.values());
    }

    private final void addClasspathEntries(Map<String, GlobPatternNode> param1, File param2) {
        for (File v6 : FileUtils.nullSafe(param2.listFiles())) {
            String v7 = v6.getName();
            if (v7.startsWith(".")) continue;
            GlobPatternNode v8 = param1.get(v7);
            if (v8 == null) {
                v8 = new GlobPatternNode(v7);
                param1.put(v7, v8);
            }
            if (!v6.isDirectory()) continue;
            this.addReleaseInputs(v6, v8);
        }
    }

    private final void addReleaseInputs(File param1, GlobPatternNode param2) {
        for (File v6 : FileUtils.nullSafe(param1.listFiles())) {
            String v7 = v6.getName();
            if (v7.startsWith(".")) continue;
            GlobPatternNode v8 = param2.findChild(v7);
            if (v8 == null) {
                v8 = new GlobPatternNode(v7, param2);
            }
            if (!v6.isDirectory()) continue;
            this.addReleaseInputs(v6, v8);
        }
    }
}
