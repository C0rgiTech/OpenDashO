package com.preemptive.dasho;

import com.preemptive.dasho.EntryPointType;
import com.preemptive.dasho.ProjectXmlHandler;
import com.preemptive.dasho.RuleKind;
import com.preemptive.dasho.XmlDocument;
import java.util.Stack;
import org.xml.sax.Attributes;
import org.xml.sax.SAXException;

public class ClassMappingHandler
extends ProjectXmlHandler {
    private static final String[] MAPPING_PATH = new String[]{"mapping", "class"};

    public ClassMappingHandler(XmlDocument param1) {
        super(param1);
    }

    @Override
    public void startElement(String param1, String param2, String param3, Attributes param4) throws SAXException {
        super.startElement(param1, param2, param3, param4);
        if (ProjectXmlHandler.isAnyMissing((Stack)this.elementStack, (String[])MAPPING_PATH)) {
            this.modelBuilder.parseFromUrl(ProjectXmlHandler.getAttribute((Attributes)param4, (String)"name"), EntryPointType.PUBLIC_MEMBER_CLASS, true, RuleKind.NAME_RULE);
            return;
        }
    }

    @Override
    public void finish() {
    }
}

