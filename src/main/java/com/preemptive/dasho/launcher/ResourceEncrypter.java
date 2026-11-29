/*
 * Reconstructed from DashO 12.9.0 (build 12583).
 *
 * Upstream keeps this launcher in the unnamed package; it lives here so that the
 * whole source tree is package-qualified and can be referenced like any other
 * class. The licence identity strings ("DashOPro", "DashOProEval", ...) are
 * produced by ProductInfo.getMainClassName(...) and are unrelated to this move.
 */
package com.preemptive.dasho.launcher;

import com.preemptive.dasho.app.licensing.DashOLegacyProductInfo;
import com.preemptive.dasho.app.licensing.ProductInfo;
import com.preemptive.dasho.engine.resources.ResourceEncryptor;

public class ResourceEncrypter {
    private static final ProductInfo PRODUCT_INFO = new DashOLegacyProductInfo();

    public static void main(String[] param0) {
        ResourceEncryptor.runTask(PRODUCT_INFO, param0);
    }
}

