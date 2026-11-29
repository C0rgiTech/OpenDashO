package com.preemptive.dasho;

import com.preemptive.dasho.MethodParameters;
import com.preemptive.dasho.ProjectXmlHandler;
import com.preemptive.dasho.RuleKind;
import com.preemptive.dasho.XmlDocument;
import java.util.Stack;
import org.xml.sax.Attributes;
import org.xml.sax.SAXException;

public final class HibernateMappingHandler
extends ProjectXmlHandler {
    private static final String[] ROOT_ELEMENTS = new String[]{"hibernate-mapping"};
    private static final String[] CLASS_ELEMENTS = new String[]{"hibernate-mapping", "class"};
    private String packagePrefix = "";

    public HibernateMappingHandler(XmlDocument param1) {
        super(param1);
    }

    @Override
    public void startElement(String param1, String param2, String param3, Attributes param4) throws SAXException {
        super.startElement(param1, param2, param3, param4);
        if (HibernateMappingHandler.isAnyMissing((Stack)this.elementStack, (String[])ROOT_ELEMENTS)) {
            String v5 = HibernateMappingHandler.getAttribute((Attributes)param4, (String)"package");
            this.packagePrefix = v5 == null ? "" : v5 + ".";
            return;
        }
        if (HibernateMappingHandler.isAnyMissing((Stack)this.elementStack, (String[])CLASS_ELEMENTS)) {
            String v5 = HibernateMappingHandler.getAttribute((Attributes)param4, (String)"name");
            if (v5 != null) {
                if (v5.indexOf(46) < 0) {
                    v5 = this.packagePrefix + v5;
                }
                this.addMethodRule(v5, "public", "<init>", MethodParameters.EMPTY, false, false, RuleKind.ACCESSOR_RULE);
                this.addMethodRule(v5, "public", "get?*", MethodParameters.EMPTY, false, false, RuleKind.ACCESSOR_RULE);
                this.addMethodRule(v5, "public", "is?*", MethodParameters.EMPTY, false, false, RuleKind.ACCESSOR_RULE);
                this.addMethodRule(v5, "public", "set?*", MethodParameters.VOID, false, false, RuleKind.ACCESSOR_RULE);
            }
            return;
        }
    }

    @Override
    public void finish() {
    }
}

