package org.yaml.snakeyaml.parser;

import com.preemptive.dasho.app.VersionTagsTuple;
import com.preemptive.dasho.support.yaml.YamlEventProvider;
import org.yaml.snakeyaml.events.DocumentStartEvent;
import org.yaml.snakeyaml.events.Event;
import org.yaml.snakeyaml.tokens.Token;

public class ImplicitDocumentStartEventProducer implements YamlEventProvider {
    private final ParserImpl this$0;
   ImplicitDocumentStartEventProducer(ParserImpl param1) {
      this.this$0 = param1;
   }

   @Override
   public Event getEvent() {
      if (!this.this$0.scanner.checkToken(Token.ID.DIRECTIVE, Token.ID.DOCUMENT_START, Token.ID.STREAM_END)) {
         ParserImpl.setVersionTags(this.this$0, new VersionTagsTuple(null, ParserImpl.getDefaultTags()));
         var var4 = this.this$0.scanner.peekToken();
         var v2 = var4.getStartMark();
         DocumentStartEvent v3 = new DocumentStartEvent(v2, v2, false, null, null);
         try {
         java.lang.reflect.Constructor<DocumentEndEventProducer> v6 = DocumentEndEventProducer.class.getDeclaredConstructor(ParserImpl.class);
         v6.setAccessible(true);
         ParserImpl.getStates(this.this$0).push(v6.newInstance(this.this$0));
      } catch (ReflectiveOperationException v7) {
         throw new IllegalStateException("Unable to instantiate " + DocumentEndEventProducer.class.getName(), v7);
      }
         ParserImpl.setState(this.this$0, new BlockNodeEventProducer(this.this$0));
         return v3;
      } else {
         ExplicitDocumentStartEventProducer v1;
      try {
         java.lang.reflect.Constructor<ExplicitDocumentStartEventProducer> v4 = ExplicitDocumentStartEventProducer.class.getDeclaredConstructor(ParserImpl.class);
         v4.setAccessible(true);
         v1 = v4.newInstance(this.this$0);
      } catch (ReflectiveOperationException v5) {
         throw new IllegalStateException("Unable to instantiate " + ExplicitDocumentStartEventProducer.class.getName(), v5);
      }
         return v1.getEvent();
      }
   }
}
