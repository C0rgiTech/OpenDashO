package com.preemptive.dasho.bytecode.attributes;

import com.preemptive.dasho.support.logging.DashoLogger;
import com.preemptive.dasho.support.text.StringUtils;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.logging.Level;

public abstract class AttributeSelection {
    private final List<String> allValues;
    public final Set<String> selectedValues;

   public AttributeSelection(List<String> param1, String param2) {
      this.allValues = param1;
      this.selectedValues = new HashSet<>();
      if (param2 != null) {
         param2 = param2.trim();
         if (!param2.isEmpty() && !"none".equalsIgnoreCase(param2)) {
            if ("all".equalsIgnoreCase(param2)) {
               this.selectAll();
            } else {
               HashMap<String, String> v3 = new HashMap<String, String>();

               for (String v5 : param1) {
                  v3.put(v5.toLowerCase(Locale.ROOT), v5);
               }

               for (String v7 : param2.split("\\s+")) {
                  v7 = v7.trim();
                  if (!v7.isEmpty()) {
                     String v8 = v7.toLowerCase(Locale.ROOT);
                     if (v3.containsKey(v8)) {
                        this.selectedValues.add((String)v3.get(v8));
                     } else {
                        DashoLogger.getInstance()
                           .log(Level.WARNING, String.format("Unknown attribute '%s' configured in '<%s>'.", v7, this.getAttributeName()));
                     }
                  }
               }
            }
         }
      }
   }

    public abstract String getAttributeName();

    public String toString() {
        return StringUtils.joinIterable(this.selectedValues, " ");
    }

    public final void selectAll() {
        this.selectedValues.addAll(this.allValues);
    }

    public final void clearSelection() {
        this.selectedValues.clear();
    }

    public final boolean isAllSelected() {
        return this.selectedValues.size() == this.allValues.size();
    }

    public final boolean isNoneSelected() {
        if (this.selectedValues.size() != 0) return false;
        return true;
    }

    public final boolean contains(String param1) {
        return this.selectedValues.contains(param1);
    }

    public final void add(String param1) {
        this.selectedValues.add(param1);
    }

    public final void remove(String param1) {
        this.selectedValues.remove(param1);
    }

    public final Set<String> getSelectedValues() {
        return Collections.unmodifiableSet(this.selectedValues);
    }
}
