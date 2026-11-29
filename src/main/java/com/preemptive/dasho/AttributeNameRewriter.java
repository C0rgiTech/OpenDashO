package com.preemptive.dasho;

import com.preemptive.dasho.AbstractDomRewriter;
import com.preemptive.dasho.ClassInfo;
import com.preemptive.dasho.ClassRepository;
import com.preemptive.dasho.CompositeNodeTransformer;
import com.preemptive.dasho.DomNodeTransformer;
import com.preemptive.dasho.DomTreeHelper;
import com.preemptive.dasho.LogPrintStream;
import com.preemptive.dasho.NamedAttributeCollector;
import com.preemptive.dasho.RecursiveNodeSelector;
import java.util.List;
import org.w3c.dom.Attr;
import org.w3c.dom.Node;

public final class AttributeNameRewriter
extends AbstractDomRewriter {
    private static final DomNodeTransformer CLASS_FILTER = new CompositeNodeTransformer(new RecursiveNodeSelector("class")).add(new NamedAttributeCollector("name"));
    private static final DomNodeTransformer FIELD_FILTER = new CompositeNodeTransformer(new RecursiveNodeSelector("field")).add(new NamedAttributeCollector("type"));

    public AttributeNameRewriter(ClassRepository param1, LogPrintStream param2) {
        super(param1, param2);
    }

    @Override
    public void normalize() {
        this.rewriteAttributes(DomTreeHelper.findMatchingElements(this.document, CLASS_FILTER));
        this.rewriteAttributes(DomTreeHelper.findMatchingElements(this.document, FIELD_FILTER));
    }

    private final void rewriteAttributes(List<Node> param1) {
        for (Node v3 : param1) {
            this.rewriteNameAttribute((Attr)v3);
        }
    }

    private final void rewriteNameAttribute(Attr param1) {
        ClassInfo v3;
        String v2;
        if (param1 != null && (v2 = param1.getValue().trim()).length() > 0 && (v3 = this.findClassDefinition(v2)) != null) {
            param1.setValue(AttributeNameRewriter.rewriteElement((ClassInfo)v3));
        }
    }
}

