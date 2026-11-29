package com.preemptive.dasho.engine.optimize;

import com.preemptive.dasho.bytecode.model.ClassInfo;
import com.preemptive.dasho.support.logging.DashoLogger;
import com.preemptive.dasho.project.model.ExcludeClass;
import com.preemptive.dasho.project.model.ProjectConfig;
import java.io.IOException;
import java.util.Iterator;
import java.util.List;
import java.util.Set;
import java.util.logging.Level;
import java.util.stream.Collectors;

public class AutoExcludeListUpdater {
    private final ProjectConfig configuration;
    private OversizedMethodScanner exclusionResolver;

    public AutoExcludeListUpdater(ProjectConfig param1, OversizedMethodScanner param2) {
        this.configuration = param1;
        this.exclusionResolver = param2;
    }

    public void update(Set<ClassInfo> param1) {
        if (!this.configuration.isMethodAccessRewritten()) return;
        List<String> v2 = this.exclusionResolver.findClassNames(param1);
        if (v2.isEmpty()) return;
        List<ExcludeClass> v3 = v2.stream().map(this::toReference).collect(Collectors.toList());
        boolean v4 = this.configuration.applyEntryList(v3);
        try {
            if (!v4) return;
            this.configuration.clearCache();
            this.logAdded(v2);
            return;
        }
        catch (IOException v5) {
            throw new RuntimeException(v5);
        }
    }

    private final void logAdded(List<String> param1) {
        DashoLogger v2 = DashoLogger.getInstance();
        Iterator<String> v3 = param1.iterator();
        while (v3.hasNext()) {
            String v4 = v3.next();
            v2.log(Level.INFO, "Class: " + v4 + " was added to Global Exclude List automatically.");
        }
        return;
    }

    private final ExcludeClass toReference(String param1) {
        return this.configuration.createEntry("", param1, null, false, false);
    }
}
