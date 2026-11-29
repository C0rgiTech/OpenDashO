package com.preemptive.dasho;

import com.preemptive.dasho.BuildContext;
import com.preemptive.dasho.BuilderPanel;
import com.preemptive.dasho.DocumentFileType;
import com.preemptive.dasho.HelpContentView;
import com.preemptive.dasho.InjectorEditor;
import com.preemptive.dasho.ResourceBundleHelper;

public class TamperCheckEditorPanel
extends InjectorEditor {
    private HelpContentView helpContentView = null;
    private static final String KEYSTORE_LABEL = ResourceBundleHelper.getString("InjectorEditor.TamperCheck.KeystoreLabel.text");
    private static final String KEYSTORE_TOOLTIP = ResourceBundleHelper.getString("InjectorEditor.TamperCheck.Keystore.tooltip");
    private static final String STORETYPE_LABEL = ResourceBundleHelper.getString("InjectorEditor.TamperCheck.StoretypeLabel.text");
    private static final String STORETYPE_TOOLTIP = ResourceBundleHelper.getString("InjectorEditor.TamperCheck.Storetype.tooltip");
    private static final String STOREPASS_LABEL = ResourceBundleHelper.getString("InjectorEditor.TamperCheck.StorepassLabel.text");
    private static final String STOREPASS_TOOLTIP = ResourceBundleHelper.getString("InjectorEditor.TamperCheck.Storepass.tooltip");
    private static final String ALIAS_LABEL = ResourceBundleHelper.getString("InjectorEditor.TamperCheck.AliasLabel.text");
    private static final String ALIAS_TOOLTIP = ResourceBundleHelper.getString("InjectorEditor.TamperCheck.Alias.tooltip");
    private static final String KEYSTORE_BROWSE_TITLE = ResourceBundleHelper.getString("InjectorEditor.TamperCheck.KeystoreBrowseTitle");

    public TamperCheckEditorPanel(BuildContext param1, HelpContentView param2) {
        super(param1, InjectorEditor.InjectorFieldType.NUMBER_TYPE);
        this.helpContentView = param2;
    }

    @Override
    public BuilderPanel buildDescription() {
        BuilderPanel v1 = super.buildDescription();
        new InjectorEditor.ContentFieldEditor(v1, KEYSTORE_BROWSE_TITLE, KEYSTORE_LABEL, "keystore", KEYSTORE_TOOLTIP, this.helpContentView, DocumentFileType.DOX_ENTRY_ALT);
        new InjectorEditor.AbstractFieldEditor(v1, STORETYPE_LABEL, "storetype", STORETYPE_TOOLTIP);
        new InjectorEditor.PasswordFieldEditor(v1, "ShowKeystorePassword", STOREPASS_LABEL, "storepass", STOREPASS_TOOLTIP);
        new InjectorEditor.AbstractFieldEditor(v1, ALIAS_LABEL, "alias", ALIAS_TOOLTIP);
        ResourceBundleHelper.localizeComponent("InjectorEditor.TamperCheck", v1);
        return v1;
    }
}

