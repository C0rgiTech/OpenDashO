package org.yaml.snakeyaml.parser;

import com.preemptive.dasho.support.yaml.YamlEventProvider;
import org.yaml.snakeyaml.events.Event;
import org.yaml.snakeyaml.events.SequenceEndEvent;
import org.yaml.snakeyaml.tokens.Token;

public class BlockSequenceEventProducer implements YamlEventProvider {
    private final ParserImpl this$0;
   BlockSequenceEventProducer(ParserImpl param1) {
      this.this$0 = param1;
   }

   @Override
   public Event getEvent() {
      if (this.this$0.scanner.checkToken(Token.ID.BLOCK_ENTRY)) {
         var var3 = this.this$0.scanner.getToken();
         if (!this.this$0.scanner.checkToken(Token.ID.BLOCK_ENTRY, Token.ID.KEY, Token.ID.VALUE, Token.ID.BLOCK_END)) {
            ParserImpl.getStates(this.this$0).push(new BlockSequenceEventProducer(this.this$0));
            return new BlockNodeEventProducer(this.this$0).getEvent();
         } else {
            ParserImpl.setState(this.this$0, new BlockSequenceEventProducer(this.this$0));
            return ParserImpl.access$createScalarEvent(this.this$0, var3.getEndMark());
         }
      } else {
         var v1 = this.this$0.scanner.peekToken();
         var v2 = new SequenceEndEvent(v1.getStartMark(), v1.getEndMark());
         ParserImpl.setState(this.this$0, (YamlEventProvider)ParserImpl.getStates(this.this$0).pop());
         return v2;
      }
   }
}
