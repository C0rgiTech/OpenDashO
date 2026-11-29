package com.preemptive.dasho.project.rules;

import com.preemptive.dasho.support.logging.InvalidSupertypeExpressionException;
import com.preemptive.dasho.engine.rename.NameLookupResult;
import com.preemptive.dasho.gui.controls.ResourceBundleHelper;
import com.preemptive.dasho.support.io.StringInputValidator;
import java.util.regex.PatternSyntaxException;

public class SupertypeRuleValidator
implements StringInputValidator<String> {
    private static final ClassNameSetParser RULE_CHECKER = new ClassNameSetParser();
    private static final String SUPERTYPE_MESSAGE = ResourceBundleHelper.getString("RuleEditor.Error.SupertypeMessage");

    @Override
    public NameLookupResult validate(String param1, boolean param2) {
        try {
            RULE_CHECKER.parse(param1, param2);
            return NameLookupResult.FOUND;
        }
        catch (InvalidSupertypeExpressionException invalidSupertypeExpressionException) {
            return NameLookupResult.missing(SUPERTYPE_MESSAGE);
        }
        catch (PatternSyntaxException v3) {
            return NameLookupResult.missing(String.format("Invalid regular expression: %s", v3.getPattern()));
        }
    }
}
