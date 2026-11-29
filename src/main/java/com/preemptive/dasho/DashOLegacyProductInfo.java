package com.preemptive.dasho;

import com.preemptive.dasho.ProductInfo;

public class DashOLegacyProductInfo
extends ProductInfo {
    @Override
    public String getDisplayName() {
        return "PreEmptive Protection\u2122 DashO\u2122";
    }

    @Override
    public final String getProductName() {
        return "PreEmptive Protection DashO";
    }

    @Override
    public final String getShortName() {
        return "DashO";
    }

    @Override
    public boolean isConsoleMode() {
        return true;
    }

    @Override
    public String getEdition() {
        return null;
    }

    @Override
    public String getApplicationId(boolean param1) {
        return "DA1EBC7E-2570-4B9A-BD9E-294FAD546FBB";
    }

    @Override
    public String getMainClassName(boolean param1) {
        return "DashOResourceEncrypter";
    }
}

