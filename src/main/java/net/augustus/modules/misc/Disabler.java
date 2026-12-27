package net.augustus.modules.misc;

import java.awt.Color;
import java.util.HashMap;
import java.util.Iterator;
import java.util.concurrent.CopyOnWriteArrayList;
import net.augustus.Augustus;
import net.augustus.events.EventClick;
import net.augustus.events.EventMotion;
import net.augustus.events.EventPacket;
import net.augustus.events.EventPacketDelay;
import net.augustus.events.EventSwing;
import net.augustus.events.listeners.ClickListener;
import net.augustus.events.listeners.MotionListener;
import net.augustus.events.listeners.PacketDelayListener;
import net.augustus.events.listeners.PacketListener;
import net.augustus.events.listeners.RenderListener;
import net.augustus.events.listeners.SwingListener;
import net.augustus.events.listeners.TickListener;
import net.augustus.events.listeners.UpdateListener;
import net.augustus.modules.Categorys;
import net.augustus.modules.Module;
import net.augustus.settings.BooleanValue;
import net.augustus.settings.DoubleValue;
import net.augustus.settings.MultiOptionSetting;
import net.augustus.settings.RandomizedRangeSettings;
import net.augustus.settings.RangeSetting;
import net.augustus.settings.SettingGroup;
import net.augustus.settings.StringValue;
import net.augustus.settings.options.DisablerDiggingActionOption;
import net.augustus.settings.options.DisablerEntityActionOption;
import net.augustus.settings.options.DisablerIncomingPacketOption;
import net.augustus.settings.options.DisablerOutgoingPacketOption;
import net.augustus.settings.options.DisablerPingSpoofPacketOption;
import net.augustus.utils.MoveUtil;
import net.augustus.utils.TimeHelper;
import net.augustus.utils.math.DefaultRandomGenerator;
import net.minecraft.block.Blocks;
import net.minecraft.enchantment.EnchantmentHelper;
import net.minecraft.entity.Entity;
import net.minecraft.entity.MobType;
import net.minecraft.entity.living.attribute.EntityAttributes;
import net.minecraft.entity.living.effect.StatusEffect;
import net.minecraft.entity.vehicle.BoatEntity;
import net.minecraft.entity.vehicle.MinecartEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.network.packet.Packet;
import net.minecraft.network.packet.c2s.play.ArmSwingC2SPacket;
import net.minecraft.network.packet.c2s.play.InventoryMenuConfirmC2SPacket;
import net.minecraft.network.packet.c2s.play.PlayerAbilitiesC2SPacket;
import net.minecraft.network.packet.c2s.play.PlayerHandActionC2SPacket;
import net.minecraft.network.packet.c2s.play.PlayerInputC2SPacket;
import net.minecraft.network.packet.c2s.play.PlayerInteractEntityC2SPacket;
import net.minecraft.network.packet.c2s.play.PlayerMoveC2SPacket;
import net.minecraft.network.packet.c2s.play.PlayerMovementActionC2SPacket;
import net.minecraft.network.packet.c2s.play.PlayerSpectateC2SPacket;
import net.minecraft.network.packet.c2s.play.PlayerUseC2SPacket;
import net.minecraft.network.packet.c2s.play.ResourcePackC2SPacket;
import net.minecraft.network.packet.c2s.play.PlayerMovementActionC2SPacket.Action;
import net.minecraft.network.packet.c2s.play.ResourcePackC2SPacket.Response;
import net.minecraft.network.packet.s2c.play.InventoryMenuConfirmS2CPacket;
import net.minecraft.network.packet.s2c.play.PlayerMoveS2CPacket;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.world.HitResult.Type;

public class Disabler
   extends Module
   implements UpdateListener,
   RenderListener,
   PacketListener,
   TickListener,
   MotionListener,
   ClickListener,
   SwingListener,
   PacketDelayListener {
   private final SettingGroup customPacketCanceling = new SettingGroup(this, "CustomPacketCanceling");
   private final SettingGroup incomingPackets = new SettingGroup(this, "IncomingPackets", this.customPacketCanceling);
   private final MultiOptionSetting incomingPacketsToCancel = new DisablerIncomingPacketCancelSetting(
      this, this, "IncomingPacketsToCancel", DisablerIncomingPacketOption.values(), this.incomingPackets
   );
   private final SettingGroup outgoingPackets = new SettingGroup(this, "OutgoingPackets", this.customPacketCanceling);
   private final MultiOptionSetting outGoingPacketsToCancel = new DisablerOutgoingPacketCancelSetting(
      this, this, "OutGoingPacketsToCancel", DisablerOutgoingPacketOption.values(), this.outgoingPackets
   );
   private final SettingGroup detailedPackets = new SettingGroup(this, "DetailedPackets", this.customPacketCanceling);
   private final MultiOptionSetting entityActionsToCancel = new MultiOptionSetting(
      this, "EntityActionsToCancel", DisablerEntityActionOption.values(), this.detailedPackets
   );
   private final MultiOptionSetting diggingPacket = new MultiOptionSetting(this, "DiggingPacket", DisablerDiggingActionOption.values(), this.detailedPackets);
   private final BooleanValue pingSpoof = new BooleanValue(this, "PingSpoof", false);
   private final MultiOptionSetting pingSpoofPackets;
   private final RangeSetting delay;
   private final SettingGroup place;
   private final BooleanValue place1;
   private final BooleanValue notWhileAttack1;
   private final BooleanValue notWhileScaffold1;
   private final BooleanValue onlyWhileMove1;
   private final BooleanValue onlyWhileSpeedModule1;
   private final BooleanValue place2;
   private final BooleanValue notWhileAttack2;
   private final BooleanValue notWhileScaffold2;
   private final BooleanValue onlyWhileMove2;
   private final BooleanValue onlyWhileSpeedModule2;
   private final BooleanValue place3;
   private final BooleanValue notWhileAttack3;
   private final BooleanValue notWhileScaffold3;
   private final BooleanValue onlyWhileMove3;
   private final BooleanValue onlyWhileSpeedModule3;
   private final BooleanValue royalPixels;
   private final BooleanValue spectate;
   private final BooleanValue ride;
   private final BooleanValue karhuClicking;
   private final BooleanValue mmcReachSemi;
   private final BooleanValue onGroundTrue;
   private final BooleanValue tp;
   private final RandomizedRangeSettings tpDelay;
   private final RandomizedRangeSettings tpy;
   private final RandomizedRangeSettings tpxz;
   public final BooleanValue test;
   public final BooleanValue resourcePack;
   private final BooleanValue hover;
   private final BooleanValue grimSpec;
   private final BooleanValue grimSpecAlways;
   private final BooleanValue minibloxMoveFix;
   private final BooleanValue sneak;
   private final StringValue sneakType;
   private final DoubleValue sneakDelay;
   private final CopyOnWriteArrayList spoofedPackets;
   private final HashMap spoofedPacketTimestamps;
   private int transactionCounter;
   private int sneakTickCounter;
   private boolean cancelingTransactions;
   private final CopyOnWriteArrayList heldTransactionPackets;
   private final TimeHelper unusedTimerA;
   private boolean attackedThisTick;
   private boolean pendingSwingDigPackets;
   private final TimeHelper positionJitterTimer;
   private final TimeHelper unusedTimerB;
   private final CopyOnWriteArrayList unusedPacketList;
   private boolean unusedStateFlag;

   public Disabler() {
      super("Disabler", "Deaktivierer", new Color(73, 127, 163), Categorys.MISC);
      MultiOptionSetting multiOptionSetting = new MultiOptionSetting(this, "PingSpoofPackets", DisablerPingSpoofPacketOption.values());
      BooleanValue pingSpoof2 = this.pingSpoof;
      BooleanValue booleanValue = pingSpoof2;
      this.pingSpoofPackets = multiOptionSetting.visibleWhen(() -> booleanValue.getValue());
      RangeSetting rangeSetting = new RangeSetting(this, "Delay", 1000.0, 1500.0, 1.0, 10000.0, 0);
      pingSpoof2 = this.pingSpoof;
      BooleanValue booleanValue2 = pingSpoof2;
      this.delay = rangeSetting.visibleWhen(() -> booleanValue2.getValue());
      this.place = new SettingGroup(this, "Place");
      this.place1 = new BooleanValue(this, "Place1", false, this.place);
      BooleanValue booleanValue4 = (BooleanValue)new BooleanValue(this, "NotWhileAttack1", true, this.place).withDisplayName("NotWhileAttack");
      BooleanValue place12 = this.place1;
      this.notWhileAttack1 = (BooleanValue)booleanValue4.withVisibility(() -> place12.getValue());
      BooleanValue booleanValue7 = (BooleanValue)new BooleanValue(this, "NotWhileScaffold1", true, this.place).withDisplayName("NotWhileScaffold");
      BooleanValue place13 = this.place1;
      this.notWhileScaffold1 = (BooleanValue)booleanValue7.withVisibility(() -> place13.getValue());
      BooleanValue booleanValue10 = (BooleanValue)new BooleanValue(this, "OnlyWhileMove1", true, this.place).withDisplayName("OnlyWhileMove");
      BooleanValue place14 = this.place1;
      this.onlyWhileMove1 = (BooleanValue)booleanValue10.withVisibility(() -> place14.getValue());
      BooleanValue booleanValue13 = (BooleanValue)new BooleanValue(this, "OnlyWhileSpeedModule1", true, this.place).withDisplayName("OnlyWhileSpeedModule");
      BooleanValue place15 = this.place1;
      this.onlyWhileSpeedModule1 = (BooleanValue)booleanValue13.withVisibility(() -> place15.getValue());
      this.place2 = new BooleanValue(this, "Place2", false, this.place);
      BooleanValue booleanValue16 = (BooleanValue)new BooleanValue(this, "NotWhileAttack2", true, this.place).withDisplayName("NotWhileAttack");
      BooleanValue place22 = this.place2;
      this.notWhileAttack2 = (BooleanValue)booleanValue16.withVisibility(() -> place22.getValue());
      BooleanValue booleanValue19 = (BooleanValue)new BooleanValue(this, "NotWhileScaffold2", true, this.place).withDisplayName("NotWhileScaffold");
      BooleanValue place23 = this.place2;
      this.notWhileScaffold2 = (BooleanValue)booleanValue19.withVisibility(() -> place23.getValue());
      BooleanValue booleanValue22 = (BooleanValue)new BooleanValue(this, "OnlyWhileMove2", true, this.place).withDisplayName("OnlyWhileMove");
      BooleanValue place24 = this.place2;
      this.onlyWhileMove2 = (BooleanValue)booleanValue22.withVisibility(() -> place24.getValue());
      BooleanValue booleanValue25 = (BooleanValue)new BooleanValue(this, "OnlyWhileSpeedModule2", true, this.place).withDisplayName("OnlyWhileSpeedModule");
      BooleanValue place25 = this.place2;
      this.onlyWhileSpeedModule2 = (BooleanValue)booleanValue25.withVisibility(() -> place25.getValue());
      this.place3 = new BooleanValue(this, "Place3", false, this.place);
      BooleanValue booleanValue28 = (BooleanValue)new BooleanValue(this, "NotWhileAttack3", true, this.place).withDisplayName("NotWhileAttack");
      BooleanValue place32 = this.place3;
      this.notWhileAttack3 = (BooleanValue)booleanValue28.withVisibility(() -> place32.getValue());
      BooleanValue booleanValue31 = (BooleanValue)new BooleanValue(this, "NotWhileScaffold3", true, this.place).withDisplayName("NotWhileScaffold");
      BooleanValue place33 = this.place3;
      this.notWhileScaffold3 = (BooleanValue)booleanValue31.withVisibility(() -> place33.getValue());
      BooleanValue booleanValue34 = (BooleanValue)new BooleanValue(this, "OnlyWhileMove3", true, this.place).withDisplayName("OnlyWhileMove");
      BooleanValue place34 = this.place3;
      this.onlyWhileMove3 = (BooleanValue)booleanValue34.withVisibility(() -> place34.getValue());
      BooleanValue booleanValue37 = (BooleanValue)new BooleanValue(this, "OnlyWhileSpeedModule3", true, this.place).withDisplayName("OnlyWhileSpeedModule");
      BooleanValue place35 = this.place3;
      this.onlyWhileSpeedModule3 = (BooleanValue)booleanValue37.withVisibility(() -> place35.getValue());
      this.royalPixels = new BooleanValue(this, "RoyalPixels", false);
      this.spectate = new BooleanValue(this, "Spectate", false);
      this.ride = new BooleanValue(this, "Ride", false);
      this.karhuClicking = new BooleanValue(this, "KarhuClicking", false);
      this.mmcReachSemi = new BooleanValue(this, "MMCReachSemi", false);
      this.onGroundTrue = new BooleanValue(this, "OnGroundTrue", false);
      this.tp = new BooleanValue(this, "Tp", false);
      RandomizedRangeSettings randomizedRangeSettings = new RandomizedRangeSettings(this, "TPDelay", 1000.0, 1500.0, 1.0, 10000.0, 0).withoutNotInARow();
      BooleanValue tp2 = this.tp;
      this.tpDelay = (RandomizedRangeSettings)randomizedRangeSettings.withVisibility(() -> tp2.getValue());
      RandomizedRangeSettings randomizedRangeSettings2 = new RandomizedRangeSettings(this, "TPY", 1024.0, 2048.0, 1024.0, 2048.0, 0).withoutNotInARow();
      BooleanValue tp3 = this.tp;
      this.tpy = (RandomizedRangeSettings)randomizedRangeSettings2.withVisibility(() -> tp3.getValue());
      RandomizedRangeSettings randomizedRangeSettings3 = new RandomizedRangeSettings(this, "TPXZ", 1024.0, 2048.0, 1024.0, 2048.0, 0).withoutNotInARow();
      BooleanValue tp4 = this.tp;
      this.tpxz = (RandomizedRangeSettings)randomizedRangeSettings3.withVisibility(() -> tp4.getValue());
      this.test = new BooleanValue(this, "Test", false);
      this.resourcePack = new BooleanValue(this, "ResourcePack", false);
      this.hover = new BooleanValue(this, "Hover", false);
      this.grimSpec = new BooleanValue(this, "GrimSpec", false);
      BooleanValue booleanValue42 = new BooleanValue(this, "grimSpecAlways", false);
      BooleanValue grimSpec2 = this.grimSpec;
      this.grimSpecAlways = (BooleanValue)booleanValue42.withVisibility(() -> grimSpec2.getValue());
      this.minibloxMoveFix = new BooleanValue(this, "MinibloxMoveFix", false);
      this.sneak = new BooleanValue(this, "Sneak", false);
      StringValue setting = new StringValue(this, "SneakType", "StartStop", new String[]{"StartStop", "Start", "Stop"});
      BooleanValue sneak2 = this.sneak;
      this.sneakType = (StringValue)setting.withVisibility(() -> sneak2.getValue());
      DoubleValue sneakDelaySetting = new DoubleValue(this, "SneakDelay", 10.0, 1.0, 40.0, 0);
      BooleanValue sneak3 = this.sneak;
      this.sneakDelay = sneakDelaySetting.visibleWhen(() -> sneak3.getValue());
      this.spoofedPackets = new CopyOnWriteArrayList();
      this.spoofedPacketTimestamps = new HashMap();
      this.transactionCounter = 0;
      this.sneakTickCounter = 0;
      this.cancelingTransactions = false;
      this.heldTransactionPackets = new CopyOnWriteArrayList();
      this.unusedTimerA = new TimeHelper();
      this.attackedThisTick = false;
      this.pendingSwingDigPackets = false;
      this.positionJitterTimer = new TimeHelper();
      this.unusedTimerB = new TimeHelper();
      this.unusedPacketList = new CopyOnWriteArrayList();
      this.unusedStateFlag = false;

      for (DisablerIncomingPacketOption option : DisablerIncomingPacketOption.values()) {
         SettingGroup settingGroup = new SettingGroup(this, DisablerIncomingPacketOption.getOptionName(option), this.incomingPackets)
            .visibleWhen(() -> DisablerIncomingPacketOption.isOptionSelected(option));
         DisablerIncomingPacketOption.setIntervalSetting(
            option, new DoubleValue(this, DisablerIncomingPacketOption.getOptionName(option) + "Interval", 0.0, 0.0, 20.0, 0, settingGroup).named("Interval")
         );
         DisablerIncomingPacketOption.setInvertIntervalSetting(
            option,
            (BooleanValue)new BooleanValue(this, DisablerIncomingPacketOption.getOptionName(option) + "InvertInterval", false, settingGroup)
               .withDisplayName("InvertInterval")
         );
         DisablerIncomingPacketOption.setAlwaysSetting(
            option,
            (BooleanValue)new BooleanValue(this, DisablerIncomingPacketOption.getOptionName(option) + "Always", true, settingGroup).withDisplayName("Always")
         );
         RangeSetting rangeSetting2 = new RangeSetting(
            this,
            DisablerIncomingPacketOption.getOptionName(option) + "StartTick",
            DisablerIncomingPacketOption.getOptionName(option) + "EndTick",
            0.0,
            100.0,
            0.0,
            100.0,
            0,
            settingGroup
         );
         String str16 = "EndTick";
         DisablerIncomingPacketOption.setTickRangeSetting(
            option, rangeSetting2.withBoundNames("StartTick", str16).visibleWhen(() -> isIncomingTickRangeVisible(option))
         );
         StringValue setting2 = (StringValue)new StringValue(
               this,
               DisablerIncomingPacketOption.getOptionName(option) + "CancelCondition",
               "Always",
               new String[]{"Always", "OnlyOnGround", "OnlyInAir"},
               settingGroup
            )
            .withDisplayName("CancelCondition");
         DisablerIncomingPacketOption.setCancelConditionSetting(option, setting2);
      }

      for (DisablerOutgoingPacketOption option4 : DisablerOutgoingPacketOption.values()) {
         SettingGroup settingGroup2 = new SettingGroup(this, DisablerOutgoingPacketOption.getOptionName(option4), this.outgoingPackets)
            .visibleWhen(() -> DisablerOutgoingPacketOption.isOptionSelected(option4));
         DisablerOutgoingPacketOption.setIntervalSetting(
            option4,
            new DoubleValue(this, DisablerOutgoingPacketOption.getOptionName(option4) + "Interval", 0.0, 0.0, 20.0, 0, settingGroup2).named("Interval")
         );
         DisablerOutgoingPacketOption.setInvertIntervalSetting(
            option4,
            (BooleanValue)new BooleanValue(this, DisablerOutgoingPacketOption.getOptionName(option4) + "InvertInterval", false, settingGroup2)
               .withDisplayName("InvertInterval")
         );
         DisablerOutgoingPacketOption.setAlwaysSetting(
            option4,
            (BooleanValue)new BooleanValue(this, DisablerOutgoingPacketOption.getOptionName(option4) + "Always", true, settingGroup2).withDisplayName("Always")
         );
         RangeSetting rangeSetting5 = new RangeSetting(
            this,
            DisablerOutgoingPacketOption.getOptionName(option4) + "StartTick",
            DisablerOutgoingPacketOption.getOptionName(option4) + "EndTick",
            0.0,
            100.0,
            0.0,
            100.0,
            0,
            settingGroup2
         );
         String str22 = "EndTick";
         DisablerOutgoingPacketOption.setTickRangeSetting(
            option4, rangeSetting5.withBoundNames("StartTick", str22).visibleWhen(() -> isOutgoingTickRangeVisible(option4))
         );
         StringValue setting3 = (StringValue)new StringValue(
               this,
               DisablerOutgoingPacketOption.getOptionName(option4) + "CancelCondition",
               "Always",
               new String[]{"Always", "OnlyOnGround", "OnlyInAir"},
               settingGroup2
            )
            .withDisplayName("CancelCondition");
         DisablerOutgoingPacketOption.setCancelConditionSetting(option4, setting3);
      }

      for (DisablerEntityActionOption option7 : DisablerEntityActionOption.values()) {
         SettingGroup settingGroup3 = new SettingGroup(this, DisablerEntityActionOption.getOptionName(option7), this.detailedPackets)
            .visibleWhen(() -> DisablerEntityActionOption.isOptionSelected(option7));
         DisablerEntityActionOption.setIntervalSetting(
            option7, new DoubleValue(this, DisablerEntityActionOption.getOptionName(option7) + "Interval", 0.0, 0.0, 20.0, 0, settingGroup3).named("Interval")
         );
         DisablerEntityActionOption.setInvertIntervalSetting(
            option7,
            (BooleanValue)new BooleanValue(this, DisablerEntityActionOption.getOptionName(option7) + "InvertInterval", false, settingGroup3)
               .withDisplayName("InvertInterval")
         );
         DisablerEntityActionOption.setAlwaysSetting(
            option7,
            (BooleanValue)new BooleanValue(this, DisablerEntityActionOption.getOptionName(option7) + "Always", true, settingGroup3).withDisplayName("Always")
         );
         RangeSetting rangeSetting8 = new RangeSetting(
            this,
            DisablerEntityActionOption.getOptionName(option7) + "StartTick",
            DisablerEntityActionOption.getOptionName(option7) + "EndTick",
            0.0,
            100.0,
            0.0,
            100.0,
            0,
            settingGroup3
         );
         String str28 = "EndTick";
         DisablerEntityActionOption.setTickRangeSetting(
            option7, rangeSetting8.withBoundNames("StartTick", str28).visibleWhen(() -> isEntityActionTickRangeVisible(option7))
         );
         StringValue setting4 = (StringValue)new StringValue(
               this,
               DisablerEntityActionOption.getOptionName(option7) + "CancelCondition",
               "Always",
               new String[]{"Always", "OnlyOnGround", "OnlyInAir"},
               settingGroup3
            )
            .withDisplayName("CancelCondition");
         DisablerEntityActionOption.setCancelConditionSetting(option7, setting4);
      }

      for (DisablerDiggingActionOption option8 : DisablerDiggingActionOption.values()) {
         SettingGroup settingGroup4 = new SettingGroup(this, DisablerDiggingActionOption.getOptionName(option8), this.detailedPackets)
            .visibleWhen(() -> DisablerDiggingActionOption.isOptionSelected(option8));
         DisablerDiggingActionOption.setIntervalSetting(
            option8, new DoubleValue(this, DisablerDiggingActionOption.getOptionName(option8) + "Interval", 0.0, 0.0, 20.0, 0, settingGroup4).named("Interval")
         );
         DisablerDiggingActionOption.setInvertIntervalSetting(
            option8,
            (BooleanValue)new BooleanValue(this, DisablerDiggingActionOption.getOptionName(option8) + "InvertInterval", false, settingGroup4)
               .withDisplayName("InvertInterval")
         );
         DisablerDiggingActionOption.setAlwaysSetting(
            option8,
            (BooleanValue)new BooleanValue(this, DisablerDiggingActionOption.getOptionName(option8) + "Always", true, settingGroup4).withDisplayName("Always")
         );
         RangeSetting rangeSetting11 = new RangeSetting(
            this,
            DisablerDiggingActionOption.getOptionName(option8) + "StartTick",
            DisablerDiggingActionOption.getOptionName(option8) + "EndTick",
            0.0,
            100.0,
            0.0,
            100.0,
            0,
            settingGroup4
         );
         String str34 = "EndTick";
         DisablerDiggingActionOption.setTickRangeSetting(
            option8, rangeSetting11.withBoundNames("StartTick", str34).visibleWhen(() -> isDiggingTickRangeVisible(option8))
         );
         StringValue setting5 = (StringValue)new StringValue(
               this,
               DisablerDiggingActionOption.getOptionName(option8) + "CancelCondition",
               "Always",
               new String[]{"Always", "OnlyOnGround", "OnlyInAir"},
               settingGroup4
            )
            .withDisplayName("CancelCondition");
         DisablerDiggingActionOption.setCancelConditionSetting(option8, setting5);
      }
   }

   public static void noopHook() {
   }

   @Override
   public void onEnable() {
      this.spoofedPackets.clear();
      this.spoofedPacketTimestamps.clear();
      this.tpDelay.nextValue();
      this.tpy.nextValue();
      this.tpxz.nextValue();
      this.positionJitterTimer.reset();
      this.cancelingTransactions = false;
   }

   @Override
   public void onDisable() {
      if (this.pingSpoof.getValue() && mc.player != null && mc.world != null && !this.spoofedPackets.isEmpty()) {
         Iterator it = this.spoofedPackets.iterator();

         while (it.hasNext()) {
            Packet packet = (Packet)it.next();

            try {
               mc.player.networkHandler.addToSendQueueUnchecked(packet);
               it.remove();
               this.spoofedPacketTimestamps.remove(packet);
            } catch (Exception var4) {
            }
         }
      }

      this.spoofedPackets.clear();
      if (!this.heldTransactionPackets.isEmpty()
         && mc.player != null
         && mc.world != null
         && mc.player.networkHandler != null
         && mc.getNetworkHandler() != null
         && mc.getNetworkHandler().getConnection() != null
         && mc.getNetworkHandler().getConnection().getListener() != null) {
         this.heldTransactionPackets.forEach(obj -> {
            try {
               ((Packet)obj).handle(mc.getNetworkHandler().getConnection().getListener());
            } catch (Throwable var2x) {
            }
         });
         this.heldTransactionPackets.clear();
      }
   }

   @Override
   public void updateEventSubscriptions() {
      this.toggleEventSubscription(43);
      this.toggleEventSubscription(32);
      this.toggleEventSubscription(26);
      this.toggleEventSubscription(40);
      this.toggleEventSubscription(18);
      this.toggleEventSubscription(7);
      this.toggleEventSubscription(39);
      this.toggleEventSubscription(25);
   }

   @Override
   public void onOutgoingPacketDelay(EventPacketDelay event) {
      if (this.mmcReachSemi.getValue()) {
         event.setOutgoingDelayMs(500);
      }
   }

   @Override
   public void onIncomingPacketDelay(EventPacketDelay event) {
   }

   @Override
   public void onClick(EventClick event) {
      if (this.test.getValue() && mc.crosshairTarget != null && mc.crosshairTarget.type == Type.ENTITY) {
         Entity entityHit = mc.crosshairTarget.entity;
         if (entityHit instanceof BoatEntity || entityHit instanceof MinecartEntity) {
            if (mc.player.ticks % 6 == 0) {
               event.addLeftClicks(1);
            }

            float f = entityHit instanceof BoatEntity ? ((BoatEntity)entityHit).getDamage() : ((MinecartEntity)entityHit).getDamage();
            float attributeValue = (float)mc.player.getAttribute(EntityAttributes.ATTACK_DAMAGE).get();
            float modifierForCreature = EnchantmentHelper.modifyDamage(mc.player.getDisplayItemInHand(), MobType.UNDEFINED);
            if (attributeValue > 0.0F || modifierForCreature > 0.0F) {
               if (mc.player.fallDistance > 0.0F && !mc.player.onGround && !mc.player.isClimbing() && !mc.player.isInWater()) {
                  mc.player.hasStatusEffect(StatusEffect.BLINDNESS);
               }

               attributeValue += modifierForCreature;
               if (f > 40.0F - attributeValue * 10.0F) {
                  event.addLeftClicks(1);
                  event.addRightClicks(1);
               }
            }
         }
      }
   }

   @Override
   public void onSwing(EventSwing event) {
      if (this.test.getValue() && mc.crosshairTarget != null && mc.crosshairTarget.type == Type.ENTITY) {
         Entity entityHit = mc.crosshairTarget.entity;
         if (entityHit instanceof BoatEntity || entityHit instanceof MinecartEntity) {
            if (mc.player.ticks % 6 == 0) {
               event.setCancelClientSwing(true);
            }

            float f = entityHit instanceof BoatEntity ? ((BoatEntity)entityHit).getDamage() : ((MinecartEntity)entityHit).getDamage();
            float attributeValue = (float)mc.player.getAttribute(EntityAttributes.ATTACK_DAMAGE).get();
            float modifierForCreature = EnchantmentHelper.modifyDamage(mc.player.getDisplayItemInHand(), MobType.UNDEFINED);
            if (attributeValue > 0.0F || modifierForCreature > 0.0F) {
               if (mc.player.fallDistance > 0.0F && !mc.player.onGround && !mc.player.isClimbing() && !mc.player.isInWater()) {
                  mc.player.hasStatusEffect(StatusEffect.BLINDNESS);
               }

               attributeValue += modifierForCreature;
               if (f > 40.0F - attributeValue * 10.0F) {
                  event.setCancelClientSwing(true);
               }
            }
         }
      }
   }

   @Override
   public void onPreMotion(EventMotion event) {
      if (this.sneak.getValue()) {
         this.sneakTickCounter++;
         if (this.sneakTickCounter % (int)Math.max(this.sneakDelay.getValue(), 1.0) == 0) {
            if (this.sneakType.getSelectedValue().contains("Start")) {
               mc.player.networkHandler.addToSendQueueUnchecked(new PlayerMovementActionC2SPacket(mc.player, Action.START_SNEAKING));
            }

            if (this.sneakType.getSelectedValue().contains("Stop")) {
               mc.player.networkHandler.addToSendQueueUnchecked(new PlayerMovementActionC2SPacket(mc.player, Action.STOP_SNEAKING));
            }
         }
      }

      if (this.hover.getValue() && mc.player.ticks % 2 == 0 && mc.player.onGround && event.getY() % 1.0 == 0.0) {
         double d = Math.random() * 1.0E-4;
         event.setY(event.getY() + d);
         event.setOnGround(false);
      }

      if (this.tp.getValue() && this.positionJitterTimer.reached(this.tpDelay.getLastIntValue())) {
         this.positionJitterTimer.reset();
         double y = event.getY();
         event.setY(y + this.tpy.getLastIntValue() * DefaultRandomGenerator.instance.nextInt(0, 100) % 2 == 0.0 ? -1.0 : 1.0);
         y = event.getX();
         event.setX(y + this.tpxz.nextValue() * DefaultRandomGenerator.instance.nextInt(0, 100) % 2.0 == 0.0 ? -1.0 : 1.0);
         y = event.getZ();
         event.setZ(y + this.tpxz.nextValue() * DefaultRandomGenerator.instance.nextInt(0, 100) % 2.0 == 0.0 ? -1.0 : 1.0);
         this.tpDelay.nextValue();
         this.tpy.nextValue();
      }
   }

   @Override
   public void onPacketReceiveNetty(EventPacket event) {
      if (this.shouldCancelIncomingPacket(event.getPacket())) {
         event.cancel();
      }
   }

   @Override
   public void onPacketReceive(EventPacket event) {
      Packet packet = event.getPacket();
      if (this.grimSpec.getValue()
         && mc.player != null
         && (packet instanceof PlayerMoveS2CPacket && mc.player.abilities != null && mc.player.abilities.flying || this.grimSpecAlways.getValue())) {
         this.cancelingTransactions = true;
      }

      if (packet instanceof InventoryMenuConfirmS2CPacket && this.cancelingTransactions && this.grimSpec.getValue()) {
         event.cancel();
         this.heldTransactionPackets.add(packet);
      }
   }

   @Override
   public void onPacketSend(EventPacket event) {
      Packet packet = event.getPacket();
      if (packet instanceof PlayerInteractEntityC2SPacket
         && ((PlayerInteractEntityC2SPacket)packet).getAction() == net.minecraft.network.packet.c2s.play.PlayerInteractEntityC2SPacket.Action.ATTACK) {
         this.attackedThisTick = true;
      }

      if (this.pingSpoof.getValue()) {
         Class clazz = packet.getClass();

         for (DisablerPingSpoofPacketOption option : DisablerPingSpoofPacketOption.values()) {
            if (clazz.equals(DisablerPingSpoofPacketOption.getPacketClass(option)) && DisablerPingSpoofPacketOption.isOptionSelected(option)) {
               this.spoofedPackets.add(packet);
               this.spoofedPacketTimestamps.put(packet, System.currentTimeMillis());
               event.cancel();
               break;
            }
         }
      }

      if (packet instanceof PlayerMoveC2SPacket && this.spectate.getValue()) {
         mc.player.networkHandler.sendPacket(new PlayerSpectateC2SPacket(mc.player.getUuid()));
      }

      if (packet instanceof PlayerMoveC2SPacket && this.ride.getValue()) {
         mc.player.networkHandler.addToSendQueueUnchecked(packet);
         mc.player
            .networkHandler
            .addToSendQueueUnchecked(
               new PlayerInputC2SPacket(mc.player.sidewaysSpeed, mc.player.forwardSpeed, mc.player.input.jumping, mc.player.input.sneaking)
            );
         event.cancel();
      }

      if (this.karhuClicking.getValue()) {
         if (packet instanceof ArmSwingC2SPacket && mc.crosshairTarget != null) {
            if (mc.crosshairTarget.type == Type.MISS) {
               this.sendDuplicateDigPackets();
            } else if (mc.crosshairTarget.type == Type.ENTITY) {
               this.pendingSwingDigPackets = true;
            }
         }

         if (packet instanceof PlayerMoveC2SPacket && this.pendingSwingDigPackets) {
            this.sendDuplicateDigPackets();
            this.pendingSwingDigPackets = false;
         }
      }

      if (this.onGroundTrue.getValue() && packet instanceof PlayerMoveC2SPacket) {
         ((PlayerMoveC2SPacket)packet).setOnGround(true);
      }
   }

   private void sendDuplicateDigPackets() {
      mc.player
         .networkHandler
         .sendPacket(
            new PlayerHandActionC2SPacket(
               net.minecraft.network.packet.c2s.play.PlayerHandActionC2SPacket.Action.START_DESTROY_BLOCK, BlockPos.ORIGIN, Direction.UP
            )
         );
      mc.player
         .networkHandler
         .sendPacket(
            new PlayerHandActionC2SPacket(
               net.minecraft.network.packet.c2s.play.PlayerHandActionC2SPacket.Action.START_DESTROY_BLOCK, BlockPos.ORIGIN, Direction.UP
            )
         );
   }

   @Override
   public void onPacketSendNetty(EventPacket event) {
      Packet packet = event.getPacket();
      if (this.shouldCancelOutgoingPacket(packet)) {
         event.cancel();
      }

      if (packet instanceof PlayerMovementActionC2SPacket) {
         PlayerMovementActionC2SPacket packet2 = (PlayerMovementActionC2SPacket)packet;

         for (DisablerEntityActionOption option : DisablerEntityActionOption.values()) {
            if (packet2.getAction() == DisablerEntityActionOption.getAction(option) && DisablerEntityActionOption.isOptionSelected(option)) {
               DisablerEntityActionOption.incrementPacketCount(option);
               if ((
                     DisablerEntityActionOption.getCancelConditionSetting(option).getSelectedValue().equals("Always")
                        || DisablerEntityActionOption.getCancelConditionSetting(option).getSelectedValue().equals("OnlyOnGround") && mc.player.onGround
                        || DisablerEntityActionOption.getCancelConditionSetting(option).getSelectedValue().equals("OnlyInAir") && !mc.player.onGround
                  )
                  && this.matchesCancelModulo(
                     DisablerEntityActionOption.getIntervalSetting(option),
                     DisablerEntityActionOption.getInvertIntervalSetting(option),
                     DisablerEntityActionOption.getPacketCount(option)
                  )
                  && (
                     DisablerEntityActionOption.getAlwaysSetting(option).getValue()
                        || mc.player.ticks > DisablerEntityActionOption.getTickRangeSetting(option).getMinValue()
                           && mc.player.ticks < DisablerEntityActionOption.getTickRangeSetting(option).getMaxValue()
                  )) {
                  event.cancel();
               }
               break;
            }
         }
      }

      if (packet instanceof PlayerHandActionC2SPacket) {
         PlayerHandActionC2SPacket packet3 = (PlayerHandActionC2SPacket)packet;

         for (DisablerDiggingActionOption option2 : DisablerDiggingActionOption.values()) {
            if (packet3.getAction() == DisablerDiggingActionOption.getAction(option2) && DisablerDiggingActionOption.isOptionSelected(option2)) {
               DisablerDiggingActionOption.incrementPacketCount(option2);
               if ((
                     DisablerDiggingActionOption.getCancelConditionSetting(option2).getSelectedValue().equals("Always")
                        || DisablerDiggingActionOption.getCancelConditionSetting(option2).getSelectedValue().equals("OnlyOnGround") && mc.player.onGround
                        || DisablerDiggingActionOption.getCancelConditionSetting(option2).getSelectedValue().equals("OnlyInAir") && !mc.player.onGround
                  )
                  && this.matchesCancelModulo(
                     DisablerDiggingActionOption.getIntervalSetting(option2),
                     DisablerDiggingActionOption.getInvertIntervalSetting(option2),
                     DisablerDiggingActionOption.getPacketCount(option2)
                  )
                  && (
                     DisablerDiggingActionOption.getAlwaysSetting(option2).getValue()
                        || mc.player.ticks > DisablerDiggingActionOption.getTickRangeSetting(option2).getMinValue()
                           && mc.player.ticks < DisablerDiggingActionOption.getTickRangeSetting(option2).getMaxValue()
                  )) {
                  event.cancel();
               }
               break;
            }
         }
      }

      if (this.mmcReachSemi.getValue() && packet instanceof InventoryMenuConfirmC2SPacket) {
         this.transactionCounter++;
         if (this.transactionCounter % 2 == 0) {
            event.cancel();
         }
      }
   }

   @Override
   public void onPostUpdate() {
      if (this.minibloxMoveFix.getValue()) {
         mc.player
            .networkHandler
            .sendPacket(new PlayerInputC2SPacket(mc.player.sidewaysSpeed, mc.player.forwardSpeed, mc.player.input.jumping, mc.player.input.sneaking));
      }
   }

   @Override
   public void onPreUpdate() {
      if (this.royalPixels.getValue()) {
         PlayerAbilitiesC2SPacket packet = new PlayerAbilitiesC2SPacket();
         packet.setAllowFlying(true);
         packet.setFlying(true);
         mc.player.networkHandler.sendPacket(packet);
      }

      BooleanValue onlyWhileSpeedModule12 = this.onlyWhileSpeedModule1;
      BooleanValue onlyWhileMove12 = this.onlyWhileMove1;
      BooleanValue notWhileScaffold12 = this.notWhileScaffold1;
      BooleanValue notWhileAttack12 = this.notWhileAttack1;
      if (this.shouldSendPlacePacket(this.place1, notWhileAttack12, notWhileScaffold12, onlyWhileMove12, onlyWhileSpeedModule12)) {
         mc.player
            .networkHandler
            .addToSendQueueUnchecked(new PlayerUseC2SPacket(new BlockPos(-1, -1, -1), 255, new ItemStack(Items.WATER_BUCKET), 0.0F, 0.5F, 0.0F));
         mc.player
            .networkHandler
            .addToSendQueueUnchecked(
               new PlayerUseC2SPacket(
                  new BlockPos(mc.player.x, mc.player.y - 1.5, mc.player.z),
                  1,
                  new ItemStack(Blocks.STONE.getPickItem(mc.world, new BlockPos(-1, -1, -1))),
                  0.0F,
                  0.94F,
                  0.0F
               )
            );
      }

      BooleanValue onlyWhileSpeedModule22 = this.onlyWhileSpeedModule2;
      BooleanValue onlyWhileMove22 = this.onlyWhileMove2;
      BooleanValue notWhileScaffold22 = this.notWhileScaffold2;
      BooleanValue notWhileAttack22 = this.notWhileAttack2;
      if (this.shouldSendPlacePacket(this.place2, notWhileAttack22, notWhileScaffold22, onlyWhileMove22, onlyWhileSpeedModule22)) {
         mc.player.networkHandler.addToSendQueueUnchecked(new PlayerUseC2SPacket(mc.player.getDisplayItemInHand()));
      }

      BooleanValue onlyWhileSpeedModule32 = this.onlyWhileSpeedModule3;
      BooleanValue onlyWhileMove32 = this.onlyWhileMove3;
      BooleanValue notWhileScaffold32 = this.notWhileScaffold3;
      BooleanValue notWhileAttack32 = this.notWhileAttack3;
      if (this.shouldSendPlacePacket(this.place3, notWhileAttack32, notWhileScaffold32, onlyWhileMove32, onlyWhileSpeedModule32)) {
         mc.player
            .networkHandler
            .addToSendQueueUnchecked(new PlayerUseC2SPacket(new BlockPos(-1, -1, -1), 255, new ItemStack(Items.WATER_BUCKET), 0.0F, 0.5F, 0.0F));
      }

      if (this.resourcePack.getValue()) {
         mc.player.networkHandler.addToSendQueueUnchecked(new ResourcePackC2SPacket("", Response.ACCEPTED));
      }

      this.attackedThisTick = false;
   }

   public boolean shouldSendPlacePacket(
      BooleanValue booleanValue, BooleanValue booleanValue2, BooleanValue booleanValue3, BooleanValue booleanValue4, BooleanValue booleanValue5
   ) {
      return booleanValue.getValue()
         && mc.player != null
         && mc.world != null
         && (!booleanValue2.getValue() || !this.attackedThisTick)
         && (!Augustus.getInstance().getModuleManager().scaffold.isToggled() || !booleanValue3.getValue())
         && (MoveUtil.isMoving() || !booleanValue4.getValue())
         && (Augustus.getInstance().getModuleManager().speed.isToggled() || !booleanValue5.getValue());
   }

   public boolean shouldCancelIncomingPacket(Packet packet) {
      if (mc.player == null) {
         return false;
      }

      Class clazz = packet.getClass();

      for (DisablerIncomingPacketOption option : DisablerIncomingPacketOption.values()) {
         if (clazz.equals(DisablerIncomingPacketOption.getPacketClass(option))) {
            DisablerIncomingPacketOption.incrementPacketCount(option);
            if (DisablerIncomingPacketOption.isOptionSelected(option)
               && (
                  DisablerIncomingPacketOption.getCancelConditionSetting(option).getSelectedValue().equals("Always")
                     || DisablerIncomingPacketOption.getCancelConditionSetting(option).getSelectedValue().equals("OnlyOnGround") && mc.player.onGround
                     || DisablerIncomingPacketOption.getCancelConditionSetting(option).getSelectedValue().equals("OnlyInAir") && !mc.player.onGround
               )
               && this.matchesCancelModulo(
                  DisablerIncomingPacketOption.getIntervalSetting(option),
                  DisablerIncomingPacketOption.getInvertIntervalSetting(option),
                  DisablerIncomingPacketOption.getPacketCount(option)
               )) {
               if (DisablerIncomingPacketOption.getAlwaysSetting(option).getValue()) {
                  return true;
               }

               if (mc.player.ticks > DisablerIncomingPacketOption.getTickRangeSetting(option).getMinValue()
                  && mc.player.ticks < DisablerIncomingPacketOption.getTickRangeSetting(option).getMaxValue()) {
                  return true;
               }
            }

            return false;
         }
      }

      return false;
   }

   public boolean shouldCancelOutgoingPacket(Packet packet) {
      Class clazz = packet.getClass();

      for (DisablerOutgoingPacketOption option : DisablerOutgoingPacketOption.values()) {
         if (clazz.equals(DisablerOutgoingPacketOption.getPacketClass(option))) {
            DisablerOutgoingPacketOption.incrementPacketCount(option);
            if (DisablerOutgoingPacketOption.isOptionSelected(option)
               && (
                  DisablerOutgoingPacketOption.getCancelConditionSetting(option).getSelectedValue().equals("Always")
                     || DisablerOutgoingPacketOption.getCancelConditionSetting(option).getSelectedValue().equals("OnlyOnGround") && mc.player.onGround
                     || DisablerOutgoingPacketOption.getCancelConditionSetting(option).getSelectedValue().equals("OnlyInAir") && !mc.player.onGround
               )
               && this.matchesCancelModulo(
                  DisablerOutgoingPacketOption.getIntervalSetting(option),
                  DisablerOutgoingPacketOption.getInvertIntervalSetting(option),
                  DisablerOutgoingPacketOption.getPacketCount(option)
               )) {
               if (DisablerOutgoingPacketOption.getAlwaysSetting(option).getValue()) {
                  return true;
               }

               if (mc.player.ticks > DisablerOutgoingPacketOption.getTickRangeSetting(option).getMinValue()
                  && mc.player.ticks < DisablerOutgoingPacketOption.getTickRangeSetting(option).getMaxValue()) {
                  return true;
               }
            }

            return false;
         }
      }

      return false;
   }

   @Override
   public void onRender3D(float partialTicks) {
      if (this.pingSpoof.getValue()) {
         if (!this.spoofedPackets.isEmpty()) {
            Iterator it = this.spoofedPackets.iterator();
            long l = DefaultRandomGenerator.instance.nextLong(this.delay.getMinValue(), this.delay.getMaxValue());
            long currentTimeMs = System.currentTimeMillis();

            while (it.hasNext()) {
               Packet packet = (Packet)it.next();

               try {
                  long l3 = (Long)this.spoofedPacketTimestamps.get(packet);
                  if (l3 + l < currentTimeMs) {
                     mc.player.networkHandler.addToSendQueueUnchecked(packet);
                     this.spoofedPacketTimestamps.remove(packet);
                     it.remove();
                  }
               } catch (Exception var10) {
               }
            }
         }
      } else if (!this.spoofedPackets.isEmpty()) {
         this.spoofedPackets.forEach(obj -> mc.player.networkHandler.addToSendQueueUnchecked((Packet)obj));
         this.spoofedPackets.clear();
      }
   }

   private boolean matchesCancelModulo(DoubleValue stringValue, BooleanValue booleanValue, int n) {
      return booleanValue.getValue()
         ? stringValue.getValue() <= 0.0 || n % stringValue.getValue() != 0.0
         : stringValue.getValue() <= 0.0 || n % stringValue.getValue() == 0.0;
   }

   private static boolean isDiggingTickRangeVisible(DisablerDiggingActionOption option) {
      return !DisablerDiggingActionOption.getAlwaysSetting(option).getValue();
   }

   private static boolean isEntityActionTickRangeVisible(DisablerEntityActionOption option) {
      return !DisablerEntityActionOption.getAlwaysSetting(option).getValue();
   }

   private static boolean isOutgoingTickRangeVisible(DisablerOutgoingPacketOption option) {
      return !DisablerOutgoingPacketOption.getAlwaysSetting(option).getValue();
   }

   private static boolean isIncomingTickRangeVisible(DisablerIncomingPacketOption option) {
      return !DisablerIncomingPacketOption.getAlwaysSetting(option).getValue();
   }
}
