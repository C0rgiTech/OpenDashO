package com.preemptive.dasho.support.yaml;

public class YamlConstructorOptions {
    private boolean allowDuplicateKeys = true;
    private boolean allowRecursiveKeys = false;
    private int maxAliasesForCollections = 50;
    private boolean allowUnicodeKeys;

    public boolean allowDuplicateKeys() {
        return this.allowDuplicateKeys;
    }

    public boolean allowRecursiveKeys() {
        return this.allowRecursiveKeys;
    }

    public int getMaxAliasesForCollections() {
        return this.maxAliasesForCollections;
    }

    public boolean allowUnicodeKeys() {
        return this.allowUnicodeKeys;
    }
}
