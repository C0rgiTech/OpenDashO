package com.preemptive.dasho.gui.controls;
import com.preemptive.dasho.app.OptionToggle;
import com.preemptive.dasho.support.validation.CheckBoxItem;


import java.awt.Component;
import javax.swing.JCheckBox;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.ListCellRenderer;
import javax.swing.UIManager;
import javax.swing.border.Border;
import javax.swing.border.EmptyBorder;

public class CheckBoxCellRenderer implements ListCellRenderer {
   public static final Border checkBox = new EmptyBorder(1, 1, 1, 1);
   public final Border label = UIManager.getBorder("List.focusCellHighlightBorder");

   CheckBoxCellRenderer() {
   }

   @Override
   public Component getListCellRendererComponent(JList param1, Object param2, int param3, boolean param4, boolean param5) {
      return (Component)(param2 instanceof CheckBoxItem
         ? this.getListCellRendererComponent((CheckBoxItem)param2)
         : this.configureCheckBox(param2, param1, param4, param5));
   }

   private final JLabel getListCellRendererComponent(CheckBoxItem param1) {
      var v2 = new JLabel(param1.getText());
      var v3 = param1.getToolTipText();
      if (v3 != null) {
         v2.setToolTipText(v3);
      }

      return v2;
   }

   private final JCheckBox configureCheckBox(Object param1, JList<?> param2, boolean param3, boolean param4) {
      var v5 = new JCheckBox();
      v5.setOpaque(true);
      v5.setBorder(checkBox);
      v5.setBackground(param3 ? param2.getSelectionBackground() : param2.getBackground());
      v5.setForeground(param3 ? param2.getSelectionForeground() : param2.getForeground());
      v5.setFont(param2.getFont());
      v5.setBorder(param4 ? this.label : checkBox);
      if (param1 instanceof OptionToggle) {
         var v6 = (OptionToggle)param1;
         v5.setText(v6.toString());
         v5.setSelected(v6.isExpandEntityReferences());
         v5.setEnabled(param2.isEnabled());
         var v7 = v6.getMessage();
         if (v7 != null) {
            v5.setToolTipText(v7);
         }
      } else {
         v5.setText(param1 == null ? "" : param1.toString());
         v5.setSelected(false);
         v5.setEnabled(false);
      }

      return v5;
   }
}
