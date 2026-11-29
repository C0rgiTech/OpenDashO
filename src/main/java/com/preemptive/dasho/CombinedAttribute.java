package com.preemptive.dasho;

import com.preemptive.dasho.ChannelVisitor;
import com.preemptive.dasho.ElementVisitor;
import com.preemptive.dasho.HttpContext;
import com.preemptive.dasho.HttpResponse;
import com.preemptive.dasho.HttpResponse3;
import com.preemptive.dasho.InstructionEmitter;
import com.preemptive.dasho.ParseException;
import java.io.IOException;
import java.util.List;

public final class CombinedAttribute
implements InstructionEmitter {
    private final ChannelVisitor[] primaryAttributes;
    private final ElementVisitor[] secondaryAttributes;

    public CombinedAttribute(ChannelVisitor[] param1, ElementVisitor[] param2) {
        int v3;
        if (param1 != null) {
            v3 = param1.length;
            this.primaryAttributes = new ChannelVisitor[v3];
            System.arraycopy(param1, 0, this.primaryAttributes, 0, v3);
        } else {
            this.primaryAttributes = new ChannelVisitor[0];
        }
        if (param2 == null) {
            this.secondaryAttributes = new ElementVisitor[0];
            return;
        }
        v3 = param2.length;
        this.secondaryAttributes = new ElementVisitor[v3];
        System.arraycopy(param2, 0, this.secondaryAttributes, 0, v3);
    }

    public CombinedAttribute(List<ChannelVisitor> param1, List<ElementVisitor> param2) {
        int v3;
        if (param1 != null) {
            v3 = param1.size();
            this.primaryAttributes = param1.toArray(new ChannelVisitor[v3]);
        } else {
            this.primaryAttributes = new ChannelVisitor[0];
        }
        if (param2 == null) {
            this.secondaryAttributes = new ElementVisitor[0];
            return;
        }
        v3 = param2.size();
        this.secondaryAttributes = param2.toArray(new ElementVisitor[v3]);
    }

    public CombinedAttribute(ChannelVisitor ... param1) {
        this(param1, (ElementVisitor[])null);
    }

    @Override
    public void process(HttpResponse3 param1, HttpContext param2) throws IOException, ParseException {
        ChannelVisitor[] v3 = this.primaryAttributes;
        int v4 = v3.length;
        int v5 = 0;
        while (v5 < v4) {
            ChannelVisitor v6 = v3[v5];
            v6.process(param1, param2);
            ++v5;
        }
        return;
    }

    @Override
    public void writeSecondaryAttributes(HttpResponse param1, HttpContext param2) throws IOException, ParseException {
        ElementVisitor[] v3 = this.secondaryAttributes;
        int v4 = v3.length;
        int v5 = 0;
        while (v5 < v4) {
            ElementVisitor v6 = v3[v5];
            v6.writeSecondaryAttributes(param1, param2);
            ++v5;
        }
        return;
    }
}

