package org.yaml.snakeyaml.parser;

import com.preemptive.dasho.ImplicitFlags;
import com.preemptive.dasho.ObjectArrayStack;
import com.preemptive.dasho.ParseErrorLocation;
import com.preemptive.dasho.SuffixedNamePair;
import com.preemptive.dasho.VersionTagsTuple;
import com.preemptive.dasho.YamlDumperOptions;
import com.preemptive.dasho.YamlEventParser;
import com.preemptive.dasho.YamlEventProvider;
import com.preemptive.dasho.YamlTokenScanner;
import java.util.HashMap;
import java.util.Map;
import org.yaml.snakeyaml.events.AliasEvent;
import org.yaml.snakeyaml.events.Event;
import org.yaml.snakeyaml.events.MappingStartEvent;
import org.yaml.snakeyaml.events.ScalarEvent;
import org.yaml.snakeyaml.events.SequenceStartEvent;
import org.yaml.snakeyaml.parser.BlockMappingStartEventProducer;
import org.yaml.snakeyaml.parser.BlockSequenceEventProducer;
import org.yaml.snakeyaml.parser.BlockSequenceFirstEntryEventProducer;
import org.yaml.snakeyaml.parser.FlowMappingStartEventProducer;
import org.yaml.snakeyaml.parser.FlowSequenceStartEventProducer;
import org.yaml.snakeyaml.parser.ParserException;
import org.yaml.snakeyaml.parser.StreamStartEventProducer;
import org.yaml.snakeyaml.reader.Reader;
import org.yaml.snakeyaml.scanner.ScannerImpl;
import org.yaml.snakeyaml.tokens.AliasToken;
import org.yaml.snakeyaml.tokens.AnchorToken;
import org.yaml.snakeyaml.tokens.DirectiveToken;
import org.yaml.snakeyaml.tokens.ScalarToken;
import org.yaml.snakeyaml.tokens.TagToken;
import org.yaml.snakeyaml.tokens.Token;

public class ParserImpl
implements YamlEventParser {
    private static final Map<String, String> DEFAULT_TAGS = new HashMap<String, String>();
    public final YamlTokenScanner scanner;
    private Event currentEvent;
    private final ObjectArrayStack<YamlEventProvider> states;
    private final ObjectArrayStack<ParseErrorLocation> marks;
    private YamlEventProvider currentState;
    private VersionTagsTuple versionTags;

    public ParserImpl(Reader param1) {
        this(new ScannerImpl(param1));
    }

    public ParserImpl(YamlTokenScanner param1) {
        this.scanner = param1;
        this.currentEvent = null;
        this.versionTags = new VersionTagsTuple(null, new HashMap<String, String>(DEFAULT_TAGS));
        this.states = new ObjectArrayStack(100);
        this.marks = new ObjectArrayStack(10);
        this.currentState = new StreamStartEventProducer(this);
    }

    @Override
    public boolean checkEvent(Event.ID param1) {
        this.peekEvent();
        return this.currentEvent != null && this.currentEvent.isKindOf(param1);
    }

    @Override
    public Event peekEvent() {
        if (this.currentEvent == null && this.currentState != null) {
            this.currentEvent = this.currentState.getEvent();
        }
        return this.currentEvent;
    }

    @Override
    public Event getEvent() {
        this.peekEvent();
        Event v1 = this.currentEvent;
        this.currentEvent = null;
        return v1;
    }

   private final VersionTagsTuple processDirectives() {
      YamlDumperOptions.TagInspector v1 = null;
      HashMap<String, String> v2 = new HashMap<String, String>();

      while (this.scanner.checkToken(Token.ID.DIRECTIVE)) {
         var v3 = (DirectiveToken)this.scanner.getToken();
         if (v3.getName().equals("YAML")) {
            if (v1 != null) {
               throw new ParserException(null, null, "found duplicate YAML directive", v3.getStartMark());
            }

            var v4 = v3.getValues();
            var v5 = (Integer)v4.get(0);
            if (v5 != 1) {
               throw new ParserException(null, null, "found incompatible YAML document (version 1.* is required)", v3.getStartMark());
            }

            var v6 = (Integer)v4.get(1);
            switch (v6) {
               case 0:
                  v1 = YamlDumperOptions.TagInspector.tagName;
                  break;
               default:
                  v1 = YamlDumperOptions.TagInspector.prefix;
            }
         } else if (v3.getName().equals("TAG")) {
            var var8 = v3.getValues();
            var var10 = (String)var8.get(0);
            var var11 = (String)var8.get(1);
            if (v2.containsKey(var10)) {
               throw new ParserException(null, null, "duplicate tag handle " + var10, v3.getStartMark());
            }

            v2.put(var10, var11);
         }
      }

      if (v1 != null || !v2.isEmpty()) {
         for (String var9 : DEFAULT_TAGS.keySet()) {
            if (!v2.containsKey(var9)) {
               v2.put(var9, DEFAULT_TAGS.get(var9));
            }
         }

         this.versionTags = new VersionTagsTuple(v1, v2);
      }

      return this.versionTags;
   }

    private final Event parseBlockNode() {
        return this.parseNode(false, false);
    }

    private final Event parseFlowNode() {
        return this.parseNode(true, true);
    }

    /*
     * WARNING - void declaration
     * Enabled aggressive block sorting
     */
   private final Event parseNode(boolean param1, boolean param2) {
      ParseErrorLocation v3 = null;
      ParseErrorLocation v4 = null;
      ParseErrorLocation v5 = null;
      Event v7;
      if (this.scanner.checkToken(Token.ID.ALIAS)) {
         var v6 = (AliasToken)this.scanner.getToken();
         v7 = new AliasEvent(v6.getAliasName(), v6.getStartMark(), v6.getEndMark());
         this.currentState = this.states.pop();
      } else {
         String var19 = null;
         SuffixedNamePair v8 = null;
         if (this.scanner.checkToken(Token.ID.ANCHOR)) {
            var v9 = (AnchorToken)this.scanner.getToken();
            v3 = v9.getStartMark();
            v4 = v9.getEndMark();
            var19 = v9.getValue();
            if (this.scanner.checkToken(Token.ID.TAG)) {
               var v10 = (TagToken)this.scanner.getToken();
               v5 = v10.getStartMark();
               v4 = v10.getEndMark();
               v8 = v10.getTag();
            }
         } else if (this.scanner.checkToken(Token.ID.TAG)) {
            var var20 = (TagToken)this.scanner.getToken();
            v3 = var20.getStartMark();
            v5 = v3;
            v4 = var20.getEndMark();
            v8 = var20.getTag();
            if (this.scanner.checkToken(Token.ID.ANCHOR)) {
               var var22 = (AnchorToken)this.scanner.getToken();
               v4 = var22.getEndMark();
               var19 = var22.getValue();
            }
         }

         String var21 = null;
         if (v8 != null) {
            var var23 = v8.getPrefix();
            var v11 = v8.getSuffix();
            if (var23 != null) {
               if (!this.versionTags.getPropertyTags().containsKey(var23)) {
                  throw new ParserException("while parsing a node", v3, "found undefined tag handle " + var23, v5);
               }

               var21 = this.versionTags.getPropertyTags().get(var23) + v11;
            } else {
               var21 = v11;
            }
         }

         if (v3 == null) {
            v3 = this.scanner.peekToken().getStartMark();
            v4 = v3;
         }

         boolean var24 = var21 == null || var21.equals("!");
         if (param2 && this.scanner.checkToken(Token.ID.BLOCK_ENTRY)) {
            v4 = this.scanner.peekToken().getEndMark();
            v7 = new SequenceStartEvent(var19, var21, var24, v3, v4, YamlDumperOptions.FlowStyle.scalarStyle);
            this.currentState = new BlockSequenceEventProducer(this);
         } else if (this.scanner.checkToken(Token.ID.SCALAR)) {
            var var25 = (ScalarToken)this.scanner.getToken();
            v4 = var25.getEndMark();
            ImplicitFlags v12;
            if ((!var25.isPlain() || var21 != null) && !"!".equals(var21)) {
               if (var21 == null) {
                  v12 = new ImplicitFlags(false, true);
               } else {
                  v12 = new ImplicitFlags(false, false);
               }
            } else {
               v12 = new ImplicitFlags(true, false);
            }

            v7 = new ScalarEvent(var19, var21, v12, var25.getValue(), v3, v4, var25.getStyle());
            this.currentState = this.states.pop();
         } else if (this.scanner.checkToken(Token.ID.FLOW_SEQUENCE_START)) {
            v4 = this.scanner.peekToken().getEndMark();
            v7 = new SequenceStartEvent(var19, var21, var24, v3, v4, YamlDumperOptions.FlowStyle.flowStyle);
            this.currentState = new FlowSequenceStartEventProducer(this);
         } else if (this.scanner.checkToken(Token.ID.FLOW_MAPPING_START)) {
            v4 = this.scanner.peekToken().getEndMark();
            v7 = new MappingStartEvent(var19, var21, var24, v3, v4, YamlDumperOptions.FlowStyle.flowStyle);
            this.currentState = new FlowMappingStartEventProducer(this);
         } else if (param1 && this.scanner.checkToken(Token.ID.BLOCK_SEQUENCE_START)) {
            v4 = this.scanner.peekToken().getStartMark();
            v7 = new SequenceStartEvent(var19, var21, var24, v3, v4, YamlDumperOptions.FlowStyle.scalarStyle);
            this.currentState = new BlockSequenceFirstEntryEventProducer(this);
         } else if (param1 && this.scanner.checkToken(Token.ID.BLOCK_MAPPING_START)) {
            v4 = this.scanner.peekToken().getStartMark();
            v7 = new MappingStartEvent(var19, var21, var24, v3, v4, YamlDumperOptions.FlowStyle.scalarStyle);
            this.currentState = new BlockMappingStartEventProducer(this);
         } else {
            if (var19 == null && var21 == null) {
               String var26;
               if (param1) {
                  var26 = "block";
               } else {
                  var26 = "flow";
               }

               var var27 = this.scanner.peekToken();
               throw new ParserException(
                  "while parsing a " + var26 + " node", v3, "expected the node content, but found '" + var27.getTokenId() + "'", var27.getStartMark()
               );
            }

            v7 = new ScalarEvent(var19, var21, new ImplicitFlags(var24, false), "", v3, v4, YamlDumperOptions.ScalarStyle.defaultStyle);
            this.currentState = this.states.pop();
         }
      }

      return (Event)v7;
   }

    private final Event createEmptyScalarEvent(ParseErrorLocation param1) {
        return new ScalarEvent(null, null, new ImplicitFlags(true, false), "", param1, param1, YamlDumperOptions.ScalarStyle.defaultStyle);
    }

    public static /* synthetic */ YamlEventProvider setState(ParserImpl param0, YamlEventProvider param1) {
        param0.currentState = param1;
        return param1;
    }

    public static /* synthetic */ VersionTagsTuple setVersionTags(ParserImpl param0, VersionTagsTuple param1) {
        param0.versionTags = param1;
        return param1;
    }

    public static /* synthetic */ Map getDefaultTags() {
        return DEFAULT_TAGS;
    }

    public static /* synthetic */ ObjectArrayStack getStates(ParserImpl param0) {
        return param0.states;
    }

    public static /* synthetic */ VersionTagsTuple getVersionTags(ParserImpl param0) {
        return param0.processDirectives();
    }

    public static /* synthetic */ ObjectArrayStack getMarks(ParserImpl param0) {
        return param0.marks;
    }

    public static /* synthetic */ Event access$createScalarEvent(ParserImpl param0, ParseErrorLocation param1) {
        return param0.createEmptyScalarEvent(param1);
    }

    public static /* synthetic */ Event access$parseNode(ParserImpl param0, boolean param1, boolean param2) {
        return param0.parseNode(param1, param2);
    }

    public static /* synthetic */ Event access$parseBlockNode(ParserImpl param0) {
        return param0.parseFlowNode();
    }

    public static /* synthetic */ Event access$parseFlowNode(ParserImpl param0) {
        return param0.parseBlockNode();
    }

    static {
        DEFAULT_TAGS.put("!", "!");
        DEFAULT_TAGS.put("!!", "tag:yaml.org,2002:");
    }
}

