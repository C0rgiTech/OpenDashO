package com.preemptive.dasho;

import com.preemptive.dasho.GridBagConstraintsBuilder;
import com.preemptive.dasho.ProjectWizardPage;
import java.io.File;
import java.util.Map;
import javax.swing.JLabel;

public class LibraryRulesWizardPage
extends ProjectWizardPage {
    public LibraryRulesWizardPage(String param1, String param2) {
        super(param1, param2);
    }

    public int addRows(int param1, File param2) {
        boolean v3 = new File(param2, "library-rules.pro").exists();
        if (LibraryRulesWizardPage.isAndroidLibraryProjectFlag((Map)this.getWizardDataMap()) && !v3) {
            this.add(new JLabel("<html><p>DashO will also create a file containing recommended R8 rules for a library, <tt>library-rules.pro</tt>, and add it to the configuration of the <b>release</b> builds.</p></html>"), new GridBagConstraintsBuilder(param1++, 0).fillBoth().insetsAll(8));
        }
        return param1;
    }
}

