package com.preemptive.dasho;

public enum ObfuscationStep {
    MakeSynthetic,
    Removal,
    Renaming,
    GlobalExclude,
    Check,
    EntryPoint,
    ControlFlow,
    StringEncryption,
    CustomEncryption,
    Optimization;


    public boolean isApplicable() {
        switch (this.ordinal()) {
            case 4: 
            case 5: 
            case 6: 
            case 7: 
            case 8: 
            case 9: {
                return true;
            }
            default: {
                throw new IllegalStateException();
            }
            case 1: 
            case 2: 
            case 3: 
        }
        return false;
    }
}

