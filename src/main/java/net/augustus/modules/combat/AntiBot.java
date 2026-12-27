package net.augustus.modules.combat;

import java.awt.Color;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;
import net.augustus.events.EventPacket;
import net.augustus.events.listeners.PacketListener;
import net.augustus.events.listeners.TickListener;
import net.augustus.modules.Categorys;
import net.augustus.modules.Module;
import net.augustus.settings.BooleanValue;
import net.augustus.settings.DoubleValue;
import net.augustus.settings.MultiOptionSetting;
import net.augustus.settings.SettingVisibilityCondition;
import net.augustus.settings.options.AntiBotCheckOption;
import net.augustus.utils.TextFormatUtil;
import net.minecraft.client.network.PlayerInfo;
import net.minecraft.entity.Entity;
import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.network.packet.Packet;
import net.minecraft.network.packet.s2c.play.PlayerRespawnS2CPacket;
import net.minecraft.network.packet.s2c.play.SoundEventS2CPacket;
import net.minecraft.scoreboard.team.Team;

public class AntiBot extends Module implements PacketListener, TickListener {
   private final HashSet bots = new HashSet();
   private final HashSet temporaryBots = new HashSet();
   private final List groundedPlayers = new ArrayList();
   private final List swungPlayers = new ArrayList();
   private final List soundPlayers = new CopyOnWriteArrayList();
   private final List heldItemPlayers = new ArrayList();
   private final List armoredPlayers = new ArrayList();
   private final MultiOptionSetting mode = new MultiOptionSetting(this, "Mode", AntiBotCheckOption.values());
   private final DoubleValue ticksExisted = new DoubleValue(this, "TicksExisted", 20.0, 1.0, 100.0, 0)
      .visibleWhen(AntiBotCheckOption.TICKS_EXISTED::isSelected);
   private final BooleanValue distanceCheck;
   private final DoubleValue checkDistance;
   private final BooleanValue blockHits;
   private final BooleanValue debug;

   public AntiBot() {
      super("AntiBot", "GegenFakespieler", Color.BLUE, Categorys.COMBAT);
      BooleanValue booleanValue = new BooleanValue(this, "DistanceCheck", true);
      SettingVisibilityCondition condition2 = () -> AntiBotCheckOption.isOptionSelected(AntiBotCheckOption.NEVER_ON_GROUND)
         || AntiBotCheckOption.SWING.isSelected()
         || AntiBotCheckOption.ITEM.isSelected()
         || AntiBotCheckOption.ARMOR.isSelected()
         || AntiBotCheckOption.SOUND.isSelected();
      this.distanceCheck = (BooleanValue)booleanValue.withVisibility(condition2);
      DoubleValue checkDistanceSetting = new DoubleValue(this, "CheckDistance", 10.0, 6.0, 40.0, 0);
      SettingVisibilityCondition condition3 = () -> this.distanceCheck.getValue() && this.distanceCheck.isVisible();
      this.checkDistance = checkDistanceSetting.visibleWhen(condition3);
      this.blockHits = new BooleanValue(this, "BlockHits", true);
      this.debug = new BooleanValue(this, "Debug", false);
   }

   @Override
   public void onEnable() {
      this.clearTrackedPlayers();
   }

   @Override
   public void onDisable() {
      this.clearTrackedPlayers();
   }

   @Override
   public void updateEventSubscriptions() {
      this.toggleEventSubscription(26);
      this.toggleEventSubscription(40);
   }

   @Override
   public void onTick() {
      int size = this.bots.size();

      for (Entity entity : (Iterable<Entity>)(Iterable)mc.world.entities) {
         if (entity instanceof PlayerEntity && entity != mc.player && mc.player.ticks > 5) {
            if (this.checkPlayerIsBot((PlayerEntity)entity)) {
               this.bots.add(entity);
            } else if (this.temporaryBots.contains(entity)) {
               this.bots.remove(entity);
               this.temporaryBots.remove(entity);
            }
         }
      }

      if (this.bots.size() > size && this.debug.getValue()) {
         this.sendChatMessage("Removed bot :)");
      }

      this.bots.removeIf(obj -> !mc.world.entities.contains(obj));
      this.temporaryBots.removeIf(obj2 -> !mc.world.entities.contains(obj2));
   }

   public boolean isBot(Entity entity) {
      return this.isToggled() && this.bots.contains(entity);
   }

   private boolean checkPlayerIsBot(PlayerEntity player) {
      PlayerInfo playerInfo = mc.getNetworkHandler().getOnlinePlayer(player.getUuid());
      if (AntiBotCheckOption.ADVANCED.isSelected()) {
         if (mc.player.ticks > 110) {
            if (player.getCustomName() == "") {
               return true;
            }
         } else {
            this.markTemporaryBot(player);
         }
      }

      if (AntiBotCheckOption.ILLEGAL_PITCH.isSelected() && Math.abs(player.pitch) > 90.0F) {
         return true;
      }

      if (AntiBotCheckOption.NULL_TEAM.isSelected() && player.getScoreboardTeam() == null) {
         return true;
      }

      if (AntiBotCheckOption.NEGATIVE_HEALTH.isSelected() && player.getCurrentHealth() < 0.0F) {
         return true;
      }

      if (!AntiBotCheckOption.INVALID_ENTITY_ID.isSelected() || player.getNetworkId() >= 0 && player.getNetworkId() <= 999999999) {
         if (AntiBotCheckOption.INTAVE.isSelected() && playerInfo != null) {
            Team playerTeam = playerInfo.getTeam();
            if (playerTeam != null && playerTeam.getDisplayName().equals("")) {
               return true;
            }
         }

         if (AntiBotCheckOption.HYPIXEL.isSelected() && playerInfo != null && playerInfo.getPing() != 1) {
            return true;
         }

         if (AntiBotCheckOption.ZERO_PING.isSelected() && player.ticks > 5 && playerInfo != null && playerInfo.getPing() == 0) {
            return true;
         }

         if (AntiBotCheckOption.TAB_LIST.isSelected() && playerInfo == null && player.ticks > 20) {
            this.markTemporaryBot(player);
            return true;
         }

         if (AntiBotCheckOption.INVALID_NAME.isSelected()) {
            return !TextFormatUtil.isValidMinecraftUsername(player.getName());
         }

         if (AntiBotCheckOption.SWING.isSelected()) {
            if (player.armSwinging && !this.swungPlayers.contains(player)) {
               this.swungPlayers.add(player);
            }

            if (!this.swungPlayers.contains(player) && this.isWithinCheckDistance(player)) {
               this.markTemporaryBot(player);
               return true;
            }
         }

         if (AntiBotCheckOption.NEVER_ON_GROUND.isSelected()) {
            if (this.isPlayerOnGround(player) && !this.groundedPlayers.contains(player)) {
               this.groundedPlayers.add(player);
            }

            if (!this.groundedPlayers.contains(player) && this.isWithinCheckDistance(player)) {
               this.markTemporaryBot(player);
               return true;
            }
         }

         if (AntiBotCheckOption.ITEM.isSelected()) {
            if (player.getDisplayItemInHand() != null && !this.heldItemPlayers.contains(player)) {
               this.heldItemPlayers.add(player);
            }

            if (!this.heldItemPlayers.contains(player) && this.isWithinCheckDistance(player)) {
               this.markTemporaryBot(player);
               return true;
            }
         }

         if (AntiBotCheckOption.ARMOR.isSelected()) {
            if (this.hasArmorEquipped(player) && !this.armoredPlayers.contains(player)) {
               this.armoredPlayers.add(player);
            }

            if (!this.armoredPlayers.contains(player) && this.isWithinCheckDistance(player)) {
               this.markTemporaryBot(player);
               return true;
            }
         }

         if (AntiBotCheckOption.SOUND.isSelected() && !this.soundPlayers.contains(player) && this.isWithinCheckDistance(player)) {
            this.markTemporaryBot(player);
            return true;
         } else if (AntiBotCheckOption.TICKS_EXISTED.isSelected() && player.ticks < this.ticksExisted.getValue()) {
            this.markTemporaryBot(player);
            return true;
         } else {
            return false;
         }
      } else {
         return true;
      }
   }

   private boolean isWithinCheckDistance(PlayerEntity player) {
      return !this.distanceCheck.getValue() || mc.player.distanceTo(player) < this.checkDistance.getValue();
   }

   private boolean isPlayerOnGround(PlayerEntity player) {
      return !player.entityWorld.getCollidingBoundingBoxesCapped(player, player.getShape().moved(0.0, -0.01, 0.0)).isEmpty();
   }

   private void markTemporaryBot(PlayerEntity player) {
      this.temporaryBots.add(player);
   }

   private boolean hasArmorEquipped(PlayerEntity player) {
      return player.inventory.armor[3] != null || player.inventory.armor[2] != null || player.inventory.armor[1] != null || player.inventory.armor[0] != null;
   }

   private void clearTrackedPlayers() {
      this.bots.clear();
      this.temporaryBots.clear();
      this.groundedPlayers.clear();
      this.heldItemPlayers.clear();
      this.armoredPlayers.clear();
      this.soundPlayers.clear();
      this.swungPlayers.clear();
   }

   @Override
   public void onPacketReceive(EventPacket event) {
      Packet packet = event.getPacket();
      if (packet instanceof PlayerRespawnS2CPacket) {
         this.clearTrackedPlayers();
      }

      if (packet instanceof SoundEventS2CPacket && mc.world != null) {
         SoundEventS2CPacket packet2 = (SoundEventS2CPacket)packet;
         if (!packet2.getSound().contains("step")) {
            return;
         }

         PlayerEntity closestPlayer = mc.world.getNearestPlayer(packet2.getX(), packet2.getY(), packet2.getZ(), 1.0);
         if (closestPlayer != null && !this.soundPlayers.contains(closestPlayer)) {
            this.soundPlayers.add(closestPlayer);
         }
      }
   }
}
