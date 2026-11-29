package com.preemptive.dasho.support.io;

import com.preemptive.dasho.bytecode.model.ClassName;
import com.preemptive.dasho.bytecode.model.ClassRefVisitor;
import com.preemptive.dasho.bytecode.model.ClassReferenceImpl;
import com.preemptive.dasho.project.rules.ClassRuleFormatter;
import com.preemptive.dasho.support.text.HtmlTextUtils;
import com.preemptive.dasho.support.logging.LogPrintStream;
import com.preemptive.dasho.project.rules.PatternMatchType;
import com.preemptive.dasho.project.rules.PatternMatcher2;
import com.preemptive.dasho.project.rules.PatternSpec;
import com.preemptive.dasho.project.model.ProjectConfig;
import com.preemptive.exception.DashOError;
import com.preemptive.exception.DashOException;
import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.regex.Pattern;
import java.util.regex.PatternSyntaxException;

public final class ArchiveRepository
implements Iterable<AbstractClassArchive> {
    private final LogPrintStream log;
    private final List<AbstractClassArchive> archives = new ArrayList<AbstractClassArchive>();
    private final Set<AbstractClassArchive> archiveSet = new HashSet<AbstractClassArchive>();
    private final Map<ClassName, List<ClassName>> classToArchives = new HashMap<ClassName, List<ClassName>>();
    private final Map<ClassName, ClassReferenceImpl> classIndex = new HashMap<ClassName, ClassReferenceImpl>();

    public ArchiveRepository(LogPrintStream param1) {
        this.log = param1;
    }

    public AbstractClassArchive openArchive(File param1, ProjectConfig param2) throws DashOException {
        AbstractClassArchive v3 = AbstractClassArchive.open(this.log, param2, param1);
        int v4 = this.archives.indexOf(v3);
        if (v4 >= 0) {
            return this.archives.get(v4);
        }
        this.archives.add(v3);
        this.classToArchives.clear();
        return v3;
    }

    public final AbstractClassArchive addArchive(File param1, ProjectConfig param2) {
        AbstractClassArchive abstractClassArchive;
        try {
            int v3 = this.archives.indexOf(AbstractClassArchive.open(this.log, param2, param1));
            abstractClassArchive = v3 >= 0 ? this.archives.get(v3) : null;
        }
        catch (DashOException dashOException) {
            return null;
        }
        return abstractClassArchive;
    }

    @Override
    public Iterator<AbstractClassArchive> iterator() {
        final Iterator<AbstractClassArchive> v1 = this.archives.iterator();
        return new Iterator<AbstractClassArchive>(){

            @Override
            public boolean hasNext() {
                return v1.hasNext();
            }

            @Override
            public AbstractClassArchive next() {
                return (AbstractClassArchive)v1.next();
            }

            @Override
            public void remove() {
                throw new UnsupportedOperationException();
            }
        };
    }

    public final int getArchiveCount() {
        return this.archives.size();
    }

   public final void closeAll() {
      IOException v1 = null;
      StringBuilder v2 = new StringBuilder();

      for (AbstractClassArchive v4 : this.archives) {
         try {
            v4.close();
         } catch (IOException var6) {
            if (v1 == null) {
               v1 = var6;
               v2.append("Unable to close classpath entries:").append(System.lineSeparator());
            }

            v2.append("    ").append(v4.toString()).append(System.lineSeparator());
         }
      }

      if (v1 != null) {
         throw new DashOError(v2.toString(), v1);
      }
   }

    public final boolean containsEntryIgnoreCase(ClassRefVisitor param1, String param2, String param3, Set<PatternSpec> param4, boolean param5) throws DashOException {
        return this.containsEntry(param1, ClassRuleFormatter.globToRegex(param2, ClassRuleFormatter.WildcardPattern.SINGLE_SEGMENT), ClassRuleFormatter.globToRegex(HtmlTextUtils.nullToEmpty(param3), ClassRuleFormatter.WildcardPattern.SINGLE_SEGMENT), param4, param5);
    }

    public final boolean containsEntry(ClassRefVisitor param1, String param2, String param3, Set<PatternSpec> param4, boolean param5) throws DashOException {
        DashOError dashOError;
        try {
            Pattern v6 = Pattern.compile(param2);
            PatternMatcher2 v7 = new PatternMatcher2(param3, PatternMatchType.REGULAR_EXPRESSION);
            boolean v8 = false;
            this.buildIndex();
            Iterator<Map.Entry<ClassName, ClassReferenceImpl>> v9 = this.classIndex.entrySet().iterator();
            while (true) {
                if (!v9.hasNext()) {
                    return v8;
                }
                Map.Entry<ClassName, ClassReferenceImpl> v10 = v9.next();
                if (!v6.matcher(v10.getValue().getName2()).matches() || !v7.matches(v10.getValue())) continue;
                param1.collectEntryClass(v10.getKey(), param5);
                v8 = true;
            }
        }
        catch (PatternSyntaxException v6) {
            dashOError = new DashOError("Unable to follow entry point: " + param2 + " : " + v6.getDescription(), v6);
        }
        throw dashOError;
    }

    public final InputStream openEntryStream(String param1) throws IOException {
        for (AbstractClassArchive v3 : this) {
            InputStream v4 = v3.openEntry(param1);
            if (v4 == null) continue;
            return v4;
        }
        return null;
    }

    public AbstractClassArchive getArchiveForClassName(String param1) {
        return this.getArchiveForType(new ClassName(param1));
    }

    public AbstractClassArchive getArchiveForType(ClassName param1) {
        ClassReferenceImpl v22;
        block3: {
            try {
                this.buildIndex();
                v22 = this.classIndex.get(param1);
                if (v22 != null) break block3;
                return null;
            }
            catch (DashOException v23) {
                throw new RuntimeException(v23);
            }
        }
        AbstractClassArchive abstractClassArchive = v22.getClassNode();
        return abstractClassArchive;
    }

    public AbstractClassArchive getSingleArchive() {
        if (this.archives.size() == 1) {
            return this.archives.get(0);
        }
        return null;
    }

    public final int getEntryCount(String param1) {
        try {
            this.buildIndex();
        }
        catch (DashOException v2) {
            throw new RuntimeException(v2);
        }
        ClassReferenceImpl v2 = this.classIndex.get(new ClassName(param1));
        return v2 == null ? -1 : v2.getSize();
    }

    public final Collection<String> getEntryNames(String param1) {
        Collection<String> collection;
        try {
            this.buildIndex();
            ClassReferenceImpl v2 = this.classIndex.get(new ClassName(param1));
            collection = v2 == null ? new ArrayList<String>() : v2.getClassNames();
        }
        catch (DashOException v2) {
            throw new RuntimeException(v2);
        }
        return collection;
    }

    public final List<ClassName> getClassArchives(ClassName param1) throws DashOException {
        List<ClassName> list;
        this.buildIndex();
        List<ClassName> v2 = this.classToArchives.get(param1);
        if (v2 == null) {
            list = Collections.emptyList();
            return list;
        }
        list = v2;
        return list;
    }

    public void clear() {
        Iterator<AbstractClassArchive> v1 = this.iterator();
        while (v1.hasNext()) {
            AbstractClassArchive v2 = v1.next();
            this.log.print('\t');
            this.log.println(v2.toString());
        }
        return;
    }

    private final void buildIndex() throws DashOException {
        Iterator<AbstractClassArchive> v1 = this.iterator();
        while (v1.hasNext()) {
            AbstractClassArchive v2 = v1.next();
            if (this.archiveSet.contains(v2)) continue;
            v2.collectEntries(this.classToArchives, this.classIndex);
            this.archiveSet.add(v2);
        }
        return;
    }

    public final Collection<ClassReferenceImpl> getAllClassReferences() throws DashOException {
        this.buildIndex();
        return this.classIndex.values();
    }

    public final boolean containsClass(ClassName param1) throws DashOException {
        this.buildIndex();
        return this.classIndex.containsKey(param1);
    }
}
