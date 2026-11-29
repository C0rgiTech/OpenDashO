package com.preemptive.dasho.bytecode.constantpool;

public class JvmNameConstants {
    public static String JAVA_LANG_STRING_NAME = "java/lang/String";
    public static String JAVA_LANG_STRING_DESCRIPTOR = "L" + JAVA_LANG_STRING_NAME + ";";

    public static boolean isJavaLangObject(String param0) {
        return param0.equals("java/lang/Object");
    }

    public static boolean isJavaLangClass(String param0) {
        return param0.equals("java/lang/Class");
    }

    public static boolean isConstructorName(String param0) {
        return param0.equals("<init>");
    }

    public static boolean isStaticInitializerName(String param0) {
        return param0.equals("<clinit>");
    }
}
