package org.yaml.snakeyaml.parser;

import com.preemptive.dasho.support.yaml.YamlEventProvider;
import org.yaml.snakeyaml.error.YAMLException;
import org.yaml.snakeyaml.events.DocumentStartEvent;
import org.yaml.snakeyaml.events.Event;
import org.yaml.snakeyaml.events.StreamEndEvent;
import org.yaml.snakeyaml.tokens.StreamEndToken;
import org.yaml.snakeyaml.tokens.Token;

public class ExplicitDocumentStartEventProducer implements YamlEventProvider {
    private final ParserImpl this$0;
   ExplicitDocumentStartEventProducer(ParserImpl param1) {
      this.this$0 = param1;
   }

   @Override
   public Event getEvent() {
      while (this.this$0.scanner.checkToken(Token.ID.DOCUMENT_END)) {
         this.this$0.scanner.getToken();
      }

      Object v5;
      if (!this.this$0.scanner.checkToken(Token.ID.STREAM_END)) {
         var v1 = this.this$0.scanner.peekToken();
         var v2 = v1.getStartMark();
         var v3 = ParserImpl.getVersionTags(this.this$0);
         if (!this.this$0.scanner.checkToken(Token.ID.DOCUMENT_START)) {
            throw new ParserException(
               null,
               null,
               "expected '<document start>', but found '" + this.this$0.scanner.peekToken().getTokenId() + "'",
               this.this$0.scanner.peekToken().getStartMark()
            );
         }

         v1 = this.this$0.scanner.getToken();
         var v4 = v1.getEndMark();
         v5 = new DocumentStartEvent(v2, v4, true, v3.getVersion(), v3.getPropertyTags());
         ParserImpl.getStates(this.this$0).push(new DocumentEndEventProducer(this.this$0));
         ParserImpl.setState(this.this$0, new DocumentContentEventProducer(this.this$0));
      } else {
         var var7 = (StreamEndToken)this.this$0.scanner.getToken();
         v5 = new StreamEndEvent(var7.getStartMark(), var7.getEndMark());
         if (!ParserImpl.getStates(this.this$0).isEmpty()) {
            throw new YAMLException("Unexpected end of stream. States left: " + ParserImpl.getStates(this.this$0));
         }

         if (!ParserImpl.getMarks(this.this$0).isEmpty()) {
            throw new YAMLException("Unexpected end of stream. Marks left: " + ParserImpl.getMarks(this.this$0));
         }

         ParserImpl.setState(this.this$0, null);
      }

      return (Event)v5;
   }
}
