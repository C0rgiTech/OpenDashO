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
import java.util.Iterator;
import java.util.List;
import org.w3c.dom.Attr;
import org.w3c.dom.Node;

public final class JnlpDescriptorNormalizer
extends AbstractDomRewriter {
    private static final DomNodeTransformer DESCRIPTOR_FILTER = new CompositeNodeTransformer(new CompositeNodeCollector(new RecursiveNodeSelector("application-desc")).add(new RecursiveNodeSelector("applet-desc")).add(new RecursiveNodeSelector("installer-desc"))).add(new NamedAttributeCollector("main-class"));

    public JnlpDescriptorNormalizer(ClassRepository param1, LogPrintStream param2) {
        super(param1, param2);
    }

    @Override
    public void normalize() {
        this.applyAttributes(DomTreeHelper.findMatchingElements(this.document, DESCRIPTOR_FILTER));
    }

    private final void applyAttributes(List<Node> param1) {
        Iterator<Node> v2 = param1.iterator();
        while (v2.hasNext()) {
            Node v3 = v2.next();
            this.applyAttribute((Attr)v3);
        }
        return;
    }

    private final void applyAttribute(Attr param1) {
        ClassInfo v3;
        String v2;
        if (param1 != null && (v2 = param1.getValue().trim()).length() > 0 && (v3 = this.rewriteDocument(v2)) != null) {
            param1.setValue(JnlpDescriptorNormalizer.rewriteElement((ClassInfo)v3));
        }
    }
}

