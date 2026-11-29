package com.preemptive.dasho;

import com.preemptive.dasho.AbstractDomRewriter;
import com.preemptive.dasho.AttributeNameFilter;
import com.preemptive.dasho.BytecodeMethodModel;
import com.preemptive.dasho.ChildNodeCollector;
import com.preemptive.dasho.ClassInfo;
import com.preemptive.dasho.ClassRepository;
import com.preemptive.dasho.CompositeNodeCollector;
import com.preemptive.dasho.CompositeNodeTransformer;
import com.preemptive.dasho.DomNodeTransformer;
import com.preemptive.dasho.DomTreeHelper;
import com.preemptive.dasho.FeatureOptions;
import com.preemptive.dasho.LogPrintStream;
import com.preemptive.dasho.NamedAttributeCollector;
import com.preemptive.dasho.ObfuscationRule;
import com.preemptive.dasho.RecursiveNodeSelector;
import com.preemptive.dasho.SpringBeanRenameRegistry;
import java.util.Iterator;
import java.util.List;
import org.w3c.dom.Attr;
import org.w3c.dom.Element;
import org.w3c.dom.Node;
import org.w3c.dom.NodeList;

public final class SpringBeanScanner
extends AbstractDomRewriter {
    private static final DomNodeTransformer BEAN_ELEMENT = new RecursiveNodeSelector("bean");
    private static final DomNodeTransformer LIFECYCLE_METHOD_SCHEMA = new CompositeNodeCollector(new NamedAttributeCollector("init-method")).add(new NamedAttributeCollector("destroy-method"));
    private static final DomNodeTransformer FACTORY_METHOD_SCHEMA = new NamedAttributeCollector("factory-method");
    private static final DomNodeTransformer CONSTRUCTOR_ARG_SCHEMA = new CompositeNodeTransformer(new ChildNodeCollector("constructor-arg")).add(new NamedAttributeCollector("type"));
    private static final DomNodeTransformer REQUIRED_BEAN_PROPERTY_SCHEMA = new CompositeNodeTransformer(new CompositeNodeCollector(new AttributeNameFilter("class", "org.springframework.beans.factory.annotation.RequiredAnnotationBeanPostProcessor")).add(new AttributeNameFilter("class", "org.springframework.jndi.JndiObjectFactoryBean")).add(new AttributeNameFilter("class", "org.springframework.ejb.access.LocalStatelessSessionProxyFactoryBean")).add(new AttributeNameFilter("class", "org.springframework.ejb.access.SimpleRemoteStatelessSessionProxyFactoryBean"))).add(new ChildNodeCollector("property")).add(new CompositeNodeCollector(new AttributeNameFilter("name", "requiredAnnotationType")).add(new AttributeNameFilter("name", "expectedType")).add(new AttributeNameFilter("name", "proxyInterface")).add(new AttributeNameFilter("name", "businessInterface")).add(new AttributeNameFilter("name", "homeInterface"))).add(new NamedAttributeCollector("value"));
    private static final DomNodeTransformer ANNOTATED_CLASSES_SCHEMA = new CompositeNodeTransformer(new AttributeNameFilter("class", "org.springframework.orm.hibernate3.annotation.AnnotationSessionFactoryBean")).add(new ChildNodeCollector("property")).add(new AttributeNameFilter("name", "annotatedClasses")).add(new ChildNodeCollector("list")).add(new ChildNodeCollector("value"));
    private static final DomNodeTransformer JNDI_LOOKUP_SCHEMA = new CompositeNodeTransformer(new CompositeNodeCollector(new RecursiveNodeSelector("jndi-lookup")).add(new RecursiveNodeSelector("local-slsb")).add(new RecursiveNodeSelector("remote-slsb"))).add(new CompositeNodeCollector(new NamedAttributeCollector("expected-type")).add(new NamedAttributeCollector("proxy-interface")).add(new NamedAttributeCollector("business-interface")).add(new NamedAttributeCollector("home-interface")));
    private static final DomNodeTransformer DATASOURCE_SCHEMA = new CompositeNodeTransformer(new AttributeNameFilter("class", "org.apache.commons.dbcp.BasicDataSource")).add(new ChildNodeCollector("property")).add(new AttributeNameFilter("name", "driverClassName")).add(new NamedAttributeCollector("value"));
    private static final DomNodeTransformer FIELD_FACTORY_BEAN_SCHEMA = new CompositeNodeTransformer(new AttributeNameFilter("class", "org.springframework.beans.factory.config.FieldRetrievingFactoryBean"));
    private static final DomNodeTransformer METHOD_FACTORY_BEAN_SCHEMA = new CompositeNodeCollector(new AttributeNameFilter("class", "org.springframework.beans.factory.config.MethodInvokingFactoryBean")).add(new AttributeNameFilter("class", "org.springframework.scheduling.quartz.MethodInvokingJobDetailFactoryBean")).add(new AttributeNameFilter("class", "org.springframework.scheduling.timer.MethodInvokingTimerTaskFactoryBean"));
    private static final DomNodeTransformer TARGET_CLASS_SCHEMA = new CompositeNodeTransformer(new ChildNodeCollector("property")).add(new AttributeNameFilter("name", "targetClass")).add(new NamedAttributeCollector("value"));
    private static final DomNodeTransformer TARGET_METHOD_SCHEMA = new CompositeNodeTransformer(new ChildNodeCollector("property")).add(new AttributeNameFilter("name", "targetMethod")).add(new NamedAttributeCollector("value"));
    private static final DomNodeTransformer ARGUMENTS_SCHEMA = new CompositeNodeTransformer(new ChildNodeCollector("property")).add(new AttributeNameFilter("name", "arguments"));
    private static final DomNodeTransformer REMOTING_EXPORTER_SCHEMA = new CompositeNodeTransformer(new CompositeNodeCollector(new AttributeNameFilter("class", "org.springframework.remoting.rmi.RmiServiceExporter")).add(new AttributeNameFilter("class", "org.springframework.remoting.rmi.RmiProxyFactoryBean")).add(new AttributeNameFilter("class", "org.springframework.remoting.caucho.HessianServiceExporter")).add(new AttributeNameFilter("class", "org.springframework.remoting.caucho.HessianProxyFactoryBean")).add(new AttributeNameFilter("class", "org.springframework.remoting.caucho.BurlapServiceExporter")).add(new AttributeNameFilter("class", "org.springframework.remoting.caucho.BurlapProxyFactoryBean")).add(new AttributeNameFilter("class", "org.springframework.remoting.httpinvoker.HttpInvokerServiceExporter")).add(new AttributeNameFilter("class", "org.springframework.remoting.httpinvoker.HttpInvokerProxyFactoryBean")).add(new AttributeNameFilter("class", "org.springframework.remoting.jaxrpc.JaxRpcPortProxyFactoryBean"))).add(new ChildNodeCollector("property")).add(new CompositeNodeCollector(new AttributeNameFilter("name", "serviceInterface")).add(new AttributeNameFilter("name", "portInterface"))).add(new NamedAttributeCollector("value"));
    private static final DomNodeTransformer JOB_DETAIL_SCHEMA = new CompositeNodeTransformer(new AttributeNameFilter("class", "org.springframework.scheduling.quartz.JobDetailBean")).add(new ChildNodeCollector("property")).add(new AttributeNameFilter("name", "jobClass")).add(new NamedAttributeCollector("value"));
    private static final DomNodeTransformer VALUE_SCHEMA = new CompositeNodeTransformer(new CompositeNodeCollector(new ChildNodeCollector("property")).add(new ChildNodeCollector("constructor-arg"))).add(new NamedAttributeCollector("value"));
    private static final DomNodeTransformer VALUE_TEXT_SCHEMA = new CompositeNodeTransformer(new CompositeNodeCollector(new ChildNodeCollector("property")).add(new ChildNodeCollector("constructor-arg"))).add(new ChildNodeCollector("value"));
    private static final DomNodeTransformer COLLECTION_VALUE_SCHEMA = new CompositeNodeTransformer(new CompositeNodeCollector(new ChildNodeCollector("property")).add(new ChildNodeCollector("constructor-arg"))).add(new CompositeNodeCollector(new ChildNodeCollector("list")).add(new ChildNodeCollector("set")).add(new ChildNodeCollector("array"))).add(new ChildNodeCollector("value"));
    private static final DomNodeTransformer REPLACED_METHOD_SCHEMA = new CompositeNodeTransformer(new ChildNodeCollector("replaced-method")).add(new ChildNodeCollector("arg-type"));
    private static final DomNodeTransformer MAP_ENTRY_SCHEMA = new CompositeNodeTransformer(new CompositeNodeCollector(new ChildNodeCollector("property")).add(new ChildNodeCollector("constructor-arg"))).add(new ChildNodeCollector("map")).add(new ChildNodeCollector("entry"));
    private static final DomNodeTransformer PROPERTIES_SCHEMA = new CompositeNodeTransformer(new CompositeNodeCollector(new ChildNodeCollector("property")).add(new ChildNodeCollector("constructor-arg"))).add(new ChildNodeCollector("props")).add(new ChildNodeCollector("prop"));
    private static final DomNodeTransformer PROPERTY_NAME_SCHEMA = new CompositeNodeTransformer(new ChildNodeCollector("property")).add(new NamedAttributeCollector("name"));
    private static final DomNodeTransformer METHOD_NAME_SCHEMA = new CompositeNodeTransformer(new CompositeNodeCollector(new ChildNodeCollector("lookup-method")).add(new ChildNodeCollector("replaced-method"))).add(new NamedAttributeCollector("name"));
    private static final DomNodeTransformer STATIC_FIELD_SCHEMA = new CompositeNodeTransformer(new ChildNodeCollector("property")).add(new ChildNodeCollector("constant")).add(new NamedAttributeCollector("static-field"));

    public SpringBeanScanner(ClassRepository param1, LogPrintStream param2) {
        super(param1, param2);
    }

    @Override
    public void normalize() {
        Element v1 = this.document.getDocumentElement();
        this.recordDefaultMethod(v1.getAttributeNode("default-init-method"));
        this.recordDefaultMethod(v1.getAttributeNode("default-destroy-method"));
        List<Node> v2 = DomTreeHelper.findMatchingElements(this.document, BEAN_ELEMENT);
        Iterator<Node> v3 = v2.iterator();
        while (true) {
            if (!v3.hasNext()) {
                this.registerBeans(CONSTRUCTOR_ARG_SCHEMA.filterAttributes(v2));
                this.registerBeans(REQUIRED_BEAN_PROPERTY_SCHEMA.filterAttributes(v2));
                this.registerBeans(REMOTING_EXPORTER_SCHEMA.filterAttributes(v2));
                this.scanFieldFactoryBeans(FIELD_FACTORY_BEAN_SCHEMA.filterAttributes(v2));
                this.scanMethodFactoryBeans(METHOD_FACTORY_BEAN_SCHEMA.filterAttributes(v2));
                this.registerBeans(JOB_DETAIL_SCHEMA.filterAttributes(v2));
                this.rewriteElements(ANNOTATED_CLASSES_SCHEMA.filterAttributes(v2));
                this.registerBeans(DomTreeHelper.findMatchingElements(this.document, JNDI_LOOKUP_SCHEMA));
                this.registerBeans(DomTreeHelper.findMatchingElements(this.document, DATASOURCE_SCHEMA));
                this.scanConstructorArgumentValues(VALUE_SCHEMA.filterAttributes(v2));
                this.scanTextReferences(VALUE_TEXT_SCHEMA.filterAttributes(v2));
                this.scanTextReferences(COLLECTION_VALUE_SCHEMA.filterAttributes(v2));
                this.scanMapEntries(MAP_ENTRY_SCHEMA.filterAttributes(v2));
                this.scanProperties(PROPERTIES_SCHEMA.filterAttributes(v2));
                this.scanMapReferences(REPLACED_METHOD_SCHEMA.filterAttributes(v2));
                this.scanStaticFieldReferences(STATIC_FIELD_SCHEMA.filterAttributes(v2));
                return;
            }
            Node v4 = v3.next();
            this.scanBeanElement((Element)v4);
        }
    }

    private final void scanBeanElement(Element param1) {
        Attr v2 = param1.getAttributeNode("class");
        if (v2 != null) {
            String v4;
            ClassInfo v3 = this.resolveBeanReference(v2);
            v4 = v3.getSimpleName();
            if (v3 == null) return;
            SpringBeanRenameRegistry.addRename(this.path, v4, !v4.equals(SpringBeanScanner.rewriteElement((ClassInfo)v3)));
            Attr v5 = param1.getAttributeNode("factory-bean");
            Attr v6 = param1.getAttributeNode("factory-method");
            if (v6 == null || v5 == null) {
                // empty if block
            }
            this.replaceMethodReferences(v3, "()V", DomTreeHelper.collectMatchingNodes(param1, LIFECYCLE_METHOD_SCHEMA));
            this.replaceMethodReferences(v3, "**", DomTreeHelper.collectMatchingNodes(param1, FACTORY_METHOD_SCHEMA));
            this.replaceMethodReferences(v3, "**", DomTreeHelper.collectMatchingNodes(param1, METHOD_NAME_SCHEMA));
            FeatureOptions v7 = SpringBeanRenameRegistry.getConfig(v3.getSimpleName());
            if (v7 == null) return;
            if (!v7.isAllowAll()) return;
            this.markReferencedMethods(DomTreeHelper.collectMatchingNodes(param1, PROPERTY_NAME_SCHEMA));
            return;
        }
        Attr v3 = param1.getAttributeNode("abstract");
        Attr v4 = param1.getAttributeNode("parent");
        if (v3 == null || !v3.getValue().toLowerCase().equals("true")) {
            if (v4 == null) return;
        }
        this.markReferencedMethods(DomTreeHelper.collectMatchingNodes(param1, LIFECYCLE_METHOD_SCHEMA));
        this.markReferencedMethods(DomTreeHelper.collectMatchingNodes(param1, FACTORY_METHOD_SCHEMA));
        this.markReferencedMethods(DomTreeHelper.collectMatchingNodes(param1, METHOD_NAME_SCHEMA));
        this.markReferencedMethods(DomTreeHelper.collectMatchingNodes(param1, PROPERTY_NAME_SCHEMA));
    }

    private final void replaceMethodReferences(ClassInfo param1, String param2, List<Node> param3) {
        Iterator<Node> v4 = param3.iterator();
        while (v4.hasNext()) {
            Attr v5 = (Attr)v4.next();
            v5.setValue(this.getAttributeValue(param1, v5.getValue(), param2));
        }
        return;
    }

    private final void registerBeans(List<Node> param1) {
        Iterator<Node> v2 = param1.iterator();
        while (v2.hasNext()) {
            Node v3 = v2.next();
            this.resolveBeanReference((Attr)v3);
        }
        return;
    }

    private final ClassInfo resolveBeanReference(Attr param1) {
        ClassInfo v2 = null;
        if (param1 != null && (v2 = this.rewriteDocument(param1.getValue())) != null) {
            param1.setValue(SpringBeanScanner.rewriteElement((ClassInfo)v2));
        }
        return v2;
    }

    private final void scanConstructorArgumentValues(List<Node> param1) {
        Iterator<Node> v2 = param1.iterator();
        while (v2.hasNext()) {
            Node v3 = v2.next();
            this.resolveParentBeanReference((Attr)v3);
        }
        return;
    }

    private final ClassInfo resolveParentBeanReference(Attr param1) {
        String v3;
        ClassInfo v2 = null;
        if (param1 != null && this.matchesClassName(v3 = param1.getValue())) {
            v2 = this.rewriteDocument(v3);
            if (v2 != null) {
                param1.setValue(SpringBeanScanner.rewriteElement((ClassInfo)v2));
            } else {
                int v4 = v3.lastIndexOf(46);
                v2 = this.rewriteDocument(v3.substring(0, v4));
                if (v2 != null) {
                    SpringBeanScanner.rewriteElement((ClassInfo)v2);
                    String v5 = v3.substring(v4 + 1);
                    ObfuscationRule v6 = v2.findMethodByName(v5);
                    if (v6 != null) {
                        param1.setValue(SpringBeanScanner.rewriteElement((ClassInfo)v2) + "." + SpringBeanScanner.getDottedName((ObfuscationRule)v6));
                    }
                }
            }
        }
        return v2;
    }

    private final void markReferencedMethods(List<Node> param1) {
        Iterator<Node> v2 = param1.iterator();
        while (v2.hasNext()) {
            Node v3 = v2.next();
            this.recordDefaultMethod((Attr)v3);
        }
        return;
    }

    private final void recordDefaultMethod(Attr param1) {
        if (param1 == null) return;
        String v2 = param1.getValue();
        String v3 = SpringBeanRenameRegistry.flipCase(v2);
        if (v3 != null) {
            param1.setValue(v3);
            return;
        }
        if (v2.indexOf(46) <= -1) return;
        String[] v4 = v2.split("\\.");
        StringBuffer v5 = new StringBuffer();
        for (String v8 : v4) {
            v3 = SpringBeanRenameRegistry.flipCase(v8);
            v5.append(v3 != null ? v3 : v8).append('.');
        }
        if (v5.length() > 0) {
            v5.deleteCharAt(v5.length() - 1);
        }
        param1.setValue(v5.toString());
    }

   public void scanMapReferences(List<Node> param1) {
      for (Object v3 : param1) {
         var v4 = (Element)v3;
         var v5 = v4.getAttributeNode("match");
         if (v5 != null) {
            this.resolveParentBeanReference(v5);
         }

         this.resolveBeanElement(v4);
      }
   }

    public void scanTextReferences(List<Node> param1) {
        Iterator<Node> v2 = param1.iterator();
        while (v2.hasNext()) {
            Node v3 = v2.next();
            this.resolveBeanElement((Element)v3);
        }
        return;
    }

    private final ClassInfo resolveBeanElement(Element param1) {
        String v4;
        Node v3;
        ClassInfo v2 = null;
        if (param1 != null && (v3 = DomTreeHelper.normalizeElement(param1)) != null && this.matchesClassName(v4 = v3.getNodeValue().trim())) {
            v2 = this.rewriteDocument(v4);
            if (v2 != null) {
                v3.setNodeValue(SpringBeanScanner.rewriteElement((ClassInfo)v2));
            } else {
                int v5 = v4.lastIndexOf(46);
                v2 = this.rewriteDocument(v4.substring(0, v5));
                if (v2 != null) {
                    SpringBeanScanner.rewriteElement((ClassInfo)v2);
                    String v6 = v4.substring(v5 + 1);
                    ObfuscationRule v7 = v2.findMethodByName(v6);
                    if (v7 != null) {
                        v3.setNodeValue(SpringBeanScanner.rewriteElement((ClassInfo)v2) + "." + SpringBeanScanner.getDottedName((ObfuscationRule)v7));
                    }
                }
            }
        }
        return v2;
    }

    private final void scanMapEntries(List<Node> param1) {
        Iterator<Node> v2 = param1.iterator();
        while (v2.hasNext()) {
            Node v3 = v2.next();
            this.scanPropertyElement((Element)v3);
        }
        return;
    }

    private final void scanPropertyElement(Element param1) {
        if (param1 != null) {
            String v5;
            ClassInfo v2;
            Object v4;
            Attr v3 = param1.getAttributeNode("key");
            if (v3 != null && this.matchesClassName((String)(v4 = v3.getValue())) && (v2 = this.rewriteDocument((String)v4)) != null) {
                v3.setValue(SpringBeanScanner.rewriteElement((ClassInfo)v2));
            }
            Attr v6 = param1.getAttributeNode("value");
            if (v6 != null && this.matchesClassName(v5 = v6.getValue()) && (v2 = this.rewriteDocument(v5)) != null) {
                v6.setValue(SpringBeanScanner.rewriteElement((ClassInfo)v2));
            }
        }
    }

    private final void scanProperties(List<Node> param1) {
        Iterator<Node> v2 = param1.iterator();
        while (v2.hasNext()) {
            Node v3 = v2.next();
            this.scanPropertyValueElement((Element)v3);
        }
        return;
    }

    private final void scanPropertyValueElement(Element param1) {
        if (param1 != null) {
            String v5;
            ClassInfo v2;
            Object v4;
            Attr v3 = param1.getAttributeNode("key");
            if (v3 != null && this.matchesClassName((String)(v4 = v3.getValue())) && (v2 = this.rewriteDocument((String)v4)) != null) {
                v3.setValue(SpringBeanScanner.rewriteElement((ClassInfo)v2));
            }
            Node v6 = DomTreeHelper.normalizeElement(param1);
            if (v6 != null && this.matchesClassName(v5 = v6.getNodeValue().trim()) && (v2 = this.rewriteDocument(v5)) != null) {
                v6.setNodeValue(SpringBeanScanner.rewriteElement((ClassInfo)v2));
            }
        }
    }

    private final boolean matchesClassName(String param1) {
        if (param1 == null) return false;
        if (param1.indexOf(46) == -1) return false;
        return true;
    }

    private final void scanStaticFieldReferences(List<Node> param1) {
        for (Node v3 : param1) {
            this.recordStaticFieldAttribute((Attr)v3);
        }
    }

    private final void recordStaticFieldAttribute(Attr param1) {
        String v4;
        ClassInfo v5;
        String v2;
        int v3;
        if (param1 != null && (v3 = (v2 = param1.getValue()).lastIndexOf(46)) >= 0 && (v5 = this.rewriteDocument(v4 = v2.substring(0, v3))) != null) {
            v4 = SpringBeanScanner.rewriteElement((ClassInfo)v5);
            String v6 = v2.substring(v3 + 1);
            ObfuscationRule v7 = v5.findMethodByName(v6);
            if (v7 != null) {
                param1.setValue(v4 + "." + SpringBeanScanner.getDottedName((ObfuscationRule)v7));
            }
        }
    }

    private final void scanMethodFactoryBeans(List<Node> param1) {
        Iterator<Node> v2 = param1.iterator();
        block0: while (v2.hasNext()) {
            Attr v7;
            ClassInfo v6;
            Node v3 = v2.next();
            Element v4 = (Element)v3;
            Attr v5 = (Attr)DomTreeHelper.replaceNode(v4, TARGET_CLASS_SCHEMA);
            if (v5 == null || (v6 = this.resolveBeanReference(v5)) == null || (v7 = (Attr)DomTreeHelper.replaceNode(v4, TARGET_METHOD_SCHEMA)) == null) continue;
            boolean v8 = DomTreeHelper.collectMatchingNodes(v4, ARGUMENTS_SCHEMA).isEmpty();
            List<BytecodeMethodModel> v9 = v6.findFieldsByName(v7.getNodeValue());
            Iterator<BytecodeMethodModel> v10 = v9.iterator();
            boolean bl = true;
            do {
                if (bl && !(bl = false) && true) continue;
                BytecodeMethodModel v11 = v10.next();
                if (v8 == !v11.getDescriptorText().startsWith("()")) continue;
                v7.setValue(SpringBeanScanner.getDottedName((BytecodeMethodModel)v11));
                continue block0;
            } while (v10.hasNext());
        }
        return;
    }

    private final void scanFieldFactoryBeans(List<Node> param1) {
        Iterator<Node> v2 = param1.iterator();
        while (v2.hasNext()) {
            Node v3 = v2.next();
            this.scanChildNode(v3);
        }
        return;
    }

    private final void scanChildNode(Node param1) {
        String v8;
        String v7;
        Node v6;
        this.recordStaticFieldAttribute((Attr)param1.getAttributes().getNamedItem("id"));
        NodeList v2 = param1.getChildNodes();
        Node v3 = null;
        Node v4 = null;
        for (int v5 = 0; v5 < v2.getLength(); ++v5) {
            v6 = v2.item(v5);
            v7 = v6.getNodeName();
            if (!((String)v7).equals("property")) continue;
            v8 = this.getAttribute(v6.getAttributes(), "name");
            if ("targetClass".equals(v8)) {
                v3 = v6;
                continue;
            }
            if (!"targetField".equals(v8)) continue;
            v4 = v6;
        }
        if (v3 != null && v4 != null) {
            String v5 = this.getValue(v3);
            String v10 = this.getValue(v4);
            ClassInfo v11 = this.rewriteDocument(v5);
            if (v11 != null) {
                ObfuscationRule v9;
                v8 = v11.getPackageName();
                if (v8 != null) {
                    this.setValue(v3, v8);
                }
                if ((v9 = v11.findMethodByName(v10)) != null && (v8 = v9.getRenamedName()) != null) {
                    this.setValue(v4, v8);
                }
            }
        }
    }
}

