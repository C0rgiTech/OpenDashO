package com.preemptive.dasho.android;

import com.preemptive.dasho.bytecode.attributes.MethodParameters;
import com.preemptive.dasho.project.xml.ProjectXmlHandler;
import com.preemptive.dasho.project.rules.RuleKind;
import com.preemptive.dasho.support.text.StringUtils;
import com.preemptive.dasho.project.xml.XmlDocument;
import org.xml.sax.Attributes;
import org.xml.sax.SAXException;

public final class AndroidUiRuleParser
extends ProjectXmlHandler {
    private static final MethodParameters annotation = MethodParameters.parseReturnType("android.view.View");

    public AndroidUiRuleParser(XmlDocument param1) {
        super(param1);
    }

    @Override
    public void startElement(String param1, String param2, String param3, Attributes param4) throws SAXException {
        String v5;
        super.startElement(param1, param2, param3, param4);
        if (this.modelBuilder.hasElement(param2)) {
            this.parseViewClass(param2);
        } else if (param2.equals("view")) {
            v5 = AndroidUiRuleParser.getAttribute((Attributes)param4, (String)"class");
            if (!StringUtils.isNumeric(v5) && this.modelBuilder.hasElement(v5)) {
                this.parseViewClass(v5);
            }
        } else if (param2.equalsIgnoreCase("fragment")) {
            v5 = AndroidUiRuleParser.getAttribute((Attributes)param4, (String)"name");
            if (!StringUtils.isNumeric(v5) && this.modelBuilder.hasElement(v5)) {
                this.parseTargetClass(v5);
            }
        } else if (param2.equalsIgnoreCase("intent") && !StringUtils.isNumeric(v5 = AndroidUiRuleParser.getAttribute((Attributes)param4, (String)"targetClass")) && this.modelBuilder.hasElement(v5)) {
            this.parseFragmentName(v5);
        }
        v5 = AndroidUiRuleParser.getAttribute((Attributes)param4, (String)"onClick");
        if (!StringUtils.isNumeric(v5)) {
            this.parseIntentName(v5);
        }
    }

    private final void parseViewClass(String param1) {
        this.modelBuilder.createEntryWithFlags(param1, "public", "<init>", MethodParameters.PRIMITIVE, false, false, RuleKind.CONSTRUCTOR_RULE);
    }

    private final void parseFragmentName(String param1) {
        this.modelBuilder.setDoctype(param1);
    }

    private final void parseTargetClass(String param1) {
        this.modelBuilder.createEntryWithFlags(param1, "public", "<init>", MethodParameters.PRIMITIVE, false, false, RuleKind.CONSTRUCTOR_RULE);
    }

    private final void parseIntentName(String param1) {
        this.modelBuilder.createEntryWithFlags("**", "public", param1, annotation, false, false, RuleKind.CONSTRUCTOR_RULE);
    }

    @Override
    public void finish() {
    }
}
