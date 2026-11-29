package com.preemptive.dasho.engine.rename;

import java.util.Collections;
import java.util.HashSet;
import java.util.Set;

public class NameFilterSet {
    private static final Set<String> includePatterns;
    private static final Set<String> excludePatterns;
    private static final Set<String> knownNames;

    public static Set<String> getIncludes() {
        return includePatterns;
    }

    public static Set<String> getExcludes() {
        return excludePatterns;
    }

    public static boolean matches(String param0) {
        if (knownNames.contains(param0)) return false;
        return true;
    }

    static {
        HashSet<String> v0 = new HashSet<String>();
        v0.add("abstract");
        v0.add("boolean");
        v0.add("break");
        v0.add("byte");
        v0.add("case");
        v0.add("catch");
        v0.add("char");
        v0.add("class");
        v0.add("const");
        v0.add("continue");
        v0.add("default");
        v0.add("do");
        v0.add("double");
        v0.add("else");
        v0.add("extends");
        v0.add("final");
        v0.add("finally");
        v0.add("float");
        v0.add("for");
        v0.add("goto");
        v0.add("if");
        v0.add("implements");
        v0.add("import");
        v0.add("instanceof");
        v0.add("int");
        v0.add("interface");
        v0.add("long");
        v0.add("native");
        v0.add("new");
        v0.add("package");
        v0.add("private");
        v0.add("protected");
        v0.add("public");
        v0.add("return");
        v0.add("short");
        v0.add("static");
        v0.add("strictfp");
        v0.add("super");
        v0.add("switch");
        v0.add("synchronized");
        v0.add("this");
        v0.add("throw");
        v0.add("throws");
        v0.add("transient");
        v0.add("try");
        v0.add("void");
        v0.add("volatile");
        v0.add("while");
        v0.add("true");
        v0.add("false");
        v0.add("null");
        v0.add("_");
        v0.add("var");
        includePatterns = Collections.unmodifiableSet(v0);
        v0 = new HashSet();
        v0.add("aux");
        v0.add("clock$");
        v0.add("com1");
        v0.add("com2");
        v0.add("com3");
        v0.add("com4");
        v0.add("com5");
        v0.add("com6");
        v0.add("com7");
        v0.add("com8");
        v0.add("com9");
        v0.add("con");
        v0.add("lpt1");
        v0.add("lpt2");
        v0.add("lpt3");
        v0.add("lpt4");
        v0.add("lpt5");
        v0.add("lpt6");
        v0.add("lpt7");
        v0.add("lpt8");
        v0.add("lpt9");
        v0.add("nul");
        v0.add("prn");
        v0.addAll(includePatterns);
        excludePatterns = Collections.unmodifiableSet(v0);
        v0 = new HashSet();
        v0.add("ConstantValue");
        v0.add("Code");
        v0.add("StackMapTable");
        v0.add("Exceptions");
        v0.add("InnerClasses");
        v0.add("EnclosingMethod");
        v0.add("Synthetic");
        v0.add("Signature");
        v0.add("SourceFile");
        v0.add("SourceDebugExtension");
        v0.add("LineNumberTable");
        v0.add("LocalVariableTable");
        v0.add("LocalVariableTypeTable");
        v0.add("Deprecated");
        v0.add("RuntimeVisibleAnnotations");
        v0.add("RuntimeInvisibleAnnotations");
        v0.add("RuntimeVisibleParameterAnnotations");
        v0.add("RuntimeInvisibleParameterAnnotations");
        v0.add("RuntimeVisibleTypeAnnotations");
        v0.add("RuntimeInvisibleTypeAnnotations");
        v0.add("AnnotationDefault");
        v0.add("BootstrapMethods");
        v0.add("MethodParameters");
        knownNames = Collections.unmodifiableSet(v0);
    }
}
