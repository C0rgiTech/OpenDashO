package com.preemptive.dasho;

import com.preemptive.dasho.WrapLayout;
import java.awt.Container;
import java.awt.Dimension;
import java.awt.Insets;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import javax.swing.JComponent;

public final class ComponentLayoutBuilder {
    private final Container container;
    private final WrapLayout layout;
    private LayoutItem currentItem;
    private int currentSpan;
    private boolean lineBreak;
    private final List<LayoutItem> items = new ArrayList<LayoutItem>();

    public ComponentLayoutBuilder(Container param1, WrapLayout param2) {
        this.container = param1;
        this.layout = param2;
    }

    public ComponentLayoutBuilder setRowSpan(int param1) {
        if (param1 < 0) {
            throw new IllegalArgumentException();
        }
        this.currentSpan = param1;
        return this;
    }

    public ComponentLayoutBuilder addItem(int param1, boolean param2) {
        this.setRowSpan(param1);
        this.lineBreak = param2;
        return this;
    }

    public ComponentLayoutBuilder newItem() {
        return this.setLineFill(true);
    }

    public ComponentLayoutBuilder setLineFill(boolean param1) {
        this.lineBreak = param1;
        return this;
    }

    public ComponentLayoutBuilder addComponent(JComponent param1) {
        return this.addComponentWithGrow(param1, this.layout.isTopAligned(), this.layout.isLeftAligned());
    }

    public ComponentLayoutBuilder addComponentWithGrow(JComponent param1, boolean param2, boolean param3) {
        if (this.currentItem != null) {
            this.container.remove(this.currentItem.component);
        }
        if (param1 != null) {
            this.currentItem = new LayoutItem();
            this.currentItem.component = param1;
            this.currentItem.growX = param2;
            this.currentItem.growY = param3;
            this.container.add(this.currentItem.component);
        }
        return this;
    }

    public ComponentLayoutBuilder newRow() {
        return this.addSpannedComponent(null, 1, this.layout.isWrapEnabled(), this.layout.isHorizontal());
    }

    public ComponentLayoutBuilder addComponentSpanned(JComponent param1) {
        return this.addSpannedComponent(param1, 1, this.layout.isWrapEnabled(), this.layout.isHorizontal());
    }

    public ComponentLayoutBuilder addComponentWithSpan(JComponent param1, int param2) {
        return this.addSpannedComponent(param1, param2, this.layout.isWrapEnabled(), this.layout.isHorizontal());
    }

    public ComponentLayoutBuilder addSpannedComponent(JComponent param1, int param2, boolean param3, boolean param4) {
        if (param2 < 1) {
            throw new IllegalArgumentException("span < 1");
        }
        LayoutItem v5 = new LayoutItem();
        v5.component = param1;
        v5.span = param2;
        v5.growX = param3;
        v5.growY = param4;
        this.items.add(v5);
        if (param1 == null) return this;
        this.container.add(param1);
        return this;
    }

    public ComponentLayoutBuilder setColumnSpan(int param1) {
        if (param1 < 1) {
            throw new IllegalArgumentException("span < 1");
        }
        this.currentItem().span = param1;
        return this;
    }

    public ComponentLayoutBuilder finishRow() {
        return this.setGrow(true);
    }

    public ComponentLayoutBuilder setGrow(boolean param1) {
        this.currentItem().growX = param1;
        return this;
    }

    public final boolean hasCurrentItem() {
        if (this.currentItem == null) return false;
        return true;
    }

    public final int getCurrentSpan() {
        if (this.currentItem == null) {
            return 0;
        }
        int n = this.currentItem.getPreferredHeight();
        return n;
    }

    public final int setCurrentSpan(int param1) {
        if (this.currentItem == null) {
            return 0;
        }
        int n = this.currentItem.getPreferredWidth(param1);
        return n;
    }

   public final int layoutItems(int param1, int param2, int param3) {
      int v4 = this.currentItem == null ? 0 : param1;
      if (param2 != 0) {
         for (LayoutItem v6 : this.items) {
            int v7 = v6.span;
            if (v7 == 1) {
               v4 += param2;
            } else {
               v4 += param2 * v7;
            }
         }
      } else {
         var var11 = 0;

         for (LayoutItem var13 : this.items) {
            int v8 = var13.getPreferredWidth(param3);
            if (v8 != 0) {
               int v9 = var13.span;
               v8 = Math.max(v9, v8);
               if (v9 == 1) {
                  param2 = Math.max(param2, v8);
                  var11++;
               } else {
                  int v10 = v8 / v9;
                  if (v8 % v9 != 0) {
                     v10++;
                  }

                  param2 = Math.max(param2, v10);
                  var11 += v9;
               }
            } else {
               var11 += var13.span;
            }
         }

         v4 += var11 * param2;
      }

      return v4;
   }

    public final int getColumnCount() {
        if (this.currentSpan > 0) {
            return this.currentSpan;
        }
        int v1 = this.currentItem == null ? 0 : this.currentItem.getPreferredHeight();
        Iterator<LayoutItem> v2 = this.items.iterator();
        while (v2.hasNext()) {
            LayoutItem v3 = v2.next();
            v1 = Math.max(v1, v3.getPreferredHeight());
        }
        return v1;
    }

    public final int getItemCount() {
        int v1 = 0;
        for (LayoutItem v3 : this.items) {
            v1 += v3.span;
        }
        if (v1 == 0) return 1;
        int n = v1;
        return n;
    }

    public final boolean isLineBreak() {
        return this.lineBreak;
    }

    private final LayoutItem currentItem() {
        if (this.items.isEmpty()) {
            return null;
        }
        List<LayoutItem> list = this.items;
        LayoutItem layoutItem = list.get(list.size() - 1);
        return layoutItem;
    }

    public final int getFillSpan() {
        int v1;
        if (this.currentSpan > 0) {
            return this.currentSpan;
        }
        int n = v1 = this.currentItem == null ? 0 : this.currentItem.component.getPreferredSize().height;
        if (this.items.size() != 0) {
            for (LayoutItem v3 : this.items) {
                if (v3.component == null) continue;
                Dimension v4 = v3.component.getPreferredSize();
                v1 = Math.max(v1, v4.height);
            }
        }
        return v1;
    }

    public final void layoutContainer(int param1, int param2, int param3, int param4) {
        Insets v5 = this.container.getInsets();
        int v6 = v5.left;
        if (this.currentItem != null) {
            this.currentItem.setBounds(v6, param1, param3, Math.max(this.getCurrentSpan(), param2), param4);
            v6 += param3;
        }
        int v7 = this.container.getWidth() - v6 - v5.right;
        int v8 = this.getItemCount();
        int v9 = v7 / v8;
        int v10 = v7 - v9 * v8;
        Iterator<LayoutItem> v11 = this.items.iterator();
        while (v11.hasNext()) {
            LayoutItem v12 = v11.next();
            int v13 = v12.span;
            int v14 = v9;
            if (v13 != 1) {
                v14 *= v13;
            }
            if (v10 > 0) {
                int v15 = Math.min(v10, v13);
                v14 += v15;
                v10 -= v15;
            }
            v12.setBounds(v6, param1, v14, param2, param4);
            v6 += v14;
        }
        return;
    }

    private static final class LayoutItem {
        public JComponent component;
        public int span;
        public boolean growX;
        public boolean growY;

        private LayoutItem() {
        }

        public final void setBounds(int param1, int param2, int param3, int param4, int param5) {
            if (this.component == null) return;
            int v6 = param3;
            int v7 = param1;
            if (this.growX) {
                v7 += param5;
                v6 -= param5;
            }
            if (this.growY) {
                v6 -= param5;
            }
            this.component.setBounds(v7, param2, v6, param4);
        }

        public final int getPreferredHeight() {
            if (this.component == null) {
                return 0;
            }
            int n = this.component.getPreferredSize().height;
            return n;
        }

        public final int getPreferredWidth(int param1) {
            if (this.component == null) {
                return 0;
            }
            int v2 = this.component.getPreferredSize().width;
            if (this.growX) {
                v2 += param1;
            }
            if (this.growY) {
                v2 += param1;
            }
            return v2;
        }

    }
}

