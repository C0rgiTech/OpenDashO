package com.preemptive.dasho.project.xml;

import com.preemptive.dasho.bytecode.model.ClassPathResourceEntry;
import com.preemptive.dasho.project.rules.EntryPoint;
import com.preemptive.dasho.project.rules.EntryPointType;
import com.preemptive.dasho.bytecode.model.FieldReferenceItem;
import com.preemptive.dasho.bytecode.model.MemberDescriptor;
import com.preemptive.dasho.bytecode.attributes.MethodParameters;
import com.preemptive.dasho.project.rules.RuleKind;
import java.util.Set;
import java.util.Stack;
import org.w3c.dom.Document;
import org.w3c.dom.Element;
import org.w3c.dom.NamedNodeMap;
import org.w3c.dom.Node;
import org.w3c.dom.NodeList;
import org.xml.sax.Attributes;
import org.xml.sax.SAXException;
import org.xml.sax.helpers.DefaultHandler;

public abstract class ProjectXmlHandler
extends DefaultHandler {
    public final XmlDocument modelBuilder;
    public final Stack elementStack = new Stack();
    private final StringBuilder textBuffer = new StringBuilder();

    public ProjectXmlHandler(XmlDocument param1) {
        this.modelBuilder = param1;
    }

    public abstract void finish();

    public final void writeDocument(Document param1) throws SAXException {
        this.startDocument();
        this.addElement(param1.getDocumentElement());
        this.endDocument();
    }

    private final void addElement(Element param1) throws SAXException {
        String v2 = param1.getNamespaceURI();
        String v3 = param1.getLocalName();
        String v4 = param1.getNodeName();
        this.startElement(v2, v3, v4, new DomAttributes(param1.getAttributes()));
        NodeList v5 = param1.getChildNodes();
        int v6 = v5.getLength();
        block4: for (int v7 = 0; v7 < v6; ++v7) {
            Node v8 = v5.item(v7);
            switch (v8.getNodeType()) {
                case 1: {
                    this.addElement((Element)v8);
                    continue block4;
                }
                case 3:
                case 4: {
                    char[] v9 = v8.getNodeValue().toCharArray();
                    this.characters(v9, 0, v9.length);
                }
            }
        }
        this.endElement(v2, v3, v4);
    }

    public void addDirective(String param1, EntryPointType param2, boolean param3, RuleKind param4) {
        if (param1 != null && (param1 = param1.trim()).length() > 0) {
            this.modelBuilder.parseFromUrl(param1, param2, param3, param4);
        }
    }

    public MemberDescriptor addEntryPoint(String param1, EntryPointType param2, boolean param3, boolean param4, boolean param5, RuleKind param6) {
        if (param1 != null && (param1 = param1.trim()).length() > 0) {
            return this.modelBuilder.createEntry(param1, param2, param3, param4, param5, param6);
        }
        return null;
    }

    public void addComment(EntryPoint param1) {
        Set<MemberDescriptor> v2 = this.modelBuilder.getElementNames();
        String v3 = param1.getName();
        boolean v4 = false;
        for (MemberDescriptor v6 : v2) {
            if (v6.getKind() != 8 || !v6.getClassName().equals(v3)) continue;
            ClassPathResourceEntry v7 = (ClassPathResourceEntry)v6;
            EntryPoint v8 = (EntryPoint)v7.getClassFileEntry();
            v8.copyFrom(param1);
            v4 = true;
        }
        if (!v4) {
            this.modelBuilder.setDocument(new ClassPathResourceEntry(param1, RuleKind.INJECTION_RULE));
        }
    }

    public void addInclude(FieldReferenceItem param1) {
        if (!param1.getClassName().startsWith("java")) {
            this.modelBuilder.parseFromSource(param1);
        }
    }

    public void addMethodRule(String param1, String param2, String param3, MethodParameters param4, boolean param5, boolean param6, RuleKind param7) {
        if (param1 != null && param3 != null && param4 != null) {
            param1 = param1.trim();
            param3 = param3.trim();
            if (param1.length() > 0 && param3.length() > 0) {
                this.modelBuilder.createEntryWithFlags(param1, param2, param3, param4, param5, param6, param7);
            }
        }
    }

    public void addFieldRule(String param1, String param2, String param3, MethodParameters param4, boolean param5, RuleKind param6) {
        this.addMethodRule(param1, param2, param3, param4, param5, false, param6);
    }

    @Override
    public void characters(char[] param1, int param2, int param3) throws SAXException {
        super.characters(param1, param2, param3);
        this.textBuffer.append(param1, param2, param3);
    }

    @Override
    public void endElement(String param1, String param2, String param3) throws SAXException {
        this.finish();
        this.elementStack.pop();
        super.endElement(param1, param2, param3);
    }

    @Override
    public void startElement(String param1, String param2, String param3, Attributes param4) throws SAXException {
        this.elementStack.push(param2);
        this.textBuffer.delete(0, this.textBuffer.length());
        super.startElement(param1, param2, param3, param4);
    }

    public String getElementName() {
        return this.textBuffer.toString().trim();
    }

    public static boolean isAnyMissing(Stack param0, String[] param1) {
        int v2 = param0.size() - 1;
        int v3 = param1.length - 1;
        while (v3 >= 0) {
            if (!param0.get(v2).equals(param1[v3])) {
                return false;
            }
            v3 += -1;
            v2 += -1;
        }
        return true;
    }

    public static String getAttribute(Attributes param0, String param1) {
        return ProjectXmlHandler.getAttribute(param0, param1, null);
    }

    public static String getAttribute(Attributes param0, String param1, String param2) {
        if (param0 != null) {
            for (int v3 = 0; v3 < param0.getLength(); ++v3) {
                if (!param0.getLocalName(v3).equals(param1)) continue;
                String v4 = param0.getValue(v3);
                return v4 == null || v4.length() == 0 ? param2 : v4;
            }
        }
        return param2;
    }

    private static class DomAttributes
    implements Attributes {
        private final NamedNodeMap nodeMap;

        private static boolean hasAttribute(String param0, String param1) {
            return param0 == null ? param1 == null : param0.equals(param1);
        }

        public DomAttributes(NamedNodeMap param1) {
            this.nodeMap = param1;
        }

        @Override
        public int getIndex(String param1) {
            for (int v2 = this.getLength(); v2 >= 0; v2 += -1) {
                if (!DomAttributes.hasAttribute(this.nodeMap.item(v2).getNodeName(), param1)) continue;
                return v2;
            }
            return -1;
        }

        @Override
        public int getIndex(String param1, String param2) {
            for (int v3 = this.getLength(); v3 >= 0; v3 += -1) {
                Node v4 = this.nodeMap.item(v3);
                if (!DomAttributes.hasAttribute(v4.getNamespaceURI(), param1) || !DomAttributes.hasAttribute(v4.getLocalName(), param2)) continue;
                return v3;
            }
            return -1;
        }

        @Override
        public int getLength() {
            return this.nodeMap.getLength();
        }

        @Override
        public String getLocalName(int param1) {
            return this.nodeMap.item(param1).getLocalName();
        }

        @Override
        public String getQName(int param1) {
            return this.nodeMap.item(param1).getNodeName();
        }

        @Override
        public String getType(int param1) {
            return "CDATA";
        }

        @Override
        public String getType(String param1) {
            int v2 = this.getIndex(param1);
            if (v2 < 0) {
                return null;
            }
            return this.getType(v2);
        }

        @Override
        public String getType(String param1, String param2) {
            int v3 = this.getIndex(param1, param2);
            if (v3 < 0) {
                return null;
            }
            return this.getType(v3);
        }

        @Override
        public String getURI(int param1) {
            return this.nodeMap.item(param1).getNamespaceURI();
        }

        @Override
        public String getValue(int param1) {
            return this.nodeMap.item(param1).getNodeValue();
        }

        @Override
        public String getValue(String param1) {
            int v2 = this.getIndex(param1);
            if (v2 < 0) {
                return null;
            }
            return this.getValue(v2);
        }

        @Override
        public String getValue(String param1, String param2) {
            int v3 = this.getIndex(param1, param2);
            if (v3 < 0) {
                return null;
            }
            return this.getValue(v3);
        }
    }
}
