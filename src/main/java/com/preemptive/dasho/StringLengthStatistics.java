package com.preemptive.dasho;

import com.preemptive.dasho.HtmlTextUtils;
import com.preemptive.dasho.StringDecrypterConfigurator;
import java.util.Iterator;
import java.util.Map;
import java.util.Properties;
import java.util.Set;
import java.util.TreeMap;

public class StringLengthStatistics {
    private final StringDecrypterConfigurator classRegistry;
    private final int[] lengthCounts = new int[100];
    private final Map<Integer, Integer> overflowLengthCounts = new TreeMap<Integer, Integer>();
    private int multibyteCount;
    private int minimum;
    private int maximum;
    private int count;
    private int medianCount;
    private int median;
    private double sum;
    private double mean;
    private double variance;
    private double stdDeviation;

    public StringLengthStatistics(StringDecrypterConfigurator param1) {
        this.classRegistry = param1;
    }

    public void addName(String param1, String param2) {
        Set<String> v42;
        if (param1 != null && (v42 = this.classRegistry.getExcludedNames().get(param1)) != null && v42.contains(param2)) {
            return;
        }
        ++this.count;
        this.multibyteCount += HtmlTextUtils.hasNonLatinCharacter(param2) ? 1 : 0;
        int v43 = param2.length();
        if (v43 >= this.lengthCounts.length) {
            this.overflowLengthCounts.merge(v43, 1, Integer::sum);
        } else {
            int n = v43;
            this.lengthCounts[n] = this.lengthCounts[n] + 1;
        }
        if (this.minimum == 0 || v43 < this.minimum) {
            this.minimum = v43;
        }
        if (v43 <= this.maximum) return;
        this.maximum = v43;
    }

    public Properties toProperties() {
        if (this.count > 0) {
            int v1 = Integer.min(this.maximum, this.lengthCounts.length - 1);
            int v2 = 1;
            boolean bl = true;
            while (true) {
                Iterator<Map.Entry<Integer, Integer>> v32 = null;
                if (!bl || (bl = false) || !true) {
                    if (v32.hasNext()) {
                        Map.Entry<Integer, Integer> v4 = v32.next();
                        this.accumulate(v2, v4.getKey(), v4.getValue());
                        continue;
                    }
                    if (v2 == 1) {
                        this.mean = this.sum / (double)this.count;
                    } else {
                        this.stdDeviation = this.count > 1 ? Math.sqrt(this.variance / (double)(this.count - 1)) : 0.0;
                    }
                    ++v2;
                }
                if (v2 > 2) break;
                for (int v33 = this.minimum; v33 <= v1; ++v33) {
                    int v4 = this.lengthCounts[v33];
                    if (v4 <= 0) continue;
                    this.accumulate(v2, v33, v4);
                }
                v32 = this.overflowLengthCounts.entrySet().iterator();
            }
        }
        Properties v1 = new Properties();
        v1.put("minimum", (Object)this.minimum);
        v1.put("maximum", (Object)this.maximum);
        v1.put("count", (Object)this.count);
        v1.put("multibyte", (Object)this.multibyteCount);
        v1.put("mean", (Object)this.mean);
        v1.put("median", (Object)this.median);
        v1.put("stddev", (Object)this.stdDeviation);
        return v1;
    }

    private final void accumulate(int param1, int param2, int param3) {
        if (param1 == 1) {
            this.sum += (double)(param2 * param3);
        } else {
            double v4 = (double)param2 - this.mean;
            this.variance += v4 * v4 * (double)param3;
            if (this.medianCount < (this.count + 1) / 2) {
                this.median = param2;
                this.medianCount += param3;
            }
        }
    }
}

