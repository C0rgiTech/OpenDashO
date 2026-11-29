package com.preemptive.dasho;

import com.preemptive.dasho.MethodNameMapping;
import com.preemptive.dasho.PropertyFileReader;
import com.preemptive.dasho.ReportDocumentWriter;
import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Iterator;

public final class RuleCatalog {
    private final ArrayList<MethodNameMapping> rules = new ArrayList();

    public static RuleCatalog loadFromFile(String param0) throws IOException {
        RuleCatalog v1 = new RuleCatalog();
        v1.load(new File(param0));
        return v1;
    }

    public void load(File param1) throws IOException {
        if (param1 == null) {
            throw new IllegalArgumentException("file cannot be null");
        }
        this.rules.clear();
        new PropertyFileReader().readFile(param1, new ReportDocumentWriter(){
            private MethodNameMapping currentRule;

            @Override
            public void startDocument() {
            }

            @Override
            public void closeDocument() {
            }

            @Override
            public void writeClassMapping(String param1, String param2) {
                this.currentRule = RuleCatalog.this.addRule(param1, param2);
            }

            @Override
            public void endElement() {
                this.currentRule = null;
            }

            @Override
            public void writeElementWithValue(String param1, String param2, String param3) {
                if (this.currentRule != null) {
                    this.currentRule.createMethodRef(param1, param2, param3);
                }
            }

            @Override
            public void writeElementWithAttributes(String param1, String param2, String param3) {
                if (this.currentRule != null) {
                    this.currentRule.createFieldRef(param1, param2, param3);
                }
            }
        });
    }

    public Iterator<MethodNameMapping> iterator() {
        return this.rules.iterator();
    }

    public MethodNameMapping findByName(String param1) {
        MethodNameMapping v3;
        String v4;
        param1 = param1.replace('/', '.');
        Iterator<MethodNameMapping> v2 = this.iterator();
        do {
            if (v2.hasNext()) continue;
            return null;
        } while (!((v4 = (v3 = v2.next()).getNewName()) == null ? param1.equals(v3.getName()) : param1.equals(v4)));
        return v3;
    }

    public MethodNameMapping addRule(String param1, String param2) {
        MethodNameMapping v3 = new MethodNameMapping(param1, param2);
        this.rules.add(v3);
        return v3;
    }
}

