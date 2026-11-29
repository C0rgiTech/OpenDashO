package com.preemptive.dasho;

import com.preemptive.dasho.ClassItemSource;
import com.preemptive.dasho.NonNull;
import java.io.IOException;
import java.util.List;
import javax.annotation.Nullable;

public interface ArtifactRepository<T extends ClassItemSource> {
    @NonNull
    public List<String> listEntries() throws IOException;

    @Nullable
    public ArtifactHandle<T> getEntryByName(@NonNull String var1) throws IOException;

    public static interface ArtifactHandle<T extends ClassItemSource> {
        @NonNull
        public T getDexData();
    }
}

