package com.preemptive.dasho.engine.flow;

import com.preemptive.dasho.support.collections.AbstractTriple;
import com.preemptive.dasho.bytecode.model.AsmType;
import com.preemptive.dasho.bytecode.instructions.OperandStack;
import com.preemptive.dasho.support.collections.Triple;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Set;

public class NameUsageCollector {
    private final List<String> names = new ArrayList<String>();
    private final List<AbstractTriple<Integer, Integer, AsmType>> firstSites = new ArrayList<AbstractTriple<Integer, Integer, AsmType>>();
    private final List<AbstractTriple<Integer, Integer, AsmType>> sites = new ArrayList<AbstractTriple<Integer, Integer, AsmType>>();
    private final Set<Integer> lineNumbers = new HashSet<Integer>();
    private final Map<String, Integer> occurrences = new HashMap<String, Integer>();
    private final ControlFlowSplittingTransform.SplittingMode options;
    private boolean enabled;

    public NameUsageCollector(ControlFlowSplittingTransform.SplittingMode param1) {
        this.options = param1;
    }

    public void addFirstSite(int param1, int param2, AsmType param3) {
        this.firstSites.add(new Triple<Integer, Integer, AsmType>(param1, param2, param3));
    }

    public boolean hasFirstSites() {
        if (this.firstSites.isEmpty()) return false;
        return true;
    }

    public boolean isEnabled() {
        return this.enabled;
    }

    public void setEnabled(boolean param1) {
        this.enabled = param1;
    }

    public void addSite(int param1, int param2, AsmType param3) {
        this.sites.add(new Triple<Integer, Integer, AsmType>(param1, param2, param3));
    }

    public boolean hasSites() {
        if (this.sites.isEmpty()) return false;
        return true;
    }

    public void addLineNumber(int param1) {
        this.lineNumbers.add(param1);
    }

    public void addMethodName(OperandStack param1) {
        String v2 = param1.describe().intern();
        this.countName(v2);
        this.names.add(v2);
    }

    private final void countName(String param1) {
        Integer v2;
        if (!this.options.legacyMode) {
            if (param1.contains("*")) return;
            if (param1.contains("?")) {
                return;
            }
        }
        this.occurrences.put(param1, (v2 = this.occurrences.get(param1)) == null ? 1 : v2 + 1);
    }

    public String getName(int param1) {
        return this.names.get(param1);
    }

   public List<Integer> getSitesAt(int param1) {
      ArrayList<Integer> v2 = new ArrayList<Integer>();
      if (this.options != ControlFlowSplittingTransform.SplittingMode.SIMPLE && this.options != ControlFlowSplittingTransform.SplittingMode.SIMPLE_BLOCKS) {
         var var7 = this.names.size() - 1;
         int var9 = 1;

         while (var9 < var7) {
            var var11 = this.names.get(var9);
            if (!var11.contains("*") && !var11.contains("?")) {
               v2.add(var9);
               if (this.options.splitSwitches) {
                  var9 += param1;
               } else {
                  var9++;
               }
            } else {
               var9++;
            }
         }
      } else {
         var v3 = this.getSummary();
         if (v3 == null) {
            return v2;
         }

         int v4 = this.names.size() - 1;
         var v5 = 1;

         while (v5 < v4) {
            var v6 = this.names.get(v5);
            if (v6.equals(v3)) {
               v2.add(v5);
            }

            if (this.options.splitSwitches) {
               v5 += param1;
            } else {
               v5++;
            }
         }
      }

      if (this.options.splitBranches && !this.firstSites.isEmpty()) {
         ArrayList<Integer> var8 = new ArrayList<Integer>();
         int var10 = 0;

         for (AbstractTriple<Integer, Integer, AsmType> var14 : this.firstSites) {
            var10 = Math.max(var10, var14.getMiddle());
         }

         for (Integer var15 : v2) {
            if (var15 < var10) {
               var8.add(var15);
            }
         }

         v2.removeAll(var8);
      }

      return v2;
   }

    private final String getSummary() {
        int v1 = 0;
        String v2 = null;
        for (Map.Entry<String, Integer> v4 : this.occurrences.entrySet()) {
            int v5 = v4.getValue();
            if (v5 > v1) {
                v2 = v4.getKey();
                v1 = v5;
            }
            if (!this.options.splitBlocks) continue;
            if (v4.getKey().equals("")) {
                return "";
            }
        }
        return v2;
    }

    public int getNameCount() {
        return this.names.size();
    }
}
