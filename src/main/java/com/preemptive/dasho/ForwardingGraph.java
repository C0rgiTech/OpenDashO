package com.preemptive.dasho;

import com.preemptive.dasho.BytecodeAssembler;
import com.preemptive.dasho.DebugInfoWriter;
import com.preemptive.dasho.DebugItem2;
import com.preemptive.dasho.HiddenApiRestriction;
import com.preemptive.dasho.IndexSection;
import com.preemptive.dasho.Instruction;
import com.preemptive.dasho.MemberContainer;
import com.preemptive.dasho.MemberReferenceEntry;
import com.preemptive.dasho.NonNull;
import java.io.IOException;
import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.Set;
import javax.annotation.Nullable;

public interface ForwardingGraph<StringKey extends CharSequence, TypeKey extends CharSequence, TypeListKey, ClassKey, FieldKey, MethodKey, AnnotationSetKey, EncodedArrayKey>
extends IndexSection<ClassKey> {
    @NonNull
    public Collection<? extends ClassKey> getInternedClasses();

    @Nullable
    public Map.Entry<? extends ClassKey, Integer> findInternedEntry(@Nullable TypeKey var1);

    @NonNull
    public TypeKey bridge$getText(@NonNull ClassKey var1);

    public int bridge$getIntIndex(@NonNull ClassKey var1);

    @Nullable
    public TypeKey bridge$getName(@NonNull ClassKey var1);

    @Nullable
    public TypeListKey bridge$getValue(@NonNull ClassKey var1);

    @Nullable
    public StringKey bridge$getCharSequence(@NonNull ClassKey var1);

    @Nullable
    public EncodedArrayKey bridge$getEntry(@NonNull ClassKey var1);

    @NonNull
    public Collection<? extends FieldKey> bridge$getCollectionValues(@NonNull ClassKey var1);

    @NonNull
    public Collection<? extends FieldKey> bridge$getCollectionItems(@NonNull ClassKey var1);

    @NonNull
    public Collection<? extends FieldKey> bridge$getCollectionAll(@NonNull ClassKey var1);

    @NonNull
    public Collection<? extends MethodKey> bridge$getCollectionChildren(@NonNull ClassKey var1);

    @NonNull
    public Collection<? extends MethodKey> bridge$getCollectionMembers(@NonNull ClassKey var1);

    @NonNull
    public Collection<? extends MethodKey> bridge$getCollection(@NonNull ClassKey var1);

    public int bridge$getIntFlags(@NonNull FieldKey var1);

    public int bridge$getIntValue(@NonNull MethodKey var1);

    @NonNull
    public Set<HiddenApiRestriction> bridge$getSetChildren(@NonNull FieldKey var1);

    @NonNull
    public Set<HiddenApiRestriction> bridge$getSet(@NonNull MethodKey var1);

    @Nullable
    public AnnotationSetKey bridge$getNode(@NonNull ClassKey var1);

    @Nullable
    public AnnotationSetKey bridge$getDelegate(@NonNull FieldKey var1);

    @Nullable
    public AnnotationSetKey bridge$getObject(@NonNull MethodKey var1);

    @Nullable
    public List<? extends AnnotationSetKey> bridge$getListChildren(@NonNull MethodKey var1);

    @Nullable
    public Iterable<? extends DebugItem2> bridge$getIterableMembers(@NonNull MethodKey var1);

    @Nullable
    public Iterable<? extends StringKey> bridge$getIterableChildren(@NonNull MethodKey var1);

    public int bridge$size(@NonNull MethodKey var1);

    @Nullable
    public Iterable<? extends Instruction> incidentEdgesIterable(@NonNull MethodKey var1);

    @NonNull
    public List<? extends MemberContainer<? extends MemberReferenceEntry>> bridge$getList(@NonNull MethodKey var1);

    @Nullable
    public TypeKey getNodeName(@NonNull MemberReferenceEntry var1);

    @NonNull
    public BytecodeAssembler bridge$getKind(@NonNull MethodKey var1);

    public void bridge$setCount(@NonNull ClassKey var1, int var2);

    public int bridge$getCount(@NonNull ClassKey var1);

    public void bridge$setIntFlag(@NonNull MethodKey var1, int var2);

    public int bridge$getIntFlag(@NonNull MethodKey var1);

    public void bridge$setInt(@NonNull MethodKey var1, int var2);

    public int componentCount(@NonNull MethodKey var1);

    public void internClassNode(@NonNull DebugInfoWriter<StringKey, TypeKey> var1, DebugItem2 var2) throws IOException;
}

