package com.preemptive.dasho.gui.controls;
import com.preemptive.dasho.app.OptionToggle;


import java.awt.event.KeyEvent;
import java.awt.event.KeyListener;
import java.awt.event.MouseEvent;
import java.awt.event.MouseListener;
import javax.swing.JCheckBox;
import javax.swing.UIManager;

public class CheckBoxListHandler implements MouseListener, KeyListener {
   public final CheckBoxList list;
   public int model = (int)new JCheckBox().getPreferredSize().getWidth() - UIManager.getInt("CheckBox.textIconGap");

   public CheckBoxListHandler(CheckBoxList param1) {
      this.list = param1;
   }

   @Override
   public void mouseClicked(MouseEvent param1) {
      if (param1.getX() <= this.model) {
         this.selectionChanged();
      }
   }

   @Override
   public void mousePressed(MouseEvent param1) {
   }

   @Override
   public void mouseReleased(MouseEvent param1) {
   }

   @Override
   public void mouseEntered(MouseEvent param1) {
   }

   @Override
   public void mouseExited(MouseEvent param1) {
   }

   @Override
   public void keyPressed(KeyEvent param1) {
      if (param1.getKeyChar() == ' ') {
         this.selectionChanged();
      }
   }

   @Override
   public void keyTyped(KeyEvent param1) {
   }

   @Override
   public void keyReleased(KeyEvent param1) {
   }

   public void selectionChanged() {
      int v1 = this.list.getSelectedIndex();
      if (v1 >= 0) {
         var v2 = this.list.getModel();
         var v3 = v2.getElementAt(v1);
         if (v3 instanceof OptionToggle) {
            var v4 = (OptionToggle)v3;
            if (v4.isDirectory()) {
               v4.setXIncludeAware(!v4.isExpandEntityReferences());
               if (v2 instanceof ListModelAdapter) {
                  ((ListModelAdapter)v2).fireElementUpdated(v1);
               } else {
                  this.list.repaint();
               }
            }
         }
      }
   }
}
