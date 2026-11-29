/*
 * Reconstructed from DashO 12.9.0 (build 12583).
 *
 * Upstream keeps this launcher in the unnamed package; it lives here so that the
 * whole source tree is package-qualified and can be referenced like any other
 * class. The licence identity strings ("DashOPro", "DashOProEval", ...) are
 * produced by ProductInfo.getMainClassName(...) and are unrelated to this move.
 */
package com.preemptive.dasho.launcher;

import com.preemptive.dasho.app.licensing.DashOProductInfo;
import com.preemptive.dasho.app.analytics.ExceptionReporter;
import com.preemptive.dasho.engine.watermark.PreMarkTool;
import com.preemptive.dasho.app.licensing.ProductInfo;
import com.preemptive.exception.DashOException;

public class Watermarker {
    private static final ProductInfo productInfo = new DashOProductInfo();

    public static void main(String[] param0) throws DashOException {
        ExceptionReporter.installHandler();
        System.exit(new PreMarkTool(productInfo).handleArguments(param0));
    }
}

