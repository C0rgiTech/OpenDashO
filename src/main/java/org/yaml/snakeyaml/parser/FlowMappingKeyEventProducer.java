package org.yaml.snakeyaml.parser;

import com.preemptive.dasho.support.logging.ParseErrorLocation;
import com.preemptive.dasho.support.yaml.YamlEventProvider;
import org.yaml.snakeyaml.events.Event;
import org.yaml.snakeyaml.events.MappingEndEvent;
import org.yaml.snakeyaml.tokens.Token;

public class FlowMappingKeyEventProducer implements YamlEventProvider {
    private final ParserImpl this$0;
   private boolean empty;

   public FlowMappingKeyEventProducer(ParserImpl param1, boolean param2) {
      this.this$0 = param1;
      this.empty = false;
      this.empty = param2;
   }

   @Override
   public Event getEvent() {
      if (!this.this$0.scanner.checkToken(Token.ID.FLOW_MAPPING_END)) {
         if (!this.empty) {
            if (!this.this$0.scanner.checkToken(Token.ID.FLOW_ENTRY)) {
               var var4 = this.this$0.scanner.peekToken();
               throw new ParserException(
                  "while parsing a flow mapping",
                  (ParseErrorLocation)ParserImpl.getMarks(this.this$0).pop(),
                  "expected ',' or '}', but got " + var4.getTokenId(),
                  var4.getStartMark()
               );
            }

            this.this$0.scanner.getToken();
         }

         if (this.this$0.scanner.checkToken(Token.ID.KEY)) {
            var var3 = this.this$0.scanner.getToken();
            if (!this.this$0.scanner.checkToken(Token.ID.VALUE, Token.ID.FLOW_ENTRY, Token.ID.FLOW_MAPPING_END)) {
               ParserImpl.getStates(this.this$0).push(new FlowMappingValueEventProducer(this.this$0));
               return ParserImpl.access$parseFlowNode(this.this$0);
            }

            ParserImpl.setState(this.this$0, new FlowMappingValueEventProducer(this.this$0));
            return ParserImpl.access$createScalarEvent(this.this$0, var3.getEndMark());
         }

         if (!this.this$0.scanner.checkToken(Token.ID.FLOW_MAPPING_END)) {
            ParserImpl.getStates(this.this$0).push(new FlowMappingEmptyValueEventProducer(this.this$0));
            return ParserImpl.access$parseFlowNode(this.this$0);
         }
      }

      var v1 = this.this$0.scanner.getToken();
      var v2 = new MappingEndEvent(v1.getStartMark(), v1.getEndMark());
      ParserImpl.setState(this.this$0, (YamlEventProvider)ParserImpl.getStates(this.this$0).pop());
      ParserImpl.getMarks(this.this$0).pop();
      return v2;
   }
}
