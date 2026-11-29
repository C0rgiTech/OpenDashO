package com.preemptive.dasho.gui.controls;

import java.awt.event.ItemEvent;
import java.awt.event.ItemListener;
import javax.swing.JComboBox;

public abstract class EnumComboBox<T extends Enum>
extends JComboBox {
    public EnumComboBox() {
        this.addItemListener(new ItemListener(){

            @Override
            public void itemStateChanged(ItemEvent param1) {
                EnumComboBox enumComboBox = EnumComboBox.this;
                enumComboBox.onSelectionChanged(enumComboBox.getSelectedValue());
            }
        });
    }

    public abstract void onSelectionChanged(T var1);

    public void addEntry(String param1, T param2) {
        this.addItem(new Entry<T>(param1, param2));
    }

    public void selectValue(T param1) {
        for (int v2 = 0; v2 < this.getItemCount(); ++v2) {
            Entry v3 = (Entry)this.getItemAt(v2);
            if (param1 != v3.value) continue;
            this.setSelectedIndex(v2);
            break;
        }
    }

    public T getSelectedValue() {
        Entry v1 = (Entry)this.getSelectedItem();
        return (T)(v1 == null ? null : v1.value);
    }

    private static class Entry<T extends Enum> {
        private final String label;
        private final T value;

        public Entry(String param1, T param2) {
            this.label = param1;
            this.value = param2;
        }

        public String toString() {
            return this.label;
        }
    }
}
