package com.preemptive.dasho;

import com.preemptive.dasho.AbstractDomRewriter;
import com.preemptive.dasho.BytecodeMethodModel;
import com.preemptive.dasho.ChildNodeCollector;
import com.preemptive.dasho.ClassInfo;
import com.preemptive.dasho.ClassRepository;
import com.preemptive.dasho.CompositeNodeCollector;
import com.preemptive.dasho.DomNodeTransformer;
import com.preemptive.dasho.DomTreeHelper;
import com.preemptive.dasho.LogPrintStream;
import com.preemptive.dasho.ParsedMemberReference;
import com.preemptive.dasho.RecursiveNodeSelector;
import com.preemptive.dasho.UnsupportedFormatException;
import java.util.Iterator;
import org.w3c.dom.Element;
import org.w3c.dom.Node;

public final class StrutsFunctionHandler
extends AbstractDomRewriter {
    private static final DomNodeTransformer functionElement = new RecursiveNodeSelector("function");
    private static final DomNodeTransformer functionClassElement = new ChildNodeCollector("function-class");
    private static final DomNodeTransformer functionSignatureElement = new ChildNodeCollector("function-signature");
    private static final DomNodeTransformer tagClassElements = new CompositeNodeCollector(new RecursiveNodeSelector("tag-class")).add(new RecursiveNodeSelector("tei-class")).add(new RecursiveNodeSelector("teiclass")).add(new RecursiveNodeSelector("listener-class")).add(new RecursiveNodeSelector("validator-class"));

    public StrutsFunctionHandler(ClassRepository param1, LogPrintStream param2) {
        super(param1, param2);
    }

    @Override
    public void normalize() {
        this.rewriteElements(DomTreeHelper.findMatchingElements(this.document, tagClassElements));
        Iterator<Node> v1 = DomTreeHelper.findMatchingElements(this.document, functionElement).iterator();
        while (v1.hasNext()) {
            Node v2 = v1.next();
            this.processFunction((Element)v2);
        }
        return;
    }

    private final void processFunction(Element param1) {
        Element v2 = (Element)DomTreeHelper.replaceNode(param1, functionClassElement);
        if (v2 == null) {
            this.log.printMessage(new UnsupportedFormatException(this.path + " - <function> missing <function-class>.  No class to rename."));
            return;
        }
        ClassInfo v3 = this.rewriteElement(v2);
        if (v3 == null) return;
        Element v4 = (Element)DomTreeHelper.replaceNode(param1, functionSignatureElement);
        if (v4 == null) {
            this.log.printMessage(new UnsupportedFormatException(this.path + " - <function> using " + v3.getSimpleName() + " missing <function-signature>.  Only the class can be renamed."));
            return;
        }
        this.renameFunction(v3, v4);
    }

    private final void renameFunction(ClassInfo param1, Element param2) {
        Node v3 = DomTreeHelper.normalizeElement(param2);
        if (v3 == null) return;
        String v4 = v3.getNodeValue().trim();
        ParsedMemberReference v5 = ParsedMemberReference.parse(v4);
        if (v5 == null) {
            this.log.printMessage(new UnsupportedFormatException(this.path + " - <function-signature> " + v4 + " could not be parsed.  Only the class can be renamed."));
            return;
        }
        BytecodeMethodModel v6 = param1.findFieldByDescriptor(v5.getName(), v5.getArguments(), v5.getType());
        if (v6 != null) {
            v5.setName(StrutsFunctionHandler.getDottedName((BytecodeMethodModel)v6));
            v5.setArguments(v6.getSimpleName());
            v5.setType(v6.getKey());
            v3.setNodeValue(v5.toString());
            return;
        }
        this.log.printMessage(new UnsupportedFormatException(this.path + " - <function-signature> " + v4 + " not found in " + param1.getSimpleName() + ".  Only the class can be renamed."));
    }
}

