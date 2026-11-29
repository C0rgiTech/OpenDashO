package com.preemptive.dasho.engine.protection;

import com.preemptive.annotation.instrumentation.ShelfLifeCheck;
import com.preemptive.dasho.project.rules.AbstractInjectableRule;
import com.preemptive.dasho.project.model.CheckLocationTypeAdapter;
import com.preemptive.dasho.project.rules.MatchPlacement;
import java.util.List;
import java.util.Properties;

public class ShelfLifeConfig
extends AbstractInjectableRule {
    public static final String CHECK_NAME = ShelfLifeCheck.class.getSimpleName();
    private String expirationDate;
    private String warningDate;
    private String startDateSource;
    private String expirationPeriod;
    private String warningPeriod;
    private String tokenSource;

    public ShelfLifeConfig() {
        super(AbstractInjectableRule.InjectableKind.SHELF_LIFE_CHECK);
    }

    public ShelfLifeConfig(MatchPlacement param1, boolean param2, String param3, String param4, List<CheckLocationTypeAdapter> param5, String param6, String param7, String param8, String param9, String param10, String param11) {
        super(AbstractInjectableRule.InjectableKind.SHELF_LIFE_CHECK, param1, param2, param3, param4, param5);
        this.expirationDate = param6;
        this.warningDate = param7;
        this.startDateSource = param8;
        this.expirationPeriod = param9;
        this.warningPeriod = param10;
        this.tokenSource = param11;
    }

    public String getExpirationDate() {
        return this.expirationDate;
    }

    public String getWarningDate() {
        return this.warningDate;
    }

    public String getStartDateSource() {
        return this.startDateSource;
    }

    public String getExpirationPeriod() {
        return this.expirationPeriod;
    }

    public String getWarningPeriod() {
        return this.warningPeriod;
    }

    public String getTokenSource() {
        return this.tokenSource;
    }

    @Override
    public Properties getProperties() {
        Properties v1 = super.getProperties();
        if (this.expirationDate != null) {
            v1.setProperty("expirationDate", this.expirationDate);
        }
        if (this.warningDate != null) {
            v1.setProperty("warningDate", this.warningDate);
        }
        if (this.startDateSource != null) {
            v1.setProperty("startDateSource", this.startDateSource);
        }
        if (this.expirationPeriod != null) {
            v1.setProperty("expirationPeriod", String.valueOf(this.expirationPeriod));
        }
        if (this.warningPeriod != null) {
            v1.setProperty("warningPeriod", String.valueOf(this.warningPeriod));
        }
        if (this.tokenSource != null) {
            v1.setProperty("tokenSource", this.tokenSource);
        }
        return v1;
    }

    @Override
   public void setProperty(String param1, String param2) {
      switch (param1) {
         case "expirationDate":
            this.expirationDate = param2;
            break;
         case "warningDate":
            this.warningDate = param2;
            break;
         case "startDateSource":
            this.startDateSource = param2;
            break;
         case "expirationPeriod":
            this.expirationPeriod = param2;
            break;
         case "warningPeriod":
            this.warningPeriod = param2;
            break;
         case "tokenSource":
            this.tokenSource = param2;
            break;
         default:
            super.setProperty(param1, param2);
      }
   }
}
