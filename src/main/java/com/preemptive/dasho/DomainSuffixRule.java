package com.preemptive.dasho;

import com.preemptive.dasho.ArgumentAssertions;
import com.preemptive.dasho.PublicSuffixType;
import java.util.Collections;
import java.util.List;

public final class DomainSuffixRule {
    private final PublicSuffixType domainType;
    private final List<String> suffixRules;
    private final List<String> extraRules;

    public DomainSuffixRule(PublicSuffixType param1, List<String> param2, List<String> param3) {
        this.domainType = ArgumentAssertions.checkNotNull(param1, "Domain type");
        this.suffixRules = Collections.unmodifiableList(ArgumentAssertions.checkNotNull(param2, "Domain suffix rules"));
        this.extraRules = Collections.unmodifiableList(param3 != null ? param3 : Collections.emptyList());
    }

    public PublicSuffixType getDomainType() {
        return this.domainType;
    }

    public List<String> getSuffixRules() {
        return this.suffixRules;
    }

    public List<String> getExtraRules() {
        return this.extraRules;
    }
}

