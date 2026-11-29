package org.yaml.snakeyaml.parser;

import com.preemptive.dasho.support.yaml.YamlEventProvider;
import org.yaml.snakeyaml.events.Event;
import org.yaml.snakeyaml.tokens.Token;

public class FlowMappingValueEventProducer implements YamlEventProvider {
    private final ParserImpl this$0;
   FlowMappingValueEventProducer(ParserImpl param1) {
      this.this$0 = param1;
   }

   @Override
   public Event getEvent() {
      if (this.this$0.scanner.checkToken(Token.ID.VALUE)) {
         var var2 = this.this$0.scanner.getToken();
         if (!this.this$0.scanner.checkToken(Token.ID.FLOW_ENTRY, Token.ID.FLOW_MAPPING_END)) {
            ParserImpl.getStates(this.this$0).push(new FlowMappingKeyEventProducer(this.this$0, false));
            return ParserImpl.access$parseFlowNode(this.this$0);
         } else {
            ParserImpl.setState(this.this$0, new FlowMappingKeyEventProducer(this.this$0, false));
            return ParserImpl.access$createScalarEvent(this.this$0, var2.getEndMark());
         }
      } else {
         ParserImpl.setState(this.this$0, new FlowMappingKeyEventProducer(this.this$0, false));
         var v1 = this.this$0.scanner.peekToken();
         return ParserImpl.access$createScalarEvent(this.this$0, v1.getStartMark());
      }
   }
}
