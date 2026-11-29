package com.preemptive.dasho;

import com.preemptive.dasho.ProductInfo;

public class DefaultProductInfo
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
        return false;
    }

    @Override
    public String getEdition() {
        String string;
        StringBuilder stringBuilder = new StringBuilder().append("Pro");
        if (this.isEvaluationLicense()) {
            string = "Eval";
            return stringBuilder.append(string).toString();
        }
        string = "";
        return stringBuilder.append(string).toString();
    }

    @Override
    public String getApplicationId(boolean param1) {
        if (!param1) return "DAF0FB86-45F5-4E77-A7F7-F8DD160043E4";
        return "9A11FB86-45F5-4E77-A7F7-F8DD160043E4";
    }

    @Override
    public String getMainClassName(boolean param1) {
        String string;
        StringBuilder stringBuilder = new StringBuilder().append("DashOPro");
        if (param1) {
            string = "EvalGui";
            return stringBuilder.append(string).toString();
        }
        string = "Gui";
        return stringBuilder.append(string).toString();
    }
}

