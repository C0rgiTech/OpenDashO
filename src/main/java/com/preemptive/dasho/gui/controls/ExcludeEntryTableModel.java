package com.preemptive.dasho.gui.controls;

import com.preemptive.dasho.project.model.BuildContext;
import com.preemptive.dasho.support.text.CellTextProvider;
import com.preemptive.dasho.project.model.ChecksModelBuilder;
import com.preemptive.dasho.support.logging.DiagnosticMessage;
import com.preemptive.dasho.app.licensing.LicenseRecord;
import java.util.ArrayList;
import java.util.List;
import javax.swing.table.AbstractTableModel;

public class ExcludeEntryTableModel
extends AbstractTableModel
implements CellTextProvider {
    private ChecksModelBuilder entries;
    private List<LicenseRecord> columnNames;
    private List<DiagnosticMessage> excludeModel;

    public ExcludeEntryTableModel(List<DiagnosticMessage> param1) {
        this.excludeModel = param1;
        this.columnNames = new ArrayList<LicenseRecord>();
    }

    public void setRows(ChecksModelBuilder param1, String[] param2) {
        this.entries = param1;
        this.columnNames.clear();
        List<BuildContext> v3 = param1.getCheckList();
        ArrayList<String> v4 = new ArrayList<String>();
        for (String v8 : param2) {
            v4.add(v8);
        }
        for (BuildContext v6 : v3) {
            if (!v4.contains(v6.getDisplayName())) continue;
            this.columnNames.add(new LicenseRecord(v6));
        }
        this.clearRows();
    }

    public void fireTableChanged() {
        this.columnNames.clear();
        this.clearRows();
    }

    public LicenseRecord getExcludeAt(int param1) {
        if (param1 < this.columnNames.size()) {
            return this.columnNames.get(param1);
        }
        return null;
    }

    public LicenseRecord getEntryAt(int param1) {
        if (param1 < this.columnNames.size()) {
            LicenseRecord v2 = this.columnNames.remove(param1);
            this.entries.getCheckList().remove(v2.getMemberReference());
            this.clearRows();
            return v2;
        }
        return null;
    }

    public void removeExclude(LicenseRecord param1) {
        this.columnNames.add(param1);
        this.entries.getCheckList().add(param1.getMemberReference());
        this.clearRows();
    }

    @Override
    public int getRowCount() {
        return this.columnNames == null ? 0 : this.columnNames.size();
    }

    @Override
    public Object getValueAt(int param1, int param2) {
        if (this.columnNames != null && param1 < this.columnNames.size()) {
            LicenseRecord v3 = this.columnNames.get(param1);
            switch (param2) {
                case 0: {
                    return v3.getLicenseId();
                }
                case 1: {
                    return v3.getProductCode();
                }
                case 2: {
                    return v3.formatList(this.excludeModel);
                }
            }
        }
        return null;
    }

    @Override
    public int getColumnCount() {
        return 3;
    }

    @Override
    public String getColumnValue(int param1, int param2) {
        if (this.columnNames != null && param1 < this.columnNames.size()) {
            LicenseRecord v3 = this.columnNames.get(param1);
            switch (param2) {
                case 0: {
                    return v3.getLicenseId();
                }
                case 1: {
                    return v3.getSignature();
                }
                case 2: {
                    return v3.formatList(this.excludeModel);
                }
            }
        }
        return null;
    }

    public void clearRows() {
        this.fireTableDataChanged();
        for (LicenseRecord v2 : this.columnNames) {
            v2.update();
        }
    }
}
