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
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.screen.game.inventory.ChestScreen;
import net.minecraft.client.gui.screen.menu.GameMenuScreen;
import net.minecraft.client.sound.SoundCategory;
import net.minecraft.inventory.slot.InventorySlot;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.network.packet.Packet;
import net.minecraft.network.packet.s2c.play.ChatMessageS2CPacket;
import net.minecraft.network.packet.s2c.play.DisconnectS2CPacket;
import net.minecraft.network.packet.s2c.play.PlayerMoveS2CPacket;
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
      BooleanValue setSlotAfterRespawn2 = this.setSlotAfterRespawn;
      BooleanValue booleanValue = setSlotAfterRespawn2;
      this.delayToSetSlowAfterRespawn = (RandomizedRangeSettings)((RandomizedRangeSettings)randomizedRangeSettings.withVisibility(() -> booleanValue.getValue()))
         .markAllVisualOnly();
      DoubleValue slotToSetAfterRespawnSetting = new DoubleValue(this, "SlotToSetAfterRespawn", 0.0, 0.0, 8.0, 0);
      setSlotAfterRespawn2 = this.setSlotAfterRespawn;
      BooleanValue booleanValue2 = setSlotAfterRespawn2;
      this.slotToSetAfterRespawn = (DoubleValue)slotToSetAfterRespawnSetting.visibleWhen(() -> booleanValue2.getValue()).markVisualOnly();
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
      this.savedMasterVolume = mc.options.getSoundCategoryVolume(SoundCategory.MASTER);
      if (this.cancelSound.getValue()) {
         mc.options.setSoundCategoryVolume(SoundCategory.MASTER, 0.0F);
      }

      this.autoGambleCompleted = false;
   }

   @Override
   public void onDisable() {
      mc.options.setSoundCategoryVolume(SoundCategory.MASTER, this.savedMasterVolume);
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
      if (mc.screen instanceof ClickGuiScreen && Mouse.isGrabbed()) {
         Mouse.setGrabbed(false);
      }

      if (mc.screen instanceof GameMenuScreen && this.removeEscape.getValue()) {
         mc.screen = (Screen)null;
         mc.player.setSpoofedScreen(null);
         mc.focused = true;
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
      Packet packet = event.getPacket();
      if (packet instanceof PlayerMoveS2CPacket) {
         PlayerMoveS2CPacket packet2 = (PlayerMoveS2CPacket)packet;
         if (mc.player.distanceTo(packet2.getX(), packet2.getY(), packet2.getZ()) > 30.0) {
            this.delayToSetSlowAfterRespawn.nextValue();
            this.ticksSinceRespawn = 0;
         }
      }
   }

   @Override
   public void onPacketReceiveNetty(EventPacket event) {
      Packet packet = event.getPacket();
      if (packet instanceof DisconnectS2CPacket) {
         mc.mouseHelper.unlock();
      }

      if (packet instanceof ChatMessageS2CPacket) {
         String unformattedText = ((ChatMessageS2CPacket)packet).getMessage().getString();
         if (this.mode.getSelectedValue().equals("HypixelNormal")) {
            if (unformattedText.contains("You won! Want to play again? Click here!")) {
               mc.player.sendChat("/play solo_normal");
            }

            if (unformattedText.contains("You died!")) {
               mc.player.sendChat("/play solo_normal");
            }
         }

         if (this.mode.getSelectedValue().equals("HypixelInsane")) {
            if (unformattedText.contains("You won! Want to play again? Click here!")) {
               mc.player.sendChat("/play solo_insane");
            }

            if (unformattedText.contains("You died!")) {
               mc.player.sendChat("/play solo_insane");
            }
         }

         if (this.mode.getSelectedValue().equals("UniversocraftSkywars") && unformattedText.contains("Jugar de nuevo - Salir")) {
            mc.player.sendChat("/skywars random");
         }
      }
   }

   @Override
   public void onClick(EventClick event) {
      if (mc.isNotInGui()) {
         ItemStack stack = mc.player.playerMenu.getSlot(mc.player.inventory.selectedSlot + 36).getItem();
         if (stack != null) {
            if (stack.getHoverName().contains("Unranked") && this.mode.getSelectedValue().equals("MinemenUnranked")) {
               event.addRightClicks(1);
            }

            if (!stack.getHoverName().contains("Unranked") && stack.getHoverName().contains("Ranked") && this.mode.getSelectedValue().equals("MinemenRanked")) {
               event.addRightClicks(1);
            }

            if (stack.getHoverName().contains("Play Again") && this.mode.getSelectedValue().equals("MinemenUnranked")) {
               event.addRightClicks(1);
            }

            if (stack.getHoverName().contains("Play Again") && this.pikaPlayAgainTimer.reached(6000L) && this.mode.getSelectedValue().equals("PikaSkywars")) {
               event.addRightClicks(1);
               this.pikaPlayAgainTimer.reset();
            }

            if (this.mode.getSelectedValue().equals("GommeKit1v1Ranked")
               && (this.matchesGommeKitItemName(stack.getHoverName()) || stack.getItem().equals(Items.BLAZE_ROD))
               && this.itemUseTimer.reached(DefaultRandomGenerator.instance.nextInt(150, 250))) {
               event.addRightClicks(1);
               this.itemUseTimer.reset();
            }

            if (this.mode.getSelectedValue().equals("GommeKit1v1Unranked")
               && (this.matchesGommeKitItemName(stack.getHoverName()) || stack.getItem().equals(Items.BLAZE_ROD))
               && this.itemUseTimer.reached(DefaultRandomGenerator.instance.nextInt(150, 250))) {
               event.addLeftClicks(1);
               this.itemUseTimer.reset();
            }

            if (this.mode.getSelectedValue().equalsIgnoreCase("kitpvp")
               && this.itemUseTimer.reached(DefaultRandomGenerator.instance.nextInt(1000, 2000))
               && Item.byId((int)this.hotbarItemID.getValue()) == stack.getItem()) {
               event.addRightClicks(1);
               this.itemUseTimer.reset();
            }

            if (this.mode.getSelectedValue().equals("AutoGamblePVPDojo")
               && !this.autoGambleCompleted
               && SilentSlotManager.isOwnedBy(this)
               && this.itemUseTimer.reached(DefaultRandomGenerator.instance.nextInt(1000, 2000))
               && stack.getHoverName().contains("Collection")) {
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
            SilentSlotManager.realHotbarSlot = mc.player.inventory.selectedSlot = (int)this.slotToSetAfterRespawn.getValue(true);
         }

         this.ticksSinceRespawn++;
      }
   }

   @Override
   public void onPostSilentSlot() {
      if (mc.isNotInGui()) {
         for (int i = 36; i < mc.player.playerMenu.slots.size(); i++) {
            ItemStack stack = mc.player.playerMenu.getSlot(i).getItem();
            if (stack != null) {
               Item item = stack.getItem();
               String displayName2 = stack.getHoverName();
               switch (this.mode.getSelectedValue()) {
                  case "MinemenUnranked":
                     if (displayName2.contains("Unranked")) {
                        SilentSlotManager.requestSlot(this, 20, i - 36, this.silentSlotSwitching.getValue());
                     } else if (displayName2.contains("Play Again")) {
                        SilentSlotManager.requestSlot(this, 20, i - 36, this.silentSlotSwitching.getValue());
                     }
                     break;
                  case "MinemenRanked":
                     if (!displayName2.contains("Unranked") && stack.getHoverName().contains("Ranked")) {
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

                     if (item.equals(Items.BLAZE_ROD)) {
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
      } else if (mc.screen instanceof ChestScreen) {
         long l = 350 + this.randomChestClickDelay;
         if (this.chestClickTimer.reached(l)) {
            ChestScreen currentScreen = (ChestScreen)mc.screen;
            ItemStack stack = currentScreen.menu.getSlot(8).getItem();
            boolean flag = false;

            for (int i = 0; i < currentScreen.menu.slots.size(); i++) {
               ItemStack stack2 = currentScreen.menu.getSlot(i).getItem();
               if (i == this.chestslot.getValue() && stack2 != null && this.mode.getSelectedValue().equals("Kitpvp")) {
                  this.clickChestSlot(i);
                  break;
               }

               if (stack2 != null) {
                  boolean flag2 = false;
                  switch (this.mode.getSelectedValue()) {
                     case "MinemenUnranked":
                        if (stack2.getHoverName().contains(this.gamemodeMMC.getSelectedValue())) {
                           System.out.println(stack2 + " " + this.gamemodeMMC.getSelectedValue());
                           this.clickChestSlot(i);
                           flag2 = true;
                        }
                        break;
                     case "MinemenRanked":
                        if (stack2.getHoverName().contains(this.gamemodeMMC.getSelectedValue())) {
                           this.clickChestSlot(i);
                           flag2 = true;
                        }
                        break;
                     case "GamsterKitpvp":
                        if (stack2.getItem() == Items.DIAMOND_SWORD) {
                           this.clickChestSlot(i);
                           flag2 = true;
                        }
                        break;
                     case "PvpDojo":
                        if (stack2.getItem() == Items.STONE_SWORD || stack2.getItem() == Items.NETHER_STAR) {
                           this.clickChestSlot(i);
                           flag2 = true;
                        }
                        break;
                     case "AutoGamblePVPDojo":
                        if (stack2.getHoverName().contains("Collection") && i < 36) {
                           flag = true;
                           this.clickChestSlot(i);
                        }
                  }

                  if (flag2) {
                     break;
                  }
               }
            }

            if (this.mode.getSelectedValue().equals("AutoGamblePVPDojo") && !flag && stack != null && stack.getItem().equals(Items.SIGN)) {
               this.autoGambleCompleted = true;
            }
         }
      }
   }

   private void handleGamsterPlayAgainItem(ItemStack stack, Item item) {
      if (Items.PAPER.equals(item) && stack.getHoverName().contains("Play") && stack.getHoverName().contains("Again")) {
         String str = (String)this.gamsterPlayCommands.get(this.gamemodeGamster.getSelectedValue());
         if (str == null) {
            return;
         }

         mc.player.sendChat(str);
      }
   }

   private void clickChestSlot(int n) {
      ChestScreen currentScreen = (ChestScreen)mc.screen;
      InventorySlot slot = currentScreen.menu.getSlot(n);

      try {
         currentScreen.mouseClicked(slot.x + 2 + currentScreen.x, slot.y + 2 + currentScreen.y, 0);
      } catch (IOException e) {
         e.printStackTrace();
      }

      this.chestClickTimer.reset();
   }

   private boolean matchesGommeKitItemName(String str) {
      switch (this.gamemodeKit1v1.getSelectedValue()) {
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
