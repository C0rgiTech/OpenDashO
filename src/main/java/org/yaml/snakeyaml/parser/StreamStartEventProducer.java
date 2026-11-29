package org.yaml.snakeyaml.parser;

import com.preemptive.dasho.support.yaml.YamlEventProvider;
import org.yaml.snakeyaml.events.Event;
import org.yaml.snakeyaml.events.StreamStartEvent;
import org.yaml.snakeyaml.tokens.StreamStartToken;

public class StreamStartEventProducer implements YamlEventProvider {
    private final ParserImpl this$0;
   StreamStartEventProducer(ParserImpl param1) {
      this.this$0 = param1;
   }

   @Override
   public Event getEvent() {
      var v1 = (StreamStartToken)this.this$0.scanner.getToken();
      var v2 = new StreamStartEvent(v1.getStartMark(), v1.getEndMark());
      ParserImpl.setState(this.this$0, new ImplicitDocumentStartEventProducer(this.this$0));
      return v2;
   }
}
