package com.preemptive.dasho.app.licensing;

import com.preemptive.dasho.support.io.FileAccessFactory;
import com.preemptive.dasho.support.http.HostResolver;
import com.preemptive.dasho.annotations.NonNull;
import com.preemptive.dasho.app.ProcessRunner;
import com.preemptive.dasho.engine.protection.ShelfLifeConstants;
import java.io.BufferedReader;
import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.util.Collections;
import java.util.List;
import javax.annotation.Nullable;

public class MachineIdProvider
implements HostResolver {
    private final FileAccessFactory fileSystem;

    public MachineIdProvider(FileAccessFactory param1) {
        this.fileSystem = param1;
    }

    @Override
    @Nullable
    public String getMachineId() {
        File v1 = this.fileSystem.getFile("/etc/machine-id");
        try {
            InputStream v2 = this.fileSystem.openInputStream(v1);
            try {
                InputStreamReader v4 = new InputStreamReader(v2);
                try {
                    BufferedReader v6 = new BufferedReader(v4);
                    try {
                        return v6.readLine();
                    }
                    finally {
                        v6.close();
                    }
                }
                finally {
                    v4.close();
                }
            }
            finally {
                v2.close();
            }
        }
        catch (IOException v0) {
            return null;
        }
    }
    @Override
    @NonNull
   public String getProcessorArchitecture() {
      var v1 = new ProcessRunner("uname").execWithTimeout(5, true, "-m");
      return v1 == null ? "(unknown: timeout)" : v1.trim();
   }

    @Override
    @NonNull
   public List<File> getPlatformDetails() {
      return Collections.singletonList(new File(ShelfLifeConstants.USER_HOME_DIR, ".preemptivesolutions").getAbsoluteFile());
   }
}
