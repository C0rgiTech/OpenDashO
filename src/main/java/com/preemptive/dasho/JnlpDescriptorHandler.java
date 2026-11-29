package com.preemptive.dasho;

import com.preemptive.dasho.EntryPointType;
import com.preemptive.dasho.MethodParameters;
import com.preemptive.dasho.ProjectXmlHandler;
import com.preemptive.dasho.RuleKind;
import com.preemptive.dasho.XmlDocument;
import java.util.Stack;
import org.xml.sax.Attributes;
import org.xml.sax.SAXException;

public final class JnlpDescriptorHandler
extends ProjectXmlHandler {
    private static final String[] APPLICATION_DESC_ELEMENTS = new String[]{"application-desc"};
    private static final String[] APPLET_DESC_ELEMENTS = new String[]{"applet-desc"};

    public JnlpDescriptorHandler(XmlDocument param1) {
        super(param1);
    }

    @Override
    public void finish() {
    }

    @Override
    public void startElement(String param1, String param2, String param3, Attributes param4) throws SAXException {
        super.startElement(param1, param2, param3, param4);
        if (JnlpDescriptorHandler.isAnyMissing((Stack)this.elementStack, (String[])APPLICATION_DESC_ELEMENTS)) {
            this.modelBuilder.createEntryWithFlags(JnlpDescriptorHandler.getAttribute((Attributes)param4, (String)"main-class"), "public static", "main", MethodParameters.OBJECT, true, false, RuleKind.MAIN_CLASS_RULE);
            return;
        }
        if (JnlpDescriptorHandler.isAnyMissing((Stack)this.elementStack, (String[])APPLET_DESC_ELEMENTS)) {
            this.modelBuilder.parseFromUrl(JnlpDescriptorHandler.getAttribute((Attributes)param4, (String)"main-class"), EntryPointType.APPLET_CLASS, false, RuleKind.MAIN_CLASS_RULE);
            return;
        }
    }
}

