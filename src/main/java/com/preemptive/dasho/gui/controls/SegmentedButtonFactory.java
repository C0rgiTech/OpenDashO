package com.preemptive.dasho.gui.controls;

import javax.swing.JButton;

public final class SegmentedButtonFactory {
    public static JButton createSegmentedButton(JButton param0, int param1) {
        return SegmentedButtonFactory.applyPosition(param0, "segmented", param1);
    }

    public static JButton applyPosition(JButton param0, String param1, int param2) {
        SegmentedButtonFactory.applyStyle(param0, param1);
        String v3 = "only";
        switch (param2) {
            case 1: {
                v3 = "first";
                break;
            }
            case 3: {
                v3 = "last";
                break;
            }
            case 2: {
                v3 = "middle";
                break;
            }
        }
        param0.putClientProperty("JButton.segmentPosition", v3);
        return param0;
    }

    public static JButton applyStyle(JButton param0, String param1) {
        param0.putClientProperty("JButton.buttonType", param1);
        return param0;
    }
}
