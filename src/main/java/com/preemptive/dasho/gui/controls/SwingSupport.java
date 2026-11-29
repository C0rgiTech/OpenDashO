package com.preemptive.dasho.gui.controls;

import com.preemptive.dasho.gui.panels.OkCancelDialog;
import com.preemptive.dasho.project.model.Project;
import com.preemptive.dasho.project.model.ProjectConfig;
import java.awt.Component;
import java.awt.Container;
import java.awt.Dimension;
import java.awt.MouseInfo;
import java.awt.Point;
import java.awt.Toolkit;
import javax.swing.JDialog;
import javax.swing.JFrame;

public class SwingSupport {
    public static JDialog findDialogAncestor(Component param0) {
        if (param0 == null) {
            return null;
        }
        Container v1 = param0.getParent();
        if (v1 instanceof JDialog) {
            return (JDialog)v1;
        }
        return SwingSupport.findDialogAncestor(v1);
    }

    public static JFrame findFrameAncestor(Component param0) {
        if (param0 == null) {
            return null;
        }
        Container v1 = param0.getParent();
        if (v1 instanceof JFrame) {
            return (JFrame)v1;
        }
        return SwingSupport.findFrameAncestor(v1);
    }

    public static OkCancelDialog findOkCancelDialogAncestor(Component param0) {
        Container v1 = param0.getParent();
        if (v1 == null) {
            return null;
        }
        if (v1 instanceof OkCancelDialog) {
            return (OkCancelDialog)v1;
        }
        return SwingSupport.findOkCancelDialogAncestor(v1);
    }

    public static boolean isAnalysisRequired(Project param0) {
        if (param0 == null) {
            return false;
        }
        ProjectConfig v1 = new ProjectConfig(param0);
        return v1.isProjectLoaded();
    }

    public static boolean isObfuscationRequired(Project param0) {
        if (param0 == null) {
            return false;
        }
        ProjectConfig v1 = new ProjectConfig(param0);
        return v1.isProjectModified();
    }

    public static boolean isMouseOver(Component param0) {
        Point v1 = MouseInfo.getPointerInfo().getLocation();
        Point v2 = param0.getLocationOnScreen();
        Dimension v3 = param0.getSize();
        return v1.x >= v2.x && v1.x <= v2.x + v3.width && v1.y >= v2.y && v1.y <= v2.y + v3.height;
    }

    public static Dimension clampHeight(Dimension param0, ScreenFraction param1) {
        Dimension v2 = Toolkit.getDefaultToolkit().getScreenSize();
        return new Dimension(param0.width, Math.min(param0.height, (int)((double)v2.height * param1.getFraction())));
    }

    public static enum ScreenFraction {
        THREE_QUARTERS(0.75),
        MOST(0.85),
        FULL(1.0);

        private double fraction;

        private ScreenFraction(double param3) {
            this.fraction = param3;
        }

        public final double getFraction() {
            return this.fraction;
        }
    }
}
