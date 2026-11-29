package com.preemptive.dasho.engine.protection;

import com.preemptive.dasho.bytecode.asm.AbstractBytecodeStep;
import com.preemptive.dasho.support.io.ArchiveEntryType;
import com.preemptive.dasho.bytecode.model.ClassName;
import com.preemptive.dasho.bytecode.instructions.EdgeWeight;
import com.preemptive.dasho.support.collections.ListenerRegistry;
import com.preemptive.dasho.bytecode.asm.MemberSignature;
import com.preemptive.dasho.support.logging.Messages;
import com.preemptive.dasho.support.collections.SignificanceRounder;
import java.util.Arrays;
import java.util.List;
import org.objectweb.asm.Label;
import org.objectweb.asm.Type;
import org.objectweb.asm.commons.Method;

public class AndroidHookCheck
extends AbstractBytecodeStep {
    private static final Type systemType = Type.getType("Ljava/lang/System;");
    private static final Type objectType = new ClassName("com.preemptive.common.Bootstrap").toAsmType();
    private static final Method loadLibraryMethod = Method.getMethod("void loadLibrary (String)");
    private static final Method initMethod = Method.getMethod("void init ()");
    private static final Method pollMethod = Method.getMethod("int poll ()");
    private static final Method setLogLevelMethod = Method.getMethod("void setLogLevel (int)");

    public AndroidHookCheck() {
        super("HookCheck", true);
    }

    @Override
    public boolean isInjectionEnabled() {
        if (!super.isInjectionEnabled()) {
            return false;
        }
        if (this.isStaticContext()) {
            return true;
        }
        this.visitVarInsnName(String.format(LOG_TAG_PREFIX, this.stringEncryptionClassName));
        return false;
    }

    @Override
    public String getCheckName() {
        return "hook check";
    }

    @Override
    public List<Messages> getMessages() {
        return Arrays.asList(Messages.HOOK_USED, Messages.ANDROID_HOOK_CHECK);
    }

    @Override
    public void initialize(MemberSignature param1, TamperResponse param2) {
        ListenerRegistry.notifyListeners(ArchiveEntryType.JSON);
        this.checkTimer.stop().startTiming("Hook - NativeDetection");
        this.setDetectionLogLevel("corekit");
        this.checkTimer.start();
    }

    private final void setDetectionLogLevel(String param1) {
        this.setLogLevelFromProperty(param1);
        this.loadLibrary();
        this.runCheck();
        int v2 = this.getDetectionLevel();
        this.setDetectionLevel(v2);
        this.applyFlag(v2, 1, DetectionFlag.NEXT);
        this.applyFlag(v2, 2, DetectionFlag.PREVIOUS);
        this.applyFlag(v2, 4, DetectionFlag.FIRST);
        this.applyFlag(v2, 8, DetectionFlag.LAST);
    }

    private final void loadLibrary() {
        Integer v1 = this.getConfiguredLevel();
        if (v1 == null) {
            return;
        }
        this.pushInt(v1);
        this.invokeDynamic(objectType, setLogLevelMethod);
    }

    private final void setLogLevelFromProperty(String param1) {
        this.ldcString(param1);
        this.invokeDynamic(systemType, loadLibraryMethod);
    }

    private final void runCheck() {
        this.invokeDynamic(objectType, initMethod);
    }

    private final int getDetectionLevel() {
        this.invokeDynamic(objectType, pollMethod);
        return this.newLocalOfType(Type.INT_TYPE);
    }

    private final void setDetectionLevel(int param1) {
        Label v2 = this.newLabelRef();
        this.getLocalType(param1, Type.INT_TYPE);
        this.pushInt(16);
        this.monitorExit();
        this.visitLineNumber(153, v2);
        this.recordError(DetectionFlag.NEXT);
        this.recordError(DetectionFlag.PREVIOUS);
        this.recordError(DetectionFlag.FIRST);
        this.recordError(DetectionFlag.LAST);
        this.markLabel(v2);
    }

    private final void applyFlag(int param1, int param2, DetectionFlag param3) {
        Label v4 = this.newLabelRef();
        this.getLocalType(param1, Type.INT_TYPE);
        this.pushInt(param2);
        this.monitorExit();
        this.visitLineNumber(153, v4);
        this.recordError(param3);
        this.markLabel(v4);
    }

    /*
     * Unable INPUT_STREAM_READER_TYPE fully structure code
     */
   private final Integer getConfiguredLevel() {
      var v1 = this.resolveString("HookCheck.fridaDetectionLogLevel");
      if (v1 == null) {
         return null;
      } else {
         v1 = v1.trim();
         if (v1.isEmpty()) {
            return null;
         } else {
            try {
               int v2 = Integer.parseInt(v1);
               if (v2 >= 0 && v2 <= 4) {
                  return v2;
               } else {
                  boolean var10002 = true;
                  byte var10001 = 5;
                  Object[] var5 = new Object[5];
                  byte var10006 = 1;
                  byte var10005 = 5;
                  var5[0] = "HookCheck";
                  var10006 = 3;
                  var10005 = 3;
                  var10006 = 8;
                  var10005 = 8;
                  boolean var11 = true;
                  var10005 = 3;
                  var5[1] = "fridaDetectionLogLevel";
                  var5[2] = 0;
                  var5[3] = 4;
                  var5[4] = v1;
                  this.visitLabelName(String.format("%EXCEPTION_TYPE.%EXCEPTION_TYPE must be COMPILE_METHOD range [%LONG_TYPE,%LONG_TYPE], found '%EXCEPTION_TYPE' \u00e2\u20ac\u201d ignoring", var5));
                  return null;
               }
            } catch (NumberFormatException var3) {
               this.visitLabelName(String.format("%EXCEPTION_TYPE.%EXCEPTION_TYPE must be an integer, found '%EXCEPTION_TYPE' \u00e2\u20ac\u201d ignoring", "HookCheck", "fridaDetectionLogLevel", v1));
               return null;
            }
         }
      }
   }

    public static enum DetectionFlag implements EdgeWeight
    {
        NEXT(100),
        PREVIOUS(100),
        FIRST(100),
        LAST(100);

        private final double weight;

        private DetectionFlag(int param3) {
            this.weight = SignificanceRounder.roundToSignificance(param3, this.ordinal());
        }

        @Override
        public double getWeight() {
            return this.weight;
        }
    }
}
