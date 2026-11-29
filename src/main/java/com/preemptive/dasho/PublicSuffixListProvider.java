package com.preemptive.dasho;

import com.preemptive.dasho.ArgumentAssertions;
import com.preemptive.dasho.CharsetConstants;
import com.preemptive.dasho.DomainSuffixMatcher;
import com.preemptive.dasho.DomainSuffixRule;
import com.preemptive.dasho.ProgressEventListener;
import com.preemptive.dasho.PublicSuffixListParser;
import com.preemptive.dasho.PublicSuffixType;
import com.preemptive.dasho.TypeResolverRegistry;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.net.URL;
import java.util.Arrays;
import java.util.List;

public final class PublicSuffixListProvider {
    private static volatile DomainSuffixMatcher INSTANCE;

    private static DomainSuffixMatcher parse(InputStream param0) throws IOException {
        List<DomainSuffixRule> v1 = new PublicSuffixListParser().parse(new InputStreamReader(param0, CharsetConstants.UTF_8));
        return new DomainSuffixMatcher(v1);
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     * Enabled aggressive block sorting
     * Enabled unnecessary exception pruning
     * Enabled aggressive exception aggregation
     */
    public static DomainSuffixMatcher load(URL param0) throws IOException {
        ArgumentAssertions.checkNotNull(param0, "URL");
        InputStream v1 = param0.openStream();
        DomainSuffixMatcher v2 = PublicSuffixListProvider.parse(v1);
        v1.close();
        return v2;
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     * Enabled aggressive block sorting
     * Enabled unnecessary exception pruning
     * Enabled aggressive exception aggregation
     */
    public static DomainSuffixMatcher getInstance() {
        if (INSTANCE != null) {
            return INSTANCE;
        }
        synchronized (PublicSuffixListProvider.class) {
            if (INSTANCE != null) {
                return INSTANCE;
            }
            URL v1 = PublicSuffixListProvider.class.getResource("/mozilla/public-suffix-list.txt");
            if (v1 == null) {
                INSTANCE = new DomainSuffixMatcher(PublicSuffixType.ICANN, Arrays.asList("com"), null);
                return INSTANCE;
            }
            try {
                INSTANCE = PublicSuffixListProvider.load(v1);
            }
            catch (IOException v2) {
                ProgressEventListener v3 = TypeResolverRegistry.getResolver(PublicSuffixListProvider.class);
                if (!v3.isProcessCancelled()) {
                    return INSTANCE;
                }
                v3.processError("Failure loading public suffix list from default resource", v2);
            }
            return INSTANCE;
        }
    }
}

