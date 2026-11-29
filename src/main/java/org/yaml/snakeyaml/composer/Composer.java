package org.yaml.snakeyaml.composer;

import com.preemptive.dasho.support.yaml.NodeTuple;
import com.preemptive.dasho.support.yaml.NodeValueHolder;
import com.preemptive.dasho.support.logging.ParseErrorLocation;
import com.preemptive.dasho.support.yaml.YamlConstructorOptions;
import com.preemptive.dasho.support.yaml.YamlEventParser;
import com.preemptive.dasho.support.yaml.YamlNodeKind;
import com.preemptive.dasho.support.yaml.YamlScalarNodeView;
import com.preemptive.dasho.support.yaml.YamlSequenceNodeView;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import org.yaml.snakeyaml.error.YAMLException;
import org.yaml.snakeyaml.events.AliasEvent;
import org.yaml.snakeyaml.events.Event;
import org.yaml.snakeyaml.events.MappingStartEvent;
import org.yaml.snakeyaml.events.NodeEvent;
import org.yaml.snakeyaml.events.ScalarEvent;
import org.yaml.snakeyaml.events.SequenceStartEvent;
import org.yaml.snakeyaml.nodes.Node;
import org.yaml.snakeyaml.nodes.Tags;
import org.yaml.snakeyaml.resolver.Resolver;

public class Composer {
    public final YamlEventParser parser;
    private final Resolver resolver;
    private final Map<String, Node> anchors;
    private final Set<Node> activeNodes;
    private int nonScalarAliasCount = 0;
    private final YamlConstructorOptions constructorOptions;

    public Composer(YamlEventParser param1, Resolver param2, YamlConstructorOptions param3) {
        this.parser = param1;
        this.resolver = param2;
        this.anchors = new HashMap<String, Node>();
        this.activeNodes = new HashSet<Node>();
        this.constructorOptions = param3;
    }

    public Node composeDocument() {
        this.parser.getEvent();
        Node v1 = this.composeNode(null);
        this.parser.getEvent();
        this.anchors.clear();
        this.activeNodes.clear();
        return v1;
    }

    public Node composeSingleDocument() {
        Event v2;
        this.parser.getEvent();
        Node v1 = null;
        if (!this.parser.checkEvent(Event.ID.StreamEnd)) {
            v1 = this.composeDocument();
        }
        if (!this.parser.checkEvent(Event.ID.StreamEnd)) {
            v2 = this.parser.getEvent();
        } else {
            this.parser.getEvent();
            return v1;
        }
        ParseErrorLocation v3 = v1 != null ? v1.getStartMark() : null;
        throw new ComposerException("expected a single document in the stream", v3, "but found another document", v2.getStartMark());
    }

    private final Node composeNode(Node param1) {
        Node v4;
        if (param1 != null) {
            this.activeNodes.add(param1);
        }
        if (this.parser.checkEvent(Event.ID.Alias)) {
            AliasEvent v2 = (AliasEvent)this.parser.getEvent();
            String v3 = v2.getAnchor();
            if (!this.anchors.containsKey(v3)) {
                throw new ComposerException(null, null, "found undefined alias " + v3, v2.getStartMark());
            }
            v4 = this.anchors.get(v3);
            if (!(v4 instanceof YamlScalarNodeView)) {
                ++this.nonScalarAliasCount;
                if (this.nonScalarAliasCount > this.constructorOptions.getMaxAliasesForCollections()) {
                    throw new YAMLException("Number of aliases for non-scalar nodes exceeds the specified max=" + this.constructorOptions.getMaxAliasesForCollections());
                }
            }
            if (this.activeNodes.remove(v4)) {
                v4.setTwoStepsResolving(true);
            }
        } else {
            NodeEvent v2 = (NodeEvent)this.parser.peekEvent();
            String v3 = v2.getAnchor();
            v4 = this.parser.checkEvent(Event.ID.Scalar) ? this.composeScalarNode(v3) : (this.parser.checkEvent(Event.ID.SequenceStart) ? this.composeSequenceNode(v3) : this.composeMappingNode(v3));
        }
        this.activeNodes.remove(param1);
        return v4;
    }

    public Node composeScalarNode(String param1) {
        Tags v5;
        ScalarEvent v2 = (ScalarEvent)this.parser.getEvent();
        String v3 = v2.getTag();
        boolean v4 = false;
        if (v3 != null && !v3.equals("!")) {
            v5 = new Tags(v3);
        } else {
            v5 = this.resolver.resolve(YamlNodeKind.scalar, v2.getValue(), v2.getImplicit().isFirstImplicit());
            v4 = true;
        }
        YamlScalarNodeView v6 = new YamlScalarNodeView(v5, v4, v2.getValue(), v2.getStartMark(), v2.getEndMark(), v2.getStyle());
        if (param1 == null) return v6;
        v6.setAnchor(param1);
        this.anchors.put(param1, v6);
        return v6;
    }

    public Node composeSequenceNode(String param1) {
        Tags v5;
        SequenceStartEvent v2 = (SequenceStartEvent)this.parser.getEvent();
        String v3 = v2.getTag();
        boolean v4 = false;
        if (v3 != null && !v3.equals("!")) {
            v5 = new Tags(v3);
        } else {
            v5 = this.resolver.resolve(YamlNodeKind.sequence, null, v2.isImplicit());
            v4 = true;
        }
        ArrayList<Node> v6 = new ArrayList<Node>();
        YamlSequenceNodeView v7 = new YamlSequenceNodeView(v5, v4, v6, v2.getStartMark(), null, v2.getFlowStyle());
        if (param1 != null) {
            v7.setAnchor(param1);
            this.anchors.put(param1, v7);
        }
        while (true) {
            if (this.parser.checkEvent(Event.ID.SequenceEnd)) {
                Event v8 = this.parser.getEvent();
                v7.endMark = v8.getEndMark();
                return v7;
            }
            v6.add(this.composeNode(v7));
        }
    }

    public Node composeMappingNode(String param1) {
        Tags v5;
        MappingStartEvent v2 = (MappingStartEvent)this.parser.getEvent();
        String v3 = v2.getTag();
        boolean v4 = false;
        if (v3 != null && !v3.equals("!")) {
            v5 = new Tags(v3);
        } else {
            v5 = this.resolver.resolve(YamlNodeKind.mapping, null, v2.isImplicit());
            v4 = true;
        }
        ArrayList<NodeTuple> v6 = new ArrayList<NodeTuple>();
        NodeValueHolder v7 = new NodeValueHolder(v5, v4, v6, v2.getStartMark(), null, v2.getFlowStyle());
        if (param1 != null) {
            v7.setAnchor(param1);
            this.anchors.put(param1, v7);
        }
        while (true) {
            if (this.parser.checkEvent(Event.ID.MappingEnd)) {
                Event v8 = this.parser.getEvent();
                v7.endMark = v8.getEndMark();
                return v7;
            }
            this.composeMappingEntry(v6, v7);
        }
    }

    public void composeMappingEntry(List<NodeTuple> param1, NodeValueHolder param2) {
        Node v3 = this.composeKeyNode(param2);
        if (v3.getTag().equals(Tags.MERGE)) {
            param2.setValueRequired(true);
        }
        Node v4 = this.composeValueNode(param2);
        param1.add(new NodeTuple(v3, v4));
    }

    public Node composeKeyNode(NodeValueHolder param1) {
        return this.composeNode(param1);
    }

    public Node composeValueNode(NodeValueHolder param1) {
        return this.composeNode(param1);
    }
}

