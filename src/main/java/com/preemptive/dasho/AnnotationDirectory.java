package com.preemptive.dasho;

import com.preemptive.dasho.AbstractIndexedList;
import com.preemptive.dasho.AnnotationInfo;
import com.preemptive.dasho.DexFileReader;
import com.preemptive.dasho.ImmutableHashSet;
import com.preemptive.dasho.ImmutableList;
import com.preemptive.dasho.IndexedSet;
import com.preemptive.dasho.NonNull;
import java.util.List;
import java.util.Set;

public abstract class AnnotationDirectory {
    public static final AnnotationDirectory EMPTY = new AnnotationDirectory(){

        @Override
        @NonNull
        public Set<? extends AnnotationInfo> getClassAnnotations() {
            return ImmutableHashSet.emptySet();
        }

        @Override
        @NonNull
        public AnnotationSetRef getFieldAnnotationRefs() {
            return AnnotationSetRef.EMPTY;
        }

        @Override
        @NonNull
        public AnnotationSetRef getMethodAnnotationRefs() {
            return AnnotationSetRef.EMPTY;
        }

        @Override
        @NonNull
        public AnnotationSetRef getParameterAnnotationRefs() {
            return AnnotationSetRef.EMPTY;
        }
    };

    @NonNull
    public abstract Set<? extends AnnotationInfo> getClassAnnotations();

    @NonNull
    public abstract AnnotationSetRef getFieldAnnotationRefs();

    @NonNull
    public abstract AnnotationSetRef getMethodAnnotationRefs();

    @NonNull
    public abstract AnnotationSetRef getParameterAnnotationRefs();

    @NonNull
    public static AnnotationDirectory read(@NonNull DexFileReader param0, int param1) {
        if (param1 == 0) {
            return EMPTY;
        }
        return new BufferAnnotationDirectory(param0, param1);
    }

    @NonNull
    public static Set<? extends AnnotationInfo> readAnnotationSet(final @NonNull DexFileReader param0, final int param1) {
        if (param1 != 0) {
            final int v2 = param0.getProtoIds().readSmallUint(param1);
            return new IndexedSet<AnnotationInfo>(){

                @Override
                @NonNull
                public AnnotationInfo get(int param12) {
                    int v22 = param0.getProtoIds().readSmallUint(param1 + 4 + 4 * param12);
                    return new AnnotationInfo(param0, v22);
                }

                @Override
                public int size() {
                    return v2;
                }
            };
        }
        return ImmutableHashSet.emptySet();
    }

    @NonNull
    public static List<Set<? extends AnnotationInfo>> readAnnotationRefLists(final @NonNull DexFileReader param0, final int param1) {
        if (param1 > 0) {
            final int v2 = param0.getProtoIds().readSmallUint(param1);
            return new AbstractIndexedList<Set<? extends AnnotationInfo>>(){

                @Override
                @NonNull
                public Set<? extends AnnotationInfo> getValue(int param12) {
                    int v22 = param0.getProtoIds().readSmallUint(param1 + 4 + (param12 << 2));
                    return AnnotationDirectory.readAnnotationSet(param0, v22);
                }

                @Override
                public int size() {
                    return v2;
                }
            };
        }
        return ImmutableList.asList2();
    }

    private static class BufferAnnotationDirectory
    extends AnnotationDirectory {
        @NonNull
        public final DexFileReader data;
        private final int offset;

        public BufferAnnotationDirectory(@NonNull DexFileReader param1, int param2) {
            this.data = param1;
            this.offset = param2;
        }

        public int getFieldCount() {
            return this.data.getProtoIds().readSmallUint(this.offset + 4);
        }

        public int getMethodCount() {
            return this.data.getProtoIds().readSmallUint(this.offset + 8);
        }

        public int getParameterCount() {
            return this.data.getProtoIds().readSmallUint(this.offset + 12);
        }

        @Override
        @NonNull
        public Set<? extends AnnotationInfo> getClassAnnotations() {
            DexFileReader dexFileReader = this.data;
            return BufferAnnotationDirectory.readAnnotationSet((DexFileReader)dexFileReader, (int)dexFileReader.getProtoIds().readSmallUint(this.offset));
        }

        @Override
        @NonNull
        public AnnotationSetRef getFieldAnnotationRefs() {
            int v1 = this.getFieldCount();
            if (v1 == 0) {
                return AnnotationSetRef.EMPTY;
            }
            return new AnnotationSetRefEntry(this.offset + 16, v1);
        }

        @Override
        @NonNull
        public AnnotationSetRef getMethodAnnotationRefs() {
            int v1 = this.getMethodCount();
            if (v1 == 0) {
                return AnnotationSetRef.EMPTY;
            }
            int v2 = this.getFieldCount();
            int v3 = this.offset + 16 + (v2 << 3);
            return new AnnotationSetRefEntry(v3, v1);
        }

        @Override
        @NonNull
        public AnnotationSetRef getParameterAnnotationRefs() {
            int v1 = this.getParameterCount();
            if (v1 == 0) {
                return AnnotationSetRef.EMPTY;
            }
            int v2 = this.getFieldCount();
            int v3 = this.getMethodCount();
            int v4 = this.offset + 16 + (v2 << 3) + (v3 << 3);
            return new AnnotationSetRefEntry(v4, v1);
        }

        private class AnnotationSetRefEntry
        implements AnnotationSetRef {
            private final int offset;
            private final int count;
            private int index;
            private int key;

            public AnnotationSetRefEntry(int param2, int param3) {
                this.offset = param2;
                this.count = param3;
                this.key = BufferAnnotationDirectory.this.data.getProtoIds().readSmallUint(param2);
                this.index = 0;
            }

            @Override
            public int findOffset(int param1) {
                while (this.key < param1 && this.index + 1 < this.count) {
                    ++this.index;
                    this.key = BufferAnnotationDirectory.this.data.getProtoIds().readSmallUint(this.offset + (this.index << 3));
                }
                if (this.key == param1) {
                    return BufferAnnotationDirectory.this.data.getProtoIds().readSmallUint(this.offset + (this.index << 3) + 4);
                }
                return 0;
            }
        }
    }

    public static interface AnnotationSetRef {
        public static final AnnotationSetRef EMPTY = new AnnotationSetRef(){

            @Override
            public int findOffset(int param1) {
                return 0;
            }
        };

        public int findOffset(int var1);
    }
}

