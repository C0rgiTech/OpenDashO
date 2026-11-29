package com.preemptive.dasho;

import com.preemptive.dasho.ProductInfo;

public class DashOProductInfo2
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
        if (!param1) return "DAF0BF8D-F17B-4481-A633-046C9894CCFD";
        return "DC5DBF8D-F17B-4481-A633-046C9894CCFD";
    }

    @Override
    public String getMainClassName(boolean param1) {
        return "DashOPro" + (param1 ? "Eval" : "");
    }
}

