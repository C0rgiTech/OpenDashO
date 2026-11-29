package com.preemptive.dasho.project.xml;

import java.io.StringReader;
import org.xml.sax.EntityResolver;
import org.xml.sax.InputSource;

public class EmptyEntityResolver
implements EntityResolver {
    @Override
    public InputSource resolveEntity(String param1, String param2) {
        return new InputSource(new StringReader(""));
    }
}
