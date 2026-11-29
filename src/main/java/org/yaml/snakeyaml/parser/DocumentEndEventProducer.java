package org.yaml.snakeyaml.parser;

import com.preemptive.dasho.support.yaml.YamlEventProvider;
import org.yaml.snakeyaml.events.DocumentEndEvent;
import org.yaml.snakeyaml.events.Event;
import org.yaml.snakeyaml.tokens.Token;

public class DocumentEndEventProducer implements YamlEventProvider {
    private final ParserImpl this$0;
   DocumentEndEventProducer(ParserImpl param1) {
      this.this$0 = param1;
   }

   @Override
   public Event getEvent() {
      var v1 = this.this$0.scanner.peekToken();
      var v2 = v1.getStartMark();
      var v3 = v2;
      boolean v4 = false;
      if (this.this$0.scanner.checkToken(Token.ID.DOCUMENT_END)) {
         v1 = this.this$0.scanner.getToken();
         v3 = v1.getEndMark();
         v4 = true;
      }

      var v5 = new DocumentEndEvent(v2, v3, v4);
      ParserImpl.setState(this.this$0, new ExplicitDocumentStartEventProducer(this.this$0));
      return v5;
   }
}
