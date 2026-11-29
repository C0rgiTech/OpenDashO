package com.preemptive.dasho;

import com.preemptive.dasho.AbstractSortableItem;
import com.preemptive.dasho.AnnotatedMember;
import com.preemptive.dasho.AnnotationSetProvider;
import com.preemptive.dasho.ArrayPayloadInstruction;
import com.preemptive.dasho.BoundedElement;
import com.preemptive.dasho.ByteBranchInstruction;
import com.preemptive.dasho.BytecodeAssembler;
import com.preemptive.dasho.BytecodeWriter;
import com.preemptive.dasho.CallSiteArrayLookup;
import com.preemptive.dasho.ChunkedOutputStream;
import com.preemptive.dasho.CollectionFactory;
import com.preemptive.dasho.ColumnNameFormatter;
import com.preemptive.dasho.ConstantPoolWriter;
import com.preemptive.dasho.DebugInfoWriter;
import com.preemptive.dasho.DebugItem2;
import com.preemptive.dasho.DexVersionResolver;
import com.preemptive.dasho.DiagnosticLocation;
import com.preemptive.dasho.DiagnosticMessage2;
import com.preemptive.dasho.DualRegisterInstruction;
import com.preemptive.dasho.EncodedArrayLookup;
import com.preemptive.dasho.ExclusionRule;
import com.preemptive.dasho.FieldInstruction;
import com.preemptive.dasho.FieldReference2;
import com.preemptive.dasho.FieldReferenceIndex;
import com.preemptive.dasho.FiveRegisterDoubleReferenceInstruction;
import com.preemptive.dasho.FiveRegisterInstruction;
import com.preemptive.dasho.ForwardingGraph;
import com.preemptive.dasho.HandlerRangeTable;
import com.preemptive.dasho.HashHelper;
import com.preemptive.dasho.HiddenApiRestriction;
import com.preemptive.dasho.ImmutableList;
import com.preemptive.dasho.IndexSection;
import com.preemptive.dasho.IndexedElement;
import com.preemptive.dasho.IndexedItem;
import com.preemptive.dasho.IndexedTypeItem;
import com.preemptive.dasho.Instruction;
import com.preemptive.dasho.InstructionWithReference;
import com.preemptive.dasho.IntBranchInstruction;
import com.preemptive.dasho.InvokeDynamicInstruction;
import com.preemptive.dasho.ItemKindPredicates;
import com.preemptive.dasho.ItemSection;
import com.preemptive.dasho.Iterables;
import com.preemptive.dasho.JumboReferenceInstruction;
import com.preemptive.dasho.KeyedMultimap;
import com.preemptive.dasho.LineNumberDebugItem3;
import com.preemptive.dasho.Lists;
import com.preemptive.dasho.MemberContainer;
import com.preemptive.dasho.MemberReferenceEntry;
import com.preemptive.dasho.MessageException;
import com.preemptive.dasho.MethodHandleResolver;
import com.preemptive.dasho.MethodInstruction;
import com.preemptive.dasho.MethodReferenceResolver;
import com.preemptive.dasho.NamedElement;
import com.preemptive.dasho.NamedTypedItem;
import com.preemptive.dasho.NibbleLiteralInstruction;
import com.preemptive.dasho.NoOperandInstruction;
import com.preemptive.dasho.NonNull;
import com.preemptive.dasho.OneRegisterInstruction;
import com.preemptive.dasho.OneRegisterInstruction2;
import com.preemptive.dasho.Opcode;
import com.preemptive.dasho.OpcodeMetadata;
import com.preemptive.dasho.Ordering;
import com.preemptive.dasho.OutputStreamFactory;
import com.preemptive.dasho.PackageName;
import com.preemptive.dasho.PositionedDataOutputStream;
import com.preemptive.dasho.ProtoKeyResolver;
import com.preemptive.dasho.QualifiedName;
import com.preemptive.dasho.RandomAccessDataStore;
import com.preemptive.dasho.ReferenceOffsetInstruction;
import com.preemptive.dasho.RegisterHigh16LiteralInstruction;
import com.preemptive.dasho.RegisterIndexInstruction;
import com.preemptive.dasho.RegisterRangeInstruction2;
import com.preemptive.dasho.RegisterReferenceInstruction;
import com.preemptive.dasho.RegisterShortLiteralInstruction;
import com.preemptive.dasho.RegisterShortLiteralInstruction2;
import com.preemptive.dasho.RelayOutputStream;
import com.preemptive.dasho.ShortBranchInstruction;
import com.preemptive.dasho.ShortLiteralInstruction;
import com.preemptive.dasho.SingleRegisterInstruction2;
import com.preemptive.dasho.SortedContentItem;
import com.preemptive.dasho.StringPoolIndexer;
import com.preemptive.dasho.SwitchEntryItem;
import com.preemptive.dasho.SwitchPayloadInstruction;
import com.preemptive.dasho.ThreeRegisterInstruction2;
import com.preemptive.dasho.TwoNibbleRegisterInstruction;
import com.preemptive.dasho.TwoRegisterBranchInstruction;
import com.preemptive.dasho.TwoRegisterOffsetInstruction;
import com.preemptive.dasho.TwoRegisterReferenceInstruction;
import com.preemptive.dasho.TwoWideRegisterInstruction;
import com.preemptive.dasho.TypeInstruction;
import com.preemptive.dasho.TypeKeyRegistry;
import com.preemptive.dasho.TypeMultimap;
import com.preemptive.dasho.TypeName;
import com.preemptive.dasho.TypedElement;
import java.io.ByteArrayOutputStream;
import java.io.FilterOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.Comparator;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.zip.Adler32;
import javax.annotation.Nullable;

public abstract class DexWriter<StringKey extends CharSequence, StringRef extends TypeName, TypeKey extends CharSequence, TypeRef extends PackageName, ProtoRefKey extends QualifiedName, FieldRefKey extends FieldReference2, MethodRefKey extends DiagnosticMessage2, ClassKey extends Comparable<? super ClassKey>, CallSiteKey extends DiagnosticLocation, MethodHandleKey extends IndexedTypeItem, AnnotationKey extends AnnotatedMember, AnnotationSetKey, TypeListKey, FieldKey, MethodKey, EncodedArrayKey, EncodedValue, AnnotationElement extends NamedTypedItem, StringSectionType extends StringPoolIndexer<StringKey, StringRef>, TypeSectionType extends TypeKeyRegistry<StringKey, TypeKey, TypeRef>, ProtoSectionType extends ProtoKeyResolver<StringKey, TypeKey, ProtoRefKey, TypeListKey>, FieldSectionType extends FieldReferenceIndex<StringKey, TypeKey, FieldRefKey, FieldKey>, MethodSectionType extends MethodReferenceResolver<StringKey, TypeKey, ProtoRefKey, MethodRefKey, MethodKey>, ClassSectionType extends ForwardingGraph<StringKey, TypeKey, TypeListKey, ClassKey, FieldKey, MethodKey, AnnotationSetKey, EncodedArrayKey>, CallSiteSectionType extends CallSiteArrayLookup<CallSiteKey, EncodedArrayKey>, MethodHandleSectionType extends MethodHandleResolver<MethodHandleKey, FieldRefKey, MethodRefKey>, TypeListSectionType extends TypeMultimap<TypeKey, TypeListKey>, AnnotationSectionType extends KeyedMultimap<StringKey, TypeKey, AnnotationKey, AnnotationElement, EncodedValue>, AnnotationSetSectionType extends AnnotationSetProvider<AnnotationKey, AnnotationSetKey>, EncodedArraySectionType extends EncodedArrayLookup<EncodedArrayKey, EncodedValue>> {
    public final OpcodeMetadata dexPool;
    public int stringIdsSectionOffset = 0;
    public int typeIdsSectionOffset = 0;
    public int protoIdsSectionOffset = 0;
    public int fieldIdsSectionOffset = 0;
    public int methodIdsSectionOffset = 0;
    public int classDefsSectionOffset = 0;
    public int methodHandlesSectionOffset = 0;
    public int callSitesSectionOffset = 0;
    public int dataSectionOffset = 0;
    public int mapSectionOffset = 0;
    public int debugInfoSectionOffset = 0;
    public int codeItemSectionOffset = 0;
    public int annotationDirectorySectionOffset = 0;
    public int annotationSetSectionOffset = 0;
    public int annotationsSectionOffset = 0;
    public int encodedArraySectionOffset = 0;
    public int typeListSectionOffset = 0;
    public int stringDataSectionOffset = 0;
    public int mapSectionSize = 0;
    public int classDataSectionOffset = 0;
    public boolean sectionOffsetsComputed = false;
    public int headerSectionOffset = 0;
    public int staticValueSectionOffset = 0;
    public int interfaceSectionOffset = 0;
    public int sectionCount = 0;
    public int headerSize = 0;
    public final StringSectionType stringPool;
    public final TypeSectionType typePool;
    public final ProtoSectionType protoPool;
    public final FieldSectionType fieldPool;
    public final MethodSectionType methodPool;
    public final ClassSectionType typeListPool;
    public final CallSiteSectionType callSitePool;
    public final MethodHandleSectionType methodHandlePool;
    public final TypeListSectionType classPool;
    public final AnnotationSectionType classDataPool;
    public final AnnotationSetSectionType debugInfoPool;
    public final EncodedArraySectionType encodedArrayPool;
    private final IndexSection<?>[] sectionWriters;
    private Comparator<Map.Entry<? extends CallSiteKey, Integer>> callSiteComparator = new Comparator<Map.Entry<? extends CallSiteKey, Integer>>(){

        @Override
        public int compare(Map.Entry<? extends CallSiteKey, Integer> param1, Map.Entry<? extends CallSiteKey, Integer> param2) {
            int v3 = DexWriter.this.encodedArrayPool.getIndex(DexWriter.this.callSitePool.getEncodedArrayKey((CallSiteKey)((DiagnosticLocation)param1.getKey())));
            int v4 = DexWriter.this.encodedArrayPool.getIndex(DexWriter.this.callSitePool.getEncodedArrayKey((CallSiteKey)((DiagnosticLocation)param2.getKey())));
            return HashHelper.compareInts(v3, v4);
        }
    };
    private static Comparator<Map.Entry> entryComparator = new Comparator<Map.Entry>(){

        @Override
        public int compare(Map.Entry param1, Map.Entry param2) {
            return param1.getKey().toString().compareTo(param2.getKey().toString());
        }
    };

    public DexWriter(OpcodeMetadata param1) {
        this.dexPool = param1;
        Context v2 = this.newSectionAccessor();
        this.stringPool = v2.getStringSection();
        this.typePool = v2.getTypeSection();
        this.protoPool = v2.getProtoSection();
        this.fieldPool = v2.getFieldSection();
        this.methodPool = v2.getMethodSection();
        this.typeListPool = v2.getClassSection();
        this.callSitePool = v2.getCallSiteSection();
        this.methodHandlePool = v2.getMethodHandleSection();
        this.classPool = v2.getTypeListSection();
        this.classDataPool = v2.getAnnotationSection();
        this.debugInfoPool = v2.getAnnotationSetSection();
        this.encodedArrayPool = v2.getEncodedArraySection();
        this.sectionWriters = new IndexSection[]{this.typePool, this.protoPool, this.fieldPool, this.methodPool, this.callSitePool, this.methodHandlePool};
    }

    @NonNull
    public abstract Context newSectionAccessor();

    public abstract void writeEncodedValue(@NonNull DexSectionWriter var1, @NonNull EncodedValue var2) throws IOException;

    private static <T extends Comparable<? super T>> Comparator<Map.Entry<? extends T, ?>> getEntryComparator() {
        return new Comparator<Map.Entry<? extends T, ?>>(){

            @Override
            public int compare(Map.Entry<? extends T, ?> param1, Map.Entry<? extends T, ?> param2) {
                return ((Comparable)param1.getKey()).compareTo(param2.getKey());
            }
        };
    }

    private final int getHeaderSize() {
        return 112 + (this.stringPool.size() << 2) + (this.typePool.size() << 2) + this.protoPool.size() * 12 + (this.fieldPool.size() << 3) + (this.methodPool.size() << 3) + (this.typeListPool.size() << 5) + (this.callSitePool.size() << 2) + (this.methodHandlePool.size() << 3);
    }

    public void writeTo(@NonNull RandomAccessDataStore param1) throws IOException {
        this.writeToWithArguments(param1, ChunkedOutputStream.newFactory());
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     * Enabled aggressive block sorting
     * Enabled unnecessary exception pruning
     * Enabled aggressive exception aggregation
     */
    public void writeToWithArguments(@NonNull RandomAccessDataStore param1, @NonNull OutputStreamFactory param2) throws IOException {
       try {
          int v3 = this.getHeaderSize();
          PositionedDataOutputStream v4 = getWriter(param1, 0);
          PositionedDataOutputStream v5 = getWriter(param1, 112);
          PositionedDataOutputStream v6 = getWriter(param1, v3);

          try {
             this.writeHeader(v5, v6);
             this.writeStringIds(v5);
             this.writeData(v6);
             this.writeTypeIds(v5);
             this.writeProtoIds(v5);
             this.writeFieldIds(v5);
             PositionedDataOutputStream v7 = getWriter(param1, v5.getPosition() + (this.typeListPool.size() << 5) + (this.callSitePool.size() << 2));

             try {
                this.writeMethodHandles(v7);
             } finally {
                v7.close();
             }

             this.writeDebugInfos(v6);
             PositionedDataOutputStream v8 = getWriter(param1, v5.getPosition() + (this.typeListPool.size() << 5));

             try {
                this.writeMethodIds(v8);
             } finally {
                v8.close();
             }

             this.writeCodeItems(v6);
             this.writeAnnotationSets(v6);
             this.writeAnnotationDirectories(v6);
             this.writeEncodedArrays(v6);
             this.writeEncodedArray(v6, param2.createOutputStream());
             this.writeMapSection(param1, v5, v6);
             this.writeClassDefs(v6);
             this.writeCodeItem(v4, v3, v6.getPosition());
          } finally {
             v4.close();
             v5.close();
             v6.close();
          }

          this.writeHeaderOnly(param1);
          this.writeHeaderItems(param1);
       } finally {
          param1.close();
       }
    }

    private final void writeHeaderOnly(@NonNull RandomAccessDataStore param1) throws IOException {
        MessageDigest v2;
        try {
            v2 = MessageDigest.getInstance("SHA-1");
        }
        catch (NoSuchAlgorithmException v3) {
            throw new RuntimeException(v3);
        }
        byte[] v3 = new byte[4096];
        InputStream v4 = param1.openInputStream(32);
        int v5 = v4.read(v3);
        while (v5 >= 0) {
            v2.update(v3, 0, v5);
            v5 = v4.read(v3);
        }
        byte[] v6 = v2.digest();
        if (v6.length != 20) {
            throw new RuntimeException("unexpected digest write: " + v6.length + " bytes");
        }
        OutputStream v7 = param1.openOutputStream(12);
        v7.write(v6);
        v7.close();
        return;
    }

    private final void writeHeaderItems(@NonNull RandomAccessDataStore param1) throws IOException {
        Adler32 v2 = new Adler32();
        byte[] v3 = new byte[4096];
        InputStream v4 = param1.openInputStream(12);
        int v5 = v4.read(v3);
        while (v5 >= 0) {
            v2.update(v3, 0, v5);
            v5 = v4.read(v3);
        }
        OutputStream v6 = param1.openOutputStream(8);
        PositionedDataOutputStream.writeByteStatic(v6, (int)v2.getValue());
        v6.close();
    }

    private static PositionedDataOutputStream getWriter(RandomAccessDataStore param0, int param1) throws IOException {
        return new PositionedDataOutputStream(param0.openOutputStream(param1), param1);
    }

    private final void writeHeader(@NonNull PositionedDataOutputStream param1, @NonNull PositionedDataOutputStream param2) throws IOException {
        this.stringIdsSectionOffset = param1.getPosition();
        this.dataSectionOffset = param2.getPosition();
        int v3 = 0;
        ArrayList<Map.Entry> v4 = Lists.newArrayListFromIterable(this.stringPool.getMapperEntries());
        Collections.sort(v4, entryComparator);
        for (Map.Entry v6 : v4) {
            v6.setValue(v3++);
            param1.writeInt(param2.getPosition());
            String v7 = ((CharSequence)v6.getKey()).toString();
            param2.writeSignedVarInt(v7.length());
            param2.writeUtf8(v7);
            param2.write(0);
        }
    }

    private final void writeStringIds(@NonNull PositionedDataOutputStream param1) throws IOException {
        this.typeIdsSectionOffset = param1.getPosition();
        int v2 = 0;
        ArrayList<Map.Entry> v3 = Lists.newArrayListFromIterable(this.typePool.getMapperEntries());
        Collections.sort(v3, entryComparator);
        for (Map.Entry v5 : v3) {
            v5.setValue(v2++);
            param1.writeInt(this.stringPool.indexOf(((StringKey)this.typePool.getNameKey((TypeKey)((CharSequence)v5.getKey())))));
        }
    }

    private final void writeTypeIds(@NonNull PositionedDataOutputStream param1) throws IOException {
        this.protoIdsSectionOffset = param1.getPosition();
        int v2 = 0;
        ArrayList v3 = Lists.newArrayListFromIterable(this.protoPool.getMapperEntries());
        Collections.sort(v3, (Comparator)DexWriter.getEntryComparator());
        Iterator v4 = v3.iterator();
        while (v4.hasNext()) {
            Map.Entry v5 = (Map.Entry)v4.next();
            v5.setValue(v2++);
            QualifiedName v6 = (QualifiedName)v5.getKey();
            param1.writeInt(this.stringPool.indexOf(((StringKey)this.protoPool.createValueList((ProtoRefKey)v6))));
            param1.writeInt(this.typePool.indexOf(((TypeKey)this.protoPool.getDisplayName((ProtoRefKey)v6))));
            param1.writeInt(this.classPool.getItemIndex(this.protoPool.getTypeListKey((ProtoRefKey)v6)));
        }
        return;
    }

    private final void writeProtoIds(@NonNull PositionedDataOutputStream param1) throws IOException {
        this.fieldIdsSectionOffset = param1.getPosition();
        int v2 = 0;
        ArrayList v3 = Lists.newArrayListFromIterable(this.fieldPool.getMapperEntries());
        Collections.sort(v3, (Comparator)DexWriter.getEntryComparator());
        Iterator v4 = v3.iterator();
        while (v4.hasNext()) {
            Map.Entry v5 = (Map.Entry)v4.next();
            v5.setValue(v2++);
            FieldReference2 v6 = (FieldReference2)v5.getKey();
            param1.writeUnsignedShort(this.typePool.indexOf(((TypeKey)this.fieldPool.getDeclaringType((FieldRefKey)v6))));
            param1.writeUnsignedShort(this.typePool.indexOf(((TypeKey)this.fieldPool.getMemberName((FieldRefKey)v6))));
            param1.writeInt(this.stringPool.indexOf(((StringKey)this.fieldPool.getDescriptor((FieldRefKey)v6))));
        }
        return;
    }

    private final void writeFieldIds(@NonNull PositionedDataOutputStream param1) throws IOException {
        this.methodIdsSectionOffset = param1.getPosition();
        int v2 = 0;
        ArrayList<Map.Entry> v3 = Lists.newArrayListFromIterable(this.methodPool.getMapperEntries());
        Collections.sort(v3, (Comparator)DexWriter.getEntryComparator());
        for (Map.Entry v5 : v3) {
            v5.setValue(v2++);
            DiagnosticMessage2 v6 = (DiagnosticMessage2)v5.getKey();
            param1.writeUnsignedShort(this.typePool.indexOf(((TypeKey)this.methodPool.getDefiningType((MethodRefKey)v6))));
            param1.writeUnsignedShort(this.protoPool.indexOf(this.methodPool.getPrototype((MethodRefKey)v6)));
            param1.writeInt(this.stringPool.indexOf(((StringKey)this.methodPool.getDescriptor((MethodRefKey)v6))));
        }
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     * Enabled aggressive block sorting
     * Enabled unnecessary exception pruning
     * Enabled aggressive exception aggregation
     */
    private final void writeMapSection(
       @NonNull RandomAccessDataStore param1, @NonNull PositionedDataOutputStream param2, @NonNull PositionedDataOutputStream param3
    ) throws IOException {
       this.classDefsSectionOffset = param2.getPosition();
       this.mapSectionOffset = param3.getPosition();
       ArrayList<Map.Entry> v4 = Lists.newArrayListFromIterable(this.typeListPool.getMapperEntries());
       Collections.sort(v4, (Comparator)getEntryComparator());
       int v5 = 0;

       for (Map.Entry v7 : v4) {
          v5 = this.writeMapItem(param2, param3, v5, v7);
       }

       if (this.hasSectionOffsets()) {
          this.mapSectionSize = param3.getPosition();
          DexWriter.Section var14 = new DexWriter.Section(param1, param3, v4.size());

          try {
             for (Map.Entry v8 : v4) {
                for (Object v10 : this.typeListPool.bridge$getCollectionValues((ClassKey)v8.getKey())) {
                   var14.writeSection(this.typeListPool.bridge$getSetChildren((FieldKey)v10));
                }

                for (Object var19 : this.typeListPool.bridge$getCollectionItems((ClassKey)v8.getKey())) {
                   var14.writeSection(this.typeListPool.bridge$getSetChildren((FieldKey)var19));
                }

                for (Object var20 : this.typeListPool.bridge$getCollectionChildren((ClassKey)v8.getKey())) {
                   var14.writeSection(this.typeListPool.bridge$getSet((MethodKey)var20));
                }

                for (Object var21 : this.typeListPool.bridge$getCollectionMembers((ClassKey)v8.getKey())) {
                   var14.writeSection(this.typeListPool.bridge$getSet((MethodKey)var21));
                }

                var14.begin();
             }
          } finally {
             var14.end();
          }
       }
    }

    private final boolean hasSectionOffsets() {
        return this.sectionOffsetsComputed && this.dexPool.minValue >= 29;
    }

    private final int writeMapItem(
       @NonNull PositionedDataOutputStream param1, @NonNull PositionedDataOutputStream param2, int param3, @Nullable Map.Entry<? extends ClassKey, Integer> param4
    ) throws IOException {
       if (param4 == null) {
          return param3;
       } else if ((Integer)param4.getValue() != -1) {
          return param3;
       } else {
          ClassKey v5 = param4.getKey();
          param4.setValue(0);
          Map.Entry<? extends ClassKey, Integer> v6 = this.typeListPool.findInternedEntry(this.typeListPool.bridge$getName((ClassKey)v5));
          param3 = this.writeMapItem(param1, param2, param3, v6);

          for (TypeKey v8 : this.classPool.getCollection(this.typeListPool.bridge$getValue((ClassKey)v5))) {
             Map.Entry<? extends ClassKey, Integer> v9 = this.typeListPool.findInternedEntry((TypeKey)v8);
             param3 = this.writeMapItem(param1, param2, param3, v9);
          }

          param4.setValue(param3++);
          param1.writeInt(this.typePool.indexOf(this.typeListPool.bridge$getText((ClassKey)v5)));
          param1.writeInt(this.typeListPool.bridge$getIntIndex((ClassKey)v5));
          param1.writeInt(this.typePool.getItemOffset(this.typeListPool.bridge$getName((ClassKey)v5)));
          param1.writeInt(this.classPool.getItemIndex(this.typeListPool.bridge$getValue((ClassKey)v5)));
          param1.writeInt(this.stringPool.getItemOffset(this.typeListPool.bridge$getCharSequence((ClassKey)v5)));
          param1.writeInt(this.typeListPool.bridge$getCount((ClassKey)v5));
          Collection<? extends FieldKey> var15 = this.typeListPool.bridge$getCollectionValues((ClassKey)v5);
          Collection<? extends FieldKey> var16 = this.typeListPool.bridge$getCollectionItems((ClassKey)v5);
          Collection<? extends MethodKey> var17 = this.typeListPool.bridge$getCollectionChildren((ClassKey)v5);
          Collection<? extends MethodKey> v10 = this.typeListPool.bridge$getCollectionMembers((ClassKey)v5);
          boolean v11 = var15.size() > 0 || var16.size() > 0 || var17.size() > 0 || v10.size() > 0;
          if (v11) {
             param1.writeInt(param2.getPosition());
          } else {
             param1.writeInt(0);
          }

          EncodedArrayKey v12 = this.typeListPool.bridge$getEntry((ClassKey)v5);
          if (v12 != null) {
             param1.writeInt(this.encodedArrayPool.getIndex(v12));
          } else {
             param1.writeInt(0);
          }

          if (v11) {
             this.headerSize++;
             param2.writeSignedVarInt(var15.size());
             param2.writeSignedVarInt(var16.size());
             param2.writeSignedVarInt(var17.size());
             param2.writeSignedVarInt(v10.size());
             this.writeCallSites(param2, var15);
             this.writeCallSites(param2, var16);
             this.writeAnnotations(param2, var17);
             this.writeAnnotations(param2, v10);
          }

          return param3;
       }
    }

    private final void writeMethodIds(PositionedDataOutputStream param1) throws IOException {
        this.methodHandlesSectionOffset = param1.getPosition();
        ArrayList<Map.Entry> v2 = Lists.newArrayListFromIterable(this.callSitePool.getMapperEntries());
        Collections.sort(v2, (Comparator)this.callSiteComparator);
        int v3 = 0;
        for (Map.Entry v5 : v2) {
            v5.setValue(v3++);
            param1.writeInt(this.encodedArrayPool.getIndex(this.callSitePool.getEncodedArrayKey((CallSiteKey)((DiagnosticLocation)v5.getKey()))));
        }
    }

    private final void writeMethodHandles(PositionedDataOutputStream param1) throws IOException {
        IndexedTypeItem v5;
        this.callSitesSectionOffset = param1.getPosition();
        int v2 = 0;
        Iterator v3 = this.methodHandlePool.getMapperEntries().iterator();
        boolean bl = true;
        block4: while (true) {
            int v6 = 0;
            if (!bl || (bl = false) || !true) {
                param1.writeUnsignedShort(v6);
                param1.writeUnsignedShort(0);
            }
            if (!v3.hasNext()) {
                return;
            }
            Map.Entry v4 = (Map.Entry)v3.next();
            v4.setValue(v2++);
            v5 = (IndexedTypeItem)v4.getKey();
            param1.writeUnsignedShort(v5.getMethodHandleType());
            param1.writeUnsignedShort(0);
            switch (v5.getMethodHandleType()) {
                case 0: 
                case 1: 
                case 2: 
                case 3: {
                    v6 = this.fieldPool.indexOf(this.methodHandlePool.resolveFieldRef((MethodHandleKey)v5));
                    continue block4;
                }
                case 4: 
                case 5: 
                case 6: 
                case 7: 
                case 8: {
                    v6 = this.methodPool.indexOf(this.methodHandlePool.resolveMethodRef((MethodHandleKey)v5));
                    continue block4;
                }
            }
            break;
        }
        throw new MessageException("Invalid method handle type: %d", v5.getMethodHandleType());
    }

    private final void writeCallSites(@NonNull PositionedDataOutputStream param1, @NonNull Collection<? extends FieldKey> param2) throws IOException {
        int v3 = 0;
        Iterator<? extends FieldKey> v4 = param2.iterator();
        while (v4.hasNext()) {
            FieldKey v5 = v4.next();
            int v6 = this.fieldPool.visitInstruction(v5);
            if (!this.typeListPool.bridge$getSetChildren(v5).isEmpty()) {
                this.sectionOffsetsComputed = true;
            }
            param1.writeSignedVarInt(v6 - v3);
            param1.writeSignedVarInt(this.typeListPool.bridge$getIntFlags(v5));
            v3 = v6;
        }
        return;
    }

    private final void writeAnnotations(@NonNull PositionedDataOutputStream param1, @NonNull Collection<? extends MethodKey> param2) throws IOException {
        int v3 = 0;
        Iterator<? extends MethodKey> v4 = param2.iterator();
        boolean bl = true;
        while (true) {
            MethodKey v5 = null;
            int v6 = 0;
            if (!bl || (bl = false) || !true) {
                param1.writeSignedVarInt(v6 - v3);
                param1.writeSignedVarInt(this.typeListPool.bridge$getIntValue(v5));
                param1.writeSignedVarInt(this.typeListPool.componentCount(v5));
                v3 = v6;
            }
            if (!v4.hasNext()) {
                return;
            }
            v5 = v4.next();
            v6 = this.methodPool.getMethodIndex(v5);
            if (this.typeListPool.bridge$getSet(v5).isEmpty()) continue;
            this.sectionOffsetsComputed = true;
        }
    }

    private final void writeData(@NonNull PositionedDataOutputStream param1) throws IOException {
        param1.alignOutput();
        this.debugInfoSectionOffset = param1.getPosition();
        Iterator v2 = ((Collection)this.classPool.getEntries()).iterator();
        while (v2.hasNext()) {
            Map.Entry v3 = (Map.Entry)v2.next();
            param1.alignOutput();
            v3.setValue(param1.getPosition());
            Collection v4 = this.classPool.getCollection((TypeListKey)v3.getKey());
            param1.writeInt(v4.size());
            Iterator v5 = v4.iterator();
            while (v5.hasNext()) {
                param1.writeUnsignedShort(this.typePool.indexOf((TypeKey)v5.next()));
            }
        }
    }

    private final void writeDebugInfos(@NonNull PositionedDataOutputStream param1) throws IOException {
        DexSectionWriter v2 = new DexSectionWriter(param1);
        this.codeItemSectionOffset = param1.getPosition();
        Iterator v3 = ((Collection)this.encodedArrayPool.getEntries()).iterator();
        while (v3.hasNext()) {
            Map.Entry v4 = (Map.Entry)v3.next();
            v4.setValue(param1.getPosition());
            List v5 = this.encodedArrayPool.collectDiagnostics((EncodedArrayKey)v4.getKey());
            param1.writeSignedVarInt(v5.size());
            Iterator v6 = v5.iterator();
            while (v6.hasNext()) {
                this.writeEncodedValue(v2, (EncodedValue)v6.next());
            }
        }
    }

    private final void writeCodeItems(@NonNull PositionedDataOutputStream param1) throws IOException {
        DexSectionWriter v2 = new DexSectionWriter(param1);
        this.annotationDirectorySectionOffset = param1.getPosition();
        Iterator v3 = ((Collection)this.classDataPool.getEntries()).iterator();
        while (v3.hasNext()) {
            Map.Entry v4 = (Map.Entry)v3.next();
            v4.setValue(param1.getPosition());
            AnnotatedMember v5 = (AnnotatedMember)v4.getKey();
            param1.writeByte(this.classDataPool.getTypeIndex((AnnotationKey)v5));
            param1.writeSignedVarInt(this.typePool.indexOf((TypeKey)this.classDataPool.getTypeName((AnnotationKey)v5)));
            ImmutableList v6 = Ordering.from(AbstractSortableItem.SORT_COMPARATOR).sortedCopy(this.classDataPool.getElements((AnnotationKey)v5));
            param1.writeSignedVarInt(v6.size());
            Iterator v7 = v6.iterator();
            while (v7.hasNext()) {
                NamedTypedItem v8 = (NamedTypedItem)v7.next();
                param1.writeSignedVarInt(this.stringPool.indexOf((StringKey)this.classDataPool.getElementName((AnnotationElement)v8)));
                this.writeEncodedValue(v2, (EncodedValue)this.classDataPool.getElementValue((AnnotationElement)v8));
            }
        }
    }

    private final void writeAnnotationSets(@NonNull PositionedDataOutputStream param1) throws IOException {
        param1.alignOutput();
        this.annotationSetSectionOffset = param1.getPosition();
        if (this.isSectionCountKnown()) {
            param1.writeInt(0);
        }
        Iterator v2 = ((Collection)this.debugInfoPool.getEntries()).iterator();
        while (v2.hasNext()) {
            Map.Entry v3 = (Map.Entry)v2.next();
            ImmutableList v4 = Ordering.from(SortedContentItem.comparator).sortedCopy(this.debugInfoPool.collectTypesFor((AnnotationSetKey)v3.getKey()));
            param1.alignOutput();
            v3.setValue(param1.getPosition());
            param1.writeInt(v4.size());
            for (Object v6 : v4) {
                param1.writeInt(this.classDataPool.getIndex((AnnotationKey)v6));
            }
        }
    }

   private final void writeAnnotationDirectories(@NonNull PositionedDataOutputStream param1) throws IOException {
      param1.alignOutput();
      this.annotationsSectionOffset = param1.getPosition();
      var v2 = CollectionFactory.newHashMap();

      for (Object v4 : this.typeListPool.getInternedClasses()) {
         for (Object v6 : this.typeListPool.bridge$getCollection((ClassKey)v4)) {
            var v7 = this.typeListPool.bridge$getListChildren((MethodKey)v6);
            if (v7 != null) {
               var v8 = (Integer)v2.get(v7);
               if (v8 != null) {
                  this.typeListPool.bridge$setIntFlag((MethodKey)v6, v8);
               } else {
                  param1.alignOutput();
                  int v9 = param1.getPosition();
                  this.typeListPool.bridge$setIntFlag((MethodKey)v6, v9);
                  v2.put(v7, v9);
                  this.headerSectionOffset++;
                  param1.writeInt(v7.size());

                  for (Object v11 : v7) {
                     if (this.debugInfoPool.collectTypesFor((AnnotationSetKey)v11).size() > 0) {
                        param1.writeInt(this.debugInfoPool.getIndex((AnnotationSetKey)v11));
                     } else if (this.isSectionCountKnown()) {
                        param1.writeInt(this.annotationSetSectionOffset);
                     } else {
                        param1.writeInt(0);
                     }
                  }
               }
            }
         }
      }
   }

   private final void writeEncodedArrays(@NonNull PositionedDataOutputStream param1) throws IOException {
      param1.alignOutput();
      this.encodedArraySectionOffset = param1.getPosition();
      var v2 = CollectionFactory.newHashMap();
      var v3 = ByteBuffer.allocate(65536);
      v3.order(ByteOrder.LITTLE_ENDIAN);

      for (Object v5 : this.typeListPool.getInternedClasses()) {
         var v6 = this.typeListPool.bridge$getCollectionAll((ClassKey)v5);
         var v7 = this.typeListPool.bridge$getCollection((ClassKey)v5);
         int v8 = (v6.size() << 3) + (v7.size() << 4);
         if (v8 > v3.capacity()) {
            v3 = ByteBuffer.allocate(v8);
            v3.order(ByteOrder.LITTLE_ENDIAN);
         }

         v3.clear();
         int v9 = 0;
         int v10 = 0;
         int v11 = 0;

         for (Object v13 : v6) {
            var v14 = this.typeListPool.bridge$getDelegate((FieldKey)v13);
            if (v14 != null) {
               v9++;
               v3.putInt(this.fieldPool.visitInstruction((FieldKey)v13));
               v3.putInt(this.debugInfoPool.getIndex(v14));
            }
         }

         for (Object var18 : v7) {
            var var21 = this.typeListPool.bridge$getObject((MethodKey)var18);
            if (var21 != null) {
               v10++;
               v3.putInt(this.methodPool.getMethodIndex((MethodKey)var18));
               v3.putInt(this.debugInfoPool.getIndex(var21));
            }
         }

         for (Object var19 : v7) {
            var var22 = this.typeListPool.bridge$getIntFlag((MethodKey)var19);
            if (var22 != 0) {
               v11++;
               v3.putInt(this.methodPool.getMethodIndex((MethodKey)var19));
               v3.putInt(var22);
            }
         }

         var var17 = this.typeListPool.bridge$getNode((ClassKey)v5);
         if (v9 == 0 && v10 == 0 && v11 == 0) {
            if (var17 == null) {
               continue;
            }

            var var20 = (Integer)v2.get(var17);
            if (var20 != null) {
               this.typeListPool.bridge$setCount((ClassKey)v5, var20);
               continue;
            }

            v2.put(var17, param1.getPosition());
         }

         this.staticValueSectionOffset++;
         this.typeListPool.bridge$setCount((ClassKey)v5, param1.getPosition());
         param1.writeInt(this.debugInfoPool.getItemIndex(var17));
         param1.writeInt(v9);
         param1.writeInt(v10);
         param1.writeInt(v11);
         param1.write(v3.array(), 0, v3.position());
      }
   }

   private final void writeEncodedArray(@NonNull PositionedDataOutputStream param1, @NonNull RelayOutputStream param2) throws IOException {
      var v3 = new ByteArrayOutputStream();
      this.typeListSectionOffset = param1.getPosition();
      var v4 = new DebugInfoWriter(this.stringPool, this.typePool, param1);
      var v5 = new PositionedDataOutputStream(param2, 0);
      ArrayList<DexWriter.OffsetItem> v6 = Lists.newArrayList();

      for (Object v8 : this.typeListPool.getInternedClasses()) {
         var v9 = this.typeListPool.bridge$getCollectionChildren((ClassKey)v8);
         var v10 = this.typeListPool.bridge$getCollectionMembers((ClassKey)v8);

         for (Object v13 : Iterables.concat(v9, v10)) {
            var v14 = this.typeListPool.bridge$getList((MethodKey)v13);
            var v15 = this.typeListPool.incidentEdgesIterable((MethodKey)v13);
            var v16 = this.typeListPool.bridge$getIterableMembers((MethodKey)v13);
            if (v15 != null && this.stringPool.isOverflowed()) {
               boolean v17 = false;

               for (Object v19 : v15) {
                  if (((Instruction)v19).getOpcode() == Opcode.CONST_STRING
                     && this.stringPool.getStringIndex((StringRef)((InstructionWithReference)v19).getReference()) >= 65536) {
                     v17 = true;
                     break;
                  }
               }

               if (v17) {
                  BytecodeAssembler var24 = this.typeListPool.bridge$getKind((MethodKey)v13);
                  this.writeTypeLists(var24);
                  v15 = var24.getInstructions();
                  v14 = var24.getSwitchEntries();
                  v16 = var24.getSecondaryItems();
               }
            }

            int var23 = this.writeClassData(param1, v4, this.typeListPool.bridge$getIterableChildren((MethodKey)v13), v16);

            int var25;
            try {
               var25 = this.writeEncodedInstructions(v5, v3, (MethodKey)v13, v14, (Iterable<? extends Instruction>)v15, var23);
            } catch (RuntimeException var20) {
               throw new MessageException(
                  var20, "Exception occurred while writing code_item for method %s", this.methodPool.resolveMethodReference((MethodKey)v13)
               );
            }

            if (var25 != -1) {
               v6.add(new DexWriter.OffsetItem(v13, var25));
            }
         }
      }

      param1.alignOutput();
      this.stringDataSectionOffset = param1.getPosition();
      v5.close();
      param2.writeTo(param1);
      param2.close();

      for (DexWriter.OffsetItem var22 : v6) {
         this.typeListPool.bridge$setInt((MethodKey)var22.item, this.stringDataSectionOffset + var22.offset);
      }
   }

    private final void writeTypeLists(@NonNull BytecodeAssembler param1) {
        List<AbstractInstruction> v2 = param1.getInstructions();
        int v3 = 0;
        boolean bl = true;
        while (true) {
            if (!bl || (bl = false) || !true) {
                ++v3;
            }
            if (v3 >= v2.size()) {
                return;
            }
            Instruction v4 = (Instruction)v2.get(v3);
            if (v4.getOpcode() != Opcode.CONST_STRING || this.stringPool.getStringIndex((StringRef)((TypeName)((InstructionWithReference)v4).getReference())) < 65536) continue;
            param1.replaceInstruction(v3, new JumboReferenceInstruction(Opcode.CONST_STRING_JUMBO, ((OneRegisterInstruction)v4).getRegisterA(), ((InstructionWithReference)v4).getReference()));
        }
    }

   private final int writeClassData(
      @NonNull PositionedDataOutputStream param1,
      @NonNull DebugInfoWriter param2,
      @Nullable Iterable<? extends StringKey> param3,
      @Nullable Iterable<? extends DebugItem2> param4
   ) throws IOException {
      int v5 = 0;
      int v6 = -1;
      if (param3 != null) {
         v5 = Iterables.size(param3);
         int v7 = 0;

         for (Object v9 : param3) {
            if (v9 != null) {
               v6 = v7;
            }

            v7++;
         }
      }

      if (v6 != -1 || param4 != null && !Iterables.isEmpty(param4)) {
         this.interfaceSectionOffset++;
         int var12 = param1.getPosition();
         var var13 = 0;
         if (param4 != null) {
            for (Object v10 : param4) {
               if (v10 instanceof LineNumberDebugItem3) {
                  var13 = ((LineNumberDebugItem3)v10).getLineNumber();
                  break;
               }
            }
         }

         param1.writeSignedVarInt(var13);
         param1.writeSignedVarInt(v5);
         if (param3 != null) {
            var var15 = 0;

            for (Object v11 : param3) {
               if (var15 == v5) {
                  break;
               }

               var15++;
               param1.writeSignedVarInt(this.stringPool.getItemOffset((StringKey)v11) + 1);
            }
         }

         if (param4 != null) {
            param2.reset(var13);

            for (Object var18 : param4) {
               this.typeListPool.internClassNode(param2, (DebugItem2)var18);
            }
         }

         param1.write(0);
         return var12;
      } else {
         return 0;
      }
   }

   private final int writeEncodedInstructions(
      @NonNull PositionedDataOutputStream param1,
      @NonNull ByteArrayOutputStream param2,
      @NonNull MethodKey param3,
      @NonNull List<? extends MemberContainer<? extends MemberReferenceEntry>> param4,
      @Nullable Iterable<? extends Instruction> param5,
      int param6
   ) throws IOException {
      if (param5 == null && param6 == 0) {
         return -1;
      } else {
         this.sectionCount++;
         param1.alignOutput();
         int v7 = param1.getPosition();
         param1.writeUnsignedShort(this.typeListPool.bridge$size((MethodKey)param3));
         boolean v8 = ExclusionRule.INCLUDE.matchesMask(this.typeListPool.bridge$getIntValue((MethodKey)param3));
         var v9 = this.classPool.getCollection(this.protoPool.getTypeListKey(this.methodPool.toPrototypeFromReference((MethodKey)param3)));
         param1.writeUnsignedShort(ColumnNameFormatter.measureAll(v9, v8));
         if (param5 != null) {
            param4 = HandlerRangeTable.mergeRanges(param4);
            int v10 = 0;
            int v11 = 0;

            for (Instruction v13 : param5) {
               v11 += v13.getSize();
               if (v13.getOpcode().opcodeValue == 3) {
                  var v14 = (InstructionWithReference)v13;
                  var v15 = (DiagnosticMessage2)v14.getReference();
                  var v16 = v13.getOpcode();
                  int v17;
                  if (ItemKindPredicates.isLineNumberItem(v16)) {
                     v17 = ((DualRegisterInstruction)v13).getRegisterCount();
                  } else {
                     v17 = ColumnNameFormatter.measureMemberRef(v15, ItemKindPredicates.isFrameItem(v16));
                  }

                  if (v17 > v10) {
                     v10 = v17;
                  }
               }
            }

            param1.writeUnsignedShort(v10);
            param1.writeUnsignedShort(param4.size());
            param1.writeInt(param6);
            BytecodeWriter var29 = BytecodeWriter.create(
               this.dexPool, param1,
               (StringPoolIndexer<?, TypeName>)(StringPoolIndexer<?, ?>)this.stringPool,
               (TypeKeyRegistry<?, ?, PackageName>)(TypeKeyRegistry<?, ?, ?>)this.typePool,
               (FieldReferenceIndex<?, ?, FieldReference2, ?>)(FieldReferenceIndex<?, ?, ?, ?>)this.fieldPool,
               (MethodReferenceResolver<?, ?, ?, DiagnosticMessage2, ?>)(MethodReferenceResolver<?, ?, ?, ?, ?>)this.methodPool,
               (ProtoKeyResolver<?, ?, QualifiedName, ?>)(ProtoKeyResolver<?, ?, ?, ?>)this.protoPool,
               (MethodHandleResolver<IndexedTypeItem, ?, ?>)(MethodHandleResolver<?, ?, ?>)this.methodHandlePool,
               (CallSiteArrayLookup<DiagnosticLocation, ?>)(CallSiteArrayLookup<?, ?>)this.callSitePool
            );
            param1.writeInt(v11);
            int var30 = 0;

            for (Instruction var33 : param5) {
               try {
                  switch (var33.getOpcode().format) {
                     case Format10t:
                        var29.writeSimpleInstruction((ByteBranchInstruction)var33);
                        break;
                     case Format10x:
                        var29.writeNoOperandInstruction((NoOperandInstruction)var33);
                        break;
                     case Format11n:
                        var29.writeConditionalBranchInstruction((NibbleLiteralInstruction)var33);
                        break;
                     case Format11x:
                        var29.writeIntInstruction((OneRegisterInstruction2)var33);
                        break;
                     case Format12x:
                        var29.writeGotoInstruction((TwoNibbleRegisterInstruction)var33);
                        break;
                     case Format20bc:
                        var29.writeIndexedInstruction((IndexedItem)var33);
                        break;
                     case Format20t:
                        var29.writeByteInstruction((IntBranchInstruction)var33);
                        break;
                     case Format21c:
                        var29.writeShortInstruction((RegisterReferenceInstruction)var33);
                        break;
                     case Format21ih:
                        var29.writeShortPairInstruction((RegisterShortLiteralInstruction)var33);
                        break;
                     case Format21lh:
                        var29.writeShortTripleInstruction((RegisterHigh16LiteralInstruction)var33);
                        break;
                     case Format21s:
                        var29.writeCompoundInstruction((ShortLiteralInstruction)var33);
                        break;
                     case Format21t:
                        var29.writeSwitchEntryInstruction((SwitchEntryItem)var33);
                        break;
                     case Format22b:
                        var29.writeTableInstruction((InvokeDynamicInstruction)var33);
                        break;
                     case Format22c:
                        var29.writeLabelInstruction((TwoRegisterReferenceInstruction)var33);
                        break;
                     case Format22cs:
                        var29.writeConstantInstruction((TwoRegisterOffsetInstruction)var33);
                        break;
                     case Format22s:
                        var29.writeFieldInstruction((NamedElement)var33);
                        break;
                     case Format22t:
                        var29.writeTypeInstruction((TwoRegisterBranchInstruction)var33);
                        break;
                     case Format22x:
                        var29.writeStringInstruction((RegisterIndexInstruction)var33);
                        break;
                     case Format23x:
                        var29.writeMethodInstruction((ThreeRegisterInstruction2)var33);
                        break;
                     case Format30t:
                        var29.writeInvokeInstruction((ShortBranchInstruction)var33);
                        break;
                     case Format31c:
                        var29.writeInterfaceMethodInstruction((TypedElement)var33);
                        break;
                     case Format31i:
                        var29.writeMethodHandleInstruction((RegisterShortLiteralInstruction2)var33);
                        break;
                     case Format31t:
                        var29.writeConstantDynamicInstruction((SingleRegisterInstruction2)var33);
                        break;
                     case Format32x:
                        var29.writeTypeOperandInstruction((TwoWideRegisterInstruction)var33);
                        break;
                     case Format35c:
                        var29.writeAnnotationInstruction((FiveRegisterInstruction)var33);
                        break;
                     case Format35mi:
                        var29.writeAnnotationValueInstruction((MethodInstruction)var33);
                        break;
                     case Format35ms:
                        var29.writeRecordComponentInstruction((IndexedElement)var33);
                        break;
                     case Format3rc:
                        var29.writeFrameInstruction((ReferenceOffsetInstruction)var33);
                        break;
                     case Format3rmi:
                        var29.writeLocalVariableInstruction((RegisterRangeInstruction2)var33);
                        break;
                     case Format3rms:
                        var29.writeTryCatchInstruction((FieldInstruction)var33);
                        break;
                     case Format45cc:
                        var29.writeLineNumberInstruction((FiveRegisterDoubleReferenceInstruction)var33);
                        break;
                     case Format4rcc:
                        var29.writeSourceFileInstruction((TypeInstruction)var33);
                        break;
                     case Format51l:
                        var29.writeInnerClassInstruction((BoundedElement)var33);
                        break;
                     case PackedSwitchPayload:
                        var29.writeNestHostInstruction((ArrayPayloadInstruction)var33);
                        break;
                     case SparseSwitchPayload:
                        var29.writeClassInstruction((ItemSection)var33);
                        break;
                     case ArrayPayload:
                        var29.writePermissionInstruction((SwitchPayloadInstruction)var33);
                        break;
                     default:
                        throw new MessageException("Unsupported instruction format: %s", var33.getOpcode().format);
                  }
               } catch (RuntimeException var27) {
                  throw new MessageException(var27, "Error while writing instruction at code offset 0x%x", var30);
               }

               var30 += var33.getSize();
            }

            if (param4.size() > 0) {
               param1.alignOutput();
               var var32 = CollectionFactory.newHashMap();

               for (MemberContainer<? extends MemberReferenceEntry> var36 : param4) {
                  var32.put(var36.getHandlers(), 0);
               }

               PositionedDataOutputStream.writeUnsignedVarIntStatic(param2, var32.size());

               for (MemberContainer<? extends MemberReferenceEntry> var37 : param4) {
                  int var38 = var37.getStartAddress();
                  int v18 = var38 + var37.getInstructionCount();
                  int v19 = v18 - var38;
                  param1.writeInt(var38);
                  param1.writeUnsignedShort(v19);
                  if (var37.getHandlers().size() == 0) {
                     throw new MessageException("No exception handlers for the try block!");
                  }

                  var v20 = (Integer)var32.get(var37.getHandlers());
                  if (v20 != 0) {
                     param1.writeUnsignedShort(v20);
                  } else {
                     v20 = param2.size();
                     param1.writeUnsignedShort(v20);
                     var32.put(var37.getHandlers(), v20);
                     int v21 = var37.getHandlers().size();
                     var v22 = (MemberReferenceEntry)var37.getHandlers().get(v21 - 1);
                     if (v22.getName() == null) {
                        v21 = v21 * -1 + 1;
                     }

                     PositionedDataOutputStream.writeSignedVarIntStatic(param2, v21);

                     for (MemberReferenceEntry v24 : var37.getHandlers()) {
                        var v25 = this.typeListPool.getNodeName(v24);
                        int v26 = v24.getPosition();
                        if (v25 != null) {
                           PositionedDataOutputStream.writeUnsignedVarIntStatic(param2, this.typePool.indexOf(v25));
                           PositionedDataOutputStream.writeUnsignedVarIntStatic(param2, v26);
                        } else {
                           PositionedDataOutputStream.writeUnsignedVarIntStatic(param2, v26);
                        }
                     }
                  }
               }

               if (param2.size() > 0) {
                  param2.writeTo(param1);
                  param2.reset();
               }
            }
         } else {
            param1.writeUnsignedShort(0);
            param1.writeUnsignedShort(0);
            param1.writeInt(param6);
            param1.writeInt(0);
         }

         return v7;
      }
   }

    private final int getSectionCount() {
        int v1 = 0;
        v1 = 1;
        if (this.stringPool.getMapperEntries().size() > 0) {
            v1 = 3;
        }
        if (this.typePool.getMapperEntries().size() > 0) {
            ++v1;
        }
        if (this.protoPool.getMapperEntries().size() > 0) {
            ++v1;
        }
        if (this.fieldPool.getMapperEntries().size() > 0) {
            ++v1;
        }
        if (this.methodPool.getMapperEntries().size() > 0) {
            ++v1;
        }
        if (this.callSitePool.getMapperEntries().size() > 0) {
            ++v1;
        }
        if (this.methodHandlePool.getMapperEntries().size() > 0) {
            ++v1;
        }
        if (this.classPool.getEntries().size() > 0) {
            ++v1;
        }
        if (this.encodedArrayPool.getEntries().size() > 0) {
            ++v1;
        }
        if (this.classDataPool.getEntries().size() > 0) {
            ++v1;
        }
        if (this.debugInfoPool.getEntries().size() > 0 || this.isSectionCountKnown()) {
            ++v1;
        }
        if (this.headerSectionOffset > 0) {
            ++v1;
        }
        if (this.staticValueSectionOffset > 0) {
            ++v1;
        }
        if (this.interfaceSectionOffset > 0) {
            ++v1;
        }
        if (this.sectionCount > 0) {
            ++v1;
        }
        if (this.typeListPool.getMapperEntries().size() > 0) {
            ++v1;
        }
        if (this.headerSize > 0) {
            ++v1;
        }
        if (!this.hasSectionOffsets()) return ++v1;
        ++v1;
        return ++v1;
    }

    private final void writeClassDefs(@NonNull PositionedDataOutputStream param1) throws IOException {
        param1.alignOutput();
        this.classDataSectionOffset = param1.getPosition();
        int v2 = this.getSectionCount();
        param1.writeInt(v2);
        this.writeDebugInfo(param1, 0, 1, 0);
        this.writeDebugInfo(param1, 1, this.stringPool.getMapperEntries().size(), this.stringIdsSectionOffset);
        this.writeDebugInfo(param1, 2, this.typePool.getMapperEntries().size(), this.typeIdsSectionOffset);
        this.writeDebugInfo(param1, 3, this.protoPool.getMapperEntries().size(), this.protoIdsSectionOffset);
        this.writeDebugInfo(param1, 4, this.fieldPool.getMapperEntries().size(), this.fieldIdsSectionOffset);
        this.writeDebugInfo(param1, 5, this.methodPool.getMapperEntries().size(), this.methodIdsSectionOffset);
        this.writeDebugInfo(param1, 6, this.typeListPool.getMapperEntries().size(), this.classDefsSectionOffset);
        this.writeDebugInfo(param1, 7, this.callSitePool.getMapperEntries().size(), this.methodHandlesSectionOffset);
        this.writeDebugInfo(param1, 8, this.methodHandlePool.getMapperEntries().size(), this.callSitesSectionOffset);
        this.writeDebugInfo(param1, 8194, this.stringPool.getMapperEntries().size(), this.dataSectionOffset);
        this.writeDebugInfo(param1, 4097, this.classPool.getEntries().size(), this.debugInfoSectionOffset);
        this.writeDebugInfo(param1, 8197, this.encodedArrayPool.getEntries().size(), this.codeItemSectionOffset);
        this.writeDebugInfo(param1, 8196, this.classDataPool.getEntries().size(), this.annotationDirectorySectionOffset);
        this.writeDebugInfo(param1, 4099, this.debugInfoPool.getEntries().size() + (this.isSectionCountKnown() ? 1 : 0), this.annotationSetSectionOffset);
        this.writeDebugInfo(param1, 4098, this.headerSectionOffset, this.annotationsSectionOffset);
        this.writeDebugInfo(param1, 8198, this.staticValueSectionOffset, this.encodedArraySectionOffset);
        this.writeDebugInfo(param1, 8195, this.interfaceSectionOffset, this.typeListSectionOffset);
        this.writeDebugInfo(param1, 8193, this.sectionCount, this.stringDataSectionOffset);
        this.writeDebugInfo(param1, 8192, this.headerSize, this.mapSectionOffset);
        if (this.hasSectionOffsets()) {
            this.writeDebugInfo(param1, 61440, 1, this.mapSectionSize);
        }
        this.writeDebugInfo(param1, 4096, 1, this.classDataSectionOffset);
    }

    private final void writeDebugInfo(@NonNull PositionedDataOutputStream param1, int param2, int param3, int param4) throws IOException {
        if (param3 > 0) {
            param1.writeUnsignedShort(param2);
            param1.writeUnsignedShort(0);
            param1.writeInt(param3);
            param1.writeInt(param4);
        }
    }

    private final void writeCodeItem(@NonNull PositionedDataOutputStream param1, int param2, int param3) throws IOException {
        param1.write(DexVersionResolver.encodeVersion(this.dexPool.minValue));
        param1.writeInt(0);
        param1.write(new byte[20]);
        param1.writeInt(param3);
        param1.writeInt(112);
        param1.writeInt(305419896);
        param1.writeInt(0);
        param1.writeInt(0);
        param1.writeInt(this.classDataSectionOffset);
        this.writeTypeListItem(param1, this.stringPool.getMapperEntries().size(), this.stringIdsSectionOffset);
        this.writeTypeListItem(param1, this.typePool.getMapperEntries().size(), this.typeIdsSectionOffset);
        this.writeTypeListItem(param1, this.protoPool.getMapperEntries().size(), this.protoIdsSectionOffset);
        this.writeTypeListItem(param1, this.fieldPool.getMapperEntries().size(), this.fieldIdsSectionOffset);
        this.writeTypeListItem(param1, this.methodPool.getMapperEntries().size(), this.methodIdsSectionOffset);
        this.writeTypeListItem(param1, this.typeListPool.getMapperEntries().size(), this.classDefsSectionOffset);
        param1.writeInt(param3 - param2);
        param1.writeInt(param2);
    }

    private final void writeTypeListItem(PositionedDataOutputStream param1, int param2, int param3) throws IOException {
        param1.writeInt(param2);
        if (param2 > 0) {
            param1.writeInt(param3);
            return;
        }
        param1.writeInt(0);
    }

    private final boolean isSectionCountKnown() {
        if (this.dexPool.minValue >= 17) return false;
        return true;
    }

    public abstract class Context {
        @NonNull
        public abstract StringSectionType getStringSection();

        @NonNull
        public abstract TypeSectionType getTypeSection();

        @NonNull
        public abstract ProtoSectionType getProtoSection();

        @NonNull
        public abstract FieldSectionType getFieldSection();

        @NonNull
        public abstract MethodSectionType getMethodSection();

        @NonNull
        public abstract ClassSectionType getClassSection();

        @NonNull
        public abstract CallSiteSectionType getCallSiteSection();

        @NonNull
        public abstract MethodHandleSectionType getMethodHandleSection();

        @NonNull
        public abstract TypeListSectionType getTypeListSection();

        @NonNull
        public abstract AnnotationSectionType getAnnotationSection();

        @NonNull
        public abstract AnnotationSetSectionType getAnnotationSetSection();

        @NonNull
        public abstract EncodedArraySectionType getEncodedArraySection();
    }

    private static class OffsetItem<MethodKey> {
        @NonNull
        public MethodKey item;
        public int offset;

        private OffsetItem(@NonNull MethodKey param1, int param2) {
            this.offset = param2;
            this.item = param1;
        }

    }

    private static class Section {
        private final int offset;
        private final RandomAccessDataStore dexWriter;
        private final PositionedDataOutputStream firstItem;
        private final PositionedDataOutputStream lastItem;
        private boolean started = false;
        private int itemCount = 0;

        public Section(RandomAccessDataStore param1, PositionedDataOutputStream param2, int param3) throws IOException {
            this.offset = param2.getPosition();
            this.dexWriter = param1;
            this.lastItem = param2;
            int v4 = param3 << 2;
            this.lastItem.writeInt(0);
            this.firstItem = DexWriter.getWriter(param1, this.lastItem.getPosition());
            for (int v5 = 0; v5 < v4; ++v5) {
                this.lastItem.write(0);
            }
            this.lastItem.flush();
        }

        public void begin() throws IOException {
            if (!this.started) {
                this.firstItem.writeInt(0);
            }
            this.started = false;
            this.itemCount = 0;
        }

        private final void finish() throws IOException {
            if (this.started) {
                this.lastItem.writeSignedVarInt(HiddenApiRestriction.whitelist.getMask());
                return;
            }
            ++this.itemCount;
        }

        public void writeSection(@NonNull Set<HiddenApiRestriction> param1) throws IOException {
            if (param1.isEmpty()) {
                this.finish();
                return;
            }
            if (!this.started) {
                this.started = true;
                this.firstItem.writeInt(this.lastItem.getPosition() - this.offset);
                for (int v2 = 0; v2 < this.itemCount; ++v2) {
                    this.lastItem.writeSignedVarInt(HiddenApiRestriction.whitelist.getMask());
                }
                this.itemCount = 0;
            }
            this.lastItem.writeSignedVarInt(HiddenApiRestriction.toMask(param1));
        }

        public void end() throws IOException {
            FilterOutputStream v1 = null;
            this.firstItem.close();
            try {
                v1 = DexWriter.getWriter(this.dexWriter, this.offset);
                ((PositionedDataOutputStream)v1).writeInt(this.lastItem.getPosition() - this.offset);
            }
            catch (Throwable v2) {
                if (v1 == null) throw v2;
                v1.close();
                throw v2;
            }
            if (v1 == null) return;
            v1.close();
        }
    }

    protected class DexSectionWriter
    extends ConstantPoolWriter<StringKey, TypeKey, FieldRefKey, MethodRefKey, AnnotationElement, ProtoRefKey, MethodHandleKey, EncodedValue> {
        private DexSectionWriter(PositionedDataOutputStream param2) {
            super(param2, DexWriter.this.stringPool, DexWriter.this.typePool, DexWriter.this.fieldPool, DexWriter.this.methodPool, DexWriter.this.protoPool, DexWriter.this.methodHandlePool, DexWriter.this.classDataPool);
        }

        @Override
        public void addConstant(@NonNull EncodedValue param1) throws IOException {
            DexWriter.this.writeEncodedValue(this, param1);
        }

    }

}
