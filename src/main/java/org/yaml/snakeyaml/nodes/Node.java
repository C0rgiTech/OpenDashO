package org.yaml.snakeyaml.nodes;

import com.preemptive.dasho.ParseErrorLocation;
import com.preemptive.dasho.YamlNodeKind;
import org.yaml.snakeyaml.nodes.Tags;

public abstract class Node {
    private Tags tag;
    private ParseErrorLocation startMark;
    public ParseErrorLocation endMark;
    private Class<? extends Object> type;
    private boolean twoStepsResolving;
    private String anchor;
    public boolean resolved;
    public Boolean useClassConstructor;

    public Node(Tags param1, ParseErrorLocation param2, ParseErrorLocation param3) {
        this.setTag(param1);
        this.startMark = param2;
        this.endMark = param3;
        this.type = Object.class;
        this.twoStepsResolving = false;
        this.resolved = true;
        this.useClassConstructor = null;
    }

    public Tags getTag() {
        return this.tag;
    }

    public ParseErrorLocation getEndMark() {
        return this.endMark;
    }

    public abstract YamlNodeKind getNodeKind();

    public ParseErrorLocation getStartMark() {
        return this.startMark;
    }

    public void setTag(Tags param1) {
        if (param1 == null) {
            throw new NullPointerException("tag in a Node is required.");
        }
        this.tag = param1;
    }

    public final boolean equals(Object param1) {
        return super.equals(param1);
    }

    public Class<? extends Object> getType() {
        return this.type;
    }

    public void setType(Class<? extends Object> param1) {
        if (!param1.isAssignableFrom(this.type)) {
            this.type = param1;
        }
    }

    public void setTwoStepsResolving(boolean param1) {
        this.twoStepsResolving = param1;
    }

    public boolean isTwoStepsResolving() {
        return this.twoStepsResolving;
    }

    public final int hashCode() {
        return super.hashCode();
    }

    public boolean isResolved() {
        if (this.useClassConstructor == null) {
            if (!this.tag.isCustomTag() && this.resolved && !Object.class.equals(this.type) && !this.tag.equals(Tags.NULL)) {
                return true;
            }
        } else {
            return this.useClassConstructor;
        }
        return this.tag.isMappedType(this.getType());
    }

    public void setUseClassConstructor(Boolean param1) {
        this.useClassConstructor = param1;
    }

    public void setAnchor(String param1) {
        this.anchor = param1;
    }
}

