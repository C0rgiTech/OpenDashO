package com.preemptive.dasho.project.rules;

import com.preemptive.dasho.support.logging.MalformedChunkException;
import com.preemptive.dasho.support.logging.ParseException;

public class ExcludedMemberRuleSet
extends MalformedChunkException {
    private static final long serialVersionUID = -23506263930279460L;

    public ExcludedMemberRuleSet(String param1, Object ... param2) {
        super(ParseException.escapeNonPrintable(String.format(param1, param2)));
    }
}
