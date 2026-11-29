package com.preemptive.dasho;

import com.preemptive.dasho.AbstractSortableItem;
import com.preemptive.dasho.DiagnosticMessage2;
import com.preemptive.dasho.FieldReference2;
import com.preemptive.dasho.FieldReferenceIndex;
import com.preemptive.dasho.ImmutableList;
import com.preemptive.dasho.IndexedTypeItem;
import com.preemptive.dasho.KeyedMultimap;
import com.preemptive.dasho.MethodHandleResolver;
import com.preemptive.dasho.MethodReferenceResolver;
import com.preemptive.dasho.NamedTypedItem;
import com.preemptive.dasho.NonNull;
import com.preemptive.dasho.Ordering;
import com.preemptive.dasho.PositionedDataOutputStream;
import com.preemptive.dasho.ProtoKeyResolver;
import com.preemptive.dasho.StringPoolIndexer;
import com.preemptive.dasho.TypeKeyRegistry;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Iterator;

public abstract class ConstantPoolWriter<StringKey, TypeKey, FieldRefKey extends FieldReference2, MethodRefKey extends DiagnosticMessage2, AnnotationElement extends NamedTypedItem, ProtoRefKey, MethodHandleKey extends IndexedTypeItem, EncodedValue> {
    @NonNull
    private final PositionedDataOutputStream poolBuilder;
    @NonNull
    private final StringPoolIndexer<StringKey, ?> stringPool;
    @NonNull
    private final TypeKeyRegistry<?, TypeKey, ?> typeKeyPool;
    @NonNull
    private final FieldReferenceIndex<?, ?, FieldRefKey, ?> fieldRefPool;
    @NonNull
    private final MethodReferenceResolver<?, ?, ?, MethodRefKey, ?> methodRefPool;
    @NonNull
    private final ProtoKeyResolver<?, ?, ProtoRefKey, ?> protoRefPool;
    @NonNull
    private final MethodHandleResolver<MethodHandleKey, ?, ?> methodHandlePool;
    @NonNull
    private final KeyedMultimap<StringKey, TypeKey, ?, AnnotationElement, EncodedValue> annotationPool;

    public ConstantPoolWriter(@NonNull PositionedDataOutputStream param1, @NonNull StringPoolIndexer<StringKey, ?> param2, @NonNull TypeKeyRegistry<?, TypeKey, ?> param3, @NonNull FieldReferenceIndex<?, ?, FieldRefKey, ?> param4, @NonNull MethodReferenceResolver<?, ?, ?, MethodRefKey, ?> param5, ProtoKeyResolver<?, ?, ProtoRefKey, ?> param6, MethodHandleResolver<MethodHandleKey, ?, ?> param7, @NonNull KeyedMultimap<StringKey, TypeKey, ?, AnnotationElement, EncodedValue> param8) {
        this.poolBuilder = param1;
        this.stringPool = param2;
        this.typeKeyPool = param3;
        this.fieldRefPool = param4;
        this.methodRefPool = param5;
        this.protoRefPool = param6;
        this.methodHandlePool = param7;
        this.annotationPool = param8;
    }

    public abstract void addConstant(@NonNull EncodedValue var1) throws IOException;

    public void writeMembers(TypeKey param1, Collection<? extends AnnotationElement> param2) throws IOException {
        this.poolBuilder.writePackedByte(29, 0);
        this.poolBuilder.writeSignedVarInt(this.typeKeyPool.indexOf(param1));
        this.poolBuilder.writeSignedVarInt(param2.size());
        ArrayList<AnnotationElement> v3 = new ArrayList<AnnotationElement>(param2);
        v3.sort(AbstractSortableItem.SORT_COMPARATOR);
        Iterator<AnnotationElement> v4 = v3.iterator();
        while (v4.hasNext()) {
            AnnotationElement v5 = v4.next();
            this.poolBuilder.writeSignedVarInt(this.stringPool.getItemOffset(this.annotationPool.getElementName(v5)));
            ConstantPoolWriter constantPoolWriter = this;
            constantPoolWriter.addConstant(constantPoolWriter.annotationPool.getElementValue(v5));
        }
        return;
    }

    public void collectEntries(Collection<? extends EncodedValue> param1) throws IOException {
        this.poolBuilder.writePackedByte(28, 0);
        this.poolBuilder.writeSignedVarInt(param1.size());
        for (EncodedValue v3 : param1) {
            this.addConstant(v3);
        }
    }

    public void addBoolean(boolean param1) throws IOException {
        this.poolBuilder.writePackedByte(31, param1 ? 1 : 0);
    }

    public void addByte(byte param1) throws IOException {
        this.poolBuilder.writePackedShort(0, param1);
    }

    public void addChar(char param1) throws IOException {
        this.poolBuilder.writePackedInt(3, param1);
    }

    public void addDouble(double param1) throws IOException {
        this.poolBuilder.writeDoubleAt(17, param1);
    }

    public void addFieldRef(@NonNull FieldRefKey param1) throws IOException {
        this.poolBuilder.writePackedInt(27, this.fieldRefPool.indexOf(param1));
    }

    public void addMethodRef(@NonNull FieldRefKey param1) throws IOException {
        this.poolBuilder.writePackedInt(25, this.fieldRefPool.indexOf(param1));
    }

    public void addFloat(float param1) throws IOException {
        this.poolBuilder.writeFloatAt(16, param1);
    }

    public void addInt(int param1) throws IOException {
        this.poolBuilder.writePackedShort(4, param1);
    }

    public void addLong(long param1) throws IOException {
        this.poolBuilder.writePackedLong(6, param1);
    }

    public void addAnnotation(@NonNull MethodRefKey param1) throws IOException {
        this.poolBuilder.writePackedInt(26, this.methodRefPool.indexOf(param1));
    }

    public void flush() throws IOException {
        this.poolBuilder.write(30);
    }

    public void addShort(int param1) throws IOException {
        this.poolBuilder.writePackedShort(2, param1);
    }

    public void addTypeKey(@NonNull StringKey param1) throws IOException {
        this.poolBuilder.writePackedInt(23, this.stringPool.indexOf(param1));
    }

    public void addFieldRefKey(@NonNull TypeKey param1) throws IOException {
        this.poolBuilder.writePackedInt(24, this.typeKeyPool.indexOf(param1));
    }

    public void addProtoRef(@NonNull ProtoRefKey param1) throws IOException {
        this.poolBuilder.writePackedInt(21, this.protoRefPool.indexOf(param1));
    }

    public void addInvokeDynamic(@NonNull MethodHandleKey param1) throws IOException {
        this.poolBuilder.writePackedInt(22, this.methodHandlePool.indexOf(param1));
    }
}

