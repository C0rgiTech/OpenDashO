package com.preemptive.dasho.project.rules;

import com.preemptive.dasho.gui.controls.ResourceBundleHelper;

public final class MakePublicOption {
    private final String label;
    private final boolean makesPublic;
    private final boolean neverPublic;
    public static MakePublicOption AUTOMATIC = new MakePublicOption(false, false, ResourceBundleHelper.getString("MakePublicOption.Automatic"));
    public static MakePublicOption NEVER = new MakePublicOption(false, true, ResourceBundleHelper.getString("MakePublicOption.Never"));
    public static MakePublicOption ALWAYS = new MakePublicOption(true, false, ResourceBundleHelper.getString("MakePublicOption.Always"));

    private MakePublicOption(boolean param1, boolean param2, String param3) {
        this.makesPublic = param1;
        this.neverPublic = param2;
        this.label = param3;
    }

    public String toString() {
        return this.label;
    }

    public static MakePublicOption forFlags(boolean param0, boolean param1) {
        return param1 ? NEVER : (param0 ? ALWAYS : AUTOMATIC);
    }

    public final boolean makesPublic() {
        return this.makesPublic;
    }

    public final boolean isNever() {
        return this.neverPublic;
    }
}
