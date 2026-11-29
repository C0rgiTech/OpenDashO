package com.preemptive.dasho;

import com.preemptive.dasho.ContextHandler;
import com.preemptive.dasho.MultiPartInputStreamParser;
import com.preemptive.dasho.MultiPartInputStreamParser2;
import com.preemptive.dasho.Request;
import java.io.Closeable;
import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.Collection;
import java.util.EnumSet;
import java.util.Iterator;
import javax.servlet.MultipartConfigElement;
import javax.servlet.http.Part;

public interface MultiPartFormData
extends Closeable {
    public Collection<Part> getParts() throws IOException;

    public Part getPart(String var1) throws IOException;

    public ContextHandler.Context getContext();

    public static class BufferedMultiPartFormData
    implements MultiPartFormData {
        private final MultiPartInputStreamParser2 parser;
        private final ContextHandler.Context context;
        private final Request request;

        public BufferedMultiPartFormData(InputStream param1, String param2, MultipartConfigElement param3, File param4, Request param5) throws IOException {
            this.parser = new MultiPartInputStreamParser2(param1, param2, param3, param4);
            this.context = param5.getRemoteAddress();
            this.request = param5;
        }

        @Override
        public Collection<Part> getParts() throws IOException {
            Collection<Part> v1 = this.parser.getParts();
            this.recordViolations();
            return v1;
        }

        @Override
        public Part getPart(String param1) throws IOException {
            Part v2 = this.parser.getPart(param1);
            this.recordViolations();
            return v2;
        }

        @Override
        public void close() {
            this.parser.deleteParts();
        }

        @Override
        public ContextHandler.Context getContext() {
            return this.context;
        }

        private final void recordViolations() {
            ArrayList<String> v1 = (ArrayList<String>)this.request.getAttribute("org.eclipse.jetty.http.compliance.violations");
            if (v1 != null) {
                return;
            }
            EnumSet<MultiPartInputStreamParser2.NonCompliance> v2 = this.parser.getNonComplianceWarnings();
            v1 = new ArrayList<String>();
            Iterator v3 = v2.iterator();
            while (true) {
                if (!v3.hasNext()) {
                    this.request.setAttribute("org.eclipse.jetty.http.compliance.violations", v1);
                    return;
                }
                MultiPartInputStreamParser2.NonCompliance v4 = (MultiPartInputStreamParser2.NonCompliance)((Object)v3.next());
                v1.add(v4.name() + ": " + v4.getUrl());
            }
        }
    }

    public static class StreamingMultiPartFormData
    implements MultiPartFormData {
        private final MultiPartInputStreamParser parser;
        private final ContextHandler.Context context;
        private final Request request;

        public StreamingMultiPartFormData(InputStream param1, String param2, MultipartConfigElement param3, File param4, Request param5) throws IOException {
            this.parser = new MultiPartInputStreamParser(param1, param2, param3, param4);
            this.context = param5.getRemoteAddress();
            this.request = param5;
        }

        @Override
        public Collection<Part> getParts() throws IOException {
            Collection<Part> v1 = this.parser.getParts();
            this.recordViolations();
            return v1;
        }

        @Override
        public Part getPart(String param1) throws IOException {
            Part v2 = this.parser.getPart(param1);
            this.recordViolations();
            return v2;
        }

        @Override
        public void close() {
            this.parser.close();
        }

        @Override
        public ContextHandler.Context getContext() {
            return this.context;
        }

        private final void recordViolations() {
            ArrayList<String> v1 = (ArrayList<String>)this.request.getAttribute("org.eclipse.jetty.http.compliance.violations");
            if (v1 != null) {
                return;
            }
            EnumSet<MultiPartInputStreamParser.MultiPartState> v2 = this.parser.getStates();
            v1 = new ArrayList<String>();
            for (MultiPartInputStreamParser.MultiPartState v4 : v2) {
                v1.add(v4.name() + ": " + v4.getStateName());
            }
            this.request.setAttribute("org.eclipse.jetty.http.compliance.violations", v1);
        }
    }
}

