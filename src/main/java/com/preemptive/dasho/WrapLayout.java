package com.preemptive.dasho;

import com.preemptive.dasho.ComponentLayoutBuilder;
import com.preemptive.dasho.PlotBuilder;
import java.awt.Component;
import java.awt.Container;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Insets;
import java.awt.LayoutManager;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

public final class WrapLayout
implements LayoutManager,
PlotBuilder {
    private final Container target;
    private final List<ComponentLayoutBuilder> components = new ArrayList<ComponentLayoutBuilder>();
    private int gap;
    private int rowGap;
    private int alignment;
    private int verticalAlignment = -1;
    private boolean wrapEnabled = true;
    private boolean horizontal = true;
    private boolean topAligned = true;
    private boolean leftAligned = false;
    private boolean fillRows = true;
    private boolean dirty = true;

    public WrapLayout(Container param1) {
        if (param1 == null) {
            throw new IllegalArgumentException();
        }
        this.target = param1;
    }

    public ComponentLayoutBuilder getHorizontalAlignment() {
        ComponentLayoutBuilder v1 = new ComponentLayoutBuilder(this.target, this);
        this.components.add(v1);
        return v1;
    }

    public ComponentLayoutBuilder getVerticalAlignment() {
        if (this.components.isEmpty()) {
            return null;
        }
        List<ComponentLayoutBuilder> list = this.components;
        ComponentLayoutBuilder componentLayoutBuilder = list.get(list.size() - 1);
        return componentLayoutBuilder;
    }

    public PlotBuilder withAlignment(boolean param1, boolean param2) {
        this.wrapEnabled = param1;
        this.horizontal = param2;
        return this;
    }

    public PlotBuilder withGap(int param1) {
        if (param1 < 0) {
            throw new IllegalArgumentException();
        }
        this.alignment = param1;
        return this;
    }

    public PlotBuilder withWrap(boolean param1) {
        this.fillRows = param1;
        return this;
    }

    public PlotBuilder withFill(boolean param1) {
        this.dirty = param1;
        return this;
    }

    @Override
    public void addLayoutComponent(String param1, Component param2) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void removeLayoutComponent(Component param1) {
    }

    public int toPixelX(double param1) {
        if (param1 < 0.0) {
            throw new IllegalArgumentException();
        }
        return (int)Math.max((double)WrapLayout.getFontMetricsFor(this.target).getHeight() * param1, 1.0);
    }

    public int toPixelY(double param1) {
        if (param1 < 0.0) {
            throw new IllegalArgumentException();
        }
        return (int)Math.max((double)WrapLayout.getFontMetricsFor(this.target).charWidth('M') * param1, 1.0);
    }

    public final int getLayoutWidth() {
        if (this.alignment == 0) {
            this.alignment = WrapLayout.getFontMetricsFor(this.target).charWidth('M');
        }
        return this.alignment;
    }

    public final int getLayoutHeight() {
        if (this.verticalAlignment < 0) {
            this.verticalAlignment = this.toPixelX(0.5);
        }
        return this.verticalAlignment;
    }

    @Override
    public Dimension preferredLayoutSize(Container param1) {
        if (param1 != this.target) {
            throw new IllegalArgumentException();
        }
        Insets v2 = param1.getInsets();
        int v3 = v2.left + v2.right;
        int v4 = v2.top + v2.bottom;
        if (this.components.isEmpty()) {
            return new Dimension(v3, v4);
        }
        int v5 = this.getLayoutWidth();
        int v6 = this.getLayoutHeight();
        int v7 = this.gap;
        if (v7 == 0) {
            for (ComponentLayoutBuilder v9 : this.components) {
                v7 = Math.max(v7, v9.setCurrentSpan(v5));
            }
        }
        int v8 = 0;
        int v9 = this.fillRows ? v6 : 0;
        Iterator<ComponentLayoutBuilder> v10 = this.components.iterator();
        while (true) {
            if (!v10.hasNext()) {
                if (this.dirty) return new Dimension(v3 + v8, v4 + v9);
                return new Dimension(v3 + v8, v4 + (v9 -= v6));
            }
            ComponentLayoutBuilder v11 = v10.next();
            v8 = Math.max(v8, v11.layoutItems(v7, this.rowGap, v5));
            v9 += v11.getColumnCount() + v6;
        }
    }

    @Override
    public Dimension minimumLayoutSize(Container param1) {
        return this.preferredLayoutSize(param1);
    }

    public void recalculate() {
        this.target.removeAll();
        this.components.clear();
    }

    @Override
   public void layoutContainer(Container param1) {
      if (param1 != this.target) {
         throw new IllegalArgumentException();
      } else if (!this.components.isEmpty()) {
         var v2 = param1.getInsets();
         int v3 = this.getLayoutWidth();
         int v4 = this.getLayoutHeight();
         int v5 = 0;

         for (ComponentLayoutBuilder v7 : this.components) {
            if (v7.isLineBreak()) {
               v5++;
            }
         }

         int var14 = this.gap;
         if (var14 == 0) {
            for (ComponentLayoutBuilder v8 : this.components) {
               var14 = Math.max(var14, v8.setCurrentSpan(v3));
            }
         }

         var var16 = 0;
         var var17 = 0;
         if (v5 > 0) {
            var16 = param1.getHeight() - v2.top - v2.bottom;
            if (this.fillRows) {
               var16 -= v4;
            }

            for (ComponentLayoutBuilder v10 : this.components) {
               var16 -= v10.getFillSpan() + v4;
            }

            if (!this.dirty) {
               var16 += v4;
            }

            if (var16 < 0) {
               var16 = 0;
            } else if (v5 == 1) {
               var17 = var16;
            } else {
               var17 = var16 / v5;
               if (var17 * v5 < var16) {
                  var17++;
               }
            }
         }

         var var18 = (this.fillRows ? v4 : 0) + v2.top;

         for (ComponentLayoutBuilder v11 : this.components) {
            int v12 = v11.getFillSpan();
            if (var16 > 0 && v11.isLineBreak()) {
               int v13 = Math.min(var16, var17);
               v12 += v13;
               var16 -= v13;
            }

            v11.layoutContainer(var18, v12, var14, v3);
            if (v11.hasCurrentItem()) {
               var18 += Math.max(v12, v11.getCurrentSpan());
            } else {
               var18 += v12;
            }

            var18 += v4;
         }
      }
   }

    private static FontMetrics getFontMetricsFor(Component param0) {
        Font v1 = param0.getFont();
        if (v1 != null) {
            return param0.getFontMetrics(v1);
        }
        Container v2 = param0.getParent();
        if (v2 != null) {
            return WrapLayout.getFontMetricsFor(v2);
        }
        throw new IllegalStateException("Can't get font for component " + param0.getClass().getName() + "[name=\"" + param0.getName() + "\"]");
    }

    public final boolean isWrapEnabled() {
        return this.wrapEnabled;
    }

    public final boolean isHorizontal() {
        return this.horizontal;
    }

    public final boolean isTopAligned() {
        return this.topAligned;
    }

    public final boolean isLeftAligned() {
        return this.leftAligned;
    }
}

