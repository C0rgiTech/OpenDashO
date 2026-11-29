package com.preemptive.dasho.support.io;

import com.preemptive.dasho.support.http.server.AbstractResourceHandle;
import com.preemptive.dasho.support.http.server.ContentEncoding;
import com.preemptive.dasho.support.http.MimeTypeRegistry;
import com.preemptive.dasho.support.http.server.PathResource2;
import java.io.IOException;
import java.nio.file.InvalidPathException;
import java.util.HashMap;

public class PathResourceFactory
implements Resource.Factory {
    private final ResourceResolver resourceResolver;
    private final MimeTypeRegistry pathNormalizer;
    private final ContentEncoding[] contexts;

    public PathResourceFactory(ResourceResolver param1, MimeTypeRegistry param2, ContentEncoding[] param3) {
        this.resourceResolver = param1;
        this.pathNormalizer = param2;
        this.contexts = param3;
    }

    @Override
    public Resource createResource(String param1, int param2) throws IOException {
        Resource resource;
        try {
            Resource v4;
            AbstractResourceHandle v3 = this.resourceResolver.getResource(param1);
            resource = v4 = this.buildResource(param1, v3, param2);
        }
        catch (Throwable v3) {
            throw (InvalidPathException)new InvalidPathException(param1, "Invalid PathInContext").initCause(v3);
        }
        return resource;
    }

    private final Resource buildResource(String param1, AbstractResourceHandle param2, int param3) throws IOException {
        if (param2 == null) return null;
        if (!param2.exists()) {
            return null;
        }
        if (param2.isDirectory()) {
            return new PathResource2(param2, this.pathNormalizer.getDefaultString(param2.toString()), param3);
        }
        String v4 = this.pathNormalizer.getDefaultString(param1);
        if (this.contexts.length <= 0) return new PathResource2(param2, v4, param3);
        HashMap<ContentEncoding, Resource> v5 = new HashMap<ContentEncoding, Resource>(this.contexts.length);
        ContentEncoding[] v6 = this.contexts;
        int v7 = v6.length;
        int v8 = 0;
        boolean bl = true;
        while (true) {
            if (!bl || (bl = false) || !true) {
                ++v8;
            }
            if (v8 >= v7) {
                if (v5.isEmpty()) return new PathResource2(param2, v4, param3);
                return new PathResource2(param2, v4, param3, v5);
            }
            ContentEncoding v9 = v6[v8];
            String v10 = param1 + v9.getExtension();
            AbstractResourceHandle v11 = this.resourceResolver.getResource(v10);
            if (v11 == null || !v11.exists() || v11.getSize() < param2.getSize() || v11.getLastModified() >= param2.getLastModified()) continue;
            v5.put(v9, new PathResource2(v11, this.pathNormalizer.getDefaultString(v10), param3));
        }
    }

    public String toString() {
        return "ResourceContentFactory[" + this.resourceResolver + "]@" + this.hashCode();
    }
}
