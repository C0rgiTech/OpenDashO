package com.preemptive.dasho;

import com.preemptive.dasho.ClassArchiveProcessor;
import com.preemptive.dasho.DashOClassPool;
import com.preemptive.dasho.LogPrintStream;
import com.preemptive.dasho.ProjectConfig;
import com.preemptive.exception.DashOException;
import com.preemptive.exception.handler.MethodTooLargeExceptionOptionHandler;
import com.preemptive.exception.message.builder.MethodTooLargeExceptionMessageBuilder;
import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import org.objectweb.asm.MethodTooLargeException;

public class AnalysisReportPrinter {
    private final DashOClassPool analysisResult;
    private final LogPrintStream logStream;

    public AnalysisReportPrinter(DashOClassPool param1, LogPrintStream param2) {
        this.analysisResult = param1;
        this.logStream = param2;
    }

    public void printReport(List<File> param1, ProjectConfig param2) throws IOException, DashOException {
        this.analysisResult.reset();
        ClassArchiveProcessor v3 = new ClassArchiveProcessor(this.analysisResult, this.logStream, param2.isKeepResourceNamesEnabled());
        MethodTooLargeExceptionMessageBuilder v4 = new MethodTooLargeExceptionMessageBuilder(this.analysisResult);
        ArrayList<String> v5 = new ArrayList<String>();
        Iterator<File> v6 = param1.iterator();
        while (true) {
            Object v7;
            if (!v6.hasNext()) {
                if (v5.size() > 0) {
                    MethodTooLargeExceptionOptionHandler v9 = new MethodTooLargeExceptionOptionHandler(this.logStream);
                    v7 = v4.buildFramesMessage(v5);
                    v9.logMessage((String)v7, param2.isMethodAccessRewritten());
                }
                return;
            }
            v7 = v6.next();
            try {
                v3.process((File)v7);
                continue;
            }
            catch (MethodTooLargeException v8) {
                v5.add(v4.buildMessage(v8));
                continue;
            }
        }
    }
}

