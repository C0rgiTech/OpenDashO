package org.yaml.snakeyaml.parser;

import com.preemptive.dasho.support.yaml.YamlEventProvider;
import org.yaml.snakeyaml.events.Event;

public class FlowSequenceStartEventProducer implements YamlEventProvider {
    private final ParserImpl this$0;
   FlowSequenceStartEventProducer(ParserImpl param1) {
      this.this$0 = param1;
   }

   @Override
   public Event getEvent() {
      var v1 = this.this$0.scanner.getToken();
      ParserImpl.getMarks(this.this$0).push(v1.getStartMark());
      return new FlowSequenceEntryEventProducer(this.this$0, true).getEvent();
   }
}
