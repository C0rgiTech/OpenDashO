package com.preemptive.dasho.bytecode.model;

import com.preemptive.dasho.engine.rename.NameLookupResult;
import com.preemptive.dasho.support.collections.PredicateRegistry;
import com.preemptive.dasho.gui.controls.ResourceBundleHelper;
import com.preemptive.dasho.support.io.StringInputValidator;
import java.util.ArrayList;

public class ModifierValidator
implements StringInputValidator<String> {
    private static final String INVALID_MODIFIER_MESSAGE = ResourceBundleHelper.getString("RuleEditor.Error.InvalidModifier");

    public NameLookupResult validateModifiers(String param1, boolean param2) {
        String[] v3 = param1.split("\\s");
        ArrayList<String> v4 = new ArrayList<String>();
        for (int v5 = 0; v5 < v3.length; ++v5) {
            String v6 = v3[v5];
            boolean v7 = PredicateRegistry.isKnown(v6);
            if (v7) continue;
            v4.add(INVALID_MODIFIER_MESSAGE + " " + v6);
        }
        if (v4.size() > 0) {
            return NameLookupResult.missing(String.join((CharSequence)", ", v4));
        }
        return NameLookupResult.FOUND;
    }

   public NameLookupResult validate(String param1, boolean param2) {
      return this.validateModifiers(param1, param2);
   }
}
