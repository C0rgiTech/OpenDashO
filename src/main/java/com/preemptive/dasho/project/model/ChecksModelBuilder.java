package com.preemptive.dasho.project.model;

import com.preemptive.dasho.project.rules.AbstractInjectableRule;
import com.preemptive.dasho.project.rules.AbstractInstrumentationResponse;
import com.preemptive.dasho.gui.controls.BasicCheckItem;
import com.preemptive.dasho.bytecode.constantpool.ConstantValueNode;
import com.preemptive.dasho.support.collections.DoxAdapterMapper;
import com.preemptive.dasho.project.rules.EmulatorResponsePolicy;
import com.preemptive.dasho.project.rules.FridaDetectionConfig;
import com.preemptive.dasho.support.text.HtmlTextUtils;
import com.preemptive.dasho.project.rules.MatchPlacement;
import com.preemptive.dasho.engine.ObfuscationStep;
import com.preemptive.dasho.gui.controls.PlainCheckItem;
import com.preemptive.dasho.app.ProgramExecutionTask;
import com.preemptive.dasho.project.rules.RuleElement;
import com.preemptive.dasho.engine.protection.ShelfLifeConfig;
import com.preemptive.dasho.gui.controls.SimpleCheckItem;
import com.preemptive.dasho.support.http.SslHttpConnection;
import com.preemptive.dasho.support.text.StringUtils;
import com.preemptive.dasho.engine.protection.TamperResponse;
import com.preemptive.dasho.engine.protection.TamperResponsePolicy;
import com.preemptive.dasho.support.text.TextValueNode;
import com.preemptive.dasho.support.collections.ValueListNode;
import com.preemptive.dasho.dox.model.CheckLocationType;
import com.preemptive.dasho.dox.model.ChecksType;
import com.preemptive.dasho.dox.model.DebugEnabledCheckType;
import com.preemptive.dasho.dox.model.DebugEnabledResponseType;
import com.preemptive.dasho.dox.model.DebuggingCheckType;
import com.preemptive.dasho.dox.model.DebuggingResponseType;
import com.preemptive.dasho.dox.model.EmulatorCheckType;
import com.preemptive.dasho.dox.model.EmulatorResponseType;
import com.preemptive.dasho.dox.model.HookCheckType;
import com.preemptive.dasho.dox.model.HookResponseType;
import com.preemptive.dasho.dox.model.InjectWhereType;
import com.preemptive.dasho.dox.model.InjectableBooleanCheckType;
import com.preemptive.dasho.dox.model.InjectableCheckType;
import com.preemptive.dasho.dox.model.InjectableResponseType;
import com.preemptive.dasho.dox.model.InjectableType;
import com.preemptive.dasho.dox.model.InjectionType;
import com.preemptive.dasho.dox.model.LocationsType;
import com.preemptive.dasho.dox.model.ObjectFactory;
import com.preemptive.dasho.dox.model.ResponseType;
import com.preemptive.dasho.dox.model.RootCheckType;
import com.preemptive.dasho.dox.model.RootResponseType;
import com.preemptive.dasho.dox.model.ShelfLifeCheckType;
import com.preemptive.dasho.dox.model.SigningType;
import com.preemptive.dasho.dox.model.TamperCheckType;
import com.preemptive.dasho.dox.model.TamperResponseType;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

public class ChecksModelBuilder {
    public List<BuildContext> checks = null;
    private Project project;
    private CheckLocationFactory options;
    private DoxAdapterMapper<CheckLocationType, CheckLocationTypeAdapter> locationCache;

    public ChecksModelBuilder(Project param1, CheckLocationFactory param2) {
        this.project = param1;
        this.options = param2;
        this.locationCache = new DoxAdapterMapper<CheckLocationType, CheckLocationTypeAdapter>(param2);
    }

    public final ChecksType getChecks() {
        InjectionType v1 = this.project.getInjectionSettings().getInjection();
        if (v1 == null) {
            return null;
        }
        return v1.getChecks();
    }

    public final ChecksType createChecksType() {
        ChecksType v1 = this.project.getObjectFactory().createChecksType();
        this.project.getInjectionSettings().getOrCreateInjection().setChecks(v1);
        return v1;
    }

    public synchronized List<BuildContext> getCheckList() {
        List v2;
        if (this.checks != null) return this.checks;
        this.checks = new ArrayList<BuildContext>();
        ChecksType v1 = this.getChecks();
        if (v1 == null || (v2 = v1.getTamperCheckOrTamperResponseOrDebuggingCheck()) == null || v2.isEmpty()) return this.checks;
        Iterator v3 = v2.iterator();
        while (v3.hasNext()) {
            AbstractInstrumentationResponse abstractInstrumentationResponse;
            var v4 = v3.next();
            if (v4 instanceof InjectableCheckType) {
                AbstractInjectableRule abstractInjectableRule = this.createCheckModel((InjectableCheckType)v4);
                if (abstractInjectableRule == null) continue;
                this.checks.add(abstractInjectableRule);
                continue;
            }
            if (!(v4 instanceof InjectableResponseType) || (abstractInstrumentationResponse = this.createResponseModel((InjectableResponseType)v4)) == null) continue;
            this.checks.add(abstractInstrumentationResponse);
        }
        return this.checks;
    }

    public void addCheck(AbstractInjectableRule param1) {
        this.getCheckList().add(param1);
    }

    public void addResponse(AbstractInstrumentationResponse param1) {
        this.getCheckList().add(param1);
    }

    public CheckLocationTypeAdapter createLocationModel(String param1, String param2, boolean param3) {
        CheckLocationTypeAdapter v4 = this.options.create(ObfuscationStep.Check);
        v4.setModifierText(StringUtils.reverse(param1));
        v4.setName(StringUtils.uncapitalize(param2));
        v4.setStripChecks(param3);
        return v4;
    }

    public void refresh() {
        List<BuildContext> v1 = this.getCheckList();
        if (v1.isEmpty()) {
            InjectionType v2 = this.project.getInjectionSettings().getInjection();
            if (v2 == null) return;
            v2.setChecks(null);
            return;
        }
        ChecksType v2 = this.getChecks();
        if (v2 == null) {
            v2 = this.createChecksType();
        }
        List v3 = v2.getTamperCheckOrTamperResponseOrDebuggingCheck();
        v3.clear();
        Iterator<BuildContext> v4 = v1.iterator();
        while (v4.hasNext()) {
            BuildContext v5 = v4.next();
            if (v5 instanceof AbstractInjectableRule) {
                v3.add(this.convertCheck((AbstractInjectableRule)v5, this.project.getObjectFactory()));
                continue;
            }
            if (!(v5 instanceof AbstractInstrumentationResponse)) continue;
            v3.add(this.convertResponse((AbstractInstrumentationResponse)v5, this.project.getObjectFactory()));
        }
    }

    private final AbstractInjectableRule createCheckModel(InjectableCheckType param1) {
        InjectableBooleanCheckType v4;
        MatchPlacement v2 = ChecksModelBuilder.createInjectWhere(param1.getWhere(), MatchPlacement.BEGINNING);
        List<CheckLocationTypeAdapter> v3 = this.getLocations(param1.getLocations());
        if (param1 instanceof InjectableBooleanCheckType) {
            v4 = (InjectableBooleanCheckType)param1;
            TamperResponse v5 = ChecksModelBuilder.createResponse(v4.getResponse(), TamperResponse.NONE);
            if (param1 instanceof TamperCheckType) {
                ProgramExecutionTask v6 = new ProgramExecutionTask(v5, v2, param1.isSendMessage(), param1.getCustomDataSource(), v4.getAction(), v3);
                TamperCheckType v7 = (TamperCheckType)param1;
                SigningType v8 = v7.getSignerInfo();
                if (v8 != null) {
                    v6.setCommand(v8.getAlias());
                    v6.setWorkingDirectory(v8.getKeystore());
                    v6.setOutput(v8.getStoretype());
                    v6.setArguments(v8.getStorepass());
                }
                return v6;
            }
            if (param1 instanceof DebuggingCheckType) {
                return new BasicCheckItem(v5, v2, param1.isSendMessage(), param1.getCustomDataSource(), v4.getAction(), v3);
            }
            if (param1 instanceof DebugEnabledCheckType) {
                return new SimpleCheckItem(v5, v2, param1.isSendMessage(), param1.getCustomDataSource(), v4.getAction(), v3);
            }
            if (param1 instanceof RootCheckType) {
                return new PlainCheckItem(v5, v2, param1.isSendMessage(), param1.getCustomDataSource(), v4.getAction(), v3);
            }
            if (param1 instanceof EmulatorCheckType) {
                return new SslHttpConnection(v5, v2, v4.getAction(), v3);
            }
            if (param1 instanceof HookCheckType) {
                return new FridaDetectionConfig(v5, v2, v4.getAction(), v3);
            }
        }
        if (param1 instanceof ShelfLifeCheckType) {
            ShelfLifeCheckType v9 = (ShelfLifeCheckType)param1;
            return new ShelfLifeConfig(v2, param1.isSendMessage(), param1.getCustomDataSource(), v9.getAction(), v3, v9.getExpirationDate(), v9.getWarningDate(), v9.getStartDateSource(), v9.getExpirationPeriod(), v9.getWarningPeriod(), v9.getTokenSource());
        }
        return null;
    }

    private final AbstractInstrumentationResponse createResponseModel(InjectableResponseType param1) {
        TamperResponse v2 = ChecksModelBuilder.createResponse(param1.getResponse(), TamperResponse.NONE);
        MatchPlacement v3 = ChecksModelBuilder.createInjectWhere(param1.getWhere(), MatchPlacement.BEGINNING);
        List<CheckLocationTypeAdapter> v4 = this.getLocations(param1.getLocations());
        if (param1 instanceof TamperResponseType) {
            return new RuleElement(v2, v3, param1.isSendMessage(), param1.getCustomDataSource(), param1.getSource(), param1.getProbability(), v4);
        }
        if (param1 instanceof DebuggingResponseType) {
            return new ValueListNode(v2, v3, param1.isSendMessage(), param1.getCustomDataSource(), param1.getSource(), param1.getProbability(), v4);
        }
        if (param1 instanceof DebugEnabledResponseType) {
            return new TextValueNode(v2, v3, param1.isSendMessage(), param1.getCustomDataSource(), param1.getSource(), param1.getProbability(), v4);
        }
        if (param1 instanceof RootResponseType) {
            return new ConstantValueNode(v2, v3, param1.isSendMessage(), param1.getCustomDataSource(), param1.getSource(), param1.getProbability(), v4);
        }
        if (param1 instanceof EmulatorResponseType) {
            return new EmulatorResponsePolicy(v2, v3, param1.getSource(), param1.getProbability(), v4);
        }
        if (!(param1 instanceof HookResponseType)) {
            return null;
        }
        return new TamperResponsePolicy(v2, v3, param1.getSource(), param1.getProbability(), v4);
    }

    public static TamperResponse createResponse(ResponseType param0, TamperResponse param1) {
        if (param0 == null) {
            return param1;
        }
        return TamperResponse.fromOptionName(param0.toString());
    }

    public static ResponseType createResponseFor(TamperResponse param0, ResponseType param1) {
        if (param0 == null) {
            return param1;
        }
        return ResponseType.valueOf(param0.getOptionName());
    }

    public static MatchPlacement createInjectWhere(InjectWhereType param0, MatchPlacement param1) {
        if (param0 == null) {
            return param1;
        }
        return MatchPlacement.fromString(param0.value());
    }

    public static InjectWhereType createInjectLocation(MatchPlacement param0, InjectWhereType param1) {
        if (param0 == null) {
            return param1;
        }
        return InjectWhereType.fromValue(param0.getName());
    }

    private final List<CheckLocationTypeAdapter> getLocations(LocationsType param1) {
        ArrayList<CheckLocationTypeAdapter> v2 = new ArrayList<CheckLocationTypeAdapter>();
        List<CheckLocationType> v3 = param1.getClasses();
        for (CheckLocationType v5 : v3) {
            v2.add(this.options.create(v5, ObfuscationStep.Check));
        }
        return v2;
    }

   private final InjectableType convertCheck(AbstractInjectableRule param1, ObjectFactory param2) {
      switch (param1.getKind()) {
         case TAMPER_CHECK:
            var v3 = param2.createTamperCheckType();
            this.convertResponseWithFactory(param1, param2, v3);
            var v4 = (ProgramExecutionTask)param1;
            var v5 = param2.createSigningType();
            v5.setStorepass(HtmlTextUtils.emptyToNull(v4.getArguments()));
            v5.setStoretype(HtmlTextUtils.emptyToNull(v4.getOutput()));
            v5.setKeystore(HtmlTextUtils.emptyToNull(v4.getWorkingDirectory()));
            v5.setAlias(HtmlTextUtils.emptyToNull(v4.getCommand()));
            v5 = normalizeSigning(v5);
            if (v5 != null) {
               v3.setSignerInfo(v5);
            }

            return v3;
         case DEBUGGING_CHECK:
            return this.convertResponseWithFactory(param1, param2, param2.createDebuggingCheckType());
         case DEBUG_ENABLED_CHECK:
            return this.convertResponseWithFactory(param1, param2, param2.createDebugEnabledCheckType());
         case ROOT_CHECK:
            return this.convertResponseWithFactory(param1, param2, param2.createRootCheckType());
         case EMULATOR_CHECK:
            return this.convertResponseWithFactory(param1, param2, param2.createEmulatorCheckType());
         case HOOK_CHECK:
            return this.convertResponseWithFactory(param1, param2, param2.createHookCheckType());
         case SHELF_LIFE_CHECK:
            return this.convertResponseFrom((ShelfLifeConfig)param1, param2, param2.createShelfLifeCheckType());
         default:
            throw new IllegalArgumentException("Found unsupported Check");
      }
   }

    private final InjectableCheckType convertCheckWithFactory(AbstractInjectableRule param1, ObjectFactory param2, InjectableCheckType param3) {
        param3.setSendMessage(Boolean.valueOf(param1.isSendMessage()));
        param3.setWhere(ChecksModelBuilder.createInjectLocation(param1.getScope(), InjectWhereType.BEGINNING));
        param3.setLocations(this.convertChecks(param2, param1.getSourceFiles()));
        ChecksModelBuilder.applyCheck(param3);
        return param3;
    }

    private final InjectableBooleanCheckType convertResponseWithFactory(AbstractInjectableRule param1, ObjectFactory param2, InjectableBooleanCheckType param3) {
        this.convertCheckWithFactory(param1, param2, (InjectableCheckType)param3);
        param3.setAction(param1.getAction());
        param3.setResponse(ChecksModelBuilder.createResponseFor(param1.getResponse(), ResponseType.NONE));
        ChecksModelBuilder.applyBooleanCheck(param3);
        return param3;
    }

    private final InjectableCheckType convertResponseFrom(ShelfLifeConfig param1, ObjectFactory param2, ShelfLifeCheckType param3) {
        this.convertCheckWithFactory(param1, param2, (InjectableCheckType)param3);
        param3.setAction(param1.getAction());
        param3.setExpirationDate(param1.getExpirationDate());
        param3.setWarningDate(param1.getWarningDate());
        param3.setStartDateSource(param1.getStartDateSource());
        param3.setExpirationPeriod(param1.getExpirationPeriod());
        param3.setWarningPeriod(param1.getWarningPeriod());
        param3.setTokenSource(param1.getTokenSource());
        ChecksModelBuilder.applyCheck((InjectableCheckType)param3);
        return param3;
    }

    public static void applyBooleanCheck(InjectableBooleanCheckType param0) {
        if (param0.getResponse() == ResponseType.NONE) {
            param0.setResponse(null);
        }
        ChecksModelBuilder.applyCheck((InjectableCheckType)param0);
    }

    public static void applyCheck(InjectableCheckType param0) {
        if (param0.getWhere() == InjectWhereType.BEGINNING) {
            param0.setWhere(null);
        }
        if (!param0.isSendMessage()) {
            param0.setSendMessage(null);
        }
    }

    private final LocationsType convertChecks(ObjectFactory param1, List<CheckLocationTypeAdapter> param2) {
        LocationsType v3 = param1.createLocationsType();
        List v4 = v3.getClasses();
        v4.clear();
        v4.addAll(this.locationCache.toDoxTypes(param2));
        return v3;
    }

   private final InjectableType convertResponse(AbstractInstrumentationResponse param1, ObjectFactory param2) {
      switch (param1.getKind()) {
         case DEBUGGING:
            return this.convertResponseWithWhere(param1, param2, param2.createTamperResponseType());
         case DEBUG_ENABLED:
            return this.convertResponseWithWhere(param1, param2, param2.createDebuggingResponseType());
         case TAMPER:
            return this.convertResponseWithWhere(param1, param2, param2.createDebugEnabledResponseType());
         case EMULATOR:
            return this.convertResponseWithWhere(param1, param2, param2.createRootResponseType());
         case HOOK:
            return this.convertResponseWithWhere(param1, param2, param2.createEmulatorResponseType());
         case ROOT:
            return this.convertResponseWithWhere(param1, param2, param2.createHookResponseType());
         default:
            throw new IllegalArgumentException("Found unsupported Response");
      }
   }

    private final InjectableResponseType convertResponseWithWhere(AbstractInstrumentationResponse param1, ObjectFactory param2, InjectableResponseType param3) {
        param3.setSource(param1.getSource());
        param3.setWhere(ChecksModelBuilder.createInjectLocation(param1.getScope(), InjectWhereType.BEGINNING));
        param3.setSendMessage(Boolean.valueOf(param1.isSendMessage()));
        param3.setResponse(ChecksModelBuilder.createResponseFor(param1.getResponse(), ResponseType.NONE));
        param3.setProbability(param1.getProbability());
        param3.setLocations(this.convertChecks(param2, param1.getSourceFiles()));
        ChecksModelBuilder.applyResponse(param3);
        return param3;
    }

    public static void applyResponse(InjectableResponseType param0) {
        if (param0.getWhere() == InjectWhereType.BEGINNING) {
            param0.setWhere(null);
        }
        if (param0.getResponse() == ResponseType.NONE) {
            param0.setResponse(null);
        }
        if (!param0.isSendMessage()) {
            param0.setSendMessage(null);
        }
        if (!"1.0".equals(param0.getProbability())) return;
        param0.setProbability(null);
    }

    public static SigningType normalizeSigning(SigningType param0) {
        if (param0.getAlias() == null && param0.getKeystore() == null && param0.getStoretype() == null && param0.getStorepass() == null) {
            return null;
        }
        return param0;
    }
}
