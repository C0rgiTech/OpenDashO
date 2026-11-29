package com.preemptive.dasho;

import com.preemptive.dasho.AnnotatedMember;
import com.preemptive.dasho.ArtifactDescriptor;
import com.preemptive.dasho.BytecodeAssembler;
import com.preemptive.dasho.ClassDefinition2;
import com.preemptive.dasho.ClassMetadata;
import com.preemptive.dasho.ClassTypeInfo;
import com.preemptive.dasho.ConstantPoolEntrySelector;
import com.preemptive.dasho.DebugInfoWriter;
import com.preemptive.dasho.DebugItem2;
import com.preemptive.dasho.DiagnosticLocation;
import com.preemptive.dasho.DiagnosticMessage2;
import com.preemptive.dasho.DiagnosticSink;
import com.preemptive.dasho.ElementValueMap;
import com.preemptive.dasho.FieldReference2;
import com.preemptive.dasho.FluentIterable;
import com.preemptive.dasho.ForwardingGraph;
import com.preemptive.dasho.Function;
import com.preemptive.dasho.HiddenApiRestriction;
import com.preemptive.dasho.ImmutableList;
import com.preemptive.dasho.Instruction;
import com.preemptive.dasho.InstructionDebugItem;
import com.preemptive.dasho.InstructionWithReference;
import com.preemptive.dasho.ItemAdditionNotifier;
import com.preemptive.dasho.ItemCollection;
import com.preemptive.dasho.Iterables;
import com.preemptive.dasho.IteratorBackedList;
import com.preemptive.dasho.LineNumberDebugItem3;
import com.preemptive.dasho.ListValue;
import com.preemptive.dasho.LocalVariableDebugItem;
import com.preemptive.dasho.MemberContainer;
import com.preemptive.dasho.MemberReferenceEntry;
import com.preemptive.dasho.MemberReferenceVisitor;
import com.preemptive.dasho.MessageException;
import com.preemptive.dasho.MethodReferenceCache;
import com.preemptive.dasho.MethodSignature;
import com.preemptive.dasho.MutableDexPool;
import com.preemptive.dasho.MutableStringIndex;
import com.preemptive.dasho.NamedNode;
import com.preemptive.dasho.NonNull;
import com.preemptive.dasho.Ordering;
import com.preemptive.dasho.PackageName;
import com.preemptive.dasho.Predicate;
import com.preemptive.dasho.PriorityValue;
import com.preemptive.dasho.RenamingWrapper;
import com.preemptive.dasho.SmaliTypeFormatter;
import com.preemptive.dasho.StringKeyWriter;
import com.preemptive.dasho.TemplateConfig;
import com.preemptive.dasho.TypeCollectionSet;
import com.preemptive.dasho.TypeName;
import com.preemptive.dasho.TypeSetResolver;
import java.io.IOException;
import java.util.AbstractCollection;
import java.util.Collection;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Set;
import javax.annotation.Nullable;

public class CanonicalClassMapper
extends ElementValueMap<String, TemplateConfig>
implements ForwardingGraph<CharSequence, CharSequence, TypeCollectionSet.TypeCollectionKey<? extends Collection<? extends CharSequence>>, TemplateConfig, ClassMetadata, RenamingWrapper, Set<? extends AnnotatedMember>, ListValue> {
    private ImmutableList<TemplateConfig> internedClasses = null;
    private static final Predicate<ClassDefinition2> CLASS_CHECKER = new Predicate<ClassDefinition2>(){

        public boolean test(ClassDefinition2 param1) {
            if (param1.getMembers().size() <= 0) return false;
            return true;
        }
    };
    private static final Function<ClassDefinition2, Set<? extends AnnotatedMember>> MODIFIER_GETTER = new Function<ClassDefinition2, Set<? extends AnnotatedMember>>(){

        @Override
        public Set<? extends AnnotatedMember> apply(ClassDefinition2 param1) {
            return param1.getMembers();
        }
    };

    public CanonicalClassMapper(@NonNull MutableDexPool param1) {
        super(param1);
    }

    @Override
    public int componentCount(@NonNull RenamingWrapper param1) {
        return this.getModifierFlags(param1);
    }

    @Override
    public void bridge$setInt(@NonNull RenamingWrapper param1, int param2) {
        this.setModifierFlags(param1, param2);
    }

   public void intern(@NonNull ClassTypeInfo param1) {
      var v2 = new TemplateConfig(param1);
      var v3 = this.values.put(v2.getName(), v2);
      if (v3 != null) {
         throw new MessageException("Class %s has already been interned", v2.getName());
      } else {
         ((MutableStringIndex)this.owner.typePool).add(v2.getName());
         ((MutableStringIndex)this.owner.typePool).addIfNotNull(v2.getDescriptor());
         ((TypeCollectionSet)this.owner.classPool).addCollection(v2.getAttributeNames());
         ((StringKeyWriter)this.owner.stringPool).writeKey(v2.getInternalName());
         var v4 = new HashSet();

         for (ClassMetadata v6 : v2.getAllMacros()) {
            String v7 = SmaliTypeFormatter.INSTANCE.formatFieldDefinition(v6);
            if (!v4.add(v7)) {
               throw new MessageException("Multiple definitions for field %s->%s", v2.getName(), v7);
            }

            ((MemberReferenceVisitor)this.owner.fieldPool).visitMemberReference(v6);
            PriorityValue v8 = v6.getDeclaringClass();
            if (v8 != null) {
               this.owner.visitValue(v8);
            }

            ((TypeSetResolver)this.owner.debugInfoPool).setTypes(v6.getAnnotations());
            ListValue v9 = this.getModel(v2);
            if (v9 != null) {
               ((DiagnosticSink)this.owner.encodedArrayPool).addDiagnostic(v9);
            }
         }

         var var11 = new HashSet();

         for (RenamingWrapper var13 : v2.getGlobals()) {
            String var14 = SmaliTypeFormatter.INSTANCE.formatMethodPrototype(var13);
            if (!var11.add(var14)) {
               throw new MessageException("Multiple definitions for method %s->%s", v2.getName(), var14);
            }

            ((MethodReferenceCache)this.owner.methodPool).add(var13);
            this.getTypeForClassNode(var13);
            this.getClassForTypeNode(var13);
            ((TypeSetResolver)this.owner.debugInfoPool).setTypes(var13.getAnnotationTypes());

            for (ClassDefinition2 v10 : var13.getDependencies()) {
               ((TypeSetResolver)this.owner.debugInfoPool).setTypes(v10.getMembers());
            }
         }

         ((TypeSetResolver)this.owner.debugInfoPool).setTypes(v2.getReferencedTypes());
      }
   }

   private final void getTypeForClassNode(@NonNull ArtifactDescriptor param1) {
      boolean v2 = false;
      ItemCollection v3 = param1.getClassData();
      if (v3 != null) {
         for (Instruction v5 : v3.getInstructions()) {
            v2 = true;
            if (v5 instanceof InstructionWithReference) {
               var v6 = ((InstructionWithReference)v5).getReference();
               switch (v5.getOpcode().opcodeValue) {
                  case 0:
                     ((StringKeyWriter)this.owner.stringPool).writeChars((TypeName)v6);
                     break;
                  case 1:
                     ((MutableStringIndex)this.owner.typePool).add(((PackageName)v6).getName());
                     break;
                  case 2:
                     ((MemberReferenceVisitor)this.owner.fieldPool).visitMemberReference((FieldReference2)v6);
                     break;
                  case 3:
                     ((MethodReferenceCache)this.owner.methodPool).add((DiagnosticMessage2)v6);
                     break;
                  case 4:
                  default:
                     throw new MessageException("Unrecognized reference type: %d", v5.getOpcode().opcodeValue);
                  case 5:
                     ((ItemAdditionNotifier)this.owner.callSitePool).notifyAdded((DiagnosticLocation)v6);
               }
            }
         }

         List<? extends MemberContainer<? extends MemberReferenceEntry>> var9 = v3.getSwitchEntries();
         if (!v2 && var9.size() > 0) {
            throw new MessageException("Method %s has no instructions, but has try blocks.", param1);
         }

         for (MemberContainer<? extends MemberReferenceEntry> var11 : v3.getSwitchEntries()) {
            for (MemberReferenceEntry v8 : var11.getHandlers()) {
               ((MutableStringIndex)this.owner.typePool).addIfNotNull(v8.getName());
            }
         }
      }
   }

    private final void getClassForTypeNode(@NonNull ArtifactDescriptor param1) {
        for (ClassDefinition2 v3 : param1.getDependencies()) {
            String v4 = v3.getOwner();
            if (v4 == null) continue;
            ((StringKeyWriter)this.owner.stringPool).writeChars((CharSequence)v4);
        }
        ItemCollection v2 = param1.getClassData();
        if (v2 != null) {
            for (DebugItem2 v4 : v2.getSecondaryItems()) {
                switch (v4.getDebugItemType()) {
                    case 9: {
                        ((StringKeyWriter)this.owner.stringPool).writeKey(((NamedNode)v4).getSourceFile());
                        break;
                    }
                    case 3: {
                        MethodSignature v5 = (MethodSignature)v4;
                        ((StringKeyWriter)this.owner.stringPool).writeKey(v5.getOwner());
                        ((MutableStringIndex)this.owner.typePool).addIfNotNull(v5.getName());
                        ((StringKeyWriter)this.owner.stringPool).writeKey(v5.getDescriptor());
                        break;
                    }
                }
            }
        }
    }

    @Override
    @NonNull
    public Collection<? extends TemplateConfig> getInternedClasses() {
        if (this.internedClasses == null) {
            this.internedClasses = Ordering.natural().sortedCopy(this.values.values());
        }
        return this.internedClasses;
    }

    @Override
    @Nullable
    public Map.Entry<? extends TemplateConfig, Integer> findInternedEntry(@Nullable CharSequence param1) {
        if (param1 == null) {
            return null;
        }
        final TemplateConfig v2 = (TemplateConfig)this.values.get(param1.toString());
        if (v2 != null) {
            return new Map.Entry<TemplateConfig, Integer>(){

                @Override
                public TemplateConfig getKey() {
                    return v2;
                }

                @Override
                public Integer getValue() {
                    return v2.templateIncludes;
                }

                @Override
                public Integer setValue(Integer param1) {
                    v2.templateIncludes = param1;
                    return v2.templateIncludes;
                }
            };
        }
        return null;
    }

    @NonNull
    public CharSequence getTypeName(@NonNull TemplateConfig param1) {
        return param1.getName();
    }

    public int getSymbolId(@NonNull TemplateConfig param1) {
        return param1.getAccessFlags();
    }

    @Nullable
    public CharSequence getQualifiedName(@NonNull TemplateConfig param1) {
        return param1.getDescriptor();
    }

    @Nullable
    public TypeCollectionSet.TypeCollectionKey<List<String>> getConverterFor(@NonNull TemplateConfig param1) {
        return param1.templateEncoding;
    }

    @Nullable
    public CharSequence getSimpleName(@NonNull TemplateConfig param1) {
        return param1.getInternalName();
    }

    @Nullable
    public ListValue getModel(@NonNull TemplateConfig param1) {
        return ConstantPoolEntrySelector.selectEntries(param1.getSortedMacros());
    }

    @NonNull
    public Collection<? extends ClassMetadata> getFieldList(@NonNull TemplateConfig param1) {
        return param1.getSortedMacros();
    }

    @NonNull
    public Collection<? extends ClassMetadata> getMethodList(@NonNull TemplateConfig param1) {
        return param1.getAutoImports();
    }

    @NonNull
    public Collection<? extends ClassMetadata> getInterfaceList(@NonNull TemplateConfig param1) {
        return param1.getAllMacros();
    }

    @NonNull
    public Collection<RenamingWrapper> getAnnotationList(@NonNull TemplateConfig param1) {
        return param1.getSortedAutoIncludes();
    }

    @NonNull
    public Collection<RenamingWrapper> getConstructorList(@NonNull TemplateConfig param1) {
        return param1.getSortedIncludes();
    }

    @NonNull
    public Collection<? extends RenamingWrapper> getEnumConstantList(@NonNull TemplateConfig param1) {
        return param1.getGlobals();
    }

    public int getClassFlags(@NonNull ClassMetadata param1) {
        return param1.getAccessFlags();
    }

    public int getNodeFlags(@NonNull RenamingWrapper param1) {
        return param1.getAccessFlags();
    }

    @NonNull
    public Set<HiddenApiRestriction> getClassModifiers(@NonNull ClassMetadata param1) {
        return param1.getDeclaredMembers();
    }

    @NonNull
    public Set<HiddenApiRestriction> getNodeModifiers(@NonNull RenamingWrapper param1) {
        return param1.getHiddenApiRestrictions();
    }

    @Nullable
    public Set<? extends AnnotatedMember> getModifierSet(@NonNull TemplateConfig param1) {
        Set<? extends AnnotatedMember> v2 = param1.getReferencedTypes();
        if (v2.size() == 0) {
            return null;
        }
        return v2;
    }

    @Nullable
    public Set<? extends AnnotatedMember> getClassInterfaces(@NonNull ClassMetadata param1) {
        Set<? extends AnnotatedMember> v2 = param1.getAnnotations();
        if (v2.size() == 0) {
            return null;
        }
        return v2;
    }

    @Nullable
    public Set<? extends AnnotatedMember> getNodeModifierSet(@NonNull RenamingWrapper param1) {
        Set<? extends AnnotatedMember> v2 = param1.getAnnotationTypes();
        if (v2.size() == 0) {
            return null;
        }
        return v2;
    }

    @Nullable
    public List<? extends Set<? extends AnnotatedMember>> getNodeList(@NonNull RenamingWrapper param1) {
        final List<? extends ClassDefinition2> v2 = param1.getDependencies();
        boolean v3 = Iterables.any(v2, CLASS_CHECKER);
        if (v3) {
            return new IteratorBackedList<Set<? extends AnnotatedMember>>(){

                @Override
                @NonNull
                public Iterator<Set<? extends AnnotatedMember>> iterator() {
                    return FluentIterable.createmy(v2).filter(MODIFIER_GETTER).iterator();
                }

                @Override
                public int size() {
                    return v2.size();
                }
            };
        }
        return null;
    }

    @Nullable
    public Iterable<? extends DebugItem2> getNodeIterable(@NonNull RenamingWrapper param1) {
        ItemCollection v2 = param1.getClassData();
        if (v2 != null) {
            return v2.getSecondaryItems();
        }
        return null;
    }

    @Nullable
    public Iterable<CharSequence> getMemberIterable(@NonNull RenamingWrapper param1) {
        return Iterables.transform(param1.getDependencies(), new Function<ClassDefinition2, CharSequence>(){

            @Override
            @Nullable
            public CharSequence apply(ClassDefinition2 param1) {
                return param1.getOwner();
            }
        });
    }

    public int getNodeCount(@NonNull RenamingWrapper param1) {
        ItemCollection v2 = param1.getClassData();
        if (v2 != null) {
            return v2.getRegistersSize();
        }
        return 0;
    }

    @Nullable
    public Iterable<? extends Instruction> getChildIterable(@NonNull RenamingWrapper param1) {
        ItemCollection v2 = param1.getClassData();
        if (v2 != null) {
            return v2.getInstructions();
        }
        return null;
    }

    @NonNull
    public List<? extends MemberContainer<? extends MemberReferenceEntry>> getChildList(@NonNull RenamingWrapper param1) {
        ItemCollection v2 = param1.getClassData();
        if (v2 != null) {
            return v2.getSwitchEntries();
        }
        return ImmutableList.asList2();
    }

    @Override
    @Nullable
    public CharSequence getNodeName(@NonNull MemberReferenceEntry param1) {
        return param1.getName();
    }

    @NonNull
    public BytecodeAssembler getNodeKind(@NonNull RenamingWrapper param1) {
        return new BytecodeAssembler(param1.getClassData());
    }

    public void setReferenceFlags(@NonNull TemplateConfig param1, int param2) {
        param1.templateGlobals = param2;
    }

    public int getReferenceFlags(@NonNull TemplateConfig param1) {
        return param1.templateGlobals;
    }

    public void setNodeFlagsValue(@NonNull RenamingWrapper param1, int param2) {
        param1.renameCount = param2;
    }

    public int getNodeFlagsValue(@NonNull RenamingWrapper param1) {
        return param1.renameCount;
    }

    public void setModifierFlags(@NonNull RenamingWrapper param1, int param2) {
        param1.referenceCount = param2;
    }

    public int getModifierFlags(@NonNull RenamingWrapper param1) {
        return param1.referenceCount;
    }

    @Override
    public void internClassNode(@NonNull DebugInfoWriter<CharSequence, CharSequence> param1, DebugItem2 param2) throws IOException {
        switch (param2.getDebugItemType()) {
            case 8: {
                param1.visitEpilogueBegin(param2.getCodeAddress());
                return;
            }
            case 5: {
                LocalVariableDebugItem v3 = (LocalVariableDebugItem)param2;
                param1.visitEndLocal(v3.getCodeAddress(), v3.getVariableIndex());
                return;
            }
            default: {
                throw new MessageException("Unexpected debug item type: %d", param2.getDebugItemType());
            }
            case 10: {
                LineNumberDebugItem3 v3 = (LineNumberDebugItem3)param2;
                param1.advance(v3.getCodeAddress(), v3.getLineNumber());
                return;
            }
            case 3: {
                MethodSignature v3 = (MethodSignature)param2;
                param1.visitStartLocal(v3.getCodeAddress(), v3.getAccessFlags(), v3.getOwner(), v3.getName(), v3.getDescriptor());
                return;
            }
            case 6: {
                InstructionDebugItem v3 = (InstructionDebugItem)param2;
                param1.visitRestartLocal(v3.getCodeAddress(), v3.getInstructionOffset());
                return;
            }
            case 7: {
                param1.visitPrologueEnd(param2.getCodeAddress());
                return;
            }
            case 9: 
        }
        NamedNode v3 = (NamedNode)param2;
        param1.visitSetFile(v3.getCodeAddress(), v3.getSourceFile());
        throw new MessageException("Unexpected debug item type: %d", param2.getDebugItemType());
    }

    public int getReferenceFlagsValue(@NonNull TemplateConfig param1) {
        return param1.templateIncludes;
    }

    @Override
    @NonNull
    public Collection<? extends Map.Entry<TemplateConfig, Integer>> getMapperEntries() {
        return new AbstractCollection<Map.Entry<TemplateConfig, Integer>>(){

            @Override
            @NonNull
            public Iterator<Map.Entry<TemplateConfig, Integer>> iterator() {
                return new Iterator<Map.Entry<TemplateConfig, Integer>>(){
                    public Iterator<TemplateConfig> delegate;
                    {
                        this.delegate = CanonicalClassMapper.this.values.values().iterator();
                    }

                    @Override
                    public boolean hasNext() {
                        return this.delegate.hasNext();
                    }

                    @Override
                    public Map.Entry<TemplateConfig, Integer> next() {
                        class ReferenceEntry
                        implements Map.Entry<TemplateConfig, Integer> {
                            @NonNull
                            private final TemplateConfig reference;

                            public ReferenceEntry(TemplateConfig param2) {
                                this.reference = param2;
                            }

                            @Override
                            public TemplateConfig getKey() {
                                return this.reference;
                            }

                            @Override
                            public Integer getValue() {
                                return this.reference.templateIncludes;
                            }

            @Override
            public Integer setValue(Integer param1) {
               return this.reference.templateIncludes = param1;
            }
                        }
                        return new ReferenceEntry(this.delegate.next());
                    }

                    @Override
                    public void remove() {
                        throw new UnsupportedOperationException();
                    }
                };
            }

            @Override
         public int size() {
            return CanonicalClassMapper.this.values.size();
         }
        };
    }
    @Override
    public CharSequence bridge$getCharSequence(@NonNull TemplateConfig p1) {
        return this.getSimpleName(p1);
    }
    @Override
    public Collection<? extends RenamingWrapper> bridge$getCollection(@NonNull TemplateConfig p1) {
        return this.getEnumConstantList(p1);
    }
    @Override
    public Collection<? extends ClassMetadata> bridge$getCollectionAll(@NonNull TemplateConfig p1) {
        return this.getInterfaceList(p1);
    }
    @Override
    public Collection<? extends RenamingWrapper> bridge$getCollectionChildren(@NonNull TemplateConfig p1) {
        return this.getAnnotationList(p1);
    }
    @Override
    public Collection<? extends ClassMetadata> bridge$getCollectionItems(@NonNull TemplateConfig p1) {
        return this.getMethodList(p1);
    }
    @Override
    public Collection<? extends RenamingWrapper> bridge$getCollectionMembers(@NonNull TemplateConfig p1) {
        return this.getConstructorList(p1);
    }
    @Override
    public Collection<? extends ClassMetadata> bridge$getCollectionValues(@NonNull TemplateConfig p1) {
        return this.getFieldList(p1);
    }
    @Override
    public int bridge$getCount(@NonNull TemplateConfig p1) {
        return this.getReferenceFlags(p1);
    }
    @Override
    public Set<? extends AnnotatedMember> bridge$getDelegate(@NonNull ClassMetadata p1) {
        return this.getClassInterfaces(p1);
    }
    @Override
    public ListValue bridge$getEntry(@NonNull TemplateConfig p1) {
        return this.getModel(p1);
    }
    @Override
    public int bridge$getIntFlag(@NonNull RenamingWrapper p1) {
        return this.getNodeFlagsValue(p1);
    }
    @Override
    public int bridge$getIntFlags(@NonNull ClassMetadata p1) {
        return this.getClassFlags(p1);
    }
    @Override
    public int bridge$getIntIndex(@NonNull TemplateConfig p1) {
        return this.getSymbolId(p1);
    }
    @Override
    public int bridge$getIntValue(@NonNull RenamingWrapper p1) {
        return this.getNodeFlags(p1);
    }
    @Override
    public Iterable<? extends CharSequence> bridge$getIterableChildren(@NonNull RenamingWrapper p1) {
        return this.getMemberIterable(p1);
    }
    @Override
    public Iterable<? extends DebugItem2> bridge$getIterableMembers(@NonNull RenamingWrapper p1) {
        return this.getNodeIterable(p1);
    }
    @Override
    public BytecodeAssembler bridge$getKind(@NonNull RenamingWrapper p1) {
        return this.getNodeKind(p1);
    }
    @Override
    public List<? extends MemberContainer<? extends MemberReferenceEntry>> bridge$getList(@NonNull RenamingWrapper p1) {
        return this.getChildList(p1);
    }
    @Override
    public List<? extends Set<? extends AnnotatedMember>> bridge$getListChildren(@NonNull RenamingWrapper p1) {
        return this.getNodeList(p1);
    }
    @Override
    public CharSequence bridge$getName(@NonNull TemplateConfig p1) {
        return this.getQualifiedName(p1);
    }
    @Override
    public Set<? extends AnnotatedMember> bridge$getNode(@NonNull TemplateConfig p1) {
        return this.getModifierSet(p1);
    }
    @Override
    public Set<? extends AnnotatedMember> bridge$getObject(@NonNull RenamingWrapper p1) {
        return this.getNodeModifierSet(p1);
    }
    @Override
    public Set<HiddenApiRestriction> bridge$getSet(@NonNull RenamingWrapper p1) {
        return this.getNodeModifiers(p1);
    }
    @Override
    public Set<HiddenApiRestriction> bridge$getSetChildren(@NonNull ClassMetadata p1) {
        return this.getClassModifiers(p1);
    }
    @Override
    public CharSequence bridge$getText(@NonNull TemplateConfig p1) {
        return this.getTypeName(p1);
    }
    @Override
    public TypeCollectionSet.TypeCollectionKey<? extends Collection<? extends CharSequence>> bridge$getValue(@NonNull TemplateConfig p1) {
        return this.getConverterFor(p1);
    }
    @Override
    public void bridge$setCount(@NonNull TemplateConfig p1, int p2) {
        this.setReferenceFlags(p1, p2);
    }
    @Override
    public void bridge$setIntFlag(@NonNull RenamingWrapper p1, int p2) {
        this.setNodeFlagsValue(p1, p2);
    }
    @Override
    public Iterable<? extends Instruction> incidentEdgesIterable(@NonNull RenamingWrapper param1) {
        return java.util.Collections.emptyList();
    }

    @Override
    public int indexOf(@NonNull TemplateConfig param1) {
        return this.internedClasses == null ? -1 : this.internedClasses.indexOf(param1);
    }

    @Override
    public int bridge$size(@NonNull RenamingWrapper p1) {
        return this.getNodeCount(p1);
    }

}

