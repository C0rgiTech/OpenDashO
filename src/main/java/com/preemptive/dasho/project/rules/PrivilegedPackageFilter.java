package com.preemptive.dasho.project.rules;

import com.preemptive.dasho.bytecode.model.ClassName;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.Map;
import java.util.Set;

public final class PrivilegedPackageFilter {
    private static final Set<String> PRIVILEGED_PACKAGES = Collections.unmodifiableSet(new HashSet<String>(Arrays.asList("COM.rsa", "com.oracle", "com.sun", "java", "javax", "jdk", "netscape", "org.apache", "org.ietf.jgss", "org.jcp", "org.omg", "org.w3c.dom", "sun", "sunw")));
    private static final PackageTrieNode ROOT = new PackageTrieNode();

    public static Set<String> getPrivilegedPackages() {
        return PRIVILEGED_PACKAGES;
    }

    public static boolean isPrivileged(String param0) {
        return ROOT.containsClass(new ClassName(param0));
    }

    static {
        Iterator<String> v0 = PRIVILEGED_PACKAGES.iterator();
        while (v0.hasNext()) {
            String v1 = v0.next();
            ROOT.addPackage(v1);
        }
    }

    private static class PackageTrieNode {
        private Map<String, PackageTrieNode> children = new HashMap<String, PackageTrieNode>();

        private PackageTrieNode() {
        }

        public void addPackage(String param1) {
            String[] v2 = param1.split("\\.");
            this.addPackageParts(v2, 0);
        }

        private final void addPackageParts(String[] param1, int param2) {
            PackageTrieNode v4;
            String v3 = param1[param2];
            if (!this.children.containsKey(param1[param2])) {
                v4 = new PackageTrieNode();
                this.children.put(v3, v4);
            } else {
                v4 = this.children.get(v3);
            }
            if (param1.length <= param2 + 1) return;
            v4.addPackageParts(param1, param2 + 1);
        }

        public boolean containsClass(ClassName param1) {
            String v2 = param1.getPackageName();
            if (v2.isEmpty()) {
                return false;
            }
            String[] v3 = v2.split("\\.");
            return this.containsParts(v3, 0);
        }

        private final boolean containsParts(String[] param1, int param2) {
            if (this.children.isEmpty()) {
                return true;
            }
            if (param1.length <= param2) {
                return false;
            }
            String v3 = param1[param2];
            PackageTrieNode v4 = this.children.get(v3);
            if (v4 == null) return false;
            if (!v4.containsParts(param1, param2 + 1)) return false;
            return true;
        }

    }
}
