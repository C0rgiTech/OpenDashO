/*
 * Reconstructed from DashO 12.9.0 (build 12583).
 *
 * Upstream keeps this launcher in the unnamed package; it lives here so that the
 * whole source tree is package-qualified and can be referenced like any other
 * class. The licence identity strings ("DashOPro", "DashOProEval", ...) are
 * produced by ProductInfo.getMainClassName(...) and are unrelated to this move.
 */
package com.preemptive.dasho.launcher;

import com.preemptive.dasho.app.licensing.DefaultProductInfo;
import com.preemptive.dasho.app.analytics.ExceptionReporter;
import com.preemptive.dasho.gui.panels.MainWindow;
import com.preemptive.dasho.app.licensing.ProductInfo;

public class DashOProGui {
    private static final ProductInfo productInfo = new DefaultProductInfo();

    public static void main(String[] param0) {
        ExceptionReporter.installHandler();
        int v1 = MainWindow.launch(productInfo, param0);
        if (v1 >= 0) {
            System.exit(v1);
        }
    }
}

