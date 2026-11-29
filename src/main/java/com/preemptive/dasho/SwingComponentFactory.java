package com.preemptive.dasho;

import com.preemptive.dasho.CompositeIcon;
import com.preemptive.dasho.InsetIcon;
import javax.swing.AbstractButton;
import javax.swing.GrayFilter;
import javax.swing.Icon;
import javax.swing.ImageIcon;

public final class SwingComponentFactory {
    public static AbstractButton configureButton(AbstractButton param0) {
        Icon v2;
        param0.setText(null);
        param0.setBorderPainted(false);
        param0.setContentAreaFilled(false);
        Icon v1 = param0.getIcon();
        if (v1 != null) {
            if (param0.getRolloverIcon() == null) {
                param0.setRolloverEnabled(true);
                v2 = new InsetIcon((Icon)SwingComponentFactory.toImageIcon(v1), 2);
                param0.setIcon(v2);
                param0.setRolloverIcon(new CompositeIcon((InsetIcon)v2));
            }
            if (param0.getDisabledIcon() == null) {
                param0.setDisabledIcon(new ImageIcon(GrayFilter.createDisabledImage(SwingComponentFactory.toImageIcon(param0.getIcon()).getImage())));
            }
        }
        if ((v2 = param0.getSelectedIcon()) != null) {
            if (param0.getRolloverSelectedIcon() == null) {
                param0.setRolloverEnabled(true);
                InsetIcon v3 = new InsetIcon((Icon)SwingComponentFactory.toImageIcon(v2), 2);
                param0.setSelectedIcon(v3);
                param0.setRolloverSelectedIcon(new CompositeIcon(v3));
            }
            if (param0.getDisabledSelectedIcon() == null) {
                param0.setDisabledSelectedIcon(new ImageIcon(GrayFilter.createDisabledImage(SwingComponentFactory.toImageIcon(param0.getSelectedIcon()).getImage())));
            }
        }
        return param0;
    }

    public static ImageIcon toImageIcon(Icon param0) {
        if (param0 instanceof ImageIcon) {
            return (ImageIcon)param0;
        }
        if (param0 instanceof InsetIcon) {
            return SwingComponentFactory.toImageIcon(((InsetIcon)param0).getIcon());
        }
        return null;
    }
}

