package com.preemptive.dasho;

import com.preemptive.dasho.AnnotatedMember;
import com.preemptive.dasho.AnnotationIndexer;
import com.preemptive.dasho.BooleanValue;
import com.preemptive.dasho.ByteCodeKey;
import com.preemptive.dasho.CanonicalClassMapper;
import com.preemptive.dasho.CharCodeKey;
import com.preemptive.dasho.ClassMetadata;
import com.preemptive.dasho.ClassTypeInfo;
import com.preemptive.dasho.ClassTypeInfo2;
import com.preemptive.dasho.DexWriter;
import com.preemptive.dasho.DiagnosticLocation;
import com.preemptive.dasho.DiagnosticMessage2;
import com.preemptive.dasho.DiagnosticSink;
import com.preemptive.dasho.DoubleValue;
import com.preemptive.dasho.ElementValueMap;
import com.preemptive.dasho.FieldRefHolder;
import com.preemptive.dasho.FieldRefValue;
import com.preemptive.dasho.FieldReference2;
import com.preemptive.dasho.FloatCodeKey;
import com.preemptive.dasho.IndexedTypeItem;
import com.preemptive.dasho.IntCodeKey;
import com.preemptive.dasho.ItemAdditionNotifier;
import com.preemptive.dasho.ItemColumnBinding;
import com.preemptive.dasho.ListValue;
import com.preemptive.dasho.LongCodeKey;
import com.preemptive.dasho.MemberReferenceVisitor;
import com.preemptive.dasho.MessageException;
import com.preemptive.dasho.MethodHandleOperandReader;
import com.preemptive.dasho.MethodHandleValue;
import com.preemptive.dasho.MethodRefValue;
import com.preemptive.dasho.MethodReferenceCache;
import com.preemptive.dasho.MutableStringIndex;
import com.preemptive.dasho.NamedTypedItem;
import com.preemptive.dasho.NonNull;
import com.preemptive.dasho.OpcodeMetadata;
import com.preemptive.dasho.PackageName;
import com.preemptive.dasho.PriorityValue;
import com.preemptive.dasho.PrototypeValue;
import com.preemptive.dasho.QualifiedName;
import com.preemptive.dasho.RenamingWrapper;
import com.preemptive.dasho.ShortCodeKey;
import com.preemptive.dasho.StringKeyWriter;
import com.preemptive.dasho.StringValue;
import com.preemptive.dasho.TemplateConfig;
import com.preemptive.dasho.TextValue;
import com.preemptive.dasho.TypeCollectionSet;
import com.preemptive.dasho.TypeName;
import com.preemptive.dasho.TypeSetResolver;
import java.io.IOException;
import java.util.Collection;
import java.util.Set;

public class MutableDexPool
extends DexWriter<CharSequence, TypeName, CharSequence, PackageName, QualifiedName, FieldReference2, DiagnosticMessage2, TemplateConfig, DiagnosticLocation, IndexedTypeItem, AnnotatedMember, Set<? extends AnnotatedMember>, TypeCollectionSet.TypeCollectionKey<? extends Collection<? extends CharSequence>>, ClassMetadata, RenamingWrapper, ListValue, PriorityValue, NamedTypedItem, StringKeyWriter, MutableStringIndex, ItemColumnBinding, MemberReferenceVisitor, MethodReferenceCache, CanonicalClassMapper, ItemAdditionNotifier, MethodHandleOperandReader, TypeCollectionSet, AnnotationIndexer, TypeSetResolver, DiagnosticSink> {
    private final ElementValueMap<?, ?>[] sections;

    public MutableDexPool(OpcodeMetadata param1) {
        super(param1);
        this.sections = new ElementValueMap[]{(ElementValueMap)((Object)this.stringPool), (ElementValueMap)((Object)this.typePool), (ElementValueMap)((Object)this.protoPool), (ElementValueMap)((Object)this.classDataPool), (ElementValueMap)((Object)this.methodPool), (ElementValueMap)((Object)this.typeListPool), (ElementValueMap)((Object)this.callSitePool), (ElementValueMap)((Object)this.methodHandlePool), (ElementValueMap)((Object)this.classPool), (ElementValueMap)((Object)this.classDataPool), (ElementValueMap)((Object)this.debugInfoPool), (ElementValueMap)((Object)this.encodedArrayPool)};
    }

    @Override
    @NonNull
    public DexWriter.Context newSectionAccessor() {
        return new DexSectionAccessor();
    }

    public void resetClassSection(ClassTypeInfo param1) {
        ((CanonicalClassMapper)this.typeListPool).intern(param1);
    }

    @Override
    public void writeEncodedValue(@NonNull DexSectionWriter param1, @NonNull PriorityValue param2) throws IOException {
        this.visitAnnotationValue(param1, param2);
    }

    public void visitAnnotationValue(@NonNull DexWriter.DexSectionWriter param1, @NonNull PriorityValue param2) throws IOException {
        switch (param2.getTypeId()) {
            case 2: {
                param1.addShort(((ShortCodeKey)param2).getShortCode());
                return;
            }
            case 23: {
                param1.addTypeKey(((TextValue)param2).getString());
                return;
            }
            case 22: {
                param1.addInvokeDynamic(((MethodHandleValue)param2).getMethodHandle());
                return;
            }
            case 30: {
                param1.flush();
                return;
            }
            case 27: {
                param1.addFieldRef(((FieldRefHolder)param2).getFieldReference());
                return;
            }
            case 16: {
                param1.addConstant(((FloatCodeKey)param2).getFloatCode());
                return;
            }
            case 4: {
                param1.addInt(((IntCodeKey)param2).getIntCode());
                return;
            }
            default: {
                throw new MessageException("Unrecognized value type: %d", param2.getTypeId());
            }
            case 24: {
                param1.addFieldRefKey(((StringValue)param2).getString());
                return;
            }
            case 0: {
                param1.addByte(((ByteCodeKey)param2).getByteCode());
                return;
            }
            case 17: {
                param1.addDouble(((DoubleValue)param2).getDouble());
                return;
            }
            case 25: {
                param1.addMethodRef(((FieldRefValue)param2).getFieldReference());
                return;
            }
            case 28: {
                ListValue v4 = (ListValue)param2;
                param1.collectEntries(v4.getEntries());
                return;
            }
            case 26: {
                param1.addAnnotation(((MethodRefValue)param2).getMethodReference());
                return;
            }
            case 31: {
                param1.addBoolean(((BooleanValue)param2).getBoolean());
                return;
            }
            case 3: {
                param1.addChar(((CharCodeKey)param2).getCharCode());
                return;
            }
            case 21: {
                param1.addProtoRef(((PrototypeValue)param2).getPrototype());
                return;
            }
            case 29: {
                ClassTypeInfo2 v3 = (ClassTypeInfo2)param2;
                param1.writeMembers(v3.getName(), v3.getMemberSet());
                return;
            }
            case 6: 
        }
        param1.addLong(((LongCodeKey)param2).getLongCode());
    }

   public final void visitValue(@NonNull PriorityValue param1) {
      switch (param1.getTypeId()) {
         case 21:
            ((ItemColumnBinding)this.protoPool).addItem(((PrototypeValue)param1).getPrototype());
            break;
         case 22:
            ((MethodHandleOperandReader)this.methodHandlePool).readInvokeDynamic(((MethodHandleValue)param1).getMethodHandle());
            break;
         case 23:
            ((StringKeyWriter)this.stringPool).writeChars(((TextValue)param1).getString());
            break;
         case 24:
            ((MutableStringIndex)this.typePool).add(((StringValue)param1).getString());
            break;
         case 25:
            ((MemberReferenceVisitor)this.fieldPool).visitMemberReference(((FieldRefValue)param1).getFieldReference());
            break;
         case 26:
            ((MethodReferenceCache)this.methodPool).add(((MethodRefValue)param1).getMethodReference());
            break;
         case 27:
            ((MemberReferenceVisitor)this.fieldPool).visitMemberReference(((FieldRefHolder)param1).getFieldReference());
            break;
         case 28:
            for (PriorityValue var6 : ((ListValue)param1).getEntries()) {
               this.visitValue(var6);
            }
            break;
         case 29:
            ClassTypeInfo2 v2 = (ClassTypeInfo2)param1;
            ((MutableStringIndex)this.typePool).add(v2.getName());

            for (NamedTypedItem v4 : v2.getMemberSet()) {
               ((StringKeyWriter)this.stringPool).writeChars(v4.getName());
               this.visitValue(v4.getType());
            }
      }
   }

    protected class DexSectionAccessor
    extends DexWriter.Context {
        @NonNull
        public StringKeyWriter getStringSection() {
            return new StringKeyWriter(MutableDexPool.this);
        }

        @NonNull
        public MutableStringIndex getTypeSection() {
            return new MutableStringIndex(MutableDexPool.this);
        }

        @NonNull
        public ItemColumnBinding getProtoSection() {
            return new ItemColumnBinding(MutableDexPool.this);
        }

        @NonNull
        public MemberReferenceVisitor getFieldSection() {
            return new MemberReferenceVisitor(MutableDexPool.this);
        }

        @NonNull
        public MethodReferenceCache getMethodSection() {
            return new MethodReferenceCache(MutableDexPool.this);
        }

        @NonNull
        public CanonicalClassMapper getClassSection() {
            return new CanonicalClassMapper(MutableDexPool.this);
        }

        @NonNull
        public ItemAdditionNotifier getCallSiteSection() {
            return new ItemAdditionNotifier(MutableDexPool.this);
        }

        @NonNull
        public MethodHandleOperandReader getMethodHandleSection() {
            return new MethodHandleOperandReader(MutableDexPool.this);
        }

        @NonNull
        public TypeCollectionSet getTypeListSection() {
            return new TypeCollectionSet(MutableDexPool.this);
        }

        @NonNull
        public AnnotationIndexer getAnnotationSection() {
            return new AnnotationIndexer(MutableDexPool.this);
        }

        @NonNull
        public TypeSetResolver getAnnotationSetSection() {
            return new TypeSetResolver(MutableDexPool.this);
        }

        @NonNull
        public DiagnosticSink getEncodedArraySection() {
            return new DiagnosticSink(MutableDexPool.this);
        }
    }
}

