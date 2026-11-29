package com.preemptive.dasho.android;

import com.preemptive.dasho.project.rules.EntryPointType;
import com.preemptive.dasho.bytecode.model.MemberDescriptor;
import com.preemptive.dasho.project.xml.ProjectXmlHandler;
import com.preemptive.dasho.project.rules.RuleKind;
import com.preemptive.dasho.project.xml.XmlDocument;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.Stack;
import org.xml.sax.Attributes;
import org.xml.sax.SAXException;

public final class AndroidManifestHandler
extends ProjectXmlHandler {
    private static final String[] SERVICE_PATH = new String[]{"manifest", "application", "service"};
    private static final String[] PROVIDER_PATH = new String[]{"manifest", "application", "provider"};
    private static final String[] ACTIVITY_PATH = new String[]{"manifest", "application", "activity"};
    private static final String[] RECEIVER_PATH = new String[]{"manifest", "application", "receiver"};
    private static final String[] APPLICATION_PATH = new String[]{"manifest", "application"};
    private static final String[] ACTION_PATH = new String[]{"manifest", "application", "service", "intent-filter", "action"};
    private static final String[] INSTRUMENTATION_PATH = new String[]{"manifest", "instrumentation"};
    private static final String[] USES_SDK_PATH = new String[]{"manifest", "uses-sdk"};
    private String packageName = "";
    private String pendingComponentName = null;
    private boolean actionSeen = false;
    private Set<String> COMPONENT_TAGS;
    public Boolean sdkCompatible = null;
    private final boolean checkInputPaths;
    public List<String> exportedComponents = new ArrayList<String>();
    private List<String> intentActions = new ArrayList<String>();
    private List<String> activities = new ArrayList<String>();
    private List<String> receivers = new ArrayList<String>();

    public AndroidManifestHandler(XmlDocument param1) {
        this(param1, false);
    }

    public AndroidManifestHandler(XmlDocument param1, boolean param2) {
        super(param1);
        this.checkInputPaths = param2;
        this.COMPONENT_TAGS = new HashSet<String>();
        this.COMPONENT_TAGS.add("activity");
        this.COMPONENT_TAGS.add("service");
        this.COMPONENT_TAGS.add("receiver");
    }

    public final String getPackageName() {
        return this.packageName;
    }

    @Override
    public void startElement(String param1, String param2, String param3, Attributes param4) throws SAXException {
        String v52;
        super.startElement(param1, param2, param3, param4);
        if ("manifest".equals(param2) || "manifest".equals(param3)) {
            v52 = ProjectXmlHandler.getAttribute((Attributes)param4, (String)"package");
            if (v52 != null && !v52.trim().isEmpty()) {
                this.packageName = v52.trim();
                if (this.packageName.endsWith(".")) {
                    this.packageName = this.packageName.substring(0, this.packageName.length() - 1);
                }
            } else {
                this.packageName = "";
            }
            return;
        }
        if (ProjectXmlHandler.isAnyMissing((Stack)this.elementStack, (String[])USES_SDK_PATH)) {
            String v6 = ProjectXmlHandler.getAttribute((Attributes)param4, (String)"targetSdkVersion");
            this.sdkCompatible = AndroidManifestHandler.parseSdkVersion(v6) > 16 ? Boolean.FALSE : Boolean.TRUE;
            for (String v7 : this.exportedComponents) {
                this.addExportedComponent(v7);
            }
            this.exportedComponents.clear();
            return;
        }
        if (ProjectXmlHandler.isAnyMissing((Stack)this.elementStack, (String[])PROVIDER_PATH)) {
            String v6 = this.qualifyComponentName(ProjectXmlHandler.getAttribute((Attributes)param4, (String)"name"));
            v52 = ProjectXmlHandler.getAttribute((Attributes)param4, (String)"exported");
            if (v6 != null) {
                this.exportedComponents.add(v6);
                if (v52 != null) {
                    this.addExportedComponent(v6);
                } else if (this.sdkCompatible != null) {
                    this.addExportedComponent(v6);
                }
            }
            return;
        }
        if (ProjectXmlHandler.isAnyMissing((Stack)this.elementStack, (String[])ACTIVITY_PATH)) {
            String v6 = this.qualifyComponentName(ProjectXmlHandler.getAttribute((Attributes)param4, (String)"name"));
            v52 = ProjectXmlHandler.getAttribute((Attributes)param4, (String)"exported");
            if (v6 != null) {
                this.activities.add(v6);
                if (v52 != null) {
                    this.addExportedComponent(v6);
                } else {
                    this.pendingComponentName = v6;
                    this.actionSeen = false;
                }
            }
            return;
        }
        if (ProjectXmlHandler.isAnyMissing((Stack)this.elementStack, (String[])RECEIVER_PATH)) {
            String v6 = this.qualifyComponentName(ProjectXmlHandler.getAttribute((Attributes)param4, (String)"name"));
            v52 = ProjectXmlHandler.getAttribute((Attributes)param4, (String)"exported");
            if (v6 != null) {
                this.receivers.add(v6);
                if (v52 != null) {
                    this.addExportedComponent(v6);
                } else {
                    this.pendingComponentName = v6;
                    this.actionSeen = false;
                }
            }
            return;
        }
        if (ProjectXmlHandler.isAnyMissing((Stack)this.elementStack, (String[])SERVICE_PATH)) {
            String v6 = this.qualifyComponentName(ProjectXmlHandler.getAttribute((Attributes)param4, (String)"name"));
            v52 = ProjectXmlHandler.getAttribute((Attributes)param4, (String)"exported");
            if (v6 != null) {
                if (v52 != null) {
                    this.addExportedComponent(v6);
                } else {
                    this.pendingComponentName = v6;
                    this.actionSeen = false;
                }
            }
            return;
        }
        if (param2.equals("action")) {
            this.actionSeen = true;
        }
        if (ProjectXmlHandler.isAnyMissing((Stack)this.elementStack, (String[])ACTION_PATH) && (v52 = ProjectXmlHandler.getAttribute((Attributes)param4, (String)"name")) != null && !v52.startsWith("android.intent.")) {
            this.intentActions.add(v52);
        }
        if (ProjectXmlHandler.isAnyMissing((Stack)this.elementStack, (String[])APPLICATION_PATH) || ProjectXmlHandler.isAnyMissing((Stack)this.elementStack, (String[])INSTRUMENTATION_PATH)) {
            this.addExportedComponent(this.qualifyComponentName(ProjectXmlHandler.getAttribute((Attributes)param4, (String)"name")));
            return;
        }
    }

    public static int parseSdkVersion(String param0) {
        try {
            return Integer.parseInt(param0);
        }
        catch (NumberFormatException numberFormatException) {
            if ("L".equals(param0)) {
                return 20;
            }
            return -1;
        }
    }

    @Override
    public void endElement(String param1, String param2, String param3) throws SAXException {
        super.endElement(param1, param2, param3);
        if (this.COMPONENT_TAGS.contains(param2)) {
            if (this.pendingComponentName != null) {
                this.addExportedComponent(this.pendingComponentName);
                this.pendingComponentName = null;
            }
            this.actionSeen = false;
        } else if (param2.equals("manifest") && this.sdkCompatible == null) {
            this.sdkCompatible = Boolean.TRUE;
            for (String v5 : this.exportedComponents) {
                this.addExportedComponent(v5);
            }
            this.exportedComponents.clear();
        }
    }

    public final List<String> getIntentActions() {
        return this.intentActions;
    }

    public final List<String> getActivities() {
        return this.activities;
    }

    public final List<String> getReceivers() {
        return this.receivers;
    }

    public final List<String> getExportedComponents() {
        return this.exportedComponents;
    }

    private final String qualifyComponentName(String param1) {
        if (param1 == null) {
            return null;
        }
        boolean v2 = false;
        if (param1.startsWith(".")) {
            param1 = param1.substring(1);
            v2 = true;
        } else if (!param1.contains(".")) {
            v2 = true;
        }
        if (v2 && !this.packageName.isEmpty()) {
            return this.packageName + "." + param1;
        }
        return param1;
    }

    private final void addExportedComponent(String param1) {
        if (param1 == null) {
            return;
        }
        if (this.checkInputPaths && !this.modelBuilder.hasElement(param1)) {
            return;
        }
        MemberDescriptor v2 = this.addEntryPoint(param1, EntryPointType.ANDROID_CLASS, true, false, true, RuleKind.METHOD_RULE);
        if (v2 != null && !this.modelBuilder.hasElement(param1)) {
            v2.setIncluded(false);
        }
    }

    @Override
    public MemberDescriptor addEntryPoint(String param1, EntryPointType param2, boolean param3, boolean param4, boolean param5, RuleKind param6) {
        if (!param1.startsWith("android.")) {
            return super.addEntryPoint(param1, param2, param3, param4, param5, param6);
        }
        return null;
    }

    @Override
    public void finish() {
    }
}
