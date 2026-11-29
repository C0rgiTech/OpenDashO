package com.preemptive.dasho.gui.wizard;

import com.preemptive.dasho.gui.controls.CheckBoxList;
import com.preemptive.dasho.gui.controls.GridBagConstraintsBuilder;
import com.preemptive.dasho.gui.controls.ListModelAdapter;
import com.preemptive.dasho.bytecode.model.MemberDescriptor;
import com.preemptive.dasho.project.xml.XmlDocument;
import java.awt.Component;
import java.awt.GridBagLayout;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.TreeSet;
import javax.swing.JScrollPane;
import org.netbeans.spi.wizard.Wizard;
import org.netbeans.spi.wizard.WizardPanelNavResult;

public class SelectEntryPointsWizard
extends ProjectWizardPage {
    private final ListModelAdapter<MemberDescriptor> entryPoints = new ListModelAdapter();
    private final CheckBoxList analyzer = new CheckBoxList(this.entryPoints);

    public SelectEntryPointsWizard() {
        super("appEditEntryPoints", "Select Entry Points");
        this.setLayout(new GridBagLayout());
        this.add(new JScrollPane(this.analyzer), new GridBagConstraintsBuilder(0, 0).fillHorizontal().expandBoth().insetsAll(8));
    }

    public void renderingPage() {
        XmlDocument v6;
        XmlDocument v1 = this.getAnalyzerInstance();
        TreeSet<MemberDescriptor> v2 = new TreeSet<MemberDescriptor>();
        List v3 = this.getInputList();
        for (Object v5 : v3) {
            v6 = v1.getElementById((String)v5);
            if (v6 == null) continue;
            v6.clear();
            v2.addAll(v6.getElementNames());
        }
        this.entryPoints.clear();
        this.entryPoints.addAll((Collection)v2);
        List v4 = this.getAnnotationEntryPoints();
        if (v4 == null) {
            this.analyzer.setChecked(true);
        } else {
            this.analyzer.setChecked(false);
            java.util.Iterator v8 = v4.iterator();
            while (v8.hasNext()) {
                MemberDescriptor v9 = (MemberDescriptor)v8.next();
                int v7 = this.entryPoints.indexOf(v9);
                if (v7 < 0) continue;
                ((MemberDescriptor)this.entryPoints.get(v7)).setXIncludeAware(true);
                this.entryPoints.fireContentsChanged(v7, v7);
            }
        }
        super.renderingPage();
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    public WizardPanelNavResult allowNext(String param1, Map param2, Wizard param3) {
        try {
            this.setBusy(true);
            this.setEntryPoints(null);
            ArrayList v4 = new ArrayList();
            for (int v8 : this.analyzer.getCheckedIndices()) {
                v4.add(this.entryPoints.get(v8));
            }
            this.setEntryPoints(v4);
            return super.allowNext(param1, param2, param3);
        }
        finally {
            this.setBusy(false);
        }
    }

    public static String getDescription() {
        return "Select Entry Points";
    }

    public static String getStep() {
        return "appEditEntryPoints";
    }

    public String validateContents(Component param1, Object param2) {
        String v3;
        if (this.isAndroidSystemFlag() && (v3 = this.getAnalyzerInstance().getSystemId()) != null) {
            return "Analyzer Error: " + v3;
        }
        return super.validateContents(param1, param2);
    }
}
