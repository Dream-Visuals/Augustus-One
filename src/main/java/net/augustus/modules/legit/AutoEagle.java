package net.augustus.modules.legit;

import java.awt.Color;
import java.util.function.BiFunction;
import net.augustus.Augustus;
import net.augustus.events.EventClick;
import net.augustus.events.listeners.ClickListener;
import net.augustus.events.listeners.SilentSlotListener;
import net.augustus.modules.Categorys;
import net.augustus.modules.Module;
import net.augustus.modules.modes.autoeagle.EagleAutoEagleMode;
import net.augustus.modules.modes.autoeagle.MoonWalkAutoEagleMode;
import net.augustus.modules.modes.autoeagle.UnlegitAutoEagleMode;
import net.augustus.modules.world.BridgeClickController;
import net.augustus.settings.BooleanValue;
import net.augustus.settings.DoubleValue;
import net.augustus.settings.ModeSetting;
import net.augustus.settings.RandomizedRangeSettings;
import net.augustus.settings.SettingGroup;
import net.augustus.settings.StringValue;
import net.augustus.utils.TimeHelper;
import net.augustus.utils.math.DefaultRandomGenerator;
import net.augustus.utils.player.PlayerUtil;
import net.augustus.utils.player.SilentSlotManager;
import net.augustus.utils.world.BlockUtil;
import net.minecraft.unmapped.C_24654288;
import net.minecraft.unmapped.C_71827890;
import net.minecraft.unmapped.C_24654288.C_25850426;

public class AutoEagle extends Module implements ClickListener, SilentSlotListener {
   public final ModeSetting mode;
   private final DoubleValue minPitchToEagle;
   public final BooleanValue fastPlace;
   private final RandomizedRangeSettings cps;
   private final StringValue dcpsMode;
   private final RandomizedRangeSettings dcps;
   private final BooleanValue alwaysPlaceWhenPossible;
   private final BooleanValue delayClick;
   private final BooleanValue clickPause;
   private final BooleanValue oneClick;
   public final BooleanValue onlyWhileSneak;
   private final BooleanValue autoSwap;
   private final BridgeClickController bridgeClickController;
   private boolean firstPlaceAfterPress;
   public boolean eagling;
   private boolean wasBlockBelow;
   private int postEdgeClickTicks;
   private int preEdgeLookaheadTicks;
   private int postEdgeDelayTicks;
   private final TimeHelper timeHelper;

   public AutoEagle() {
      super("AutoEagle", "AutoAdler", new Color(194, 222, 146), Categorys.LEGIT);
      BiFunction[] biFunctions = new BiFunction[]{
         (obj, obj2) -> new EagleAutoEagleMode((AutoEagle)obj, (SettingGroup)obj2),
         (obj3, obj4) -> new MoonWalkAutoEagleMode((AutoEagle)obj3, (SettingGroup)obj4),
         (obj5, obj6) -> new UnlegitAutoEagleMode((AutoEagle)obj5, (SettingGroup)obj6)
      };
      this.mode = new ModeSetting(this, "Mode", "Eagle", biFunctions);
      this.minPitchToEagle = new DoubleValue(this, "MinPitchToEagle", 65.0, -90.0, 90.0, 0);
      this.fastPlace = new BooleanValue(this, "FastPlace", true);
      RandomizedRangeSettings randomizedRangeSettings = new RandomizedRangeSettings(this, "CPS", 10.0, 20.0, 0.0, 40.0, 0).withoutNotInARow();
      BooleanValue fastPlace2 = this.fastPlace;
      BooleanValue booleanValue = fastPlace2;
      this.cps = (RandomizedRangeSettings)randomizedRangeSettings.withVisibility(() -> booleanValue.getValue());
      StringValue setting = new StringValue(this, "DCPSMode", "External", new String[]{"Internal", "External"});
      fastPlace2 = this.fastPlace;
      BooleanValue booleanValue2 = fastPlace2;
      this.dcpsMode = (StringValue)setting.withVisibility(() -> booleanValue2.getValue());
      this.dcps = (RandomizedRangeSettings)new RandomizedRangeSettings(this, "DCPS", 2.0, 4.0, 0.0, 20.0, 0)
         .withoutNotInARow()
         .withVisibility(() -> this.isExternalDcpsMode());
      BooleanValue booleanValue3 = new BooleanValue(this, "AlwaysPlaceWhenPossible", true);
      fastPlace2 = this.fastPlace;
      BooleanValue booleanValue4 = fastPlace2;
      this.alwaysPlaceWhenPossible = (BooleanValue)booleanValue3.withVisibility(() -> booleanValue4.getValue());
      BooleanValue booleanValue5 = new BooleanValue(this, "DelayClick", false);
      fastPlace2 = this.fastPlace;
      BooleanValue booleanValue6 = fastPlace2;
      this.delayClick = (BooleanValue)booleanValue5.withVisibility(() -> booleanValue6.getValue());
      BooleanValue booleanValue7 = new BooleanValue(this, "ClickPause", false);
      final BooleanValue fastPlace3 = this.fastPlace;
      this.clickPause = (BooleanValue)booleanValue7.withVisibility(() -> fastPlace3.getValue());
      BooleanValue booleanValue9 = new BooleanValue(this, "OneClick", false);
      final BooleanValue fastPlace4 = this.fastPlace;
      this.oneClick = (BooleanValue)booleanValue9.withVisibility(() -> fastPlace4.getValue());
      this.onlyWhileSneak = new BooleanValue(this, "OnlyWhileSneak", true);
      this.autoSwap = (BooleanValue)new BooleanValue(this, "AutoSwap", false).markVisualOnly();
      this.bridgeClickController = new BridgeClickController(this.cps, this.dcpsMode, this.dcps, this.alwaysPlaceWhenPossible, this.oneClick, this.delayClick);
      this.firstPlaceAfterPress = false;
      this.postEdgeClickTicks = 0;
      this.preEdgeLookaheadTicks = DefaultRandomGenerator.instance.nextInt(0, 2);
      this.postEdgeDelayTicks = DefaultRandomGenerator.instance.nextInt(0, 2);
      this.timeHelper = new TimeHelper();
   }

   @Override
   public void onEnable() {
      this.firstPlaceAfterPress = true;
   }

   @Override
   public void onDisable() {
   }

   @Override
   public void updateEventSubscriptions() {
      this.toggleEventSubscription(7);
      this.toggleEventSubscription(34);
   }

   @Override
   public void onClick(EventClick event) {
      boolean isFullBlock = mc.f_26407825
         .getBlockState(mc.f_28396371.f_78826675, mc.f_28396371.f_31030949 - 0.5, mc.f_28396371.f_97691941)
         .m_41958956()
         .m_80741346();
      if (isFullBlock && !this.wasBlockBelow) {
         this.preEdgeLookaheadTicks = DefaultRandomGenerator.instance.nextInt(0, 1);
         this.postEdgeDelayTicks = DefaultRandomGenerator.instance.nextInt(0, 1);
      }

      if (!isFullBlock && this.wasBlockBelow) {
         this.postEdgeClickTicks = this.postEdgeDelayTicks;
      }

      boolean flag = (this.preEdgeLookaheadTicks >= 0 || !this.wasBlockBelow) && !isFullBlock;
      this.wasBlockBelow = isFullBlock;
      double[] doubles = PlayerUtil.predictPlayerPosition(this.preEdgeLookaheadTicks - 1, mc.f_28396371);
      if (isFullBlock && !mc.f_26407825.getBlockState(doubles[0], mc.f_28396371.f_31030949 - 1.0, doubles[2]).m_41958956().m_80741346()) {
         flag = true;
      }

      if (isFullBlock && this.postEdgeClickTicks > 0) {
         flag = true;
         this.postEdgeClickTicks--;
      }

      if (!mc.f_58088711.f_49149367.m_70603120()) {
         this.firstPlaceAfterPress = true;
      }

      if (mc.f_58088711.f_49149367.m_70603120()
         && this.eagling
         && mc.isNotInGui()
         && mc.f_81460813 != null
         && mc.f_81460813.f_92820457 == C_25850426.f_13890456
         && mc.f_28396371.m_01577449() != null
         && mc.f_28396371.m_01577449().m_23235460() instanceof C_71827890
         && mc.f_81460813.m_76126067() != null) {
         if (flag || !this.clickPause.getValue()) {
            boolean firstPlaceAfterPress2 = this.firstPlaceAfterPress;
            C_24654288 objectMouseOver = mc.f_81460813;
            this.bridgeClickController.handleDefaultBlockClick(objectMouseOver, event, firstPlaceAfterPress2);
            this.firstPlaceAfterPress = false;
         }

         event.setIgnoreVanillaClicks(true);
         event.setRightMouseDown(false);
      }

      if (event.getRightClicks() > 0) {
         this.timeHelper.reset();
      }
   }

   public boolean isPitchAboveMinimum() {
      return Augustus.getInstance().getYawPitchHelper().realPitch > this.minPitchToEagle.getValue();
   }

   @Override
   public void onPostSilentSlot() {
      if (this.autoSwap.getValue()
         && this.fastPlace.getValue()
         && !this.timeHelper.reached(350L)
         && this.eagling
         && !BlockUtil.isValidScaffoldBlock(mc.f_28396371.m_68650840())) {
         for (int i = 0; i < 9; i++) {
            if (BlockUtil.isValidScaffoldBlock(mc.f_28396371.f_67740326.m_89372629(i + 36).m_96527510())) {
               SilentSlotManager.requestSlot(this, -2, i, true);
               SilentSlotManager.realHotbarSlot = i;
               break;
            }
         }
      }
   }

   private boolean isExternalDcpsMode() {
      return this.dcpsMode.isVisible() && this.dcpsMode.getSelectedValue().equals("External");
   }
}
