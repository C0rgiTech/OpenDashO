package com.preemptive.dasho;

import com.preemptive.dasho.CheckBoxCellRenderer;
import com.preemptive.dasho.CheckBoxListHandler;
import com.preemptive.dasho.ListModelAdapter;
import com.preemptive.dasho.OptionToggle;
import javax.swing.JList;
import javax.swing.ListModel;

public class CheckBoxList
extends JList {
    private static final int[] model = new int[0];
    private CheckBoxListHandler selection;

    public CheckBoxList() {
        this.clearSelection();
    }

    public CheckBoxList(ListModelAdapter param1) {
        super(param1);
        this.clearSelection();
    }

   public void setChecked(boolean param1) {
      var v2 = this.getModel();

      for (int v3 = 0; v3 < v2.getSize(); v3++) {
         var v4 = v2.getElementAt(v3);
         if (v4 instanceof OptionToggle) {
            var v5 = (OptionToggle)v4;
            boolean v6 = param1 ? v5.isIgnoringComments() : false;
            if (v5.isExpandEntityReferences() != v6 && v5.isDirectory()) {
               v5.setXIncludeAware(v6);
               if (v2 instanceof ListModelAdapter) {
                  ((ListModelAdapter)v2).fireElementUpdated(v3);
               } else {
                  this.repaint();
               }
            }
         }
      }
   }

    public int[] getCheckedIndices() {
        ListModel v1 = this.getModel();
        int v2 = 0;
        for (int v3 = 0; v3 < v1.getSize(); ++v3) {
            Object v42 = v1.getElementAt(v3);
            if (!(v42 instanceof OptionToggle)) continue;
            if (!((OptionToggle)v42).isExpandEntityReferences()) continue;
            ++v2;
        }
        if (v2 == 0) {
            return model;
        }
        int[] v3r = new int[v2];
        int v42i = 0;
        for (int v5 = 0; v5 < v1.getSize(); ++v5) {
            Object v6 = v1.getElementAt(v5);
            if (!(v6 instanceof OptionToggle)) continue;
            if (!((OptionToggle)v6).isExpandEntityReferences()) continue;
            v3r[v42i++] = v5;
        }
        return v3r;
    }

    public void addSelectionListener(CheckBoxListHandler param1) {
        if (this.selection != null) {
            this.removeMouseListener(this.selection);
            this.removeKeyListener(this.selection);
        }
        if (param1 != null) {
            this.addMouseListener(param1);
            this.addKeyListener(param1);
        }
        this.selection = param1;
    }

    @Override
    public void clearSelection() {
        this.setSelectionMode(0);
        this.setCellRenderer(new CheckBoxCellRenderer());
        this.addSelectionListener(new CheckBoxListHandler(this));
    }
}

