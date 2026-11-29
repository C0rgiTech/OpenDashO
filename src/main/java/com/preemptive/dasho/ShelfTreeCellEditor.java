package com.preemptive.dasho;

import com.preemptive.dasho.RuleTreeNode;
import com.preemptive.dasho.ShelfPanel;
import java.awt.Component;
import java.awt.Container;
import java.awt.event.ItemEvent;
import java.awt.event.ItemListener;
import java.util.EventObject;
import javax.swing.AbstractCellEditor;
import javax.swing.JTree;
import javax.swing.tree.TreeCellEditor;

public class ShelfTreeCellEditor
extends AbstractCellEditor
implements TreeCellEditor {
    private ShelfPanel shelfPanel;
    private Component editorComponent = null;
    private Object currentValue = null;

    public ShelfTreeCellEditor(Container param1, String param2) {
        this.shelfPanel = new ShelfPanel(param1, param2);
    }

    @Override
    public Component getTreeCellEditorComponent(JTree param1, Object param2, boolean param3, boolean param4, boolean param5, int param6) {
        this.editorComponent = this.shelfPanel.getTreeCellRendererComponent(param1, param2, true, param4, param5, param6, true);
        this.currentValue = param2;
        ItemListener v7 = new ItemListener(){

            @Override
            public void itemStateChanged(ItemEvent param1) {
                if (ShelfTreeCellEditor.this.stopCellEditing()) {
                    ShelfTreeCellEditor.this.fireEditingStopped();
                }
            }
        };
        if (this.editorComponent instanceof ShelfPanel) {
            ((ShelfPanel)this.editorComponent).addItemListener(v7);
        }
        return this.editorComponent;
    }

    @Override
    public Object getCellEditorValue() {
        if (this.editorComponent instanceof ShelfPanel) {
            ShelfPanel v1 = (ShelfPanel)this.editorComponent;
            if (this.currentValue instanceof RuleTreeNode) {
                ((RuleTreeNode)this.currentValue).setSelectedWithParents(v1.isEnabledOption());
            }
        }
        return null;
    }

    @Override
    public boolean isCellEditable(EventObject param1) {
        return true;
    }
}

