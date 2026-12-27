package net.augustus.modules.legit;

import java.awt.Color;
import java.util.function.BiFunction;
import net.augustus.ClientManagers;
import net.augustus.events.EventClick;
import net.augustus.events.EventLoadWorld;
import net.augustus.events.EventMouseMove;
import net.augustus.events.EventPacket;
import net.augustus.events.listeners.ClickListener;
import net.augustus.events.listeners.LoadWorldListener;
import net.augustus.events.listeners.MouseMoveListener;
import net.augustus.events.listeners.PacketListener;
import net.augustus.events.listeners.TickListener;
import net.augustus.modules.Categorys;
import net.augustus.modules.Module;
import net.augustus.modules.combat.helper.ClickModuleContext;
import net.augustus.modules.combat.helper.ClickSpeedMonitor;
import net.augustus.modules.modes.clicking.AbstractClickPatternMode;
import net.augustus.modules.modes.clicking.AdvancedClickPatternMode;
import net.augustus.modules.modes.clicking.DeviationClickPatternMode;
import net.augustus.modules.modes.clicking.DistributionClickPatternMode;
import net.augustus.modules.modes.clicking.DragClickPatternMode;
import net.augustus.modules.modes.clicking.RecordedClickPatternMode;
import net.augustus.modules.modes.clicking.SimpleClickPatternMode;
import net.augustus.modules.modes.clicking.SimpleV2ClickPatternMode;
import net.augustus.modules.modes.clicking.SmartClickPatternMode;
import net.augustus.settings.BooleanValue;
import net.augustus.settings.DoubleValue;
import net.augustus.settings.ModeSetting;
import net.augustus.settings.RandomizedRangeSettings;
import net.augustus.settings.SettingGroup;
import net.augustus.settings.SettingVisibilityCondition;
import net.augustus.settings.StringValue;
import net.augustus.settings.WeaponFilterSettings;
import net.augustus.settings.options.MoveHelperModeOption;
import net.augustus.utils.TimeHelper;
import net.augustus.utils.player.PlayerUtil;
import net.augustus.utils.rotation.RayTraceUtil;
import net.augustus.utils.rotation.RotationUtil;
import net.augustus.utils.simulation.EntityMovementPredictor;
import net.minecraft.unmapped.C_03562565;
import net.minecraft.unmapped.C_24654288;
import net.minecraft.unmapped.C_26934808;
import net.minecraft.unmapped.C_42232651;
import net.minecraft.unmapped.C_44929569;
import net.minecraft.unmapped.C_74425583;
import net.minecraft.unmapped.C_82690114;
import net.minecraft.unmapped.C_94584382;
import net.minecraft.unmapped.C_24654288.C_25850426;

public class AutoClicker extends Module implements ClickModuleContext, LoadWorldListener, ClickListener, MouseMoveListener, TickListener, PacketListener {
   public final ModeSetting mode;
   private final DoubleValue cpsLimiter;
   private final BooleanValue cpsLimiterIntave;
   private final StringValue timing;
   private final SettingGroup timingValues;
   private final RandomizedRangeSettings prediction;
   private final RandomizedRangeSettings loseDelay;
   private final RandomizedRangeSettings endurance;
   private final RandomizedRangeSettings enduranceReduction;
   private final RandomizedRangeSettings delayClicksAfterClosingGuiScreen;
   private final BooleanValue reduceCPSIfYouCanNotHitATargett;
   public final BooleanValue critFix;
   public final BooleanValue critFixPacketCheck;
   private final BooleanValue onlyOnTarget;
   public final BooleanValue perfectHit;
   private final BooleanValue noLoopHit;
   private final BooleanValue attackFriends;
   private final BooleanValue longClick;
   private final BooleanValue breakBlocks;
   private final DoubleValue breakTickDelay;
   public final BooleanValue onlyOnClick;
   private final WeaponFilterSettings weaponFilterSettings;
   public boolean ignoreClickDelay;
   public C_74425583 currentTarget;
   private C_74425583 lastTarget;
   private final TimeHelper timeHelper;
   public final ClickSpeedMonitor clickSpeedMonitor;
   private int ticksSinceEntityHover;
   public boolean critConfirmed;
   private boolean firstClickPending;
   private boolean wasAttackKeyDown;
   private long lastTickTimeMs;
   private int enduranceTicks;
   private boolean enduranceExhausted;

   public AutoClicker() {
      super("AutoClicker", "SelbstständigerClicker", new Color(82, 186, 74), Categorys.LEGIT);
      BiFunction[] biFunctions = new BiFunction[]{
         (obj, obj2) -> new DeviationClickPatternMode((Module)obj, (SettingGroup)obj2),
         (obj3, obj4) -> new DragClickPatternMode((Module)obj3, (SettingGroup)obj4),
         (obj5, obj6) -> new SimpleClickPatternMode((Module)obj5, (SettingGroup)obj6),
         (obj7, obj8) -> new SimpleV2ClickPatternMode((Module)obj7, (SettingGroup)obj8),
         (obj9, obj10) -> new AdvancedClickPatternMode((Module)obj9, (SettingGroup)obj10),
         (obj11, obj12) -> new RecordedClickPatternMode((Module)obj11, (SettingGroup)obj12),
         (obj13, obj14) -> new SmartClickPatternMode((Module)obj13, (SettingGroup)obj14),
         (obj15, obj16) -> new DistributionClickPatternMode((Module)obj15, (SettingGroup)obj16)
      };
      this.mode = new ModeSetting(this, "Mode", "Smart", biFunctions);
      this.cpsLimiter = new DoubleValue(this, "CPSLimiter", 20.0, 5.0, 40.0, 0);
      this.cpsLimiterIntave = new BooleanValue(this, "CPSLimiterIntave", false);
      this.timing = new StringValue(this, "Timing", "Always", new String[]{"Always", "Other"});
      this.timingValues = new SettingGroup(this, "TimingValues", true).visibleWhen(() -> this.isTimingValuesVisible());
      this.prediction = (RandomizedRangeSettings)new RandomizedRangeSettings(this, "Prediction", 3.0, 5.0, 1.0, 10.0, 0, this.timingValues)
         .withoutNotInARow()
         .withVisibility(() -> this.isPredictionVisible());
      this.loseDelay = (RandomizedRangeSettings)new RandomizedRangeSettings(this, "LoseDelay", 3.0, 5.0, 1.0, 10.0, 0, this.timingValues)
         .withoutNotInARow()
         .withVisibility(() -> this.isLoseDelayVisible());
      RandomizedRangeSettings randomizedRangeSettings3 = new RandomizedRangeSettings(this, "Endurance", 90.0, 110.0, 1.0, 400.0, 0, this.timingValues)
         .withoutNotInARow();
      SettingVisibilityCondition condition4 = () -> this.timing.getSelectedValue().equals("Other");
      this.endurance = (RandomizedRangeSettings)randomizedRangeSettings3.withVisibility(condition4);
      this.enduranceReduction = (RandomizedRangeSettings)new RandomizedRangeSettings(this, "EnduranceReduction", 5.0, 10.0, 1.0, 20.0, 0, this.timingValues)
         .withoutNotInARow()
         .withVisibility(() -> this.isEnduranceReductionVisible());
      this.delayClicksAfterClosingGuiScreen = new RandomizedRangeSettings(this, "DelayClicksAfterClosingGuiScreen", 3.0, 5.0, 1.0, 20.0, 0).withoutNotInARow();
      this.reduceCPSIfYouCanNotHitATargett = (BooleanValue)new BooleanValue(this, "ReduceCPSIfYouCanNotHitATargett", false)
         .withDisplayName("ReduceCPSIfYouCanNotHitATarget");
      this.critFix = new BooleanValue(this, "CritFix", true);
      BooleanValue booleanValue2 = new BooleanValue(this, "CritFixPacketCheck", true);
      final BooleanValue critFix2 = this.critFix;
      this.critFixPacketCheck = (BooleanValue)booleanValue2.withVisibility(() -> critFix2.getValue());
      this.onlyOnTarget = new BooleanValue(this, "OnlyOnTarget", false);
      this.perfectHit = new BooleanValue(this, "PerfectHit", false);
      this.noLoopHit = new BooleanValue(this, "NoLoopHit", false);
      this.attackFriends = new BooleanValue(this, "AttackFriends", false);
      this.longClick = (BooleanValue)new BooleanValue(this, "LongClick", false).withVisibility(() -> this.isLongClickVisible());
      this.breakBlocks = (BooleanValue)new BooleanValue(this, "BreakBlocks", false).markVisualOnly();
      DoubleValue breakTickDelaySetting = new DoubleValue(this, "BreakTickDelay", 5.0, 0.0, 20.0, 0);
      final BooleanValue breakBlocks2 = this.breakBlocks;
      this.breakTickDelay = (DoubleValue)breakTickDelaySetting.visibleWhen(() -> breakBlocks2.getValue()).markVisualOnly();
      this.onlyOnClick = (BooleanValue)new BooleanValue(this, "OnlyOnClick", true).markVisualOnly();
      this.weaponFilterSettings = new WeaponFilterSettings(this);
      this.ignoreClickDelay = false;
      this.currentTarget = null;
      this.lastTarget = null;
      this.timeHelper = new TimeHelper();
      this.clickSpeedMonitor = new ClickSpeedMonitor(60);
      this.ticksSinceEntityHover = 0;
      this.critConfirmed = false;
      this.firstClickPending = false;
      this.wasAttackKeyDown = false;
      this.lastTickTimeMs = 0L;
      this.enduranceTicks = 0;
      this.enduranceExhausted = false;
   }

   public AutoClicker(boolean flag) {
      super("AutoClicker");
      BiFunction[] biFunctions = new BiFunction[]{
         (obj, obj2) -> new DeviationClickPatternMode((Module)obj, (SettingGroup)obj2),
         (obj3, obj4) -> new DragClickPatternMode((Module)obj3, (SettingGroup)obj4),
         (obj5, obj6) -> new SimpleClickPatternMode((Module)obj5, (SettingGroup)obj6),
         (obj7, obj8) -> new SimpleV2ClickPatternMode((Module)obj7, (SettingGroup)obj8),
         (obj9, obj10) -> new AdvancedClickPatternMode((Module)obj9, (SettingGroup)obj10),
         (obj11, obj12) -> new RecordedClickPatternMode((Module)obj11, (SettingGroup)obj12),
         (obj13, obj14) -> new SmartClickPatternMode((Module)obj13, (SettingGroup)obj14),
         (obj15, obj16) -> new DistributionClickPatternMode((Module)obj15, (SettingGroup)obj16)
      };
      this.mode = new ModeSetting(this, "Mode", "Smart", biFunctions);
      this.cpsLimiter = new DoubleValue(this, "CPSLimiter", 20.0, 5.0, 40.0, 0);
      this.cpsLimiterIntave = new BooleanValue(this, "CPSLimiterIntave", false);
      this.timing = new StringValue(this, "Timing", "Always", new String[]{"Always", "Other"});
      this.timingValues = new SettingGroup(this, "TimingValues", true).visibleWhen(() -> this.isTimingValuesVisible());
      this.prediction = (RandomizedRangeSettings)new RandomizedRangeSettings(this, "Prediction", 3.0, 5.0, 1.0, 10.0, 0, this.timingValues)
         .withoutNotInARow()
         .withVisibility(() -> this.isPredictionVisible());
      this.loseDelay = (RandomizedRangeSettings)new RandomizedRangeSettings(this, "LoseDelay", 3.0, 5.0, 1.0, 10.0, 0, this.timingValues)
         .withoutNotInARow()
         .withVisibility(() -> this.isLoseDelayVisible());
      RandomizedRangeSettings randomizedRangeSettings3 = new RandomizedRangeSettings(this, "Endurance", 90.0, 110.0, 1.0, 400.0, 0, this.timingValues)
         .withoutNotInARow();
      SettingVisibilityCondition condition4 = () -> this.timing.getSelectedValue().equals("Other");
      this.endurance = (RandomizedRangeSettings)randomizedRangeSettings3.withVisibility(condition4);
      this.enduranceReduction = (RandomizedRangeSettings)new RandomizedRangeSettings(this, "EnduranceReduction", 5.0, 10.0, 1.0, 20.0, 0, this.timingValues)
         .withoutNotInARow()
         .withVisibility(() -> this.isEnduranceReductionVisible());
      this.delayClicksAfterClosingGuiScreen = new RandomizedRangeSettings(this, "DelayClicksAfterClosingGuiScreen", 3.0, 5.0, 1.0, 20.0, 0).withoutNotInARow();
      this.reduceCPSIfYouCanNotHitATargett = (BooleanValue)new BooleanValue(this, "ReduceCPSIfYouCanNotHitATargett", false)
         .withDisplayName("ReduceCPSIfYouCanNotHitATarget");
      this.critFix = new BooleanValue(this, "CritFix", true);
      BooleanValue booleanValue2 = new BooleanValue(this, "CritFixPacketCheck", true);
      final BooleanValue critFix2 = this.critFix;
      this.critFixPacketCheck = (BooleanValue)booleanValue2.withVisibility(() -> critFix2.getValue());
      this.onlyOnTarget = new BooleanValue(this, "OnlyOnTarget", false);
      this.perfectHit = new BooleanValue(this, "PerfectHit", false);
      this.noLoopHit = new BooleanValue(this, "NoLoopHit", false);
      this.attackFriends = new BooleanValue(this, "AttackFriends", false);
      this.longClick = (BooleanValue)new BooleanValue(this, "LongClick", false).withVisibility(() -> this.isLongClickVisible());
      this.breakBlocks = (BooleanValue)new BooleanValue(this, "BreakBlocks", false).markVisualOnly();
      DoubleValue breakTickDelaySetting = new DoubleValue(this, "BreakTickDelay", 5.0, 0.0, 20.0, 0);
      final BooleanValue breakBlocks2 = this.breakBlocks;
      this.breakTickDelay = (DoubleValue)breakTickDelaySetting.visibleWhen(() -> breakBlocks2.getValue()).markVisualOnly();
      this.onlyOnClick = (BooleanValue)new BooleanValue(this, "OnlyOnClick", true).markVisualOnly();
      this.weaponFilterSettings = new WeaponFilterSettings(this);
      this.ignoreClickDelay = false;
      this.currentTarget = null;
      this.lastTarget = null;
      this.timeHelper = new TimeHelper();
      this.clickSpeedMonitor = new ClickSpeedMonitor(60);
      this.ticksSinceEntityHover = 0;
      this.critConfirmed = false;
      this.firstClickPending = false;
      this.wasAttackKeyDown = false;
      this.lastTickTimeMs = 0L;
      this.enduranceTicks = 0;
      this.enduranceExhausted = false;
   }

   @Override
   public void onEnable() {
      this.ticksSinceEntityHover = 0;
      this.critConfirmed = false;
      this.firstClickPending = true;
      this.lastTickTimeMs = System.currentTimeMillis();
      this.delayClicksAfterClosingGuiScreen.nextValue();
   }

   @Override
   public void onDisable() {
      this.currentTarget = null;
      this.lastTarget = null;
      this.enduranceTicks = 0;
      this.enduranceExhausted = false;
   }

   @Override
   public void updateEventSubscriptions() {
      this.toggleEventSubscription(7);
      this.toggleEventSubscription(17);
      this.toggleEventSubscription(19);
      this.toggleEventSubscription(40);
      this.toggleEventSubscription(26);
   }

   @Override
   public void onPacketReceive(EventPacket event) {
      if (this.critFix.getValue() && this.critFixPacketCheck.getValue()) {
         C_03562565 packet = event.getPacket();
         if (packet instanceof C_44929569 && mc.f_26407825 != null) {
            C_44929569 packet2 = (C_44929569)packet;
            if (packet2.m_87015290() != 4) {
               return;
            }

            C_42232651 entityByID = mc.f_26407825.m_99124674(packet2.m_18157545());
            if (this.lastTarget != null && entityByID != null && entityByID.m_27036738() == this.lastTarget.m_27036738()) {
               this.critConfirmed = true;
            }
         }
      }
   }

   @Override
   public void onPreTick() {
      int n = (int)Math.abs(this.lastTickTimeMs - System.currentTimeMillis());
      this.lastTickTimeMs = System.currentTimeMillis();
      AbstractClickPatternMode abstractSubMode = (AbstractClickPatternMode)this.mode.getAbstractSubMode();
      if (abstractSubMode instanceof RecordedClickPatternMode) {
         ((RecordedClickPatternMode)abstractSubMode).setTickDurationMs(n);
      }
   }

   @Override
   public void onMouseMove(EventMouseMove event) {
      AbstractClickPatternMode abstractSubMode = (AbstractClickPatternMode)this.mode.getAbstractSubMode();
      if (abstractSubMode instanceof RecordedClickPatternMode) {
         ((RecordedClickPatternMode)abstractSubMode).onMouseMove(event);
      }
   }

   @Override
   public void onClick(EventClick event) {
      this.currentTarget = this.resolveCurrentTarget();
      if (this.currentTarget != null) {
         this.lastTarget = this.currentTarget;
         this.timeHelper.reset();
      }

      if (this.timeHelper.reached(2000L)) {
         this.lastTarget = null;
      }

      if (this.onlyOnClick.getValue() && (mc.f_58088711.f_16700522.m_70603120() || mc.f_58088711.f_16700522.getPressTime() > 0) && !this.wasAttackKeyDown) {
         this.firstClickPending = true;
      }

      this.wasAttackKeyDown = mc.f_58088711.f_16700522.m_70603120() || mc.f_58088711.f_16700522.getPressTime() > 0;
      if (!this.canClick() || !this.checkTimingAndEndurance(3.0, this.prediction.getLastIntValue())) {
         this.recoverEndurance();
         AbstractClickPatternMode abstractSubMode2 = (AbstractClickPatternMode)this.mode.getAbstractSubMode();
         if (abstractSubMode2 instanceof DeviationClickPatternMode) {
            ((DeviationClickPatternMode)abstractSubMode2).resetNextClickTime();
         } else if (abstractSubMode2 instanceof RecordedClickPatternMode) {
            ((RecordedClickPatternMode)abstractSubMode2).resetTiming();
         }

         if (mc.f_70816363 != null && mc.previousScreen != null) {
            this.delayClicksAfterClosingGuiScreen.nextValue();
         }
      } else if (!this.shouldBreakBlock()) {
         this.enduranceTicks++;
         if (!mc.f_28396371.m_14571956()) {
            this.applyClicks(event, this.computeClickCount());
         }

         event.setDelayBlockBreak(this.longClick.getValue());
         if (!this.longClick.getValue()) {
            event.setLeftMouseDown(false);
         }

         if (this.isInstantClickMode()) {
            event.setOverrideBlockBreak(true);
            event.setBreakingBlock(this.ignoreClickDelay);
         }
      } else {
         AbstractClickPatternMode abstractSubMode = (AbstractClickPatternMode)this.mode.getAbstractSubMode();
         if (abstractSubMode instanceof DeviationClickPatternMode) {
            ((DeviationClickPatternMode)abstractSubMode).resetNextClickTime();
         } else if (abstractSubMode instanceof RecordedClickPatternMode) {
            ((RecordedClickPatternMode)abstractSubMode).resetTiming();
         }

         event.setLeftMouseDown(true);
      }

      this.ticksSinceEntityHover++;
      if (this.mode.getAbstractSubMode() != null) {
         ((AbstractClickPatternMode)this.mode.getAbstractSubMode()).onTick();
      }
   }

   @Override
   public void onLoadWorld(EventLoadWorld event) {
      this.currentTarget = null;
      this.lastTarget = null;
   }

   private void recoverEndurance() {
      this.enduranceTicks = Math.max(this.enduranceTicks - this.enduranceReduction.nextInt(true), 0);
      if (this.enduranceTicks == 0) {
         this.enduranceExhausted = false;
      }
   }

   private int computeClickCount() {
      if (this.currentTarget != null && this.currentTarget.f_51635995 == 10) {
         this.critConfirmed = false;
      }

      int modeClickCount = this.getModeClickCount();
      if (this.firstClickPending) {
         if (modeClickCount <= 0 && !this.onlyOnClick.getValue()) {
            modeClickCount = 1;
         }

         this.firstClickPending = false;
      }

      if (this.noLoopHit.getValue() && mc.remainingTicksInFrame != 0 && modeClickCount > 0) {
         modeClickCount = 0;
      }

      if (this.perfectHit.getValue()
         && mc.f_81460813 != null
         && mc.f_81460813.f_92820457 == C_25850426.f_19478796
         && mc.f_81460813.f_38514196 instanceof C_74425583
         && !this.shouldReduceCpsForTarget()) {
         C_74425583 entityHit = (C_74425583)mc.f_81460813.f_38514196;
         if (entityHit.f_51635995 == 0 || entityHit.f_51635995 == 1) {
            modeClickCount = 1;
         }
      }

      if (ClientManagers.moduleManager.moveHelper.isToggled()
         && MoveHelperModeOption.HIT_SELECTION.isSelected()
         && ClientManagers.moduleManager.moveHelper.shouldHitSelect()) {
         modeClickCount = 0;
      } else if (modeClickCount == 0
         && ClientManagers.moduleManager.moveHelper.isToggled()
         && MoveHelperModeOption.HIT_SELECTION.isSelected()
         && !ClientManagers.moduleManager.moveHelper.shouldHitSelect()
         && ClientManagers.moduleManager.moveHelper.isPreviousShouldHitSelect()) {
         modeClickCount = 1;
      } else if (modeClickCount == 0 && this.critFix.getValue() && !this.critConfirmed && this.canCriticalHit()) {
         modeClickCount = 1;
      } else if (this.onlyOnTarget.getValue() && (mc.f_81460813 == null || mc.f_81460813.f_92820457 != C_25850426.f_19478796)) {
         modeClickCount = 0;
      }

      if (this.isTargetingFriend()) {
         modeClickCount = 0;
      }

      int n = (int)(modeClickCount + EventClick.recentClicksBuffer.sum());
      if (this.cpsLimiterIntave.getValue() ? this.clickSpeedMonitor.isExceedsCpsLimit() : n > this.cpsLimiter.getValue()) {
         modeClickCount = 0;
      }

      return modeClickCount;
   }

   private int getModeClickCount() {
      AbstractClickPatternMode abstractSubMode = (AbstractClickPatternMode)this.mode.getAbstractSubMode();
      return abstractSubMode == null ? 0 : abstractSubMode.computeClicks((EventClick)null);
   }

   private boolean isTargetingFriend() {
      if (mc.f_81460813 != null && mc.f_81460813.f_92820457 == C_25850426.f_19478796) {
         C_42232651 entityHit = mc.f_81460813.f_38514196;
         if (ClientManagers.moduleManager.midClick.isFriend(entityHit)
            && !ClientManagers.moduleManager.midClick.autoUnfriendTriggered
            && !this.attackFriends.getValue()) {
            return true;
         }
      }

      return false;
   }

   private boolean canCriticalHit() {
      return mc.f_81460813 != null
         && (
            ClientManagers.moduleManager.criticals.isToggled()
               || mc.f_28396371.f_80036488 > 0.0F
                  && !mc.f_28396371.f_47825615
                  && !mc.f_28396371.m_05676876()
                  && !mc.f_28396371.m_26067036()
                  && !mc.f_28396371.m_27258118(C_26934808.f_80991810)
                  && mc.f_28396371.f_03824457 == null
                  && mc.f_81460813.f_38514196 instanceof C_74425583
         );
   }

   private boolean shouldBreakBlock() {
      return this.breakBlocks.getValue()
         && mc.f_81460813 != null
         && mc.f_81460813.f_92820457 == C_25850426.f_13890456
         && this.ticksSinceEntityHover > this.breakTickDelay.getValue();
   }

   private boolean shouldReduceCpsForTarget() {
      return this.reduceCPSIfYouCanNotHitATargett.getValue()
         && this.currentTarget != null
         && this.currentTarget.f_51635995 == 0
         && System.currentTimeMillis() - this.currentTarget.lastDamageAttackTime > 75L
         && System.currentTimeMillis() - this.currentTarget.lastDamageAttackTime < 225L;
   }

   private void applyClicks(EventClick event, int n) {
      if (mc.f_81460813 != null && mc.f_81460813.f_92820457 == C_25850426.f_19478796) {
         this.ticksSinceEntityHover = 0;
      }

      if (this.canCriticalHit() && n > 0) {
         this.critConfirmed = true;
         event.setCriticalHit(true);
      }

      mc.f_58088711.f_16700522.setPressTime(0);
      event.addLeftClicks(n);
   }

   private boolean canClick() {
      return this.weaponFilterSettings.isHeldItemAllowed()
         && (!this.onlyOnClick.getValue() || mc.f_58088711.f_16700522.m_70603120() || mc.f_58088711.f_16700522.m_37810647())
         && mc.isNotInGui()
         && mc.getTicksWithoutScreen() >= this.delayClicksAfterClosingGuiScreen.getLastIntValue();
   }

   private boolean checkTimingAndEndurance(double d, int n) {
      if (!this.timing.getSelectedValue().equals("Other")) {
         return true;
      } else if (this.enduranceTicks <= this.endurance.getLastIntValue() && !this.enduranceExhausted) {
         if (mc.ticksLookingAtEntity == 1) {
            this.loseDelay.nextValue();
            this.prediction.nextValue();
         }

         if ((mc.f_81460813 == null || mc.f_81460813.f_92820457 != C_25850426.f_19478796) && mc.ticksNotLookingAtEntity > this.loseDelay.getLastIntValue()) {
            if (this.enduranceTicks > this.endurance.getLastIntValue() / 2) {
               return false;
            } else {
               C_24654288 hit = RayTraceUtil.rayTrace(1.0F, mc.f_28396371.f_80130373, mc.f_28396371.f_03549461, 10.0, 6.0, 1.0);
               if (hit != null && hit.f_38514196 instanceof C_74425583) {
                  C_74425583 entityHit = (C_74425583)hit.f_38514196;

                  for (int i = 1; i < n; i++) {
                     C_82690114 box = RotationUtil.createEntityBoxAt(
                        entityHit, EntityMovementPredictor.extrapolateLinearHorizontal((C_74425583)hit.f_38514196, i)
                     );
                     double[] doubles = PlayerUtil.predictPlayerPosition(i - 1, mc.f_28396371);
                     C_94584382 vec2 = new C_94584382(doubles[0], doubles[1] + mc.f_28396371.m_75246573(), doubles[2]);
                     if (vec2.m_74339345(RotationUtil.clampPointToBox(vec2, box)) < d) {
                        return true;
                     }
                  }

                  return false;
               } else {
                  return false;
               }
            }
         } else {
            return true;
         }
      } else {
         if (!this.enduranceExhausted) {
            this.endurance.nextValue();
         }

         this.enduranceExhausted = true;
         return false;
      }
   }

   private C_74425583 resolveCurrentTarget() {
      if (ClientManagers.moduleManager.aimBot.isToggled() && ClientManagers.moduleManager.aimBot.target != null) {
         return ClientManagers.moduleManager.aimBot.target;
      } else {
         return mc.f_81460813 != null && mc.f_81460813.f_92820457 == C_25850426.f_19478796 && mc.f_81460813.f_38514196 instanceof C_74425583
            ? (C_74425583)mc.f_81460813.f_38514196
            : null;
      }
   }

   private boolean isInstantClickMode() {
      return ((AbstractClickPatternMode)this.mode.getAbstractSubMode()).simulatesMousePress();
   }

   @Override
   public C_74425583 getTarget() {
      return this.currentTarget;
   }

   @Override
   public int applyHitReduction(int n) {
      if (!this.shouldReduceCpsForTarget()) {
         return n;
      } else {
         if (ClientManagers.moduleManager.debug.devToggleF != null
            && ClientManagers.moduleManager.debug.devToggleF.getValue()
            && ClientManagers.moduleManager.debug.isToggled()) {
            String str = "Reduce hits";
            ClientManagers.moduleManager.debug.sendChatMessage(str);
         }

         return 0;
      }
   }

   @Override
   public void setHoldingAttack(boolean holdingAttack) {
      this.ignoreClickDelay = holdingAttack;
   }

   @Override
   public boolean hasLandedCrit() {
      return this.critConfirmed;
   }

   @Override
   public boolean isCritFixEnabled() {
      return this.critFix.getValue();
   }

   private boolean isLongClickVisible() {
      return !this.isInstantClickMode();
   }

   private boolean isEnduranceReductionVisible() {
      return this.timing.getSelectedValue().equals("Other");
   }

   private boolean isLoseDelayVisible() {
      return this.timing.getSelectedValue().equals("Other");
   }

   private boolean isPredictionVisible() {
      return this.timing.getSelectedValue().equals("Other");
   }

   private boolean isTimingValuesVisible() {
      return !this.timing.getSelectedValue().equals("Always");
   }
}
