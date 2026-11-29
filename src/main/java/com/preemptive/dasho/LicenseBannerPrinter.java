package com.preemptive.dasho;

import com.preemptive.dasho.License;
import com.preemptive.dasho.StringUtils;
import java.io.OutputStreamWriter;
import java.io.PrintStream;
import java.io.PrintWriter;
import javax.annotation.Nullable;

public final class LicenseBannerPrinter {
    private final License license;

    public LicenseBannerPrinter(@Nullable License param1) {
        this.license = param1 != null ? param1 : new License();
    }

    public boolean isEvaluation() {
        return this.license.isEvaluation();
    }

    public void printBanner(PrintStream param1, String param2, int param3) {
        param1.flush();
        this.printBanner(new PrintWriter(new OutputStreamWriter(param1)), param2, param3);
    }

    public void printBanner(PrintWriter param1, String param2, int param3) {
        if (param2 != null) {
            param1.print(param2);
            if (this.license.isEvaluation()) {
                param1.print(" (EVALUATION)");
            }
            param1.println();
        }
        param1.println(String.format("Copyright 1998-%d PreEmptive Solutions, LLC. All Rights Reserved", param3));
        param1.println("Use of this software constitutes acceptance of the accompanying license agreement.");
        StringBuilder v4 = new StringBuilder(this.license.getLicenseKey());
        if (!this.license.getDirty()) {
            v4.append(" (from ");
            if (this.license.getModified()) {
                v4.append("environment)");
            } else {
                v4.append("file)");
            }
        }
        param1.println("Licensed to: " + this.license.getKeyId());
        param1.println(this.license.getLicenseDescription() + ": " + v4);
        String v5 = StringUtils.reverse(this.license.getLicensee());
        if (v5 != null) {
            param1.println(v5);
        }
        param1.println(this.license.getUsageStatement(false));
        param1.println();
        param1.flush();
    }
}

