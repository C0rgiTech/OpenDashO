package com.preemptive.dasho;

public class RemoveAttributeInfoMessage extends PropertiesMessage {
   public RemoveAttributeInfoMessage(AttributeSelection2 param1) {
      super("Remove Attribute Info", CheckFrequency.EACH_TIME);
      this.properties.put("types", param1.toString());
   }
}
