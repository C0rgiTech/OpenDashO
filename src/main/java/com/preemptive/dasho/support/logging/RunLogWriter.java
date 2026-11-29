package com.preemptive.dasho.support.logging;

import com.preemptive.dasho.engine.DashoCommandRuntime;
import com.preemptive.dasho.support.text.DurationFormatter;
import com.preemptive.dasho.app.licensing.LicenseBannerPrinter;
import com.preemptive.dasho.app.licensing.ProductInfo;
import java.io.PrintWriter;
import java.util.Date;

public abstract class RunLogWriter {
    public static final String PRODUCT_BANNER;
    public static final String LINE_SEPARATOR;
    public PrintWriter writer;
    private final LicenseBannerPrinter productInfo;

    public final void close() {
        if (this.writer == null) return;
        try {
            this.writer.close();
            this.writer = null;
            return;
        }
        catch (Throwable v1) {
            this.writer = null;
            throw v1;
        }
    }

    public final void print(String param1) {
        this.writer.print(param1);
    }

    public final void println(String param1) {
        this.writer.println(param1);
    }

    public final void printlnInt(int param1) {
        this.writer.println(param1);
    }

    public final void printChar(char param1) {
        this.writer.print(param1);
    }

    public final void printlnChar(char param1) {
        this.writer.println(param1);
    }

    public final void printlnEmpty() {
        this.writer.println();
    }

    public RunLogWriter(LicenseBannerPrinter param1) {
        assert (param1 != null);
        this.productInfo = param1;
    }

    public final void writeRunHeader(String param1) {
        if (this.writer != null) {
            ProductInfo v2 = DashoCommandRuntime.getProductInfo();
            this.print(v2.getDisplayName());
            this.print(" v");
            this.print(v2.getVersionWithBuild());
            this.printChar(' ');
            this.print(param1);
            this.println(v2.isEvaluationLicense() ? " (EVALUATION)" : "");
            this.println(LINE_SEPARATOR);
            this.productInfo.printBanner(this.writer, null, v2.getReleaseYear());
            this.print("Run at: ");
            this.println(new Date().toString());
            this.printlnEmpty();
        }
    }

    public final void writeProcessingTime(long param1) {
        if (this.writer != null) {
            this.printlnEmpty();
            this.print("Processing Time: ");
            this.println(DurationFormatter.formatSeconds(param1));
        }
    }

    public final void writeError(String param1) {
        if (this.writer != null) {
            this.print("ERROR: ");
            this.println(param1);
        }
    }

    public void printIndentedPair(int param1, int param2) {
        this.printKeyValue(Integer.toString(param1), param2);
    }

    public void printKeyValue(String param1, int param2) {
        int v3 = param1.length();
        while (v3++ < param2) {
            this.printChar(' ');
        }
        this.print(param1);
    }

    public void printlnKeyValue(String param1, int param2) {
        this.print(param1);
        int v3 = param1.length();
        while (v3++ < param2) {
            this.printChar(' ');
        }
    }

    static {
        int v1;
        StringBuilder v0 = new StringBuilder();
        v0.setLength(79);
        for (v1 = 0; v1 < v0.length(); ++v1) {
            v0.setCharAt(v1, '-');
        }
        PRODUCT_BANNER = v0.toString();
        v1 = 0;
        while (true) {
            if (v1 >= v0.length()) {
                LINE_SEPARATOR = v0.toString();
                break;
            }
            v0.setCharAt(v1, '=');
            ++v1;
        }
    }
}
