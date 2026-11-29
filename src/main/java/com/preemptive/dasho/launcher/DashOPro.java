/*
 * Reconstructed from DashO 12.9.0 (build 12583).
 *
 * Upstream keeps this launcher in the unnamed package; it lives here so that the
 * whole source tree is package-qualified and can be referenced like any other
 * class. The licence identity strings ("DashOPro", "DashOProEval", ...) are
 * produced by ProductInfo.getMainClassName(...) and are unrelated to this move.
 */
package com.preemptive.dasho.launcher;

import com.preemptive.dasho.app.licensing.DashOProductInfo2;
import com.preemptive.dasho.engine.DashoCommandRuntime;
import com.preemptive.dasho.app.analytics.ExceptionReporter;
import com.preemptive.dasho.app.licensing.ProductInfo;

public class DashOPro {
    private static final ProductInfo productInfo = new DashOProductInfo2();

    public static void main(String[] param0) {
        ExceptionReporter.installHandler();
        System.exit(new DashoCommandRuntime(productInfo).handleArguments(param0));
    }
}

