package com.preemptive.dasho;

import com.preemptive.dasho.CompoundIcon;
import com.preemptive.dasho.IconLoader;
import java.lang.reflect.Modifier;
import java.util.HashMap;
import javax.swing.Icon;
import javax.swing.ImageIcon;

public final class ClassIconRegistry
extends IconLoader {
    private static final HashMap iconCache = new HashMap();
    public static final ImageIcon PACKAGE_ICON = ClassIconRegistry.loadIcon((String)"package_obj.png");
    public static final ImageIcon DEFAULT_OVERLAY = ClassIconRegistry.loadIcon((String)"default_obj_ovr.png");
    public static final ImageIcon PRIVATE_OVERLAY = ClassIconRegistry.loadIcon((String)"private_obj_ovr.png");
    public static final ImageIcon PROTECTED_OVERLAY = ClassIconRegistry.loadIcon((String)"protected_obj_ovr.png");
    public static final ImageIcon CLASS_ICON = ClassIconRegistry.loadIcon((String)"class_obj.png");
    public static final ImageIcon RECORD_ICON = ClassIconRegistry.loadIcon((String)"record_obj.png");
    public static final Icon PUBLIC_CLASS_ICON = CompoundIcon.createVertical(CLASS_ICON, DEFAULT_OVERLAY);
    public static final Icon PRIVATE_CLASS_ICON = CompoundIcon.createVertical(CLASS_ICON, PRIVATE_OVERLAY);
    public static final Icon PROTECTED_CLASS_ICON = CompoundIcon.createVertical(CLASS_ICON, PROTECTED_OVERLAY);
    public static final ImageIcon INTERFACE_ICON = ClassIconRegistry.loadIcon((String)"int_obj.png");
    public static final Icon PUBLIC_INTERFACE_ICON = CompoundIcon.createVertical(INTERFACE_ICON, DEFAULT_OVERLAY);
    public static final Icon PRIVATE_INTERFACE_ICON = CompoundIcon.createVertical(INTERFACE_ICON, PRIVATE_OVERLAY);
    public static final Icon PROTECTED_INTERFACE_ICON = CompoundIcon.createVertical(INTERFACE_ICON, PROTECTED_OVERLAY);
    public static final ImageIcon ENUM_ICON = ClassIconRegistry.loadIcon((String)"enum_obj.png");
    public static final Icon PUBLIC_ENUM_ICON = CompoundIcon.createVertical(ENUM_ICON, DEFAULT_OVERLAY);
    public static final Icon PRIVATE_ENUM_ICON = CompoundIcon.createVertical(ENUM_ICON, PRIVATE_OVERLAY);
    public static final Icon PROTECTED_ENUM_ICON = CompoundIcon.createVertical(ENUM_ICON, PROTECTED_OVERLAY);
    public static final ImageIcon ANNOTATION_ICON = ClassIconRegistry.loadIcon((String)"annotation_obj.png");
    public static final Icon PUBLIC_ANNOTATION_ICON = CompoundIcon.createVertical(ANNOTATION_ICON, DEFAULT_OVERLAY);
    public static final Icon PRIVATE_ANNOTATION_ICON = CompoundIcon.createVertical(ANNOTATION_ICON, PRIVATE_OVERLAY);
    public static final Icon PROTECTED_ANNOTATION_ICON = CompoundIcon.createVertical(ANNOTATION_ICON, PROTECTED_OVERLAY);
    public static final ImageIcon PUBLIC_METHOD_ICON = ClassIconRegistry.loadIcon((String)"method_public_obj.png");
    public static final ImageIcon PRIVATE_METHOD_ICON = ClassIconRegistry.loadIcon((String)"method_private_obj.png");
    public static final ImageIcon PROTECTED_METHOD_ICON = ClassIconRegistry.loadIcon((String)"method_protected_obj.png");
    public static final ImageIcon DEFAULT_METHOD_ICON = ClassIconRegistry.loadIcon((String)"method_default_obj.png");
    private static final Icon CONSTRUCTOR_OVERLAY = ClassIconRegistry.loadIcon((String)"constr_ovr.png");
    public static final Icon PUBLIC_CONSTRUCTOR_ICON = CompoundIcon.createHorizontal(PUBLIC_METHOD_ICON, CONSTRUCTOR_OVERLAY);
    public static final Icon PRIVATE_CONSTRUCTOR_ICON = CompoundIcon.createHorizontal(PRIVATE_METHOD_ICON, CONSTRUCTOR_OVERLAY);
    public static final Icon PROTECTED_CONSTRUCTOR_ICON = CompoundIcon.createHorizontal(PROTECTED_METHOD_ICON, CONSTRUCTOR_OVERLAY);
    public static final Icon DEFAULT_CONSTRUCTOR_ICON = CompoundIcon.createHorizontal(DEFAULT_METHOD_ICON, CONSTRUCTOR_OVERLAY);
    public static final ImageIcon PUBLIC_FIELD_ICON = ClassIconRegistry.loadIcon((String)"field_public_obj.png");
    public static final ImageIcon PRIVATE_FIELD_ICON = ClassIconRegistry.loadIcon((String)"field_private_obj.png");
    public static final ImageIcon PROTECTED_FIELD_ICON = ClassIconRegistry.loadIcon((String)"field_protected_obj.png");
    public static final ImageIcon DEFAULT_FIELD_ICON = ClassIconRegistry.loadIcon((String)"field_default_obj.png");
    public static final ImageIcon MISSING_NODE_ICON = ClassIconRegistry.loadIcon((String)"missing_node.png");
    private static final Icon DEFAULT_OVERLAY_ICON;
    private static final Icon VOLATILE_OVERLAY;
    private static final Icon STATIC_OVERLAY;
    private static final Icon ABSTRACT_OVERLAY;
    private static final Icon FINAL_OVERLAY;
    private static final Icon TRANSIENT_OVERLAY;
    private static final Icon SYNTHETIC_OVERLAY;
    private static final Icon DEPRECATED_OVERLAY;

    public static Icon getMethodIcon(int param0, boolean param1) {
        boolean v2 = Modifier.isPublic(param0);
        boolean v3 = Modifier.isProtected(param0);
        boolean v4 = Modifier.isPrivate(param0);
        int v5 = (Modifier.isFinal(param0) ? 1 : 0) + (Modifier.isAbstract(param0) ? 2 : 0);
        if (param1) {
            return RECORD_ICON;
        }
        if ((param0 & 0x4000) != 0) {
            v5 &= 0xFFFFFFFE;
            if (v2) {
                return ClassIconRegistry.applyModifierOverlay(ENUM_ICON, v5);
            }
            if (v3) {
                return ClassIconRegistry.applyModifierOverlay(PROTECTED_ENUM_ICON, v5);
            }
            if (v4) {
                return ClassIconRegistry.applyModifierOverlay(PRIVATE_ENUM_ICON, v5);
            }
            return ClassIconRegistry.applyModifierOverlay(PUBLIC_ENUM_ICON, v5);
        }
        if ((param0 & 0x2000) != 0) {
            v5 &= 0xFFFFFFFD;
            if (v2) {
                return ClassIconRegistry.applyModifierOverlay(ANNOTATION_ICON, v5);
            }
            if (v3) {
                return ClassIconRegistry.applyModifierOverlay(PROTECTED_ANNOTATION_ICON, v5);
            }
            if (v4) {
                return ClassIconRegistry.applyModifierOverlay(PRIVATE_ANNOTATION_ICON, v5);
            }
            return ClassIconRegistry.applyModifierOverlay(PUBLIC_ANNOTATION_ICON, v5);
        }
        if (Modifier.isInterface(param0)) {
            v5 &= 0xFFFFFFFD;
            if (v2) {
                return ClassIconRegistry.applyModifierOverlay(INTERFACE_ICON, v5);
            }
            if (v3) {
                return ClassIconRegistry.applyModifierOverlay(PROTECTED_INTERFACE_ICON, v5);
            }
            if (v4) {
                return ClassIconRegistry.applyModifierOverlay(PRIVATE_INTERFACE_ICON, v5);
            }
            return ClassIconRegistry.applyModifierOverlay(PUBLIC_INTERFACE_ICON, v5);
        }
        if (v2) {
            return ClassIconRegistry.applyModifierOverlay(CLASS_ICON, v5);
        }
        if (v3) {
            return ClassIconRegistry.applyModifierOverlay(PROTECTED_CLASS_ICON, v5);
        }
        if (v4) {
            return ClassIconRegistry.applyModifierOverlay(PRIVATE_CLASS_ICON, v5);
        }
        return ClassIconRegistry.applyModifierOverlay(PUBLIC_CLASS_ICON, v5);
    }

    private static Icon applyModifierOverlay(Icon param0, int param1) {
        Icon[] v2 = (Icon[])iconCache.get(param0);
        if (v2 == null) {
            v2 = new Icon[128];
            iconCache.put(param0, v2);
        }
        if (v2[param1] == null) {
            v2[param1] = param0;
            if ((param1 & 1) == 1) {
                v2[param1] = CompoundIcon.createHorizontal(v2[param1], STATIC_OVERLAY);
                if ((param1 & 4) == 4) {
                    v2[param1] = new CompoundIcon(v2[param1], VOLATILE_OVERLAY);
                }
            } else if ((param1 & 8) == 8) {
                v2[param1] = CompoundIcon.createHorizontal(v2[param1], FINAL_OVERLAY);
                if ((param1 & 4) == 4) {
                    v2[param1] = new CompoundIcon(v2[param1], VOLATILE_OVERLAY);
                }
            } else if ((param1 & 2) == 2) {
                v2[param1] = CompoundIcon.createHorizontal(v2[param1], ABSTRACT_OVERLAY);
            } else if ((param1 & 4) == 4) {
                v2[param1] = CompoundIcon.createHorizontal(v2[param1], VOLATILE_OVERLAY);
            }
            if ((param1 & 0x10) == 16) {
                v2[param1] = CompoundIcon.createVertical(v2[param1], SYNTHETIC_OVERLAY);
            } else if ((param1 & 0x40) == 64) {
                v2[param1] = CompoundIcon.createVertical(v2[param1], TRANSIENT_OVERLAY);
            }
            if ((param1 & 0x20) == 32) {
                v2[param1] = CompoundIcon.createStacked(v2[param1], DEPRECATED_OVERLAY);
            }
        }
        return v2[param1];
    }

    public static ImageIcon getPublicFieldIcon() {
        return PUBLIC_FIELD_ICON;
    }

    public static Icon getFieldIcon(int param0) {
        int v1 = (Modifier.isFinal(param0) ? 1 : 0) + (Modifier.isAbstract(param0) ? 2 : 0) + (Modifier.isStatic(param0) ? 4 : 0) + (Modifier.isTransient(param0) ? 64 : 0) + (Modifier.isVolatile(param0) ? 8 : 0);
        if (Modifier.isPublic(param0)) {
            return ClassIconRegistry.applyModifierOverlay(PUBLIC_FIELD_ICON, v1);
        }
        if (Modifier.isPrivate(param0)) {
            return ClassIconRegistry.applyModifierOverlay(PRIVATE_FIELD_ICON, v1);
        }
        if (Modifier.isProtected(param0)) {
            return ClassIconRegistry.applyModifierOverlay(PROTECTED_FIELD_ICON, v1);
        }
        return ClassIconRegistry.applyModifierOverlay(DEFAULT_FIELD_ICON, v1);
    }

    public static ImageIcon getPublicMethodIcon() {
        return PUBLIC_METHOD_ICON;
    }

    public static Icon getConstructorIcon(int param0, boolean param1) {
        int v2 = (Modifier.isFinal(param0) ? 1 : 0) + (Modifier.isAbstract(param0) ? 2 : 0) + (Modifier.isStatic(param0) ? 4 : 0) + (Modifier.isNative(param0) ? 32 : 0) + (Modifier.isSynchronized(param0) ? 16 : 0);
        if (param1) {
            v2 &= 0xFFFFFFFD;
        }
        if (Modifier.isPublic(param0)) {
            return ClassIconRegistry.applyModifierOverlay(PUBLIC_METHOD_ICON, v2);
        }
        if (Modifier.isPrivate(param0)) {
            return ClassIconRegistry.applyModifierOverlay(PRIVATE_METHOD_ICON, v2);
        }
        if (Modifier.isProtected(param0)) {
            return ClassIconRegistry.applyModifierOverlay(PROTECTED_METHOD_ICON, v2);
        }
        return ClassIconRegistry.applyModifierOverlay(DEFAULT_METHOD_ICON, v2);
    }

    public static Icon getConstructorModifierIcon(int param0) {
        int v1 = (Modifier.isFinal(param0) ? 1 : 0) + (Modifier.isAbstract(param0) ? 2 : 0) + (Modifier.isStatic(param0) ? 4 : 0) + (Modifier.isNative(param0) ? 32 : 0) + (Modifier.isSynchronized(param0) ? 16 : 0);
        if (Modifier.isPublic(param0)) {
            return ClassIconRegistry.applyModifierOverlay(PUBLIC_CONSTRUCTOR_ICON, v1);
        }
        if (Modifier.isPrivate(param0)) {
            return ClassIconRegistry.applyModifierOverlay(PRIVATE_CONSTRUCTOR_ICON, v1);
        }
        if (Modifier.isProtected(param0)) {
            return ClassIconRegistry.applyModifierOverlay(PROTECTED_CONSTRUCTOR_ICON, v1);
        }
        return ClassIconRegistry.applyModifierOverlay(DEFAULT_CONSTRUCTOR_ICON, v1);
    }

    public static Icon getClassIcon() {
        return CLASS_ICON;
    }

    public static Icon getDefaultOverlayIcon() {
        return DEFAULT_OVERLAY_ICON;
    }

    static {
        ImageIcon imageIcon = PUBLIC_METHOD_ICON;
        DEFAULT_OVERLAY_ICON = new CompoundIcon(CLASS_ICON, imageIcon, imageIcon.getIconWidth() / 4, 0);
        VOLATILE_OVERLAY = ClassIconRegistry.loadIcon((String)"static_co.png");
        STATIC_OVERLAY = ClassIconRegistry.loadIcon((String)"final_co.png");
        ABSTRACT_OVERLAY = ClassIconRegistry.loadIcon((String)"abstract_co.png");
        FINAL_OVERLAY = ClassIconRegistry.loadIcon((String)"volatile_co.png");
        TRANSIENT_OVERLAY = ClassIconRegistry.loadIcon((String)"transient_co.png");
        SYNTHETIC_OVERLAY = ClassIconRegistry.loadIcon((String)"synch_co.png");
        DEPRECATED_OVERLAY = ClassIconRegistry.loadIcon((String)"native_co.png");
    }
}

