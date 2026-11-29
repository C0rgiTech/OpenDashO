package com.preemptive.dasho.support.collections;

import com.preemptive.dasho.app.ApplicationScopeListener;
import com.preemptive.dasho.support.io.ArchiveEntryType;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.Map;
import java.util.Set;

public class ListenerRegistry {
    private static Map<ArchiveEntryType, Set<ApplicationScopeListener>> listeners = new HashMap<ArchiveEntryType, Set<ApplicationScopeListener>>();

    public static synchronized void notifyListeners(ArchiveEntryType param0) {
        Set<ApplicationScopeListener> v1 = listeners.get((Object)param0);
        if (v1 == null) {
            return;
        }
        Iterator<ApplicationScopeListener> v2 = v1.iterator();
        while (v2.hasNext()) {
            ApplicationScopeListener v3 = v2.next();
            v3.scopeChanged(param0);
        }
        return;
    }

    public static synchronized void register(ApplicationScopeListener param0, ArchiveEntryType param1) {
        Set<ApplicationScopeListener> v2 = listeners.get((Object)param1);
        if (v2 == null) {
            v2 = new HashSet<ApplicationScopeListener>();
            listeners.put(param1, v2);
        }
        v2.add(param0);
    }

    public static synchronized void clearAll() {
        ArchiveEntryType[] v0 = ArchiveEntryType.values();
        int v1 = v0.length;
        int v2 = 0;
        boolean bl = true;
        while (true) {
            if (!bl || (bl = false) || !true) {
                ++v2;
            }
            if (v2 >= v1) {
                return;
            }
            ArchiveEntryType v3 = v0[v2];
            if (!v3.isCompressed()) continue;
            listeners.remove((Object)v3);
        }
    }
}
