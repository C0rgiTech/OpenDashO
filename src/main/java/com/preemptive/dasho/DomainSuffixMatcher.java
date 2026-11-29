package com.preemptive.dasho;

import com.preemptive.dasho.ArgumentAssertions;
import com.preemptive.dasho.AsciiLowerCasing;
import com.preemptive.dasho.DomainSuffixRule;
import com.preemptive.dasho.PublicSuffixType;
import java.net.IDN;
import java.util.Collection;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

public final class DomainSuffixMatcher {
    private final Map<String, PublicSuffixType> domainTypes;
    private final Map<String, PublicSuffixType> domainSuffixRules;

    public DomainSuffixMatcher(PublicSuffixType param1, Collection<String> param2, Collection<String> param3) {
        ArgumentAssertions.checkNotNull(param1, "Domain type");
        ArgumentAssertions.checkNotNull(param2, "Domain suffix rules");
        this.domainTypes = new ConcurrentHashMap<String, PublicSuffixType>(param2.size());
        for (String v5 : param2) {
            this.domainTypes.put(v5, param1);
        }
        this.domainSuffixRules = new ConcurrentHashMap<String, PublicSuffixType>();
        if (param3 != null) {
            for (String v5 : param3) {
                this.domainSuffixRules.put(v5, param1);
            }
        }
    }

    public DomainSuffixMatcher(Collection<DomainSuffixRule> param1) {
        ArgumentAssertions.checkNotNull(param1, "Domain suffix lists");
        this.domainTypes = new ConcurrentHashMap<String, PublicSuffixType>();
        this.domainSuffixRules = new ConcurrentHashMap<String, PublicSuffixType>();
        Iterator<DomainSuffixRule> v2 = param1.iterator();
        while (v2.hasNext()) {
            DomainSuffixRule v3 = v2.next();
            PublicSuffixType v4 = v3.getDomainType();
            List<String> v6 = v3.getExtraRules();
            if (v6 != null) {
                for (String v8 : v6) {
                    this.domainSuffixRules.put(v8, v4);
                }
            }
            List<String> v5 = v3.getSuffixRules();
            Iterator<String> v6i = v5.iterator();
            while (v6i.hasNext()) {
                String v7 = v6i.next();
                this.domainTypes.put(v7, v4);
            }
        }
    }

    private static PublicSuffixType lookupSuffix(Map<String, PublicSuffixType> param0, String param1) {
        if (param0 == null) {
            return null;
        }
        return param0.get(param1);
    }

    private static boolean isSameType(PublicSuffixType param0, PublicSuffixType param1) {
        if (param0 == null) return false;
        if (param1 == null) return true;
        if (!param0.equals((Object)param1)) return false;
        return true;
    }

    public String resolveDomain(String param1, PublicSuffixType param2) {
        String v3;
        if (param1 == null) {
            return null;
        }
        if (param1.startsWith(".")) {
            return null;
        }
        String v4 = v3 = AsciiLowerCasing.toLowerCase(param1);
        String v5 = null;
        while (true) {
            PublicSuffixType v11;
            if (v4 == null) {
                if (param2 == null) return v5;
                if (param2 != PublicSuffixType.UNKNOWN) return null;
                return v5;
            }
            String v6 = IDN.toUnicode(v4);
            PublicSuffixType v7 = DomainSuffixMatcher.lookupSuffix(this.domainSuffixRules, v6);
            if (DomainSuffixMatcher.isSameType(v7, param2)) {
                return v4;
            }
            PublicSuffixType v8 = DomainSuffixMatcher.lookupSuffix(this.domainTypes, v6);
            if (DomainSuffixMatcher.isSameType(v8, param2)) {
                if (v8 != PublicSuffixType.PRIVATE) return v5;
                return v4;
            }
            int v9 = v4.indexOf(46);
            String v10 = v9 != -1 ? v4.substring(v9 + 1) : null;
            if (v10 != null && DomainSuffixMatcher.isSameType(v11 = DomainSuffixMatcher.lookupSuffix(this.domainTypes, "*." + IDN.toUnicode(v10)), param2)) {
                if (v11 != PublicSuffixType.PRIVATE) return v5;
                return v4;
            }
            v5 = v4;
            v4 = v10;
        }
    }

    public boolean isKnownSuffix(String param1) {
        return this.matchesDomainSuffix(param1, null);
    }

    public boolean matchesDomainSuffix(String param1, PublicSuffixType param2) {
        if (param1 == null) {
            return false;
        }
        String v3 = this.resolveDomain(param1.startsWith(".") ? param1.substring(1) : param1, param2);
        if (v3 != null) return false;
        return true;
    }
}

