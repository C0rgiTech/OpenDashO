package com.preemptive.dasho.project.model;

import com.preemptive.dasho.support.text.HtmlTextUtils;
import com.preemptive.dasho.annotations.NonNull;
import com.preemptive.dasho.project.rules.PathPatternMatcher;
import com.preemptive.dasho.dox.model.ItemsMatchListType;
import com.preemptive.dasho.dox.model.ItemsMatchType;
import java.io.File;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

public class JarEntryFilter {
    private List<PathPatternMatcher> includedEntries = new ArrayList<PathPatternMatcher>();
    private List<PathPatternMatcher> excludedEntries = new ArrayList<PathPatternMatcher>();
    private boolean caseSensitive;

    public JarEntryFilter(ItemsMatchListType param1, ItemsMatchListType param2, boolean param3) {
        if (param1 != null && param1.getItems() != null) {
            for (Object v5o : param1.getItems()) {
         ItemsMatchType v5 = (ItemsMatchType)v5o;
                this.includedEntries.add(new PathPatternMatcher(v5.isRegex(), v5.getName(), param3));
            }
        }
        if (param2 != null && param2.getItems() != null) {
            for (Object v5o : param2.getItems()) {
         ItemsMatchType v5 = (ItemsMatchType)v5o;
                this.excludedEntries.add(new PathPatternMatcher(v5.isRegex(), v5.getName(), param3));
            }
        }
        this.caseSensitive = param3;
    }

    public boolean matchesEntry(@NonNull String param1, @NonNull String param2) {
        param1 = param2 + param1;
        return this.isExcluded(param1) && !this.isIncluded(param1);
    }

    public boolean isCaseSensitive() {
        return this.caseSensitive;
    }

    public String expandEntryName(String param1, @NonNull File param2) {
        if (!this.caseSensitive) {
            return "";
        }
        return HtmlTextUtils.nullToEmpty(param1) + param2.getName() + "/";
    }

    private final boolean isExcluded(String param1) {
        return this.acceptEntry(param1, this.includedEntries, true);
    }

    private final boolean isIncluded(String param1) {
        return this.acceptEntry(param1, this.excludedEntries, false);
    }

    private final boolean acceptEntry(String param1, List<PathPatternMatcher> param2, boolean param3) {
        PathPatternMatcher v5;
        if (param2.size() == 0) {
            return param3;
        }
        Iterator<PathPatternMatcher> v4 = param2.iterator();
        do {
            if (v4.hasNext()) continue;
            return false;
        } while (!(v5 = v4.next()).matches(param1));
        return true;
    }
}
