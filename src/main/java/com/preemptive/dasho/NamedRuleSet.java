package com.preemptive.dasho;

import com.preemptive.dasho.ArgumentAssertions;
import com.preemptive.dasho.HashCodeHelper;
import com.preemptive.dasho.NameValuePair2;
import com.preemptive.dasho.NamedItemRegistry;

public class NamedRuleSet
implements NamedItemRegistry,
Cloneable {
    private final String name;
    private final String description;
    private final NameValuePair2[] rules;

    public NamedRuleSet(String param1, String param2, NameValuePair2[] param3) {
        this.name = ArgumentAssertions.checkNotNull(param1, "Name");
        this.description = param2;
        if (param3 != null) {
            this.rules = param3;
            return;
        }
        this.rules = new NameValuePair2[0];
    }

    @Override
    public String getName() {
        return this.name;
    }

    @Override
    public String getDescription() {
        return this.description;
    }

    @Override
    public NameValuePair2[] getItems() {
        return (NameValuePair2[])this.rules.clone();
    }

    @Override
    public NameValuePair2 findRule(String param1) {
        NameValuePair2 v6;
        block3: {
            int v5;
            int v4;
            NameValuePair2[] v3;
            NameValuePair2 v2;
            block2: {
                ArgumentAssertions.checkNotNull(param1, "Name");
                v2 = null;
                v3 = this.rules;
                v4 = v3.length;
                v5 = 0;
                if (!true) break block2;
                if (v5 >= v4) return v2;
                if ((v6 = v3[v5]).getName().equalsIgnoreCase(param1)) break block3;
            }
            do {
                ++v5;
                if (v5 >= v4) return v2;
            } while (!(v6 = v3[v5]).getName().equalsIgnoreCase(param1));
        }
        return v6;
    }

    public boolean equals(Object param1) {
        if (this == param1) {
            return true;
        }
        if (!(param1 instanceof NamedItemRegistry)) return false;
        NamedRuleSet v2 = (NamedRuleSet)param1;
        if (!this.name.equals(v2.name)) return false;
        if (!HashCodeHelper.equals(this.description, v2.description)) return false;
        if (!HashCodeHelper.arrayEquals(this.rules, v2.rules)) return false;
        return true;
    }

    public int hashCode() {
        int v1 = HashCodeHelper.hashObject(17, this.name);
        v1 = HashCodeHelper.hashObject(v1, this.description);
        for (NameValuePair2 v5 : this.rules) {
            v1 = HashCodeHelper.hashObject(v1, v5);
        }
        return v1;
    }

    public String toString() {
        StringBuilder v1 = new StringBuilder();
        v1.append(this.name);
        if (this.description != null) {
            v1.append("=");
            v1.append(this.description);
        }
        NameValuePair2[] v2 = this.rules;
        int v3 = v2.length;
        int v4 = 0;
        while (v4 < v3) {
            NameValuePair2 v5 = v2[v4];
            v1.append("; ");
            v1.append(v5);
            ++v4;
        }
        return v1.toString();
    }

    public Object clone() throws CloneNotSupportedException {
        return super.clone();
    }
}

