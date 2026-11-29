package com.preemptive.dasho;

import com.preemptive.dasho.ProjectXmlHandler;
import com.preemptive.dasho.XmlDocument;
import org.xml.sax.Attributes;
import org.xml.sax.SAXException;

public final class StrutsMappingHandler
extends ProjectXmlHandler {
    public StrutsMappingHandler(XmlDocument param1) {
        super(param1);
    }

    @Override
    public void startElement(String param1, String param2, String param3, Attributes param4) throws SAXException {
        super.startElement(param1, param2, param3, param4);
    }

    @Override
    public void finish() {
    }
}

