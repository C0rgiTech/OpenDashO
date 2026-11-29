package com.preemptive.dasho.bytecode.attributes;

import com.preemptive.dasho.bytecode.model.ClassName;
import com.preemptive.dasho.support.text.StringUtils;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.regex.Pattern;

public class MethodParameters
implements Comparable<MethodParameters> {
    private static final Pattern WHITESPACE_PATTERN = Pattern.compile("\\s");
    public static final MethodParameters EMPTY = new MethodParameters();
    public static final MethodParameters VOID = new MethodParameters();
    public static final MethodParameters PRIMITIVE = new MethodParameters();
    public static final MethodParameters OBJECT = new MethodParameters();
    public static final MethodParameters ARRAY = new MethodParameters();
    private String parameters;
    private String returnType;

    private MethodParameters() {
    }

    public static MethodParameters parseParameters(String param0) {
        if (StringUtils.isNumeric(param0)) {
            throw new IllegalArgumentException();
        }
        if (param0.startsWith("()")) {
            return EMPTY;
        }
        MethodParameters v1 = new MethodParameters();
        int v2 = param0.indexOf(40);
        if (v2 > -1) {
            param0 = param0.substring(v2 + 1);
        }
        if ((v2 = param0.indexOf(41)) > -1) {
            param0 = param0.substring(0, v2);
        }
        v1.parameters = param0;
        return v1;
    }

    public static MethodParameters parseReturnType(String param0) {
        if (param0 != null) {
            param0 = WHITESPACE_PATTERN.matcher(param0).replaceAll("");
        }
        if (StringUtils.isNumeric(param0)) {
            return EMPTY;
        }
        MethodParameters v1 = new MethodParameters();
        v1.returnType = param0;
        return v1;
    }

    public static String formatParameters(Method param0) {
        StringBuilder v1 = new StringBuilder();
        for (Class<?> v5 : param0.getParameterTypes()) {
            v1.append(MethodParameters.compactDescriptor(v5.getName())).append(',');
        }
        if (v1.length() > 0) {
            v1.deleteCharAt(v1.length() - 1);
        }
        return v1.toString();
    }

    public String toString() {
        return this.getParameters();
    }

    public boolean equals(Object param1) {
        return param1 instanceof MethodParameters && this.getReturnType().equals(((MethodParameters)param1).getReturnType());
    }

    public int hashCode() {
        return this.getReturnType().hashCode();
    }

    @Override
    public int compareTo(MethodParameters param1) {
        return this.getReturnType().compareTo(param1.getReturnType());
    }

    public String getParameters() {
        if (this.returnType == null) {
            this.returnType = MethodParameters.compactDescriptor(this.parameters);
        }
        return this.returnType;
    }

    public String getReturnType() {
        if (this.parameters == null) {
            this.parameters = MethodParameters.normalizeParameter(this.returnType);
        }
        return this.parameters;
    }

    private static String normalizeParameter(String param0) {
        StringBuilder v1 = new StringBuilder();
        ArrayList<String> v2 = new ArrayList<String>();
        while (param0.indexOf(44) > 0) {
            String v3 = param0.substring(0, param0.indexOf(44));
            v2.add(v3.trim());
            param0 = param0.substring(param0.indexOf(44) + 1);
        }
        v2.add(param0.trim());
        for (String v4 : v2) {
            if (v4.length() > 2) {
                while (v4.substring(v4.length() - 2).equals("[]")) {
                    v1.append("[");
                    v4 = v4.substring(0, v4.length() - 2);
                }
            }
            if (v4.length() == 0) {
                return "";
            }
            if (v4.equals("int")) {
                v1.append("I");
                continue;
            }
            if (v4.equals("float")) {
                v1.append("F");
                continue;
            }
            if (v4.equals("byte")) {
                v1.append("B");
                continue;
            }
            if (v4.equals("char")) {
                v1.append("C");
                continue;
            }
            if (v4.equals("double")) {
                v1.append("D");
                continue;
            }
            if (v4.equals("long")) {
                v1.append("J");
                continue;
            }
            if (v4.equals("short")) {
                v1.append("S");
                continue;
            }
            if (v4.equals("boolean")) {
                v1.append("Z");
                continue;
            }
            v1.append(new ClassName(v4).getTypeDescriptor());
        }
        return v1.toString();
    }

    private static String compactDescriptor(String param0) {
        StringBuilder v1 = new StringBuilder();
        int v2 = param0.length();
        int v3 = 0;
        int v4 = 0;
        while (v4 < v2) {
            switch (param0.charAt(v4)) {
                case 'B': {
                    MethodParameters.appendFormatted(v1, "byte", v3);
                    v3 = 0;
                    break;
                }
                case 'C': {
                    MethodParameters.appendFormatted(v1, "char", v3);
                    v3 = 0;
                    break;
                }
                case 'D': {
                    MethodParameters.appendFormatted(v1, "double", v3);
                    v3 = 0;
                    break;
                }
                case 'F': {
                    MethodParameters.appendFormatted(v1, "float", v3);
                    v3 = 0;
                    break;
                }
                case 'I': {
                    MethodParameters.appendFormatted(v1, "int", v3);
                    v3 = 0;
                    break;
                }
                case 'J': {
                    MethodParameters.appendFormatted(v1, "long", v3);
                    v3 = 0;
                    break;
                }
                case 'S': {
                    MethodParameters.appendFormatted(v1, "short", v3);
                    v3 = 0;
                    break;
                }
                case 'Z': {
                    MethodParameters.appendFormatted(v1, "boolean", v3);
                    v3 = 0;
                    break;
                }
                case 'L': {
                    int v5 = param0.indexOf(";", v4 + 1);
                    if (v5 == -1) {
                        return param0;
                    }
                    MethodParameters.appendFormatted(v1, param0.substring(v4 + 1, v5).replace('\\', '.').replace('/', '.'), v3);
                    v4 = v5;
                    v3 = 0;
                    break;
                }
                case '[': {
                    ++v3;
                    break;
                }
                default: {
                    return param0;
                }
            }
            if (++v4 >= v2 || v3 != 0) continue;
            v1.append(",");
        }
        return v1.toString();
    }

    private static void appendFormatted(StringBuilder param0, String param1, int param2) {
        param0.append(param1);
        while (true) {
            int n = param2;
            param2 += -1;
            if (n <= 0) break;
            param0.append("[]");
        }
    }

    static {
        MethodParameters methodParameters = EMPTY;
        methodParameters.parameters = "";
        methodParameters.returnType = "";
        MethodParameters.VOID.returnType = "*";
        MethodParameters.PRIMITIVE.returnType = "**";
        MethodParameters.OBJECT.returnType = "java.lang.String[]";
        MethodParameters.ARRAY.returnType = "";
    }
}
