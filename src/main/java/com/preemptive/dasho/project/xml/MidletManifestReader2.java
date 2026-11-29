package com.preemptive.dasho.project.xml;

import com.preemptive.dasho.support.io.AbstractResourceRewriter;
import com.preemptive.dasho.bytecode.model.ClassInfo;
import com.preemptive.dasho.engine.ClassRepository;
import com.preemptive.dasho.support.logging.LogPrintStream;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.io.LineNumberReader;
import java.io.StringReader;
import java.util.Properties;

public final class MidletManifestReader2
extends AbstractResourceRewriter {
    private final Properties manifest = new Properties();

    public MidletManifestReader2(ClassRepository param1, LogPrintStream param2) {
        super(param1, param2);
    }

    @Override
   public final InputStream rewrite(String param1, InputStream param2) throws Exception {
      this.logRewriting(param1);
      this.manifest.clear();
      this.manifest.load(param2);
      int v3 = 1;
      var v4 = "MIDlet-" + 1;

      for (String v5 = this.manifest.getProperty(v4); v5 != null; v5 = this.manifest.getProperty(v4)) {
         int v6 = v5.lastIndexOf(44);
         if (v6 >= 0) {
            ClassInfo v7 = this.findClassDefinition(v5.substring(v6 + 1).trim());
            if (v7 != null) {
               this.manifest.setProperty(v4, v5.substring(0, v6 + 1) + getClassName(v7));
            }
         }

         v4 = "MIDlet-" + ++v3;
      }

      ByteArrayOutputStream var12 = new ByteArrayOutputStream();
      this.manifest.store(var12, null);
      LineNumberReader var13 = new LineNumberReader(new StringReader(var12.toString()));
      StringBuilder v8 = new StringBuilder();

      for (String v9 = var13.readLine(); v9 != null; v9 = var13.readLine()) {
         String v10 = v9.trim();
         if (v10.length() > 0 && v10.trim().charAt(0) != '#') {
            int v11 = v9.indexOf(61);
            if (v11 >= 0) {
               v8.append(v9.substring(0, v11)).append(':').append(v9.substring(v11 + 1)).append('\n');
            }
         }
      }

      return new ByteArrayInputStream(v8.toString().getBytes());
   }
}
