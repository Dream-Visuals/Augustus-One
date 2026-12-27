package net.augustus.modules.player;

import java.awt.Color;
import net.augustus.ClientManagers;
import net.augustus.events.EventPacket;
import net.augustus.events.listeners.PacketListener;
import net.augustus.events.listeners.TickListener;
import net.augustus.events.listeners.UpdateListener;
import net.augustus.modules.Categorys;
import net.augustus.modules.Module;
import net.augustus.settings.BooleanValue;
import net.augustus.settings.DoubleValue;
import net.augustus.settings.SettingVisibilityCondition;
import net.augustus.settings.StringValue;
import net.augustus.utils.TimeHelper;
import net.augustus.utils.rotation.RotationController;
import net.augustus.utils.rotation.RotationUtil;
import net.minecraft.network.packet.Packet;
import net.minecraft.network.packet.c2s.play.PlayerMoveC2SPacket;
import net.minecraft.network.packet.c2s.play.PlayerMoveC2SPacket.PositionAndAngles;

public class Regen extends Module implements UpdateListener, PacketListener, TickListener {
   public final StringValue mode = new StringValue(this, "Mode", "Default", new String[]{"Default", "Legit", "Grim-1.17", "/heal"});
   public final DoubleValue health = new DoubleValue(this, "Health", 20.0, 0.0, 20.0, 0);
   public final DoubleValue minHunger = new DoubleValue(this, "MinHunger", 5.0, 0.0, 20.0, 0).visibleWhen(() -> this.isMinHungerVisible());
   public final DoubleValue packets = new DoubleValue(this, "Packets", 100.0, 0.0, 200.0, 0).visibleWhen(() -> this.isPacketsVisible());
   public final BooleanValue groundCheck = (BooleanValue)new BooleanValue(this, "GroundCheck", false).withVisibility(() -> this.isGroundCheckVisible());
   public final BooleanValue stopSendPacketsIfHpReached;
   public final DoubleValue minDelay;
   private final BooleanValue notWhileKillAura;
   private final BooleanValue notWhileScaffold;
   private final TimeHelper timeHelper;

   public Regen() {
      super("Regen", "Regeneration", new Color(224, 111, 49), Categorys.PLAYER);
      BooleanValue booleanValue2 = new BooleanValue(this, "StopSendPacketsIfHpReached", false);
      SettingVisibilityCondition condition4 = () -> !this.mode.getSelectedValue().equals("/heal");
      this.stopSendPacketsIfHpReached = (BooleanValue)booleanValue2.withVisibility(condition4);
      DoubleValue minDelaySetting = new DoubleValue(this, "MinDelay", 30000.0, 0.0, 60000.0, 0);
      SettingVisibilityCondition condition5 = () -> this.mode.getSelectedValue().equals("/heal");
      this.minDelay = minDelaySetting.visibleWhen(condition5);
      this.notWhileKillAura = new BooleanValue(this, "NotWhileKillAura", false);
      this.notWhileScaffold = new BooleanValue(this, "NotWhileScaffold", true);
      this.timeHelper = new TimeHelper();
   }

   @Override
   public void onEnable() {
   }

   @Override
   public void onDisable() {
   }

   @Override
   public void updateEventSubscriptions() {
      this.toggleEventSubscription(43);
      this.toggleEventSubscription(26);
      this.toggleEventSubscription(40, 10000);
   }

   @Override
   public void onPostUpdate() {
      this.setSuffix(this.mode.getSelectedValue());
      if (this.shouldRegenerate()) {
         for (int i = 0; i < this.packets.getValue() && (this.shouldRegenerate() || !this.stopSendPacketsIfHpReached.getValue()); i++) {
            if (!this.groundCheck.getValue() || mc.player.onGround) {
               i += this.sendRegenPacket();
            }
         }
      }
   }

   @Override
   public void onPreTick() {
      if (mc.player != null
         && this.mode.getSelectedValue().equals("/heal")
         && this.timeHelper.reached(this.minDelay.getValue())
         && mc.player.getCurrentHealth() < this.health.getValue()
         && (!ClientManagers.moduleManager.killAura.isToggled() || ClientManagers.moduleManager.killAura.target == null || !this.notWhileKillAura.getValue())
         && (!ClientManagers.moduleManager.scaffold.isToggled() || !this.notWhileScaffold.getValue())) {
         mc.player.sendChat("/heal");
         this.timeHelper.reset();
      }
   }

   @Override
   public void onEarlyTick() {
      if (this.mode.getSelectedValue().equals("Grim-1.17")
         && this.shouldRegenerate()
         && ClientManagers.rotationController.getPreviousRotation().equalsRotation(ClientManagers.rotationController.getCurrentRotation())) {
         RotationController rotationController = ClientManagers.rotationController;
         float yaw = ClientManagers.rotationController.getPreviousRotation().yaw;
         float f = ClientManagers.rotationController.getPreviousRotation().pitch > 0.0F
            ? ClientManagers.rotationController.getPreviousRotation().pitch + 0.2F
            : ClientManagers.rotationController.getPreviousRotation().pitch - 0.2F;
         float f2;
         rotationController.requestRotation(RotationUtil.applyGcdFix(yaw, f, f2 = ClientManagers.rotationController.getPreviousRotation().pitch, f2), 1, this);
      }
   }

   @Override
   public void onPacketSend(EventPacket event) {
      Packet packet = event.getPacket();
      if (mc.player != null
         && mc.world != null
         && this.mode.getSelectedValue().equals("Grim-1.17")
         && this.shouldRegenerate()
         && packet instanceof PositionAndAngles) {
         for (int i = 0; i < this.packets.getValue() && (this.shouldRegenerate() || !this.stopSendPacketsIfHpReached.getValue()); i++) {
            if (!this.groundCheck.getValue() || mc.player.onGround) {
               mc.player.networkHandler.addToSendQueueUnchecked(packet);
            }
         }
      }
   }

   private int sendRegenPacket() {
      switch (this.mode.getSelectedValue()) {
         case "Default":
            mc.player.networkHandler.addToSendQueueUnchecked(new PlayerMoveC2SPacket(true));
            break;
         case "Legit":
            mc.player.onUpdateWalkingPlayer(false);
      }

      return 0;
   }

   private boolean shouldRegenerate() {
      return mc.player.getHungerManager().getFoodLevel() > this.minHunger.getValue()
         && mc.player.getCurrentHealth() < this.health.getValue()
         && (!ClientManagers.moduleManager.killAura.isToggled() || ClientManagers.moduleManager.killAura.target == null || !this.notWhileKillAura.getValue())
         && (!ClientManagers.moduleManager.scaffold.isToggled() || !this.notWhileScaffold.getValue());
   }

   private boolean isGroundCheckVisible() {
      return !this.mode.getSelectedValue().equals("/heal");
   }

   private boolean isPacketsVisible() {
      return !this.mode.getSelectedValue().equals("/heal");
   }

   private boolean isMinHungerVisible() {
      return !this.mode.getSelectedValue().equals("/heal");
   }
}
