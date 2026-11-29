package com.preemptive.dasho;

import com.preemptive.dasho.AttributeContainer3;
import com.preemptive.dasho.ElementHolder;
import com.preemptive.dasho.InvalidSupertypeExpressionException;
import com.preemptive.dasho.PatternSpec;
import com.preemptive.dasho.ProjectStep;
import com.preemptive.exception.DashOError;
import java.util.Collection;
import java.util.Collections;
import java.util.HashSet;
import java.util.Iterator;
import java.util.Set;
import java.util.function.BooleanSupplier;
import java.util.regex.PatternSyntaxException;

public abstract class SupertypeExpressionFilter
implements ProjectStep {
    private final String expressionText;
    private final BooleanSupplier filterSupplier;

    public SupertypeExpressionFilter(String param1, BooleanSupplier param2) {
        this.expressionText = param1;
        this.filterSupplier = param2;
    }

    @Override
    public boolean isEnabled() {
        return this.filterSupplier.getAsBoolean();
    }

    public String getExpressionText() {
        return this.expressionText;
    }

    @Override
    public void execute() {
        if (!this.isEnabled()) {
            return;
        }
        this.validateExpression();
        this.loadProviders();
    }

    @Override
    public Set<PatternSpec> collectSupertypeExpressions() {
        if (!this.filterSupplier.getAsBoolean()) {
            return Collections.emptySet();
        }
        HashSet<PatternSpec> v1 = new HashSet<PatternSpec>();
        Iterator<Collection<? extends ElementHolder>> v2 = this.getProviderCollection().iterator();
        block0: while (v2.hasNext()) {
            Collection<? extends ElementHolder> v3 = v2.next();
            Iterator<? extends ElementHolder> v4 = v3.iterator();
            while (true) {
                if (!v4.hasNext()) continue block0;
                ElementHolder v5 = v4.next();
                AttributeContainer3 v6 = v5.getRuleKind();
                if (v6 == null) continue;
                v1.addAll(v6.getAttributeNames());
            }
        }
        return v1;
    }

    public abstract void loadProviders();

    public abstract Collection<Collection<? extends ElementHolder>> getProviderCollection();

    public void validateExpression() {
        for (Collection<? extends ElementHolder> v2 : this.getProviderCollection()) {
            for (ElementHolder v4 : v2) {
                AttributeContainer3 v5 = v4.getRuleKind();
                if (v5 == null) continue;
                try {
                    v5.getAttributeNames();
                }
                catch (PatternSyntaxException v6) {
                    throw new DashOError("Invalid Regular Expression used in " + this.getExpressionText() + ": '" + v5.getSupertype() + "'", v6);
                }
                catch (InvalidSupertypeExpressionException v6) {
                    throw new DashOError("Invalid Supertype Expression used in " + this.getExpressionText() + ": '" + v6.getExpression() + "'", v6);
                }
            }
        }
    }
}
