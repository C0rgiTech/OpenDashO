package org.yaml.snakeyaml.parser;

import com.preemptive.dasho.support.yaml.YamlEventProvider;
import org.yaml.snakeyaml.events.Event;
import org.yaml.snakeyaml.tokens.Token;

public class DocumentContentEventProducer implements YamlEventProvider {
    private final ParserImpl this$0;
   DocumentContentEventProducer(ParserImpl param1) {
      this.this$0 = param1;
   }

   @Override
   public Event getEvent() {
      if (this.this$0.scanner.checkToken(Token.ID.DIRECTIVE, Token.ID.DOCUMENT_START, Token.ID.DOCUMENT_END, Token.ID.STREAM_END)) {
         var v1 = ParserImpl.access$createScalarEvent(this.this$0, this.this$0.scanner.peekToken().getStartMark());
         ParserImpl.setState(this.this$0, (YamlEventProvider)ParserImpl.getStates(this.this$0).pop());
         return v1;
      } else {
         var v2 = new BlockNodeEventProducer(this.this$0);
         return v2.getEvent();
      }
   }
}
