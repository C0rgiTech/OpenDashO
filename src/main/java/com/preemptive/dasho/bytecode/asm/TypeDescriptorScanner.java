package com.preemptive.dasho.bytecode.asm;

import java.util.HashSet;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import org.objectweb.asm.Type;

public class TypeDescriptorScanner {
    private static final Pattern descriptorPattern = Pattern.compile("L([^;]+);");
    private static final Pattern descriptorCache = Pattern.compile("L([^<;]+)[<;]");

    public static Set<String> collectDescriptors(String param0, String param1) {
        HashSet<String> v2 = new HashSet<String>();
        TypeDescriptorScanner.addDescriptors(param0, v2);
        if (param1 != null) {
            TypeDescriptorScanner.scanWithPattern(param1, descriptorCache, v2);
        }
        return v2;
    }

    public static Set<String> getDescriptors(String param0) {
        HashSet<String> v1 = new HashSet<String>();
        TypeDescriptorScanner.addDescriptors(param0, v1);
        return v1;
    }

    private static void addDescriptors(String param0, Set<String> param1) {
        TypeDescriptorScanner.scanWithPattern(param0, descriptorPattern, param1);
    }

    private static void scanWithPattern(String param0, Pattern param1, Set<String> param2) {
        Matcher v3 = param1.matcher(param0);
        int v4 = 0;
        while (v3.find(v4)) {
            param2.add(v3.group(1));
            v4 = v3.end(1);
        }
        return;
    }

    public static String toDescriptor(Type[] param0, Type param1) {
        StringBuilder v2 = new StringBuilder("(");
        boolean v3 = true;
        int v4 = param0.length;
        int v5 = 0;
        while (true) {
            Type v6;
            block3: {
                block2: {
                    block1: {
                        if (v5 >= v4) break block1;
                        v6 = param0[v5];
                        if (!v3) break block2;
                        v3 = false;
                        break block3;
                    }
                    v2.append(")");
                    v2.append(param1.getDescriptor());
                    return v2.toString();
                }
                v2.append(",");
            }
            v2.append(v6.getDescriptor());
            ++v5;
        }
    }

    public static String extractClassName(String param0) {
        if (param0 != null && param0.startsWith("L")) {
            if (param0.endsWith(";")) {
                return param0.substring(1, param0.length() - 1);
            }
        }
        return param0;
    }
}
