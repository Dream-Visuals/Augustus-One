package net.augustus.modules.misc;

import java.awt.Color;
import java.io.IOException;
import java.util.HashMap;
import net.augustus.clickgui.ClickGuiScreen;
import net.augustus.events.EventClick;
import net.augustus.events.EventLoadWorld;
import net.augustus.events.EventPacket;
import net.augustus.events.listeners.ClickListener;
import net.augustus.events.listeners.LoadWorldListener;
import net.augustus.events.listeners.PacketListener;
import net.augustus.events.listeners.RenderListener;
import net.augustus.events.listeners.SilentSlotListener;
import net.augustus.events.listeners.TickListener;
import net.augustus.modules.Categorys;
import net.augustus.modules.Module;
import net.augustus.settings.BooleanValue;
import net.augustus.settings.DoubleValue;
import net.augustus.settings.RandomizedRangeSettings;
import net.augustus.settings.StringValue;
import net.augustus.utils.TimeHelper;
import net.augustus.utils.math.DefaultRandomGenerator;
import net.augustus.utils.player.SilentSlotManager;
import net.minecraft.unmapped.C_03562565;
import net.minecraft.unmapped.C_12356698;
import net.minecraft.unmapped.C_24866764;
import net.minecraft.unmapped.C_28706180;
import net.minecraft.unmapped.C_47185453;
import net.minecraft.unmapped.C_55401126;
import net.minecraft.unmapped.C_67358769;
import net.minecraft.unmapped.C_80147496;
import net.minecraft.unmapped.C_85740840;
import net.minecraft.unmapped.C_88708284;
import net.minecraft.unmapped.C_97448347;
import net.minecraft.unmapped.C_98888256;
import org.lwjgl.input.Mouse;

public class AutoPlay extends Module implements LoadWorldListener, ClickListener, TickListener, RenderListener, PacketListener, SilentSlotListener {
   private final StringValue mode = (StringValue)new StringValue(
         this,
         "Mode",
         "MinemenRanked",
         new String[]{
            "MinemenUnranked",
            "MinemenRanked",
            "PikaSkywars",
            "HypixelNormal",
            "HypixelInsane",
            "GommeKit1v1Ranked",
            "GommeKit1v1Unranked",
            "Kitpvp",
            "PvpDojo",
            "UniversocraftSkywars",
            "AutoGamblePVPDojo",
            "Gamster"
         }
      )
      .markVisualOnly();
   private final StringValue gamemodeMMC = (StringValue)((StringValue)((StringValue)new StringValue(
               this, "GamemodeMMC", "Sumo", new String[]{"Sumo", "Boxing", "Parkour"}
            )
            .withDisplayName("Gamemode"))
         .withVisibility(() -> this.isMinemenModeSelected()))
      .markVisualOnly();
   private final StringValue gamemodeKit1v1 = (StringValue)((StringValue)((StringValue)new StringValue(
               this, "GamemodeKit1v1", "OnlySword", new String[]{"UHC", "OnlySword", "Soup", "SG", "SW", "QSG"}
            )
            .withDisplayName("Gamemode"))
         .withVisibility(() -> this.isGommeKit1v1Selected()))
      .markVisualOnly();
   private final StringValue gamemodeGamster;
   public final BooleanValue removeEscape;
   public final BooleanValue cancelSound;
   private final BooleanValue silentSlotSwitching;
   private final DoubleValue hotbarItemID;
   private final DoubleValue chestslot;
   private final BooleanValue setSlotAfterRespawn;
   private final RandomizedRangeSettings delayToSetSlowAfterRespawn;
   private final DoubleValue slotToSetAfterRespawn;
   private final TimeHelper chestClickTimer;
   private final TimeHelper pikaPlayAgainTimer;
   private final TimeHelper itemUseTimer;
   private int ticksSinceRespawn;
   private float savedMasterVolume;
   public float[] savedRotations;
   private int randomChestClickDelay;
   private boolean autoGambleCompleted;
   private final HashMap gamsterPlayCommands;

   public AutoPlay() {
      super("AutoPlay", "AutoSpielen", Color.green, Categorys.MISC);
      StringValue setting = new StringValue(
         this,
         "GamemodeGamster",
         "SkyWarsSolo",
         new String[]{"SkyWarsSolo", "SkyWarsTeams", "SkyWarsLucky", "BedWarsSolo", "BedWarsDuos", "BedWarsTrios", "BedWarsTeams"}
      );
      this.gamemodeGamster = (StringValue)((StringValue)setting.withVisibility(() -> this.isGamsterModeSelected())).markVisualOnly();
      this.removeEscape = (BooleanValue)new BooleanValue(this, "RemoveEscape", false).markVisualOnly();
      this.cancelSound = (BooleanValue)new BooleanValue(this, "CancelSound", false).markVisualOnly();
      this.silentSlotSwitching = new BooleanValue(this, "SilentSlotSwitching", true);
      this.hotbarItemID = (DoubleValue)new DoubleValue(this, "HotbarItemID", 54.0, 0.0, 2267.0, 0).markVisualOnly();
      this.chestslot = (DoubleValue)new DoubleValue(this, "Chestslot", 0.0, 0.0, 54.0, 0).visibleWhen(() -> this.isChestSlotVisible()).markVisualOnly();
      this.setSlotAfterRespawn = (BooleanValue)new BooleanValue(this, "SetSlotAfterRespawn", false).markVisualOnly();
      RandomizedRangeSettings randomizedRangeSettings = new RandomizedRangeSettings(this, "DelayToSetSlowAfterRespawn", 5.0, 10.0, 0.0, 20.0, 0)
         .withoutNotInARow();
      final BooleanValue setSlotAfterRespawn2 = this.setSlotAfterRespawn;
      this.delayToSetSlowAfterRespawn = (RandomizedRangeSettings)((RandomizedRangeSettings)randomizedRangeSettings.withVisibility(
            () -> setSlotAfterRespawn2.getValue()
         ))
         .markAllVisualOnly();
      DoubleValue slotToSetAfterRespawnSetting = new DoubleValue(this, "SlotToSetAfterRespawn", 0.0, 0.0, 8.0, 0);
      final BooleanValue setSlotAfterRespawn3 = this.setSlotAfterRespawn;
      this.slotToSetAfterRespawn = (DoubleValue)slotToSetAfterRespawnSetting.visibleWhen(() -> setSlotAfterRespawn3.getValue()).markVisualOnly();
      this.chestClickTimer = new TimeHelper();
      this.pikaPlayAgainTimer = new TimeHelper();
      this.itemUseTimer = new TimeHelper();
      this.ticksSinceRespawn = 0;
      this.savedRotations = new float[2];
      this.randomChestClickDelay = 0;
      this.autoGambleCompleted = false;
      this.gamsterPlayCommands = new HashMap();
      this.gamsterPlayCommands.put("SkyWarsSolo", "/play sw-solo");
      this.gamsterPlayCommands.put("SkyWarsTeams", "/play sw-teams");
      this.gamsterPlayCommands.put("SkyWarsLucky", "/play sw-lucky");
      this.gamsterPlayCommands.put("BedWarsSolo", "/play bw-solo");
      this.gamsterPlayCommands.put("BedWarsDuos", "/play bw-duo");
      this.gamsterPlayCommands.put("BedWarsTrios", "/play bw-trio");
      this.gamsterPlayCommands.put("BedWarsTeams", "/play bw-teams");
   }

   @Override
   public void onEnable() {
      this.savedMasterVolume = mc.f_58088711.m_19614245(C_28706180.f_07609830);
      if (this.cancelSound.getValue()) {
         mc.f_58088711.m_81604679(C_28706180.f_07609830, 0.0F);
      }

      this.autoGambleCompleted = false;
   }

   @Override
   public void onDisable() {
      mc.f_58088711.m_81604679(C_28706180.f_07609830, this.savedMasterVolume);
   }

   @Override
   public void updateEventSubscriptions() {
      this.toggleEventSubscription(7);
      this.toggleEventSubscription(40);
      this.toggleEventSubscription(32);
      this.toggleEventSubscription(26);
      this.toggleEventSubscription(34);
      this.toggleEventSubscription(17);
   }

   @Override
   public void onRender3D(float partialTicks) {
      if (mc.f_70816363 instanceof ClickGuiScreen && Mouse.isGrabbed()) {
         Mouse.setGrabbed(false);
      }

      if (mc.f_70816363 instanceof C_55401126 && this.removeEscape.getValue()) {
         mc.f_70816363 = (C_85740840)null;
         mc.f_28396371.setSpoofedScreen(null);
         mc.f_92501186 = true;
      }
   }

   @Override
   public void onLoadWorld(EventLoadWorld event) {
      this.autoGambleCompleted = false;
      this.delayToSetSlowAfterRespawn.nextValue();
      this.ticksSinceRespawn = 0;
   }

   @Override
   public void onPacketReceive(EventPacket event) {
      C_03562565 packet = event.getPacket();
      if (packet instanceof C_24866764) {
         C_24866764 packet2 = (C_24866764)packet;
         if (mc.f_28396371.m_65039111(packet2.m_08637855(), packet2.m_74552989(), packet2.m_29318203()) > 30.0) {
            this.delayToSetSlowAfterRespawn.nextValue();
            this.ticksSinceRespawn = 0;
         }
      }
   }

   @Override
   public void onPacketReceiveNetty(EventPacket event) {
      C_03562565 packet = event.getPacket();
      if (packet instanceof C_67358769) {
         mc.mouseHelper.m_53328103();
      }

      if (packet instanceof C_47185453) {
         String unformattedText = ((C_47185453)packet).m_02570234().m_30058393();
         if (this.mode.getSelectedValue().equals("HypixelNormal")) {
            if (unformattedText.contains("You won! Want to play again? Click here!")) {
               mc.f_28396371.m_83442988("/play solo_normal");
            }

            if (unformattedText.contains("You died!")) {
               mc.f_28396371.m_83442988("/play solo_normal");
            }
         }

         if (this.mode.getSelectedValue().equals("HypixelInsane")) {
            if (unformattedText.contains("You won! Want to play again? Click here!")) {
               mc.f_28396371.m_83442988("/play solo_insane");
            }

            if (unformattedText.contains("You died!")) {
               mc.f_28396371.m_83442988("/play solo_insane");
            }
         }

         if (this.mode.getSelectedValue().equals("UniversocraftSkywars") && unformattedText.contains("Jugar de nuevo - Salir")) {
            mc.f_28396371.m_83442988("/skywars random");
         }
      }
   }

   @Override
   public void onClick(EventClick event) {
      if (mc.isNotInGui()) {
         C_88708284 stack = mc.f_28396371.f_67740326.m_89372629(mc.f_28396371.f_29439708.f_13682807 + 36).m_96527510();
         if (stack != null) {
            if (stack.m_33380262().contains("Unranked") && this.mode.getSelectedValue().equals("MinemenUnranked")) {
               event.addRightClicks(1);
            }

            if (!stack.m_33380262().contains("Unranked") && stack.m_33380262().contains("Ranked") && this.mode.getSelectedValue().equals("MinemenRanked")) {
               event.addRightClicks(1);
            }

            if (stack.m_33380262().contains("Play Again") && this.mode.getSelectedValue().equals("MinemenUnranked")) {
               event.addRightClicks(1);
            }

            if (stack.m_33380262().contains("Play Again") && this.pikaPlayAgainTimer.reached(6000L) && this.mode.getSelectedValue().equals("PikaSkywars")) {
               event.addRightClicks(1);
               this.pikaPlayAgainTimer.reset();
            }

            if (this.mode.getSelectedValue().equals("GommeKit1v1Ranked")
               && (this.matchesGommeKitItemName(stack.m_33380262()) || stack.m_23235460().equals(C_97448347.f_57116402))
               && this.itemUseTimer.reached((long)DefaultRandomGenerator.instance.nextInt(150, 250))) {
               event.addRightClicks(1);
               this.itemUseTimer.reset();
            }

            if (this.mode.getSelectedValue().equals("GommeKit1v1Unranked")
               && (this.matchesGommeKitItemName(stack.m_33380262()) || stack.m_23235460().equals(C_97448347.f_57116402))
               && this.itemUseTimer.reached((long)DefaultRandomGenerator.instance.nextInt(150, 250))) {
               event.addLeftClicks(1);
               this.itemUseTimer.reset();
            }

            if (this.mode.getSelectedValue().equalsIgnoreCase("kitpvp")
               && this.itemUseTimer.reached((long)DefaultRandomGenerator.instance.nextInt(1000, 2000))
               && C_98888256.m_06629599((int)this.hotbarItemID.getValue()) == stack.m_23235460()) {
               event.addRightClicks(1);
               this.itemUseTimer.reset();
            }

            if (this.mode.getSelectedValue().equals("AutoGamblePVPDojo")
               && !this.autoGambleCompleted
               && SilentSlotManager.isOwnedBy(this)
               && this.itemUseTimer.reached((long)DefaultRandomGenerator.instance.nextInt(1000, 2000))
               && stack.m_33380262().contains("Collection")) {
               event.addRightClicks(1);
               this.itemUseTimer.reset();
            }
         }
      }
   }

   @Override
   public void onPreSilentSlot() {
      if (mc.isNotInGui() && this.setSlotAfterRespawn.getValue()) {
         if (this.ticksSinceRespawn == Math.max(0, this.delayToSetSlowAfterRespawn.getLastIntValue())) {
            SilentSlotManager.realHotbarSlot = mc.f_28396371.f_29439708.f_13682807 = (int)this.slotToSetAfterRespawn.getValue(true);
         }

         this.ticksSinceRespawn++;
      }
   }

   @Override
   public void onPostSilentSlot() {
      if (mc.isNotInGui()) {
         for (int i = 36; i < mc.f_28396371.f_67740326.f_84566804.size(); i++) {
            C_88708284 stack = mc.f_28396371.f_67740326.m_89372629(i).m_96527510();
            if (stack != null) {
               C_98888256 item = stack.m_23235460();
               String displayName2 = stack.m_33380262();
               String str = this.mode.getSelectedValue();
               switch (str) {
                  case "MinemenUnranked":
                     if (displayName2.contains("Unranked")) {
                        SilentSlotManager.requestSlot(this, 20, i - 36, this.silentSlotSwitching.getValue());
                     } else if (displayName2.contains("Play Again")) {
                        SilentSlotManager.requestSlot(this, 20, i - 36, this.silentSlotSwitching.getValue());
                     }
                     break;
                  case "MinemenRanked":
                     if (!displayName2.contains("Unranked") && stack.m_33380262().contains("Ranked")) {
                        SilentSlotManager.requestSlot(this, 20, i - 36, this.silentSlotSwitching.getValue());
                     }
                     break;
                  case "PikaSkywars":
                     if (displayName2.contains("Play Again")) {
                        SilentSlotManager.requestSlot(this, 20, i - 36, this.silentSlotSwitching.getValue());
                     }
                     break;
                  case "GommeKit1v1Ranked":
                  case "GommeKit1v1Unranked":
                     if (this.matchesGommeKitItemName(displayName2)) {
                        SilentSlotManager.requestSlot(this, 20, i - 36, this.silentSlotSwitching.getValue());
                     }

                     if (item.equals(C_97448347.f_57116402)) {
                        SilentSlotManager.requestSlot(this, 20, i - 36, this.silentSlotSwitching.getValue());
                     }
                     break;
                  case "AutoGamblePVPDojo":
                     if (displayName2.contains("Collection") && !this.autoGambleCompleted) {
                        SilentSlotManager.requestSlot(this, 20, i - 36, this.silentSlotSwitching.getValue());
                     }
                     break;
                  case "Gamster":
                     this.handleGamsterPlayAgainItem(stack, item);
               }
            }
         }
      }
   }

   @Override
   public void onEarlyTick() {
      if (mc.isNotInGui()) {
         this.chestClickTimer.reset();
         this.randomChestClickDelay = DefaultRandomGenerator.instance.nextInt(0, 150);
      } else if (mc.f_70816363 instanceof C_80147496) {
         long l = 350 + this.randomChestClickDelay;
         if (this.chestClickTimer.reached(l)) {
            C_80147496 currentScreen = (C_80147496)mc.f_70816363;
            C_88708284 stack = currentScreen.f_76651046.m_89372629(8).m_96527510();
            boolean flag = false;

            for (int i = 0; i < currentScreen.f_76651046.f_84566804.size(); i++) {
               C_88708284 stack2 = currentScreen.f_76651046.m_89372629(i).m_96527510();
               if (i == this.chestslot.getValue() && stack2 != null && this.mode.getSelectedValue().equals("Kitpvp")) {
                  this.clickChestSlot(i);
                  break;
               }

               if (stack2 != null) {
                  boolean flag2 = false;
                  String str = this.mode.getSelectedValue();
                  switch (str) {
                     case "MinemenUnranked":
                        if (stack2.m_33380262().contains(this.gamemodeMMC.getSelectedValue())) {
                           System.out.println(stack2 + " " + this.gamemodeMMC.getSelectedValue());
                           this.clickChestSlot(i);
                           flag2 = true;
                        }
                        break;
                     case "MinemenRanked":
                        if (stack2.m_33380262().contains(this.gamemodeMMC.getSelectedValue())) {
                           this.clickChestSlot(i);
                           flag2 = true;
                        }
                        break;
                     case "GamsterKitpvp":
                        if (stack2.m_23235460() == C_97448347.f_77207181) {
                           this.clickChestSlot(i);
                           flag2 = true;
                        }
                        break;
                     case "PvpDojo":
                        if (stack2.m_23235460() == C_97448347.f_83523079 || stack2.m_23235460() == C_97448347.f_05713967) {
                           this.clickChestSlot(i);
                           flag2 = true;
                        }
                        break;
                     case "AutoGamblePVPDojo":
                        if (stack2.m_33380262().contains("Collection") && i < 36) {
                           flag = true;
                           this.clickChestSlot(i);
                        }
                  }

                  if (flag2) {
                     break;
                  }
               }
            }

            if (this.mode.getSelectedValue().equals("AutoGamblePVPDojo") && !flag && stack != null && stack.m_23235460().equals(C_97448347.f_27304352)) {
               this.autoGambleCompleted = true;
            }
         }
      }
   }

   private void handleGamsterPlayAgainItem(C_88708284 stack, C_98888256 item) {
      if (C_97448347.f_15352400.equals(item) && stack.m_33380262().contains("Play") && stack.m_33380262().contains("Again")) {
         String str = (String)this.gamsterPlayCommands.get(this.gamemodeGamster.getSelectedValue());
         if (str == null) {
            return;
         }

         mc.f_28396371.m_83442988(str);
      }
   }

   private void clickChestSlot(int n) {
      C_80147496 currentScreen = (C_80147496)mc.f_70816363;
      C_12356698 slot = currentScreen.f_76651046.m_89372629(n);

      try {
         currentScreen.m_23755539(slot.f_95205544 + 2 + currentScreen.f_86721753, slot.f_40293340 + 2 + currentScreen.f_86953664, 0);
      } catch (Exception e) {
         e.printStackTrace();
      }

      this.chestClickTimer.reset();
   }

   private boolean matchesGommeKitItemName(String str) {
      String str2 = this.gamemodeKit1v1.getSelectedValue();
      switch (str2) {
         case "UHC":
            return str.equals("§7Kit: §f§eUHC");
         case "OnlySword":
            return str.equals("§7Kit: §f§bOnly Sword");
         case "Soup":
            return str.equals("§7Kit: §f§cSOUP");
         case "SG":
            return str.equals("§7Kit: §f§aSG");
         case "SW":
            return str.equals("§7Kit: §f§4SW");
         case "QSG":
            return str.equals("§6Season-Kit: §f§5QSG");
         default:
            return false;
      }
   }

   public boolean shouldSuppressEscapeMenu() {
      return this.isToggled() && this.removeEscape.getValue();
   }

   private boolean isChestSlotVisible() {
      return this.mode.getSelectedValue().equalsIgnoreCase("Kitpvp");
   }

   private boolean isGamsterModeSelected() {
      return this.mode.getSelectedValue().equals("Gamster");
   }

   private boolean isGommeKit1v1Selected() {
      return this.mode.getSelectedValue().equals("GommeKit1v1Ranked") || this.mode.getSelectedValue().equals("GommeKit1v1Unranked");
   }

   private boolean isMinemenModeSelected() {
      return this.mode.getSelectedValue().equals("MinemenUnranked") || this.mode.getSelectedValue().equals("MinemenRanked");
   }
}
