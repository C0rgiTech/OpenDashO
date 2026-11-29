package com.preemptive.dasho.project.rules;

import com.preemptive.dasho.support.collections.CredentialPair;
import com.preemptive.dasho.engine.strings.StringCipher;
import com.preemptive.dasho.support.text.StringDecoder;
import com.preemptive.dasho.support.yaml.YamlObjectReader;
import java.io.File;
import java.io.FileInputStream;
import java.io.InputStream;
import java.util.Map;

public class ConfigurationLoader {
    private final File projectFile;

    public ConfigurationLoader(File param1) {
        this.projectFile = param1;
    }

   public CredentialPair load() {
      CredentialPair v1 = new CredentialPair();
      YamlObjectReader v2 = new YamlObjectReader();

      Map v5;
      try {
         boolean var13 = false /* VF: Semaphore variable */;

         try (FileInputStream v3 = new FileInputStream(this.projectFile)) {
            var13 = true;
            v5 = v2.readFromStream(v3, Map.class);
            var13 = false;
         }

      } catch (Exception var17) {
         return null;
      }

        var var18 = this.fromMap(v5, "sdkInfo", Map.class);
        if (var18 != null) {
            var var19 = this.fromMap(var18, "minSdkVersion", String.class);
            if (var19 != null) {
                v1.setUserName(var19);
            }
            var v6 = this.fromMap(var18, "targetSdkVersion", String.class);
            if (v6 != null) {
                v1.setPassword(v6);
            }
        }
        return v1;
    }

    private final <T> T fromMap(Map param1, String param2, Class<T> param3) {
        var v4 = param1.get(param2);
        return (T)(v4 != null && param3.isInstance(v4) ? v4 : null);
    }
}
