package com.preemptive.dasho;

import com.preemptive.dasho.AbstractIndexedList;
import com.preemptive.dasho.AnnotatedMember;
import com.preemptive.dasho.AnnotationDirectory;
import com.preemptive.dasho.AnnotationInfo;
import com.preemptive.dasho.ArtifactDescriptor;
import com.preemptive.dasho.BaseMethodReference;
import com.preemptive.dasho.ClassDefinition2;
import com.preemptive.dasho.CodeItem;
import com.preemptive.dasho.DexFileReader;
import com.preemptive.dasho.DexInstructionReader;
import com.preemptive.dasho.HiddenApiRestriction;
import com.preemptive.dasho.ImmutableHashSet;
import com.preemptive.dasho.ImmutableList;
import com.preemptive.dasho.IteratorBackedList;
import com.preemptive.dasho.MethodCodeModel;
import com.preemptive.dasho.NonNull;
import com.preemptive.dasho.SetEntryIterator;
import java.util.EnumSet;
import java.util.Iterator;
import java.util.List;
import java.util.Set;
import javax.annotation.Nullable;

public class DexBackedClassDef
extends BaseMethodReference
implements ArtifactDescriptor {
    @NonNull
    public final DexFileReader dexFile;
    @NonNull
    public final MethodCodeModel typeReference;
    public final int accessFlags;
    private final int classDataOffset;
    private final int annotationsOffset;
    private final int annotationSetOffset;
    private final int hiddenApiRestrictions;
    public final int typeIndex;
    private final int superclassIndex;
    private int interfacesOffset;
    private int sourceFileIndex;
    private int classDataFieldsOffset = -1;

    public DexBackedClassDef(@NonNull DexFileReader param1, @NonNull DexInstructionReader param2, @NonNull MethodCodeModel param3, int param4, @NonNull AnnotationDirectory.AnnotationSetRef param5, @NonNull AnnotationDirectory.AnnotationSetRef param6, int param7) {
        this.dexFile = param1;
        this.typeReference = param3;
        this.superclassIndex = param2.readByte();
        int v8 = param2.readVarInt();
        this.typeIndex = v8 + param4;
        this.accessFlags = param2.readShort();
        this.classDataOffset = param2.readShort();
        this.hiddenApiRestrictions = param7;
        this.annotationSetOffset = param5.findOffset(this.typeIndex);
        this.annotationsOffset = param6.findOffset(this.typeIndex);
    }

    @Override
    @NonNull
    public String getDeclaringClass() {
        return this.typeReference.getName();
    }

    @Override
    public int getAccessFlags() {
        return this.accessFlags;
    }

    @Override
    @NonNull
    public String getArtifactId() {
        return (String)this.dexFile.getFieldIds().get(this.dexFile.getTypeIds().readSmallUint(this.getInterfacesOffset() + 4));
    }

    @Override
    @NonNull
    public String getSeverityName() {
        return (String)this.dexFile.getMethodIds().get(this.dexFile.getTypeIds().readSmallUint(this.getSourceFileIndex() + 4));
    }

    @Override
    @NonNull
    public List<? extends ClassDefinition2> getDependencies() {
        int v1 = this.getClassDataOffset();
        if (v1 > 0) {
            final List<String> v2 = this.getParameterTypes();
            return new IteratorBackedList<ClassDefinition2>(){

                @Override
                @NonNull
                public Iterator<ClassDefinition2> iterator() {
                    return new SetEntryIterator(v2, DexBackedClassDef.this.getAnnotations(), DexBackedClassDef.this.getFields());
                }

                @Override
                public int size() {
                    return v2.size();
                }
            };
        }
        return ImmutableList.asList2();
    }

    @NonNull
    public List<? extends Set<? extends AnnotationInfo>> getAnnotations() {
        return AnnotationDirectory.readAnnotationRefLists(this.dexFile, this.annotationsOffset);
    }

    @NonNull
    public Iterator<String> getFields() {
        CodeItem v1 = this.getClassData();
        if (v1 != null) {
            return v1.getDebugStrings(null);
        }
        return (Iterator<String>)(Iterator)ImmutableHashSet.emptySet().iterator();
    }

    @NonNull
    public List<String> getParameterTypes() {
        int v1 = this.getClassDataOffset();
        if (v1 > 0) {
            final int v2 = this.dexFile.getProtoIds().readSmallUint(v1 + 0);
            final int v3 = v1 + 4;
            return new AbstractIndexedList<String>(){

                @Override
                @NonNull
                public String get(int param1) {
                    return (String)DexBackedClassDef.this.dexFile.getMethodIds().get(DexBackedClassDef.this.dexFile.getProtoIds().readUshort(v3 + 2 * param1));
                }

                @Override
                public int size() {
                    return v2;
                }

                @Override
                @NonNull
                public String getValue(int param1) {
                    return this.get(param1);
                }

            };
        }
        return ImmutableList.asList2();
    }

    @Override
    @NonNull
    public Set<? extends AnnotatedMember> getAnnotationTypes() {
        return AnnotationDirectory.readAnnotationSet(this.dexFile, this.annotationSetOffset);
    }

    @Override
    @NonNull
    public Set<HiddenApiRestriction> getHiddenApiRestrictions() {
        if (this.hiddenApiRestrictions == 7) {
            return ImmutableHashSet.emptySet();
        }
        return EnumSet.copyOf(HiddenApiRestriction.fromMask(this.hiddenApiRestrictions));
    }

    @Override
    @Nullable
    public CodeItem getClassData() {
        if (this.classDataOffset > 0) {
            DexFileReader dexFileReader = this.dexFile;
            return dexFileReader.readTable(dexFileReader, this, this.classDataOffset);
        }
        return null;
    }

    private final int getInterfacesOffset() {
        if (this.interfacesOffset == 0) {
            this.interfacesOffset = this.dexFile.getMethodHandleOffsets().getOffset(this.typeIndex);
        }
        return this.interfacesOffset;
    }

    private final int getSourceFileIndex() {
        if (this.sourceFileIndex == 0) {
            int v1 = this.dexFile.getTypeIds().readUshort(this.getInterfacesOffset() + 2);
            this.sourceFileIndex = this.dexFile.getCallSiteOffsets().getOffset(v1);
        }
        return this.sourceFileIndex;
    }

    private final int getClassDataOffset() {
        if (this.classDataFieldsOffset == -1) {
            this.classDataFieldsOffset = this.dexFile.getTypeIds().readSmallUint(this.getSourceFileIndex() + 8);
        }
        return this.classDataFieldsOffset;
    }

    public static void skipFields(@NonNull DexInstructionReader param0, int param1) {
        int v2 = 0;
        while (v2 < param1) {
            param0.reset();
            param0.reset();
            param0.reset();
            ++v2;
        }
        return;
    }
}

