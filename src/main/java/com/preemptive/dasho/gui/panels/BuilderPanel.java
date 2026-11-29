package com.preemptive.dasho.gui.panels;

import com.preemptive.dasho.gui.controls.ComponentLayoutBuilder;
import com.preemptive.dasho.bytecode.instructions.PlotBuilder;
import com.preemptive.dasho.gui.controls.WrapLayout;
import java.awt.LayoutManager;
import javax.swing.JPanel;

public class BuilderPanel
extends JPanel
implements PlotBuilder {
    public final WrapLayout layoutManager = new WrapLayout(this);

    public BuilderPanel(boolean param1) {
        super(null, param1);
        super.setLayout(this.layoutManager);
    }

    public BuilderPanel() {
        this(true);
    }

    public ComponentLayoutBuilder getPrimaryComponent() {
        return this.layoutManager.getHorizontalAlignment();
    }

    public ComponentLayoutBuilder getSecondaryComponent() {
        return this.layoutManager.getVerticalAlignment();
    }

    public int toPixelSize(double param1) {
        return this.layoutManager.toPixelY(param1);
    }

    public PlotBuilder configureStretch(boolean param1, boolean param2) {
        this.layoutManager.withAlignment(param1, param2);
        return this;
    }

    public PlotBuilder setGap(int param1) {
        this.layoutManager.withGap(param1);
        return this;
    }

    public PlotBuilder setHorizontalLayout(boolean param1) {
        this.layoutManager.withWrap(param1);
        return this;
    }

    public PlotBuilder setVerticalLayout(boolean param1) {
        this.layoutManager.withFill(param1);
        return this;
    }

    public void refreshLayout() {
        this.layoutManager.recalculate();
    }

    @Override
    public void setLayout(LayoutManager param1) {
    }
}
