package com.preemptive.dasho.android;

import com.preemptive.dasho.project.xml.AbstractDomRewriter;
import com.preemptive.dasho.bytecode.model.ClassInfo;
import com.preemptive.dasho.engine.ClassRepository;
import com.preemptive.dasho.support.logging.LogPrintStream;
import org.w3c.dom.Attr;
import org.w3c.dom.Element;
import org.w3c.dom.Node;
import org.w3c.dom.NodeList;

public final class AndroidManifestRenamer
extends AbstractDomRewriter {
    private String packagePrefix;

    public AndroidManifestRenamer(ClassRepository param1, LogPrintStream param2) {
        super(param1, param2);
    }

    @Override
    public void normalize() {
        this.visitElement("", this.document.getDocumentElement());
    }

    private final void visitElement(String param1, Element param2) {
        String v3 = null;
        block10: {
            block12: {
                block11: {
                    block14: {
                        block13: {
                            block9: {
                                v3 = param2.getNodeName();
                                if (!param1.equals("") || !v3.equals("manifest")) break block9;
                                this.readManifestPackage(param2);
                                break block10;
                            }
                            if (param1.equals("manifest") && (v3.equals("application") || v3.equals("instrumentation"))) break block11;
                            if (!param1.equals("application")) break block12;
                            if (!v3.equals("activity")) break block13;
                            this.rewriteNameAttribute(param2);
                            this.rewriteParentActivityName(param2);
                            break block10;
                        }
                        if (!v3.equals("service") && !v3.equals("receiver")) break block14;
                        this.rewriteNameAttribute(param2);
                        break block10;
                    }
                    if (v3.equals("activity-alias")) {
                        this.rewriteNameAttribute(param2);
                        this.rewriteTargetActivity(param2);
                        break block10;
                    } else if (v3.equals("provider")) {
                        this.rewriteNameAttribute(param2);
                    }
                    break block10;
                }
                this.rewriteNameAttribute(param2);
                break block10;
            }
            if (param1.equals("intent-filter") && v3.equals("action")) {
                this.rewriteNameAttribute(param2);
            } else if (v3.equals("meta-data")) {
                this.rewriteMetaDataValue(param2);
            }
        }
        NodeList v4 = param2.getChildNodes();
        int v5 = 0;
        while (v5 < v4.getLength()) {
            Node v6 = v4.item(v5);
            if (v6 instanceof Element) {
                this.visitElement(v3, (Element)v6);
            }
            ++v5;
        }
        return;
    }

    private final void readManifestPackage(Element param1) {
        this.packagePrefix = param1.getAttribute("package");
        this.packagePrefix = this.packagePrefix == null ? "" : this.packagePrefix + ".";
    }

    private final void rewriteNameAttribute(Element param1) {
        this.rewriteComponentName(param1.getAttributeNodeNS("http://schemas.android.com/apk/res/android", "name"));
    }

    private final void rewriteParentActivityName(Element param1) {
        this.rewriteComponentName(param1.getAttributeNodeNS("http://schemas.android.com/apk/res/android", "parentActivityName"));
    }

    private final void rewriteMetaDataValue(Element param1) {
        this.rewriteComponentName(param1.getAttributeNodeNS("http://schemas.android.com/apk/res/android", "value"));
    }

    private final void rewriteTargetActivity(Element param1) {
        this.rewriteComponentName(param1.getAttributeNodeNS("http://schemas.android.com/apk/res/android", "targetActivity"));
    }

    private final void rewriteComponentName(Attr param1) {
        if (param1 != null) {
            boolean v3 = false;
            String v2 = param1.getValue();
            boolean bl = !v2.startsWith(".") && v2.indexOf(46) != -1 ? false : (v3 = true);
            String v4 = v3 ? this.qualifyName(v2) : v2;
            ClassInfo v5 = this.rewriteDocument(v4);
            if (v5 != null) {
                String v6 = AndroidManifestRenamer.rewriteElement((ClassInfo)v5);
                if (v3) {
                    v6 = this.stripPackagePrefix(v6);
                    if (v2.charAt(0) == '.') {
                        if (v6.charAt(0) != '.') {
                            v6 = "." + v6;
                        }
                    } else if (v6.charAt(0) == '.') {
                        v6 = v6.substring(1);
                    }
                }
                param1.setValue(v6);
            }
        }
    }

    private final String qualifyName(String param1) {
        if (param1.charAt(0) == '.') {
            param1 = param1.substring(1);
        }
        return this.packagePrefix + param1;
    }

    private final String stripPackagePrefix(String param1) {
        if (this.packagePrefix.length() != 0 && param1.startsWith(this.packagePrefix)) {
            param1 = param1.substring(this.packagePrefix.length() - 1);
        }
        return param1;
    }
}
