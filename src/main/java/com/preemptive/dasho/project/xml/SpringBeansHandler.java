package com.preemptive.dasho.project.xml;

import com.preemptive.dasho.bytecode.model.ClassName;
import com.preemptive.dasho.project.rules.ConfigurableNode;
import com.preemptive.dasho.project.rules.EntryPoint;
import com.preemptive.dasho.project.rules.EntryPointType;
import com.preemptive.dasho.bytecode.model.FieldReferenceItem;
import com.preemptive.dasho.bytecode.attributes.MethodParameters;
import com.preemptive.dasho.support.http.RequestConfigBuilder;
import com.preemptive.dasho.project.rules.RuleKind;
import com.preemptive.dasho.support.text.StringUtils;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Properties;
import java.util.Set;
import java.util.Stack;
import org.xml.sax.Attributes;
import org.xml.sax.SAXException;

public final class SpringBeansHandler
extends ProjectXmlHandler {
    private static final String[] PROPERTY_PATH = new String[]{"bean", "property"};
    private static final String[] LOOKUP_METHOD_PATH = new String[]{"bean", "lookup-method"};
    private static final String[] REPLACED_METHOD_PATH = new String[]{"bean", "replaced-method"};
    private String defaultInitMethod;
    private String defaultDestroyMethod;
    private final Stack<BeanFrame> beanStack = new Stack();
    private String currentBeanName;
    private final HashMap<String, String> methodOverrides = new HashMap();

    public SpringBeansHandler(XmlDocument param1) {
        super(param1);
    }

    @Override
    public void startElement(String param1, String param2, String param3, Attributes param4) throws SAXException {
        super.startElement(param1, param2, param3, param4);
        if (param1 == null || param1.equals("http://www.springframework.org/schema/beans")) {
            if (param2.equals("beans")) {
                this.defaultInitMethod = SpringBeansHandler.getAttribute((Attributes)param4, (String)"default-init-method");
                this.defaultDestroyMethod = SpringBeansHandler.getAttribute((Attributes)param4, (String)"default-destroy-method");
                return;
            }
            if (param2.equals("bean")) {
                BeanFrame v5 = new BeanFrame(param1, param3);
                v5.stringField = SpringBeansHandler.getAttribute((Attributes)param4, (String)"id");
                v5.className = SpringBeansHandler.getAttribute((Attributes)param4, (String)"class");
                v5.initMethod = SpringBeansHandler.getAttribute((Attributes)param4, (String)"factory-bean");
                v5.destroyMethod = SpringBeansHandler.getAttribute((Attributes)param4, (String)"factory-method");
                v5.lazyInit = SpringBeansHandler.getAttribute((Attributes)param4, (String)"init-method");
                v5.parent = SpringBeansHandler.getAttribute((Attributes)param4, (String)"destroy-method");
                this.beanStack.push(v5);
                if (v5.stringField != null) {
                    this.methodOverrides.put(v5.stringField, v5.className);
                }
                return;
            }
            if (SpringBeansHandler.isAnyMissing((Stack)this.elementStack, (String[])PROPERTY_PATH)) {
                this.currentBeanName = SpringBeansHandler.getAttribute((Attributes)param4, (String)"name");
                BeanFrame v5 = this.beanStack.peek();
                String v6 = SpringBeansHandler.getAttribute((Attributes)param4, (String)"value");
                if (v6 == null) {
                    v6 = SpringBeansHandler.getAttribute((Attributes)param4, (String)"ref");
                }
                v5.putOverride(this.currentBeanName, v6);
                return;
            }
            if (SpringBeansHandler.isAnyMissing((Stack)this.elementStack, (String[])LOOKUP_METHOD_PATH) || SpringBeansHandler.isAnyMissing((Stack)this.elementStack, (String[])REPLACED_METHOD_PATH)) {
                BeanFrame v5 = this.beanStack.peek();
                String v6 = SpringBeansHandler.getAttribute((Attributes)param4, (String)"name");
                if (v6 != null) {
                    v5.removeOverride(v6);
                }
            }
            return;
        }
        if ("http://www.springframework.org/schema/util".equals(param1)) {
            if (param2.equals("constant")) {
                this.addBean(SpringBeansHandler.getAttribute((Attributes)param4, (String)"static-field"));
            }
        } else if ("http://www.springframework.org/schema/jee".equals(param1)) {
            if (param2.equals("jndi-lookup") || param2.equals("local-slsb") || param2.equals("remote-slsb")) {
                BeanFrame v5 = new BeanFrame(param1, param3);
                for (int v6 = 0; v6 < param4.getLength(); ++v6) {
                    v5.putOverride(param4.getLocalName(v6), param4.getValue(v6));
                }
                this.beanStack.push(v5);
            }
            return;
        }
    }

    @Override
    public void finish() {
        BeanFrame v22 = this.beanStack.peek();
        String v3;
        String v1 = (String)this.elementStack.peek();
        if (v1.equals("bean")) {
            if (v22.className != null && !v22.className.startsWith("java.")) {
                if (v22.className.startsWith("org.springframework.")) {
                    this.registerProperty(v22);
                } else {
                    this.registerLookupMethod(v22);
                }
            }
            return;
        }
        if (v1.equals("jndi-lookup") || v1.equals("local-slsb") || v1.equals("remote-slsb")) {
            this.registerReplacedMethod(v22.getOverride("expected-type"));
            this.registerReplacedMethod(v22.getOverride("proxy-interface"));
            this.popElement(v22.getOverride("business-interface"));
            this.popElement(v22.getOverride("home-interface"));
            return;
        }
        if (v1.equals("value") && !this.beanStack.isEmpty() && this.currentBeanName != null && ((v3 = (v22 = this.beanStack.peek()).getOverride(this.currentBeanName)) == null || "".equals(v3))) {
            v22.putOverride(this.currentBeanName, this.getElementName());
        }
    }

    private final void registerProperty(BeanFrame param1) {
        if (param1.className.equals("org.springframework.beans.factory.annotation.RequiredAnnotationBeanPostProcessor")) {
            this.registerReplacedMethod(param1.getOverride("requiredAnnotationType"));
            return;
        }
        if (param1.className.endsWith("org.springframework.beans.factory.config.FieldRetrievingFactoryBean")) {
            this.addBean(param1.stringField);
            this.addBean(param1.getOverride("staticField"));
            this.pushElement(param1);
        }
        if (param1.className.equals("org.springframework.jndi.JndiObjectFactoryBean")) {
            this.registerReplacedMethod(param1.getOverride("expectedType"));
            this.registerReplacedMethod(param1.getOverride("proxyInterface"));
            return;
        }
        if (param1.className.equals("org.springframework.ejb.access.LocalStatelessSessionProxyFactoryBean")) {
            this.registerReplacedMethod(param1.getOverride("businessInterface"));
            return;
        }
        if (param1.className.equals("org.springframework.ejb.access.SimpleRemoteStatelessSessionProxyFactoryBean")) {
            this.registerReplacedMethod(param1.getOverride("businessInterface"));
            this.registerReplacedMethod(param1.getOverride("homeInterface"));
            return;
        }
        if (param1.className.equals("org.springframework.beans.factory.config.MethodInvokingFactoryBean") || param1.className.equals("org.springframework.scheduling.quartz.MethodInvokingJobDetailFactoryBean") || param1.className.equals("org.springframework.scheduling.timer.MethodInvokingTimerTaskFactoryBean")) {
            String v32 = null;
            String v2 = param1.getOverride("targetClass");
            if (v2 == null && (v32 = param1.getOverride("targetObject")) != null) {
                v2 = this.methodOverrides.get(v32);
            }
            if (v2 != null) {
                this.addMethodRule(v2, "public", param1.getOverride("targetMethod"), v32 != null ? MethodParameters.PRIMITIVE : MethodParameters.EMPTY, true, v32 == null, RuleKind.INJECTION_RULE);
            }
            return;
        }
        if (param1.className.equals("org.springframework.remoting.rmi.RmiServiceExporter") || param1.className.equals("org.springframework.remoting.rmi.RmiProxyFactoryBean") || param1.className.equals("org.springframework.remoting.caucho.HessianServiceExporter") || param1.className.equals("org.springframework.remoting.caucho.HessianProxyFactoryBean") || param1.className.equals("org.springframework.remoting.caucho.BurlapServiceExporter") || param1.className.equals("org.springframework.remoting.caucho.BurlapProxyFactoryBean") || param1.className.equals("org.springframework.remoting.httpinvoker.HttpInvokerServiceExporter") || param1.className.equals("org.springframework.remoting.httpinvoker.HttpInvokerProxyFactoryBean") || param1.className.equals("org.springframework.remoting.jaxrpc.JaxRpcPortProxyFactoryBean")) {
            this.registerReplacedMethod(param1.getOverride("serviceInterface"));
            this.registerReplacedMethod(param1.getOverride("portInterface"));
            return;
        }
        if (param1.className.equals("org.springframework.scheduling.quartz.JobDetailBean")) {
            this.registerReplacedMethod(param1.getOverride("jobClass"));
            return;
        }
    }

    private final void registerLookupMethod(BeanFrame param1) {
        StringBuffer v2 = new StringBuffer();
        v2.append(this.resolveMethodName(param1.lazyInit, this.defaultInitMethod));
        v2.append(',').append(this.resolveMethodName(param1.parent, this.defaultDestroyMethod));
        String v3 = "";
        if (param1.destroyMethod != null && param1.initMethod == null) {
            v3 = param1.destroyMethod;
        }
        v2.append(',').append(v3);
        for (String v5 : param1.getOverrideNames()) {
            v2.append(',').append(v5);
        }
        this.addComment(new EntryPoint(param1.className, null, null, false, true, true, true, v2.toString(), true));
    }

    private final String resolveMethodName(String param1, String param2) {
        if (param1 != null) {
            return param1;
        }
        if (param2 != null) {
            return param2;
        }
        return "";
    }

    private final void addBean(String param1) {
        if (param1 == null) {
            return;
        }
        int v2 = param1.lastIndexOf(46);
        if (v2 >= 0 && v2 < param1.length() - 1) {
            String v3 = StringUtils.reverse(param1.substring(0, v2));
            String v4 = StringUtils.reverse(param1.substring(v2 + 1));
            if (v3 == null || v4 == null) {
                return;
            }
            ClassName v5 = new ClassName(v3);
            ConfigurableNode v6 = new RequestConfigBuilder().setRoute(v5).withPathAsHeader(v4).withHeaderAsAddress(RuleKind.INJECTION_RULE);
            this.addInclude((FieldReferenceItem)v6.build());
        }
    }

    private final void pushElement(BeanFrame param1) {
        String v2 = StringUtils.reverse(param1.getOverride("targetClass"));
        String v3 = StringUtils.reverse(param1.getOverride("targetField"));
        if (v2 != null && v3 != null) {
            ConfigurableNode v4 = new RequestConfigBuilder().setRoute(new ClassName(v2)).withPathAsHeader(v3).withHeaderAsAddress(RuleKind.INJECTION_RULE);
            this.addInclude((FieldReferenceItem)v4.build());
        }
    }

    private final void registerReplacedMethod(String param1) {
        if (param1 != null && !param1.startsWith("java.") && !param1.startsWith("javax.")) {
            this.addDirective(param1, EntryPointType.PUBLIC_MEMBER_CLASS, true, RuleKind.INJECTION_RULE);
        }
    }

    private final void popElement(String param1) {
        if (param1 != null) {
            this.addDirective(param1, EntryPointType.ENTERPRISE_JAVA_BEAN, true, RuleKind.INJECTION_RULE);
        }
    }

    private static class BeanFrame {
        public final String ELEMENT_NAMESPACE;
        public final String ELEMENT_NAME;
        public String stringField;
        public String className;
        public String initMethod;
        public String destroyMethod;
        public String lazyInit;
        public String parent;
        private Set<String> overrideNames = new HashSet<String>();
        private final Properties attributes = new Properties();

        public BeanFrame(String param1, String param2) {
            this.ELEMENT_NAMESPACE = param1;
            this.ELEMENT_NAME = param2;
        }

        public final void putOverride(String param1, String param2) {
            if (param1 != null && param1.length() > 0) {
                this.attributes.setProperty(param1, param2 == null ? "" : param2);
            }
        }

        public final String getOverride(String param1) {
            if (param1 == null) {
                return null;
            }
            return this.attributes.getProperty(param1);
        }

        public final void removeOverride(String param1) {
            this.overrideNames.add(param1);
        }

        public final Set<String> getOverrideNames() {
            return this.overrideNames;
        }
    }
}
