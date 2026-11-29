package com.preemptive.dasho;

import com.preemptive.dasho.BaseStringReference;
import com.preemptive.dasho.HashHelper;
import com.preemptive.dasho.MemberReferenceEntry;
import com.preemptive.dasho.NonNull;
import com.preemptive.dasho.ObjectEquality;
import com.preemptive.dasho.PackageName;
import java.util.Comparator;
import javax.annotation.Nullable;

public abstract class AbstractNameRule
implements MemberReferenceEntry {
    public static final Comparator<MemberReferenceEntry> NAME_ORDERING = new Comparator<MemberReferenceEntry>(){

        @Override
        public int compare(MemberReferenceEntry param1, MemberReferenceEntry param2) {
            String v3 = param1.getName();
            if (v3 == null) {
                if (param2.getName() != null) {
                    return 1;
                }
                return 0;
            }
            String v4 = param2.getName();
            if (v4 != null) {
                return v3.compareTo(param2.getName());
            }
            return -1;
        }
    };

    @Override
    @Nullable
    public PackageName getNameProvider() {
        final String v1 = this.getName();
        if (v1 == null) {
            return null;
        }
        return new BaseStringReference(){

            @Override
            @NonNull
            public String getName() {
                return v1;
            }
        };
    }

    @Override
    public int hashCode() {
        String v1 = this.getName();
        int v2 = v1 == null ? 0 : v1.hashCode();
        return v2 * 31 + this.getPosition();
    }

    @Override
    public boolean equals(@Nullable Object param1) {
        if (!(param1 instanceof MemberReferenceEntry)) return false;
        MemberReferenceEntry v2 = (MemberReferenceEntry)param1;
        if (!ObjectEquality.equal(this.getName(), v2.getName())) return false;
        if (this.getPosition() != v2.getPosition()) return false;
        return true;
    }

    @Override
    public int compareTo(@NonNull MemberReferenceEntry param1) {
        String v2 = this.getName();
        if (v2 == null) {
            if (param1.getName() == null) return HashHelper.compareInts(this.getPosition(), param1.getPosition());
            return 1;
        }
        String v3 = param1.getName();
        if (v3 == null) {
            return -1;
        }
        int v4 = v2.compareTo(param1.getName());
        if (v4 != 0) return v4;
        return HashHelper.compareInts(this.getPosition(), param1.getPosition());
    }
}

