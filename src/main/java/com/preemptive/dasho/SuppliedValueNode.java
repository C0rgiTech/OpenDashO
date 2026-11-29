package com.preemptive.dasho;

import com.preemptive.dasho.ElementHolder;
import com.preemptive.dasho.ObfuscationEntry;
import com.preemptive.dasho.SupertypeExpressionFilter;
import java.util.Collection;
import java.util.Collections;
import java.util.function.BooleanSupplier;
import java.util.function.Supplier;
import com.preemptive.exception.DashOError;
import java.util.regex.Pattern;
import java.util.regex.Pattern;
import java.util.regex.PatternSyntaxException;

public class SuppliedValueNode
extends SupertypeExpressionFilter {
    private Supplier<Collection<ObfuscationEntry>> supplier;

    public SuppliedValueNode(String param1, BooleanSupplier param2, Supplier<Collection<ObfuscationEntry>> param3) {
        super(param1, param2);
        this.supplier = param3;
    }

    /*
     * Exception decompiling
     */
    @Override
   public void loadProviders() {
      for (ObfuscationEntry v3 : this.supplier.get()) {
         if (v3.isRegex()) {
            var v4 = v3.getName();

            try {
               Pattern.compile(v4);
            } catch (PatternSyntaxException var6) {
               throw new DashOError("Invalid Regular Expression used in " + this.getExpressionText() + ": '" + v4 + "'", var6);
            }
         }
      }
   }

    @Override
    public Collection<Collection<? extends ElementHolder>> getProviderCollection() {
        return Collections.singleton(this.supplier.get());
    }
}

