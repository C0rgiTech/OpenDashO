package com.preemptive.dasho.project.rules;

import com.preemptive.dasho.support.collections.CaseInsensitiveComparator;
import com.preemptive.dasho.annotations.NonNull;
import java.io.Serializable;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.TreeMap;

public class GlobPatternNode
implements Serializable,
Comparable<GlobPatternNode> {
    private static final long serialVersionUID = 42L;
    private final String pattern;
    private final GlobPatternNode parent;
    private TreeMap<String, GlobPatternNode> children;

    public GlobPatternNode(@NonNull String param1) {
        this(param1, null);
    }

    public GlobPatternNode(@NonNull String param1, GlobPatternNode param2) {
        this.pattern = param1;
        this.parent = param2;
        this.children = new TreeMap(new CaseInsensitiveComparator());
        if (param2 != null) {
            param2.addChild(this);
        }
    }

    @Override
    public int compareTo(GlobPatternNode param1) {
        return this.pattern.compareToIgnoreCase(param1.pattern);
    }

    public String getPattern() {
        return this.pattern;
    }

    public GlobPatternNode findChild(@NonNull String param1) {
        if (this.children.containsKey(param1)) {
            return this.children.get(param1);
        }
        return null;
    }

    public List<GlobPatternNode> getChildren() {
        return Collections.unmodifiableList(new ArrayList<GlobPatternNode>(this.children.values()));
    }

    private final void addChild(@NonNull GlobPatternNode param1) {
        this.children.put(param1.getPattern(), param1);
    }

    public boolean isWildcard() {
        return !this.children.isEmpty();
    }

    public boolean isMatchAll() {
        return this.parent != null;
    }

    public String renderPath(boolean param1) {
        StringBuilder v2 = new StringBuilder();
        this.appendPath(v2);
        if (this.isWildcard()) {
            v2.append('/').append(param1 ? ".*" : "**");
        }
        return v2.toString();
    }

    private final void appendPath(@NonNull StringBuilder param1) {
        if (this.isMatchAll()) {
            this.parent.appendPath(param1);
            param1.append('/');
        }
        param1.append(this.pattern);
    }
}
