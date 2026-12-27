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
import net.minecraft.unmapped.C_03562565;
import net.minecraft.unmapped.C_04694721;
import net.minecraft.unmapped.C_40996800;
import net.minecraft.unmapped.C_42232651;
import net.minecraft.unmapped.C_81132206;
import net.minecraft.unmapped.C_97147141;
import net.minecraft.unmapped.C_97595263;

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

      for (C_42232651 entity : mc.f_26407825.f_97717459) {
         if (entity instanceof C_40996800 && entity != mc.f_28396371 && mc.f_28396371.f_41909716 > 5) {
            if (this.checkPlayerIsBot((C_40996800)entity)) {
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

      this.bots.removeIf(obj -> !mc.f_26407825.f_97717459.contains(obj));
      this.temporaryBots.removeIf(obj2 -> !mc.f_26407825.f_97717459.contains(obj2));
   }

   public boolean isBot(C_42232651 entity) {
      return this.isToggled() && this.bots.contains(entity);
   }

   private boolean checkPlayerIsBot(C_40996800 player) {
      C_97147141 playerInfo = mc.m_55181026().m_00890679(player.m_90846921());
      if (AntiBotCheckOption.ADVANCED.isSelected()) {
         if (mc.f_28396371.f_41909716 > 110) {
            if (player.m_76362430() == "") {
               return true;
            }
         } else {
            this.markTemporaryBot(player);
         }
      }

      if (AntiBotCheckOption.ILLEGAL_PITCH.isSelected() && Math.abs(player.f_03549461) > 90.0F) {
         return true;
      } else if (AntiBotCheckOption.NULL_TEAM.isSelected() && player.m_00786958() == null) {
         return true;
      } else if (AntiBotCheckOption.NEGATIVE_HEALTH.isSelected() && player.getCurrentHealth() < 0.0F) {
         return true;
      } else if (!AntiBotCheckOption.INVALID_ENTITY_ID.isSelected() || player.m_27036738() >= 0 && player.m_27036738() <= 999999999) {
         if (AntiBotCheckOption.INTAVE.isSelected() && playerInfo != null) {
            C_97595263 playerTeam = playerInfo.m_04726704();
            if (playerTeam != null && playerTeam.m_68253775().equals("")) {
               return true;
            }
         }

         if (AntiBotCheckOption.HYPIXEL.isSelected() && playerInfo != null && playerInfo.m_77971615() != 1) {
            return true;
         } else if (AntiBotCheckOption.ZERO_PING.isSelected() && player.f_41909716 > 5 && playerInfo != null && playerInfo.m_77971615() == 0) {
            return true;
         } else if (AntiBotCheckOption.TAB_LIST.isSelected() && playerInfo == null && player.f_41909716 > 20) {
            this.markTemporaryBot(player);
            return true;
         } else if (AntiBotCheckOption.INVALID_NAME.isSelected()) {
            return !TextFormatUtil.isValidMinecraftUsername(player.m_98997855());
         } else {
            if (AntiBotCheckOption.SWING.isSelected()) {
               if (player.f_02492148 && !this.swungPlayers.contains(player)) {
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
               if (player.m_68650840() != null && !this.heldItemPlayers.contains(player)) {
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
            } else if (AntiBotCheckOption.TICKS_EXISTED.isSelected() && player.f_41909716 < this.ticksExisted.getValue()) {
               this.markTemporaryBot(player);
               return true;
            } else {
               return false;
            }
         }
      } else {
         return true;
      }
   }

   private boolean isWithinCheckDistance(C_40996800 player) {
      return !this.distanceCheck.getValue() || mc.f_28396371.m_22973163(player) < this.checkDistance.getValue();
   }

   private boolean isPlayerOnGround(C_40996800 player) {
      return !player.f_94306729.getCollidingBoundingBoxesCapped(player, player.m_41837471().m_64578311(0.0, -0.01, 0.0)).isEmpty();
   }

   private void markTemporaryBot(C_40996800 player) {
      this.temporaryBots.add(player);
   }

   private boolean hasArmorEquipped(C_40996800 player) {
      return player.f_29439708.f_52412003[3] != null
         || player.f_29439708.f_52412003[2] != null
         || player.f_29439708.f_52412003[1] != null
         || player.f_29439708.f_52412003[0] != null;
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
      C_03562565 packet = event.getPacket();
      if (packet instanceof C_04694721) {
         this.clearTrackedPlayers();
      }

      if (packet instanceof C_81132206 && mc.f_26407825 != null) {
         C_81132206 packet2 = (C_81132206)packet;
         if (!packet2.m_80028015().contains("step")) {
            return;
         }

         C_40996800 closestPlayer = mc.f_26407825.m_54430116(packet2.m_95170897(), packet2.m_07144161(), packet2.m_87756637(), 1.0);
         if (closestPlayer != null && !this.soundPlayers.contains(closestPlayer)) {
            this.soundPlayers.add(closestPlayer);
         }
      }
   }
}
