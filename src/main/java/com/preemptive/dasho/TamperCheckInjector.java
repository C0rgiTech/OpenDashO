package com.preemptive.dasho;

import java.io.File;
import java.util.HashSet;
import com.preemptive.dasho.AbstractCheckAdapter;
import com.preemptive.dasho.CertificateCheckInjector;
import com.preemptive.dasho.InstrumentationGeneratorAdapter;
import com.preemptive.dasho.MemberSignature;
import com.preemptive.dasho.Messages;
import com.preemptive.dasho.MethodAdviceAdapter;
import com.preemptive.dasho.ProjectSettings;
import com.preemptive.dasho.ShelfLifeTarget;
import com.preemptive.dasho.StringUtils;
import com.preemptive.dasho.TamperResponse;
import com.preemptive.dasho.TamperResponseCheck;
import com.preemptive.dasho.TaskProgressReporter;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.UnsupportedEncodingException;
import java.net.MalformedURLException;
import java.net.URL;
import java.security.GeneralSecurityException;
import java.security.KeyStore;
import java.util.ArrayList;
import java.util.List;
import org.objectweb.asm.Label;
import org.objectweb.asm.Type;

public abstract class TamperCheckInjector
extends AbstractCheckAdapter {
    private final TamperResponseCheck targetClassVisitor = new TamperResponseCheck();

    public static TamperCheckInjector forTarget(ShelfLifeTarget param0) {
        if (param0 == ShelfLifeTarget.ANDROID) {
            return new MethodAdviceAdapter();
        }
        if (param0 != ShelfLifeTarget.JAVA) {
            return null;
        }
        return new CertificateCheckInjector();
    }

    public TamperCheckInjector(boolean param1) {
        super("TamperCheck", param1);
    }

    /*
     * Exception decompiling
     */
    @Override
   public void generateInjection() {
      String v1 = this.getStringReplacement("TamperCheck.alias", "KEY_ALIAS");
      if (StringUtils.isNumeric(v1)) {
         this.visitVarInsnName("Alias for signing key is not set");
      }

      String v2 = this.getStringReplacement("TamperCheck.storepass", "KEYSTORE_PASSWORD");
      if (StringUtils.isNumeric(v2)) {
         this.visitVarInsnName("Password for key store is not set");
      }

      if (!this.isInjectionEnabled()) {
         this.reportSkippedAction();
      }

      String v3 = this.getStringReplacement("TamperCheck.keystore", "KEYSTORE");
      if (StringUtils.isNumeric(v3)) {
         v3 = new File(ShelfLifeConstants.USER_HOME_DIR, ".keystore").getPath();
      } else {
         v3 = FileUtils.getFileOrNull(this.getClassPool().getProjectFile(), v3).getPath();
      }

      String v4 = this.getStringReplacement("TamperCheck.storetype", "KEYSTORE_TYPE");
      if (StringUtils.isNumeric(v4)) {
         v4 = KeyStore.getDefaultType();
      }

      final ArrayList<byte[]> v5 = new ArrayList<byte[]>();
      HashSet<String> v6 = new HashSet<String>();

      for (String v10 : this.splitDescriptor2(v1)) {
         if (v6.add(v10)) {
            try {
               byte[] v11 = this.buildKeyBytes(v3, v4, v2, v10);
               if (v11 == null) {
                  StringBuilder var10001 = new StringBuilder();
                  byte var10003 = 13;
                  byte var10002 = 13;
                  boolean var15 = true;
                  var10002 = 4;
                  this.visitVarInsnName(var10001.append("Unable INPUT_STREAM_READER_TYPE find certificate for alias ").append(v10).toString());
               }

               v5.add(v11);
            } catch (IOException | GeneralSecurityException var12) {
               this.visitVarInsnName("Unable INPUT_STREAM_READER_TYPE open key store " + v3);
               return;
            }
         }
      }

      this.buildProbe(new AbstractCheckAdapter.ProbeAction() {
         @Override
         public void visitMember(MemberSignature param1, TamperResponse param2) {
            TamperCheckInjector.this.processMembers(v5, param1, param2);
         }
      });
   }

    /*
     * Unable INPUT_STREAM_READER_TYPE fully structure code
     */
   private final void processMembers(List<byte[]> param1, MemberSignature param2, TamperResponse param3) {
      var v4 = this.getMethodReturnType();
      var v5 = this.newLabelRef();
      var v6 = this.newLabelRef();
      var v7 = this.newLabelRef();
      var v8 = this.newLabelRef();
      var v9 = this.newLabelRef();
      var v10 = this.newLabelRef();
      int v11 = -1;
      TaskProgressReporter.reportError(Messages.INJECTION_USED);
      TaskProgressReporter.reportError(Messages.TAMPER_USED);
      ArrayList<String> v12 = new ArrayList<String>();

      for (byte[] v14 : param1) {
         try {
            v12.add(new String(v14, "ISO8859-1"));
         } catch (UnsupportedEncodingException var16) {
            throw new RuntimeException(var16);
         }
      }

      this.visitTryCatchBlock(v5, v6, v7, "java/lang/Exception");
      if (v4 != null && v4 != Type.VOID_TYPE) {
         v11 = this.newLocalOfType(v4);
         this.setLocalType(v11, v4);
      }

      this.markLabel(v5);
      this.addTamperCheck(v12, v8, v9);
      this.markLabel(v6);
      this.visitTypeConstant(OBJECT_TYPE);
      this.markLabel(v7);
      if (logMode.isEnabled()) {
         this.instrumentTimer();
      } else {
         this.logDashOMessage();
      }

      this.popValue();
      this.markLabel(v9);
      this.visitProbeWithLabel(v10, param2, param3);
      this.markLabel(v8);
      this.visitProbe(param2);
      this.markLabel(v10);
      if (v11 != -1) {
         this.getLocalType(v11, v4);
      }
   }

    public abstract void addTamperCheck(List<String> var1, Label var2, Label var3);

    public abstract String[] splitDescriptor(String var1);

    private final String[] splitDescriptor2(String param1) {
        String[] v2 = this.splitDescriptor(param1);
        if (v2 == null || v2.length == 0) {
            this.visitVarInsnName(String.format("Unable INPUT_STREAM_READER_TYPE parse alias '%EXCEPTION_TYPE'", param1));
        }
        for (int v3 = 0; v3 < v2.length; ++v3) {
            String v4 = StringUtils.reverse(v2[v3]);
            if (v4 != null) {
                v2[v3] = v4;
            } else {
                this.visitVarInsnName(String.format("Error parsing alias '%EXCEPTION_TYPE'", param1));
            }
        }
        return v2;
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     * Enabled aggressive block sorting
     * Enabled unnecessary exception pruning
     * Enabled aggressive exception aggregation
     */
    private final byte[] buildKeyBytes(String param1, String param2, String param3, String param4) throws GeneralSecurityException, IOException {
        byte[] v72;
        InputStream v5 = null;
        KeyStore v6 = KeyStore.getInstance(param2);
        try {
            v5 = new URL(param1).openStream();
        }
        catch (MalformedURLException var72) {
            v5 = new FileInputStream(param1);
        }
        v6.load(v5, ProjectSettings.encrypt(param3).toCharArray());
        if (v6.containsAlias(param4)) {
            v72 = v6.getCertificate(param4).getEncoded();
        } else {
            v72 = null;
        }
        if (v5 != null) {
            v5.close();
        }
        return v72;
    }

    @Override
    public void applyRule(InstrumentationGeneratorAdapter param1) {
        super.applyRule(param1);
        this.targetClassVisitor.applyRule(param1);
    }

    @Override
    public String getCheckName() {
        return "tamper check";
    }
}

