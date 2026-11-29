package com.preemptive.dasho;

import com.preemptive.dasho.AnnotationValueCollector;
import com.preemptive.dasho.ClassMemberRegistry;
import com.preemptive.dasho.ClassName;
import com.preemptive.dasho.EntryPointType;
import com.preemptive.dasho.MemberType;
import com.preemptive.dasho.MethodParameters;
import com.preemptive.dasho.RuleKind;
import com.preemptive.dasho.XmlDocument;
import java.util.Set;
import java.util.TreeSet;
import org.objectweb.asm.AnnotationVisitor;
import org.objectweb.asm.Attribute;
import org.objectweb.asm.ClassVisitor;
import org.objectweb.asm.FieldVisitor;
import org.objectweb.asm.MethodVisitor;

public class ClassReferenceCollector2
extends ClassVisitor {
    public static final MethodParameters INSTRUMENTATION_CLASSES = MethodParameters.parseReturnType("java.lang.String,java.lang.instrument.Instrumentation");
    public static final MethodParameters STRING_CLASS_NAME = MethodParameters.parseReturnType("java.lang.String");
    private static final MethodParameters JCOMPONENT_CLASS_NAME = MethodParameters.parseReturnType("javax.swing.JComponent");
    private final XmlDocument typeRegistry;
    private static final TreeSet<String> TYPE_DESCRIPTORS = new TreeSet();
    private static final TreeSet<String> METHOD_DESCRIPTORS;
    private static final TreeSet<String> FIELD_DESCRIPTORS;
    private static final TreeSet<String> ANNOTATION_DESCRIPTORS;
    private static final TreeSet<String> EXCEPTION_DESCRIPTORS;
    private static final TreeSet<String> SUPERCLASS_NAMES;
    private static final TreeSet<String> INTERFACE_NAMES;
    private static final TreeSet<String> SIGNATURE_PARTS;
    private static final TreeSet<String> INNER_CLASS_NAMES;
    private ClassName className;
    private String sourceFile;
    private String[] interfaces;
    private boolean isInterface;
    private final ClassMemberRegistry typeReferences;
    private final MethodVisitor methodVisitor = new MethodVisitor(589824){

        @Override
        public AnnotationVisitor visitAnnotation(String param12, boolean param2) {
            ClassReferenceCollector2.this.typeReferences.addMember(ClassName.fromDescriptor(param12), ClassReferenceCollector2.this.className, MemberType.Methods);
            return new AnnotationValueCollector(param1 -> ClassReferenceCollector2.this.typeReferences.addMember(ClassName.fromDescriptor(param1), ClassReferenceCollector2.this.className, MemberType.Methods));
        }

        @Override
        public void visitMethodInsn(int param1, String param2, String param3, String param4, boolean param5) {
            if (param2.charAt(0) == '[') {
                ClassReferenceCollector2.this.typeRegistry.appendText(param2);
            } else {
                ClassReferenceCollector2.this.typeRegistry.addAttributeName(param2);
            }
            super.visitMethodInsn(param1, param2, param3, param4, param5);
        }
    };
    private final FieldVisitor fieldVisitor = new FieldVisitor(589824){

        @Override
        public AnnotationVisitor visitAnnotation(String param12, boolean param2) {
            ClassReferenceCollector2.this.typeReferences.addMember(ClassName.fromDescriptor(param12), ClassReferenceCollector2.this.className, MemberType.Fields);
            return new AnnotationValueCollector(param1 -> ClassReferenceCollector2.this.typeReferences.addMember(ClassName.fromDescriptor(param1), ClassReferenceCollector2.this.className, MemberType.Fields));
        }

        @Override
        public void visitAttribute(Attribute param1) {
        }

        @Override
        public void visitEnd() {
        }
    };

    private static boolean shouldSkipMethod(int param0) {
        return (param0 & 1) != 0;
    }

    private static boolean shouldSkipField(int param0) {
        return (param0 & 2) != 0;
    }

    private static boolean shouldSkipAnnotation(int param0) {
        return (param0 & 8) != 0;
    }

    private static boolean shouldSkipClass(int param0) {
        return (param0 & 0x10) != 0;
    }

    public ClassReferenceCollector2(XmlDocument param1, ClassMemberRegistry param2) {
        super(589824);
        this.typeRegistry = param1;
        this.typeReferences = param2;
    }

    @Override
    public void visit(int param1, int param2, String param3, String param4, String param5, String[] param6) {
        this.className = new ClassName(param3);
        this.sourceFile = param5;
        if (this.interfaces == null) {
            this.interfaces = null;
        } else {
            this.interfaces = new String[param6.length];
            System.arraycopy(this.interfaces, 0, this.interfaces, 0, param6.length);
        }
        this.isInterface = ClassReferenceCollector2.shouldSkipMethod(param2);
        this.typeRegistry.removeAttributeName(param3);
        this.typeRegistry.addAttributeName(this.sourceFile);
        this.typeRegistry.setChildNames(this.interfaces);
        if (param3.equals("com/android/vending/licensing/ILicensingService")) {
            this.typeRegistry.parseFromUrl(param3, EntryPointType.PUBLIC_MEMBER_CLASS, false, RuleKind.CLASS_RULE);
            return;
        }
        this.typeRegistry.setText(param4);
        if (ClassReferenceCollector2.addTypeReference(this.sourceFile, TYPE_DESCRIPTORS)) {
            this.typeRegistry.parseFromUrl(param3, EntryPointType.APPLET_CLASS, false, RuleKind.APPLET_RULE);
            return;
        }
        if (ClassReferenceCollector2.addTypeReference(this.sourceFile, METHOD_DESCRIPTORS)) {
            this.typeRegistry.parseFromUrl(param3, EntryPointType.MIDLET_CLASS, false, RuleKind.MIDLET_RULE);
            return;
        }
        if (ClassReferenceCollector2.addTypeReferences(this.interfaces, ANNOTATION_DESCRIPTORS) || ClassReferenceCollector2.addTypeReference(this.sourceFile, EXCEPTION_DESCRIPTORS)) {
            this.typeRegistry.parseFromUrl(param3, EntryPointType.SERVLET_CLASS, false, RuleKind.SERVLET_RULE);
            return;
        }
        if (ClassReferenceCollector2.addTypeReferences(this.interfaces, INTERFACE_NAMES)) {
            this.typeRegistry.parseFromUrl(param3, EntryPointType.ENTERPRISE_JAVA_BEAN, false, RuleKind.EJB_RULE);
            return;
        }
        if (ClassReferenceCollector2.addTypeReferences(this.interfaces, SIGNATURE_PARTS) || ClassReferenceCollector2.addTypeReference(this.sourceFile, INNER_CLASS_NAMES)) {
            this.typeRegistry.parseFromUrl(param3, EntryPointType.PUBLIC_MEMBER_CLASS, false, RuleKind.CLASS_MEMBER_RULE);
        }
    }

    private static boolean addTypeReference(String param0, Set<String> param1) {
        return param0 != null && param1.contains(param0);
    }

    private static boolean addTypeReferences(String[] param0, Set<String> param1) {
        if (param0 != null && param0.length > 0) {
            for (String v4 : param0) {
                if (!param1.contains(v4)) continue;
                return true;
            }
        }
        return false;
    }

    private static boolean addDescriptorReferences(String[] param0, String param1) {
        if (param0 != null && param0.length > 0) {
            for (String v4 : param0) {
                if (!param1.equals(v4)) continue;
                return true;
            }
        }
        return false;
    }

    @Override
    public AnnotationVisitor visitAnnotation(String param12, boolean param2) {
        this.typeReferences.addMember(ClassName.fromDescriptor(param12), this.className, MemberType.Classes);
        return new AnnotationValueCollector(param1 -> this.typeReferences.addMember(ClassName.fromDescriptor(param1), this.className, MemberType.Classes));
    }

    @Override
    public FieldVisitor visitField(int param1, String param2, String param3, String param4, Object param5) {
        this.typeRegistry.appendText(param3);
        this.typeRegistry.appendText(param4);
        if (ClassReferenceCollector2.shouldSkipAnnotation(param1) && ClassReferenceCollector2.shouldSkipClass(param1)) {
            if (!param2.equals("serialVersionUID") || param3.equals("J")) {
                // empty if block
            }
            if (!param2.equals("serialPersistentFields") || param3.equals("[Ljava/io/ObjectStreamField;")) {
                // empty if block
            }
        }
        return this.fieldVisitor;
    }

    @Override
    public MethodVisitor visitMethod(int param1, String param2, String param3, String param4, String[] param5) {
        this.typeRegistry.setText(param3);
        this.typeRegistry.setText(param4);
        this.typeRegistry.setChildNames(param5);
        if (param2.equals("ejbFindByPrimaryKey") && param3.startsWith("(L") && !param3.startsWith("(Ljava/")) {
            this.typeRegistry.parseFromUrl(MethodParameters.parseParameters(param3).getParameters(), EntryPointType.PUBLIC_MEMBER_CLASS, false, RuleKind.EJB_RULE);
        }
        if (param2.equals("main") && param3.equals("([Ljava/lang/String;)V")) {
            if (this.isInterface && ClassReferenceCollector2.shouldSkipMethod(param1) && ClassReferenceCollector2.shouldSkipAnnotation(param1)) {
                this.typeRegistry.createEntryWithFlags(this.className.getDottedName(), "public static", param2, MethodParameters.OBJECT, false, false, RuleKind.ENTRY_POINT_RULE);
            } else {
                this.typeRegistry.createEntryWithFlags(this.className.getDottedName(), "", param2, MethodParameters.OBJECT, false, false, RuleKind.ENTRY_POINT_RULE);
            }
        } else if (param2.equals("main")) {
            this.typeRegistry.createEntryWithFlags(this.className.getDottedName(), "", param2, MethodParameters.ARRAY, false, false, RuleKind.ENTRY_POINT_RULE);
        }
        if (this.isInterface && (param2.equals("agentmain") || param2.equals("premain")) && ClassReferenceCollector2.shouldSkipMethod(param1) && ClassReferenceCollector2.shouldSkipAnnotation(param1)) {
            if (param3.equals("(Ljava/lang/String;Ljava/lang/instrument/Instrumentation;)V")) {
                this.typeRegistry.createEntryWithFlags(this.className.getDottedName(), "public static", param2, INSTRUMENTATION_CLASSES, false, false, RuleKind.ENTRY_POINT_RULE);
            }
            if (param3.equals("(Ljava/lang/String;)V")) {
                this.typeRegistry.createEntryWithFlags(this.className.getDottedName(), "public static", param2, STRING_CLASS_NAME, false, false, RuleKind.ENTRY_POINT_RULE);
            }
        }
        if (!ClassReferenceCollector2.shouldSkipField(param1) || !param2.equals("writeObject") && !param2.equals("readObject") || param3.equals("(Ljava/io/ObjectInputStream;)V")) {
            // empty if block
        }
        if (!param2.equals("writeReplace") && !param2.equals("readResolve") || param3.equals("()Ljava/lang/Object;")) {
            // empty if block
        }
        if ("javax/swing/plaf/ComponentUI".equals(this.sourceFile) && param2.equals("createUI") && ClassReferenceCollector2.shouldSkipMethod(param1) && ClassReferenceCollector2.shouldSkipAnnotation(param1) && param3.equals("(javax/swing/JComponent)Ljavax/swing/plaf/ComponentUI;")) {
            this.typeRegistry.createEntryWithFlags(this.className.getDottedName(), "public static", param2, JCOMPONENT_CLASS_NAME, false, false, RuleKind.STATIC_METHOD_RULE);
        }
        if (ClassReferenceCollector2.addTypeReference(this.sourceFile, SUPERCLASS_NAMES) && param2.equals("<init>") && ClassReferenceCollector2.shouldSkipMethod(param1)) {
            this.typeRegistry.createEntryWithFlags(this.className.getDottedName(), "public", param2, MethodParameters.parseParameters(param3), false, false, RuleKind.SERVLET_RULE);
        }
        if (ClassReferenceCollector2.addDescriptorReferences(this.interfaces, "org/springframework/beans/factory/InitializingBean") && param2.equals("afterPropertiesSet")) {
            this.typeRegistry.createEntryWithFlags(this.className.getDottedName(), "public", param2, MethodParameters.parseParameters(param3), true, false, RuleKind.INJECTION_RULE);
        }
        if (ClassReferenceCollector2.addDescriptorReferences(this.interfaces, "org/springframework/beans/factory/BeanFactoryAware") && param2.equals("setBeanFactory")) {
            this.typeRegistry.createEntryWithFlags(this.className.getDottedName(), "public", param2, MethodParameters.parseParameters(param3), true, false, RuleKind.INJECTION_RULE);
        }
        if (ClassReferenceCollector2.addDescriptorReferences(this.interfaces, "org/springframework/beans/factory/BeanNameAware") && param2.equals("setBeanName")) {
            this.typeRegistry.createEntryWithFlags(this.className.getDottedName(), "public", param2, MethodParameters.parseParameters(param3), true, false, RuleKind.INJECTION_RULE);
        }
        if (ClassReferenceCollector2.addDescriptorReferences(this.interfaces, "org/springframework/context/ResourceLoaderAware") && param2.equals("setResourceLoader")) {
            this.typeRegistry.createEntryWithFlags(this.className.getDottedName(), "public", param2, MethodParameters.parseParameters(param3), true, false, RuleKind.INJECTION_RULE);
        }
        if (ClassReferenceCollector2.addDescriptorReferences(this.interfaces, "org/springframework/validation/Validator")) {
            if (param2.equals("supports")) {
                this.typeRegistry.createEntryWithFlags(this.className.getDottedName(), "public", param2, MethodParameters.parseParameters(param3), true, false, RuleKind.INJECTION_RULE);
            }
            if (param2.equals("validate")) {
                this.typeRegistry.createEntryWithFlags(this.className.getDottedName(), "public", param2, MethodParameters.parseParameters(param3), true, false, RuleKind.INJECTION_RULE);
            }
        }
        return this.methodVisitor;
    }

    static {
        TYPE_DESCRIPTORS.add("java/applet/Applet");
        TYPE_DESCRIPTORS.add("javax/swing/JApplet");
        TYPE_DESCRIPTORS.add("java/tv/xlet/Xlet");
        METHOD_DESCRIPTORS = new TreeSet();
        METHOD_DESCRIPTORS.add("javax/microedition/midlet/MIDlet");
        METHOD_DESCRIPTORS.add("javax/microedition/xlet/Xlet");
        FIELD_DESCRIPTORS = new TreeSet();
        FIELD_DESCRIPTORS.add("android/app/Activity");
        FIELD_DESCRIPTORS.add("android/app/Application");
        FIELD_DESCRIPTORS.add("android/app/Service");
        FIELD_DESCRIPTORS.add("android/content/BroadcastReceiver");
        FIELD_DESCRIPTORS.add("android/content/ContentProvider");
        ANNOTATION_DESCRIPTORS = new TreeSet();
        ANNOTATION_DESCRIPTORS.add("javax/servlet/Filter");
        ANNOTATION_DESCRIPTORS.add("javax/servlet/FilterChain");
        ANNOTATION_DESCRIPTORS.add("javax/servlet/FilterConfig");
        ANNOTATION_DESCRIPTORS.add("javax/servlet/Servlet");
        ANNOTATION_DESCRIPTORS.add("javax/servlet/ServletConfig");
        ANNOTATION_DESCRIPTORS.add("javax/servlet/jsp/JspPage");
        ANNOTATION_DESCRIPTORS.add("javax/servlet/jsp/HttpJspPage");
        EXCEPTION_DESCRIPTORS = new TreeSet();
        EXCEPTION_DESCRIPTORS.add("javax/servlet/GenericServlet");
        EXCEPTION_DESCRIPTORS.add("javax/servlet/http/HttpServlet");
        EXCEPTION_DESCRIPTORS.add("javax/servlet/jsp/tagext/TagLibraryValidator");
        EXCEPTION_DESCRIPTORS.add("javax/servlet/jsp/tagext/TagExtraInfo");
        EXCEPTION_DESCRIPTORS.add("org/apache/wicket/Application");
        EXCEPTION_DESCRIPTORS.add("org/apache/wicket/protocol/http/WebApplication");
        EXCEPTION_DESCRIPTORS.add("org/apache/wicket/authentication/AuthenticatedWebApplication");
        EXCEPTION_DESCRIPTORS.add("org/apache/wicket/spring/SpringWebApplication");
        EXCEPTION_DESCRIPTORS.add("org/apache/wicket/spring/injection/annot/AnnotSpringWebApplication");
        EXCEPTION_DESCRIPTORS.add("org/apache/wicket/Page");
        EXCEPTION_DESCRIPTORS.add("org/apache/wicket/markup/html/WebPage");
        EXCEPTION_DESCRIPTORS.add("org/apache/wicket/markup/html/pages/AccessDeniedPage");
        EXCEPTION_DESCRIPTORS.add("org/apache/wicket/markup/html/pages/BrowserInfoPage");
        EXCEPTION_DESCRIPTORS.add("org/apache/wicket/markup/html/pages/ExceptionErrorPage");
        EXCEPTION_DESCRIPTORS.add("org/apache/wicket/markup/html/pages/InternalErrorPage");
        EXCEPTION_DESCRIPTORS.add("org/apache/wicket/markup/html/pages/PageExpiredErrorPage");
        EXCEPTION_DESCRIPTORS.add("org/apache/wicket/markup/html/pages/RedirectPage");
        EXCEPTION_DESCRIPTORS.add("org/apache/wicket/authentication/pages/SignInPage");
        EXCEPTION_DESCRIPTORS.add("org/apache/wicket/authentication/pages/SignOutPage");
        SUPERCLASS_NAMES = new TreeSet();
        SUPERCLASS_NAMES.add("org/apache/wicket/Page");
        SUPERCLASS_NAMES.add("org/apache/wicket/markup/html/WebPage");
        SUPERCLASS_NAMES.add("org/apache/wicket/markup/html/pages/AccessDeniedPage");
        SUPERCLASS_NAMES.add("org/apache/wicket/markup/html/pages/BrowserInfoPage");
        SUPERCLASS_NAMES.add("org/apache/wicket/markup/html/pages/ExceptionErrorPage");
        SUPERCLASS_NAMES.add("org/apache/wicket/markup/html/pages/InternalErrorPage");
        SUPERCLASS_NAMES.add("org/apache/wicket/markup/html/pages/PageExpiredErrorPage");
        SUPERCLASS_NAMES.add("org/apache/wicket/markup/html/pages/RedirectPage");
        SUPERCLASS_NAMES.add("org/apache/wicket/authentication/pages/SignInPage");
        SUPERCLASS_NAMES.add("org/apache/wicket/authentication/pages/SignOutPage");
        INTERFACE_NAMES = new TreeSet();
        INTERFACE_NAMES.add("javax/ejb/EnterpriseBean");
        INTERFACE_NAMES.add("javax/ejb/EntityBean");
        INTERFACE_NAMES.add("javax/ejb/MessageDrivenBean");
        INTERFACE_NAMES.add("javax/ejb/SessionBean");
        INTERFACE_NAMES.add("javax/ejb/EjbHome");
        INTERFACE_NAMES.add("javax/ejb/EjbObject");
        SIGNATURE_PARTS = new TreeSet();
        SIGNATURE_PARTS.add("javax/sql/DataSource");
        SIGNATURE_PARTS.add("java/sql/Driver");
        SIGNATURE_PARTS.add("javax/servlet/jsp/tagext/JspTag");
        SIGNATURE_PARTS.add("javax/servlet/jsp/tagext/BodyTag");
        SIGNATURE_PARTS.add("javax/servlet/jsp/tagext/IterationTag");
        SIGNATURE_PARTS.add("javax/servlet/jsp/tagext/SimpleTag");
        SIGNATURE_PARTS.add("javax/servlet/jsp/tagext/Tag");
        SIGNATURE_PARTS.add("java/beans/BeanInfo");
        SIGNATURE_PARTS.add("java/rmi/Remote");
        INNER_CLASS_NAMES = new TreeSet();
        INNER_CLASS_NAMES.add("java/util/ResourceBundle");
        INNER_CLASS_NAMES.add("java/util/ListResourceBundle");
        INNER_CLASS_NAMES.add("java/util/PropertyResourceBundle");
        INNER_CLASS_NAMES.add("javax/servlet/jsp/tagext/BodyTagSupport");
        INNER_CLASS_NAMES.add("javax/servlet/jsp/tagext/TagSupport");
        INNER_CLASS_NAMES.add("javax/servlet/jsp/tagext/SimpleTagSupport");
        INNER_CLASS_NAMES.add("javax/servlet/jsp/tagext/TagAdapter");
    }

    public static ClassName accessClassName(ClassReferenceCollector2 inst) {
        return inst.className;
    }

    public static ClassMemberRegistry accessTypeReferences(ClassReferenceCollector2 inst) {
        return inst.typeReferences;
    }

    public static XmlDocument accessTypeRegistry(ClassReferenceCollector2 inst) {
        return inst.typeRegistry;
    }
}
