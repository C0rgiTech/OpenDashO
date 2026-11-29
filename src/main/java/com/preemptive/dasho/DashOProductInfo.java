package com.preemptive.dasho;

import com.preemptive.dasho.ProductInfo;

public class DashOProductInfo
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
        if (!param1) return "DAF00FF0-BCFB-416E-A749-54CD2B17BD10";
        return "87FD0FF0-BCFB-416E-A749-54CD2B17BD10";
    }

    @Override
    public String getMainClassName(boolean param1) {
        return "PreMark" + (param1 ? "Eval" : "");
    }
}

