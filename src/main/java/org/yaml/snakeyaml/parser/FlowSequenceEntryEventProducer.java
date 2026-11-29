package org.yaml.snakeyaml.parser;

import com.preemptive.dasho.support.logging.ParseErrorLocation;
import com.preemptive.dasho.support.yaml.YamlDumperOptions;
import com.preemptive.dasho.support.yaml.YamlEventProvider;
import org.yaml.snakeyaml.events.Event;
import org.yaml.snakeyaml.events.MappingStartEvent;
import org.yaml.snakeyaml.events.SequenceEndEvent;
import org.yaml.snakeyaml.tokens.Token;

public class FlowSequenceEntryEventProducer implements YamlEventProvider {
    private final ParserImpl this$0;
   private boolean first;

   public FlowSequenceEntryEventProducer(ParserImpl param1, boolean param2) {
      this.this$0 = param1;
      this.first = false;
      this.first = param2;
   }

   @Override
   public Event getEvent() {
      if (!this.this$0.scanner.checkToken(Token.ID.FLOW_SEQUENCE_END)) {
         if (!this.first) {
            if (!this.this$0.scanner.checkToken(Token.ID.FLOW_ENTRY)) {
               var var4 = this.this$0.scanner.peekToken();
               throw new ParserException(
                  "while parsing a flow sequence",
                  (ParseErrorLocation)ParserImpl.getMarks(this.this$0).pop(),
                  "expected ',' or ']', but got " + var4.getTokenId(),
                  var4.getStartMark()
               );
            }

            this.this$0.scanner.getToken();
         }

         if (this.this$0.scanner.checkToken(Token.ID.KEY)) {
            var var3 = this.this$0.scanner.peekToken();
            MappingStartEvent var5 = new MappingStartEvent(null, null, true, var3.getStartMark(), var3.getEndMark(), YamlDumperOptions.FlowStyle.flowStyle);
            ParserImpl.setState(this.this$0, new FlowSequenceEntryMappingKeyEventProducer(this.this$0));
            return var5;
         }

         if (!this.this$0.scanner.checkToken(Token.ID.FLOW_SEQUENCE_END)) {
            ParserImpl.getStates(this.this$0).push(new FlowSequenceEntryEventProducer(this.this$0, false));
            return ParserImpl.access$parseFlowNode(this.this$0);
         }
      }

      var v1 = this.this$0.scanner.getToken();
      SequenceEndEvent v2 = new SequenceEndEvent(v1.getStartMark(), v1.getEndMark());
      ParserImpl.setState(this.this$0, (YamlEventProvider)ParserImpl.getStates(this.this$0).pop());
      ParserImpl.getMarks(this.this$0).pop();
      return v2;
   }
}
