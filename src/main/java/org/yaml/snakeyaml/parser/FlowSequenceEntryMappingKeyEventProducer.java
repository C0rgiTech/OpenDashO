package org.yaml.snakeyaml.parser;

import com.preemptive.dasho.support.yaml.YamlEventProvider;
import org.yaml.snakeyaml.events.Event;
import org.yaml.snakeyaml.tokens.Token;

public class FlowSequenceEntryMappingKeyEventProducer implements YamlEventProvider {
    private final ParserImpl this$0;
   FlowSequenceEntryMappingKeyEventProducer(ParserImpl param1) {
      this.this$0 = param1;
   }

   @Override
   public Event getEvent() {
      var v1 = this.this$0.scanner.getToken();
      if (!this.this$0.scanner.checkToken(Token.ID.VALUE, Token.ID.FLOW_ENTRY, Token.ID.FLOW_SEQUENCE_END)) {
         ParserImpl.getStates(this.this$0).push(new FlowSequenceEntryMappingValueEventProducer(this.this$0));
         return ParserImpl.access$parseFlowNode(this.this$0);
      } else {
         ParserImpl.setState(this.this$0, new FlowSequenceEntryMappingValueEventProducer(this.this$0));
         return ParserImpl.access$createScalarEvent(this.this$0, v1.getEndMark());
      }
   }
}
