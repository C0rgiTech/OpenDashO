package com.preemptive.dasho.gui.controls;

import java.awt.Component;
import java.awt.Frame;
import java.awt.GraphicsEnvironment;

public class ActiveWindowResolver {
    public static Component resolveComponent(Object param0) {
        if (!GraphicsEnvironment.isHeadless()) {
            if (param0 instanceof Component) {
                return (Component)param0;
            }
            Frame[] v1 = Frame.getFrames();
            int v2 = 0;
            while (true) {
                if (v2 < v1.length) {
                    if (v1[v2].getFocusOwner() != null) {
                        return v1[v2];
                    }
                } else {
                    if (v1.length <= 0) break;
                    return v1[0];
                }
                ++v2;
            }
        }
        return null;
    }
}
