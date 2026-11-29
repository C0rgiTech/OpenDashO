package com.preemptive.dasho;

import com.preemptive.dasho.AbstractDomRewriter;
import com.preemptive.dasho.ClassInfo;
import com.preemptive.dasho.ClassRepository;
import com.preemptive.dasho.CompositeNodeCollector;
import com.preemptive.dasho.CompositeNodeTransformer;
import com.preemptive.dasho.DomNodeTransformer;
import com.preemptive.dasho.DomTreeHelper;
import com.preemptive.dasho.LogPrintStream;
import com.preemptive.dasho.NamedAttributeCollector;
import com.preemptive.dasho.RecursiveNodeSelector;
import java.util.List;
import org.w3c.dom.Attr;
import org.w3c.dom.Element;
import org.w3c.dom.Node;

public final class PackageNameQualifier
extends AbstractDomRewriter {
    private String packageName;
    private boolean packageRemoved = false;
    private static final DomNodeTransformer PACKAGE = new NamedAttributeCollector("package");
    private static final DomNodeTransformer ENTITY_NAME = new NamedAttributeCollector("entity-name");
    private static final DomNodeTransformer CLASS = new NamedAttributeCollector("class");
    private static final DomNodeTransformer NAME = new NamedAttributeCollector("name");
    private static final DomNodeTransformer ACCESS = new NamedAttributeCollector("access");
    private static final DomNodeTransformer TYPE = new NamedAttributeCollector("type");
    private static final DomNodeTransformer EXTENDS = new NamedAttributeCollector("extends");
    private static final DomNodeTransformer PERSISTER = new NamedAttributeCollector("persister");
    private static final DomNodeTransformer CLASS_ELEMENT = new CompositeNodeTransformer(new CompositeNodeCollector(new RecursiveNodeSelector("class")).add(new RecursiveNodeSelector("type"))).add(new CompositeNodeCollector(NAME).add(ENTITY_NAME));
    private static final DomNodeTransformer ANY_ELEMENT = new CompositeNodeTransformer(new RecursiveNodeSelector("any")).add(new NamedAttributeCollector("id-type"));
    private static final DomNodeTransformer CLASS_ATTRIBUTES = new CompositeNodeTransformer(new CompositeNodeCollector(new RecursiveNodeSelector("typedef")).add(new RecursiveNodeSelector("generator")).add(new RecursiveNodeSelector("composite-id")).add(new RecursiveNodeSelector("import"))).add(CLASS);
    private static final DomNodeTransformer TO_MANY = new CompositeNodeTransformer(new CompositeNodeCollector(new RecursiveNodeSelector("one-to-many")).add(new RecursiveNodeSelector("many-to-one")).add(new RecursiveNodeSelector("component"))).add(new CompositeNodeCollector(CLASS).add(ACCESS).add(ENTITY_NAME));
    private static final DomNodeTransformer TO_ONE = new CompositeNodeTransformer(new CompositeNodeCollector(new RecursiveNodeSelector("one-to-one")).add(new RecursiveNodeSelector("many-to-many"))).add(new CompositeNodeCollector(CLASS).add(ACCESS).add(ENTITY_NAME));
    private static final DomNodeTransformer PROPERTY_ELEMENTS = new CompositeNodeTransformer(new CompositeNodeCollector(new RecursiveNodeSelector("id")).add(new RecursiveNodeSelector("version")).add(new RecursiveNodeSelector("discriminator")).add(new RecursiveNodeSelector("property")).add(new RecursiveNodeSelector("timestamp"))).add(new CompositeNodeCollector(TYPE).add(ACCESS));
    private static final DomNodeTransformer SUBCLASS_ELEMENTS = new CompositeNodeTransformer(new CompositeNodeCollector(new RecursiveNodeSelector("subclass")).add(new RecursiveNodeSelector("joined-subclass")).add(new RecursiveNodeSelector("union-subclass"))).add(new CompositeNodeCollector(NAME).add(EXTENDS).add(PERSISTER).add(ENTITY_NAME));

    public PackageNameQualifier(ClassRepository param1, LogPrintStream param2) {
        super(param1, param2);
    }

    @Override
    public void normalize() {
        Element v2;
        Attr v1 = (Attr)DomTreeHelper.replaceNode(this.document.getDocumentElement(), PACKAGE);
        if (v1 != null) {
            this.packageName = v1.getNodeValue().trim();
            if (this.packageName.length() > 0 && !this.packageName.endsWith(".")) {
                this.packageName = this.packageName + ".";
            }
        }
        this.normalizeAttributes(DomTreeHelper.findMatchingElements(this.document, CLASS_ELEMENT));
        this.normalizeAttributes(DomTreeHelper.findMatchingElements(this.document, ANY_ELEMENT));
        this.normalizeAttributes(DomTreeHelper.findMatchingElements(this.document, CLASS_ATTRIBUTES));
        this.normalizeAttributes(DomTreeHelper.findMatchingElements(this.document, TO_MANY));
        this.normalizeAttributes(DomTreeHelper.findMatchingElements(this.document, TO_ONE));
        this.normalizeAttributes(DomTreeHelper.findMatchingElements(this.document, PROPERTY_ELEMENTS));
        this.normalizeAttributes(DomTreeHelper.findMatchingElements(this.document, SUBCLASS_ELEMENTS));
        if (this.packageRemoved && v1 != null && (v2 = v1.getOwnerElement()) != null) {
            v2.removeAttribute("package");
        }
    }

    private final void normalizeAttributes(List<Node> param1) {
        for (Node v3 : param1) {
            this.normalizeAttribute((Attr)v3);
        }
    }

    private final void normalizeAttribute(Attr param1) {
        ClassInfo v3;
        if (param1 == null) return;
        String v2 = param1.getValue().trim();
        if (v2.length() <= 0) return;
        if (this.packageName != null && this.packageName.length() > 0 && v2.indexOf(46) < 0) {
            v2 = this.packageName + v2;
        }
        if ((v3 = this.rewriteDocument(v2)) == null) return;
        v2 = PackageNameQualifier.rewriteElement((ClassInfo)v3);
        if (v2.indexOf(46) == -1) {
            this.packageRemoved = true;
        }
        param1.setValue(v2);
    }
}

