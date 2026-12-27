package net.augustus.modules.world;

import java.awt.Color;
import java.util.Arrays;
import java.util.Comparator;
import java.util.HashMap;
import net.augustus.events.EventPacket;
import net.augustus.events.listeners.PacketListener;
import net.augustus.modules.Categorys;
import net.augustus.modules.Module;
import net.augustus.settings.BooleanValue;
import net.augustus.settings.DoubleValue;
import net.augustus.settings.MultiOptionSetting;
import net.augustus.settings.SettingGroup;
import net.augustus.settings.SettingVisibilityCondition;
import net.augustus.settings.StringValue;
import net.augustus.settings.options.FastBreakBlockOption;
import net.augustus.settings.options.FastBreakDedicatedItemOption;
import net.minecraft.unmapped.C_22168528;
import net.minecraft.unmapped.C_32594356;
import net.minecraft.unmapped.C_81592558;
import net.minecraft.unmapped.C_88708284;
import net.minecraft.unmapped.C_97448347;
import net.minecraft.unmapped.C_98608386;
import net.minecraft.unmapped.C_98888256;
import net.minecraft.unmapped.C_98608386.C_61305662;

public class FastBreak extends Module implements PacketListener {
   public final BooleanValue customBlockHitDelay = (BooleanValue)new BooleanValue(this, "CustomBlockHitDelay", false).withDisplayName("CustomBlockBreakDelay");
   public final DoubleValue blockHitDelay;
   public final BooleanValue ignoreMiningFatigue;
   public final BooleanValue onlyWhenBlink;
   public final BooleanValue ignoreBeds;
   public final BooleanValue debugBreakSpeed;
   private final StringValue mode;
   private final SettingGroup simpleSettings;
   private final BooleanValue customInAirMultiplier;
   private final DoubleValue inAirMultiplier;
   private final DoubleValue multiplier;
   private final DoubleValue artificialMiningSpeedEffect;
   private final BooleanValue instant;
   private BooleanValue dedicatedItemHandling;
   private SettingGroup dedicatedItems;
   private final HashMap<Object, FastBreakBlockOption> blockOptions;
   private final HashMap<Object, FastBreakDedicatedItemOption> dedicatedItemOptions;
   private boolean startedBreakingBlock;

   public FastBreak() {
      super("FastBreak", "Schnellbruch", new Color(52, 152, 219), Categorys.WORLD);
      DoubleValue blockHitDelaySetting = new DoubleValue(this, "BlockHitDelay", 0.0, 0.0, 5.0, 0);
      final BooleanValue customBlockHitDelay2 = this.customBlockHitDelay;
      this.blockHitDelay = blockHitDelaySetting.visibleWhen(() -> customBlockHitDelay2.getValue()).named("BlockBreakDelay");
      this.ignoreMiningFatigue = new BooleanValue(this, "IgnoreMiningFatigue", false);
      this.onlyWhenBlink = new BooleanValue(this, "OnlyWhenBlink", false);
      this.ignoreBeds = new BooleanValue(this, "IgnoreBeds", false);
      this.debugBreakSpeed = new BooleanValue(this, "DebugBreakSpeed", false);
      this.mode = new StringValue(this, "Mode", "Simple", new String[]{"Simple", "Expert"});
      this.simpleSettings = new SettingGroup(this, "SimpleSettings", true).visibleWhen(() -> this.isSimpleMode());
      this.customInAirMultiplier = new BooleanValue(this, "CustomInAirMultiplier", false, this.simpleSettings);
      DoubleValue inAirMultiplierSetting = new DoubleValue(this, "InAirMultiplier", 0.2, 0.0, 1.0, 2, this.simpleSettings);
      BooleanValue customInAirMultiplier2 = this.customInAirMultiplier;
      this.inAirMultiplier = inAirMultiplierSetting.visibleWhen(() -> customInAirMultiplier2.getValue());
      this.multiplier = new DoubleValue(this, "Multiplier", 1.0, 1.0, 2.0, 2, this.simpleSettings);
      this.artificialMiningSpeedEffect = new DoubleValue(this, "ArtificialMiningSpeedEffect", 0.0, 0.0, 3.0, 0, this.simpleSettings);
      this.instant = new BooleanValue(this, "Instant", false, this.simpleSettings);
      this.blockOptions = new HashMap();
      this.dedicatedItemOptions = new HashMap();
      this.startedBreakingBlock = false;
      this.populateBlockOptions(this.blockOptions);
      FastBreakBlockOption[] fastBreakBlockOptions = this.blockOptions.values().toArray(new FastBreakBlockOption[0]);
      Arrays.sort(fastBreakBlockOptions, Comparator.comparing(fastBreakBlockOption -> fastBreakBlockOption.getName()));
      new MultiOptionSetting(this, "BlocksToFastbreak", fastBreakBlockOptions);
      this.blockOptions.values().forEach(obj -> {
         StringValue mode2 = this.mode;
         SettingVisibilityCondition condition4 = () -> this.mode.getSelectedValue().equals("Expert");
         String str3 = "";
         ((FastBreakBlockOption)obj).initSettings(str3, mode2, (SettingGroup)null, condition4);
      });
      C_98888256[] items = new C_98888256[]{
         C_97448347.f_68344420,
         C_97448347.f_86397207,
         C_97448347.f_77243835,
         C_97448347.f_67164687,
         C_97448347.f_05572024,
         C_97448347.f_71420813,
         C_97448347.f_94763654,
         C_97448347.f_60116864,
         C_97448347.f_97109095,
         C_97448347.f_15965166,
         C_97448347.f_17917505,
         C_97448347.f_33353694,
         C_97448347.f_96054216,
         C_97448347.f_91693386,
         C_97448347.f_43488407,
         C_97448347.f_27794265
      };
      this.dedicatedItemHandling = new BooleanValue(this, "DedicatedItemHandling", false);
      SettingGroup dedicatedItemsGroup = new SettingGroup(this, "DedicatedItems", true);
      final BooleanValue dedicatedItemHandling2 = this.dedicatedItemHandling;
      this.dedicatedItems = dedicatedItemsGroup.visibleWhen(() -> dedicatedItemHandling2.getValue());

      for (C_98888256 item : items) {
         String resourcePath = ((C_22168528)C_98888256.f_01608225.m_55287479(item)).m_88974028();
         this.dedicatedItemOptions.put(item, new FastBreakDedicatedItemOption(this, this, resourcePath));
      }

      FastBreakDedicatedItemOption[] options = this.dedicatedItemOptions.values().toArray(new FastBreakDedicatedItemOption[0]);
      Arrays.sort(options, Comparator.comparing(FastBreakDedicatedItemOption::getName));
      new MultiOptionSetting(this, "CustomItems", options, this.dedicatedItems);
      this.dedicatedItemOptions.values().forEach(obj3 -> ((FastBreakDedicatedItemOption)obj3).initSettings());
   }

   private void populateBlockOptions(HashMap map) {
      for (C_22168528 location : C_81592558.f_83036452.m_71903807()) {
         String resourcePath = location.m_88974028();
         map.put(C_81592558.m_58693857(resourcePath), new FastBreakBlockOption(this, this, resourcePath));
      }
   }

   public boolean isCustomInAirMultiplierEnabled(C_81592558 block) {
      if (this.dedicatedItemHandling.getValue()) {
         FastBreakDedicatedItemOption option = this.getActiveDedicatedItemOption();
         if (option != null && FastBreakDedicatedItemOption.isOptionSelected(option)) {
            return option.hasCustomInAirMultiplier(block);
         }
      }

      return this.mode.getSelectedValue().equals("Simple")
         ? this.customInAirMultiplier.getValue()
         : FastBreakBlockOption.getCustomInAirMultiplierSetting(this.getBlockOption(block)).getValue();
   }

   public double getInAirMultiplier(C_81592558 block) {
      if (this.dedicatedItemHandling.getValue()) {
         FastBreakDedicatedItemOption option = this.getActiveDedicatedItemOption();
         if (option != null && FastBreakDedicatedItemOption.isOptionSelected(option)) {
            return option.getInAirMultiplier(block);
         }
      }

      return this.mode.getSelectedValue().equals("Simple")
         ? this.inAirMultiplier.getValue()
         : FastBreakBlockOption.getInAirMultiplierSetting(this.getBlockOption(block)).getValue();
   }

   public double getBreakSpeedMultiplier(C_81592558 block) {
      if (this.dedicatedItemHandling.getValue()) {
         FastBreakDedicatedItemOption option = this.getActiveDedicatedItemOption();
         if (option != null && FastBreakDedicatedItemOption.isOptionSelected(option)) {
            return option.getSpeedMultiplier(block);
         }
      }

      return this.mode.getSelectedValue().equals("Simple")
         ? this.multiplier.getValue()
         : FastBreakBlockOption.getMultiplierSetting(this.getBlockOption(block)).getValue();
   }

   public double getArtificialMiningSpeedEffect(C_81592558 block) {
      if (this.dedicatedItemHandling.getValue()) {
         FastBreakDedicatedItemOption option = this.getActiveDedicatedItemOption();
         if (option != null && FastBreakDedicatedItemOption.isOptionSelected(option)) {
            return option.getArtificialHasteEffect(block);
         }
      }

      return this.mode.getSelectedValue().equals("Simple")
         ? this.artificialMiningSpeedEffect.getValue()
         : FastBreakBlockOption.getArtificialHasteSetting(this.getBlockOption(block)).getValue();
   }

   public boolean isInstantBreak(C_81592558 block) {
      if (this.dedicatedItemHandling.getValue()) {
         FastBreakDedicatedItemOption option = this.getActiveDedicatedItemOption();
         if (option != null && FastBreakDedicatedItemOption.isOptionSelected(option)) {
            return option.isInstantBreak(block);
         }
      }

      return this.mode.getSelectedValue().equals("Simple")
         ? this.instant.getValue()
         : FastBreakBlockOption.getInstantBreakSetting(this.getBlockOption(block)).getValue();
   }

   public boolean shouldFastBreakBlock(C_81592558 block) {
      if (this.isToggled()) {
         if (this.dedicatedItemHandling.getValue()) {
            FastBreakDedicatedItemOption option = this.getActiveDedicatedItemOption();
            if (option != null && FastBreakDedicatedItemOption.isOptionSelected(option)) {
               return option.isBlockEnabled(block);
            }
         }

         FastBreakBlockOption blockOption = this.getBlockOption(block);
         return blockOption != null && FastBreakBlockOption.isOptionSelected(blockOption);
      } else {
         return false;
      }
   }

   private FastBreakBlockOption getBlockOption(C_81592558 block) {
      return (FastBreakBlockOption)this.blockOptions.get(block);
   }

   private C_98888256 getHeldItem() {
      C_88708284 currentEquippedItem = mc.f_28396371.m_01577449();
      return currentEquippedItem != null ? currentEquippedItem.m_23235460() : null;
   }

   private FastBreakDedicatedItemOption getActiveDedicatedItemOption() {
      C_98888256 heldItem = this.getHeldItem();
      return heldItem != null ? (FastBreakDedicatedItemOption)this.dedicatedItemOptions.get(heldItem) : null;
   }

   @Override
   public void onEnable() {
   }

   @Override
   public void onDisable() {
   }

   @Override
   public void updateEventSubscriptions() {
      this.toggleEventSubscription(26);
   }

   @Override
   public void onPacketSend(EventPacket event) {
      if (event.getPacket() instanceof C_98608386 && ((C_98608386)event.getPacket()).m_94032130() == C_61305662.f_00180718) {
         this.startedBreakingBlock = true;
      }
   }

   public void logDebugBreakSpeed(C_81592558 block, C_32594356 pos) {
      if (this.isToggled() && this.startedBreakingBlock && this.debugBreakSpeed.getValue()) {
         this.startedBreakingBlock = false;
         this.sendChatMessage("BreakSpeed: " + Math.round(block.m_04780401(mc.f_28396371, mc.f_28396371.f_94306729, pos) * 1000.0F));
      }
   }

   private boolean isSimpleMode() {
      return this.mode.getSelectedValue().equals("Simple");
   }

   public static SettingGroup accessDedicatedItemsSetting(FastBreak fastBreak) {
      return fastBreak.dedicatedItems;
   }

   public static void accessPopulateBlockOptions(FastBreak fastBreak, HashMap map) {
      fastBreak.populateBlockOptions(map);
   }

   public static BooleanValue accessDedicatedItemHandlingSetting(FastBreak fastBreak) {
      return fastBreak.dedicatedItemHandling;
   }
}
