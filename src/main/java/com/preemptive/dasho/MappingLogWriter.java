package com.preemptive.dasho;

import com.preemptive.dasho.ReportDocumentWriter;
import java.io.PrintWriter;
import java.io.Writer;

public class MappingLogWriter
implements ReportDocumentWriter,
AutoCloseable {
    private PrintWriter writer;
    private boolean recordOpen;

    public MappingLogWriter(Writer param1) {
        this.writer = new PrintWriter(param1);
    }

    @Override
    public void startDocument() {
        if (this.writer == null) {
            throw new RuntimeException("closed");
        }
    }

    @Override
    public void closeDocument() {
        if (this.writer != null) {
            this.writer.close();
            this.writer = null;
        }
    }

    @Override
    public void writeClassMapping(String param1, String param2) {
        if (this.recordOpen) {
            throw new RuntimeException("Format error");
        }
        if (param1 == null) throw new IllegalArgumentException("originalName cannot be null/blank");
        if (param1.length() == 0) {
            throw new IllegalArgumentException("originalName cannot be null/blank");
        }
        this.writer.print('|');
        this.writer.print(param1);
        this.writer.print('|');
        if (param2 != null && param2.length() > 0) {
            this.writer.print(param2);
        }
        this.writer.print('|');
        this.writer.println();
        this.recordOpen = true;
    }

    @Override
    public void endElement() {
        if (this.recordOpen) {
            this.writer.println();
            this.recordOpen = false;
        }
    }

    @Override
    public void writeElementWithValue(String param1, String param2, String param3) {
        if (!this.recordOpen) {
            throw new RuntimeException("Format error");
        }
        if (param1 == null) throw new IllegalArgumentException("originalName cannot be null/blank");
        if (param1.length() == 0) {
            throw new IllegalArgumentException("originalName cannot be null/blank");
        }
        if (param2 == null) throw new IllegalArgumentException("originalSignature cannot be null/blank");
        if (param2.length() == 0) {
            throw new IllegalArgumentException("originalSignature cannot be null/blank");
        }
        this.writer.print('=');
        this.writer.print(param1);
        this.writer.print('=');
        this.writer.print(param2);
        this.writer.print('=');
        if (param3 != null && param3.length() > 0) {
            this.writer.print(param3);
        }
        this.writer.println('=');
    }

    @Override
    public void writeElementWithAttributes(String param1, String param2, String param3) {
        if (!this.recordOpen) {
            throw new RuntimeException("Format error");
        }
        if (param1 == null) throw new IllegalArgumentException("originalName cannot be null/blank");
        if (param1.length() == 0) {
            throw new IllegalArgumentException("originalName cannot be null/blank");
        }
        if (param2 == null) throw new IllegalArgumentException("originalSignature cannot be null/blank");
        if (param2.length() == 0) {
            throw new IllegalArgumentException("originalSignature cannot be null/blank");
        }
        this.writer.print('+');
        this.writer.print(param1);
        this.writer.print('+');
        this.writer.print(param2);
        this.writer.print('+');
        if (param3 != null && param3.length() > 0) {
            this.writer.print(param3);
        }
        this.writer.println('+');
    }

    @Override
    public void close() {
        if (this.writer != null) {
            this.writer.close();
        }
    }
}

