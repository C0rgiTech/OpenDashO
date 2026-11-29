package com.preemptive.dasho.support.logging;

import java.io.IOException;

public interface ReportDocumentWriter {
    public void startDocument() throws IOException;

    public void closeDocument() throws IOException;

    public void writeClassMapping(String var1, String var2) throws IOException;

    public void endElement() throws IOException;

    public void writeElementWithValue(String var1, String var2, String var3) throws IOException;

    public void writeElementWithAttributes(String var1, String var2, String var3) throws IOException;
}
