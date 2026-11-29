package com.preemptive.dasho;

import com.preemptive.annotation.instrumentation.ShelfLifeCheck;
import com.preemptive.dasho.ArchiveEntryType;
import com.preemptive.dasho.InsnRewriteState;
import com.preemptive.dasho.ListenerRegistry;
import com.preemptive.dasho.MemberSignature;
import com.preemptive.dasho.Messages;
import com.preemptive.dasho.ShelfLifeKeyReader;
import com.preemptive.dasho.ShelfLifeSettings;
import com.preemptive.dasho.ShelfLifeToken;
import com.preemptive.dasho.StringUtils;
import com.preemptive.dasho.TaskProgressReporter;
import java.io.File;
import java.io.Reader;
import java.util.Date;
import java.util.Iterator;
import java.util.Map;
import java.util.Properties;
import org.objectweb.asm.Type;
import org.objectweb.asm.commons.Method;

public final class ShelfLifeCheckInstrumentor
extends InsnRewriteState {
    private static final Type TYPE_EXPIRY = Type.getType("Lcom/preemptive/instrumentation/Expiry;");
    private static final Type TYPE_TOKEN = Type.getType("Lcom/preemptive/instrumentation/Token;");
    private static final Type TYPE_READER = Type.getTypeFromClass(Reader.class);
    private static final Type TYPE_DATE = Type.getTypeFromClass(Date.class);
    private static final Method METHOD_EXPIRY_CHECK = new Method("expiryCheck", Type.VOID_TYPE, new Type[]{TYPE_TOKEN, OBJECT_TYPE});
    private static final Method METHOD_GET_TOKEN_READER = new Method("getToken", TYPE_TOKEN, new Type[]{TYPE_READER});
    private static final Method METHOD_GET_TOKEN_DATE_READER = new Method("getToken", TYPE_TOKEN, new Type[]{TYPE_DATE, TYPE_READER});
    private static final Method METHOD_GET_TOKEN_DEFAULT = new Method("getToken", TYPE_TOKEN, STRING_ARG_TYPES);
    private static final Method METHOD_GET_TOKEN_DATE = new Method("getToken", TYPE_TOKEN, new Type[]{TYPE_DATE, STRING_TYPE});

    public static ShelfLifeCheckInstrumentor create() {
        return new ShelfLifeCheckInstrumentor(ShelfLifeCheck.class.getSimpleName());
    }

    private ShelfLifeCheckInstrumentor(String param1) {
        super(param1, false);
    }

    @Override
    public void generateInjection() {
        if (this.isClassSupported()) {
            MemberSignature v1 = this.newMethodInsn(this.stringEncryptionClassName + ".action", MemberSignature.MemberKind.SETTER, TYPE_TOKEN);
            this.addProbe(v1);
        }
    }

    private final boolean isClassSupported() {
        boolean bl;
        ShelfLifeToken v32 = null;
        Method v33 = METHOD_GET_TOKEN_READER;
        block8: {
            MemberSignature v1 = this.createProbeRef(this.stringEncryptionClassName + ".tokenSource", TYPE_READER);
            if (this.isConstructor(v1)) {
                MemberSignature v2 = this.getProbeRef();
                if (this.isConstructor(v2)) {
                    TaskProgressReporter.reportError(Messages.SHELF_LIFE_START_DATE_SOURCE);
                    this.visitFieldAccess(v2);
                    v33 = METHOD_GET_TOKEN_DATE_READER;
                }
            } else {
                String v2 = this.getCheckName();
                if (StringUtils.isNumeric(v2)) {
                    this.visitVarInsnName("Key file/token source not specified");
                    return false;
                }
                try {
                    v32 = new ShelfLifeKeyReader(new File(v2)).getKeyInfo();
                    break block8;
                }
                catch (Exception v4) {
                    this.visitVarInsnName("Key file cannot be read/invalid key : " + v2);
                    this.visitTryCatch(v4);
                }
                return false;
            }
            this.visitFieldAccess(v1);
            this.invokeDynamic(TYPE_TOKEN, v33);
            return true;
        }
        String v4 = this.getStringReplacement(this.stringEncryptionClassName + ".expirationDate", "EXPIRATION_DATE");
        if (!StringUtils.isNumeric(v4)) {
            bl = this.hasMemberMethod(v32, v4);
            return bl;
        }
        bl = this.hasReaderConstructor(v32);
        return bl;
    }

    private final String getCheckName() {
        if (this.hasReplacement("ExpiryKeyFile")) {
            TaskProgressReporter.reportError(Messages.SHELF_LIFE_EXPIRY_KEY_FILE);
        }
        return this.putStringReplacement("ExpiryKeyFile", "KEY_FILE");
    }

    public MemberSignature createProbeRef(String param1, Type param2) {
        return this.newMethodInsn(param1, MemberSignature.MemberKind.GETTER, param2);
    }

    private final boolean hasMemberMethod(ShelfLifeToken param1, String param2) {
        if (!ShelfLifeSettings.isValidDate(param2)) {
            this.visitVarInsnName("Invalid expiration date: " + param2);
            return false;
        }
        param1.setExpirationDate(ShelfLifeSettings.parseDate(param2));
        if (!this.hasTokenAccessor(param1)) {
            this.visitVarInsnName("Expiration configuration error");
            return false;
        }
        this.ldcString(param1.getShelfLifeId());
        this.invokeDynamic(TYPE_TOKEN, METHOD_GET_TOKEN_DEFAULT);
        return true;
    }

    private final boolean hasReaderConstructor(ShelfLifeToken param1) {
        String v2 = this.getStringReplacement(this.stringEncryptionClassName + ".expirationPeriod", "EXPIRATION_PERIOD");
        if (StringUtils.isNumeric(v2)) {
            this.visitVarInsnName("Neither expiration date nor period specified");
            return false;
        }
        if (!ShelfLifeSettings.isValidPeriod(v2)) {
            this.visitVarInsnName("Invalid expiration period: " + v2);
            return false;
        }
        param1.setExpirationPeriod(ShelfLifeSettings.parsePeriod(v2));
        MemberSignature v3 = this.getProbeRef();
        if (v3 == null) {
            this.visitVarInsnName("Missing start date source");
            return false;
        }
        TaskProgressReporter.reportError(Messages.SHELF_LIFE_START_DATE_SOURCE);
        if (!v3.isVarArgs()) {
            this.visitVarInsnName("Invalid start date source: " + v3.toString());
            return false;
        }
        if (this.hasTokenAccessor(param1)) {
            this.visitFieldAccess(v3);
            this.ldcString(param1.getShelfLifeId());
            this.invokeDynamic(TYPE_TOKEN, METHOD_GET_TOKEN_DATE);
            return true;
        }
        this.visitVarInsnName("Expiration configuration error");
        return false;
    }

    private final MemberSignature getProbeRef() {
        return this.createProbeRef(this.stringEncryptionClassName + ".startDateSource", TYPE_DATE);
    }

    private final boolean hasTokenAccessor(ShelfLifeToken param1) {
        Object v3;
        String v2 = this.getStringReplacement(this.stringEncryptionClassName + ".warningDate", "WARNING_DATE");
        if (!StringUtils.isNumeric(v2)) {
            if (ShelfLifeSettings.isValidDate(v2)) {
                param1.setWarningDate(ShelfLifeSettings.parseDate(v2));
            } else {
                this.visitVarInsnName("Invalid warning date: " + v2);
            }
        } else {
            v3 = this.getStringReplacement(this.stringEncryptionClassName + ".warningPeriod", "WARNING_PERIOD");
            if (!StringUtils.isNumeric((CharSequence)v3)) {
                if (ShelfLifeSettings.isValidPeriod((String)v3)) {
                    param1.setWarningPeriod(ShelfLifeSettings.parsePeriod((String)v3));
                } else {
                    this.visitVarInsnName("Invalid warning period: " + v2);
                }
            }
        }
        if (((Properties)(v3 = this.newLabelOffset().getProperties())).isEmpty()) return param1.isExpired();
        Properties v4 = new Properties();
        Iterator<Map.Entry<Object, Object>> v5 = ((Properties)v3).entrySet().iterator();
        while (true) {
            if (!v5.hasNext()) {
                param1.setProperties(v4);
                return param1.isExpired();
            }
            Map.Entry<Object, Object> v6 = v5.next();
            v4.setProperty(v6.getKey().toString(), v6.getValue().toString());
        }
    }

    private final void addProbe(MemberSignature param1) {
        TaskProgressReporter.reportError(Messages.INJECTION_USED);
        TaskProgressReporter.reportError(Messages.SHELF_LIFE_USED);
        TaskProgressReporter.reportError(Messages.SHELF_LIFE_CHECK);
        ListenerRegistry.notifyListeners(ArchiveEntryType.CSV);
        if (this.isConstructor(param1)) {
            this.visitFieldAccess(param1);
            return;
        }
        this.scanClassHierarchy();
    }

    private final void scanClassHierarchy() {
        if (this.isStatic()) {
            this.ldcString(null);
        } else {
            this.dupValue();
        }
        this.invokeDynamic(TYPE_EXPIRY, METHOD_EXPIRY_CHECK);
    }
}

