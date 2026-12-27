package net.augustus.modules.movement;

import java.awt.Color;
import net.augustus.events.EventPacket;
import net.augustus.events.listeners.PacketListener;
import net.augustus.events.listeners.RenderListener;
import net.augustus.modules.Categorys;
import net.augustus.modules.Module;
import net.augustus.settings.BooleanValue;
import net.augustus.settings.DoubleValue;
import net.augustus.settings.StringValue;
import net.augustus.utils.TimeHelper;
import net.minecraft.network.packet.Packet;
import net.minecraft.network.packet.s2c.play.InventoryMenuConfirmS2CPacket;
import net.minecraft.network.packet.s2c.play.PlayerMoveS2CPacket;

public class Clip extends Module implements RenderListener, PacketListener {
   private final StringValue mode = new StringValue(this, "Mode", "IntaveInstant", new String[]{"Intave1", "Intave2", "IntaveInstant"});
   private final BooleanValue autoDisable = new BooleanValue(this, "AutoDisable", true);
   private final DoubleValue time;
   private final TimeHelper timeHelper;

   public Clip() {
      super("Clip", "Clip", new Color(135, 168, 50), Categorys.MOVEMENT);
      DoubleValue timeSetting = new DoubleValue(this, "Time", 50.0, 0.0, 1000.0, 0);
      BooleanValue autoDisable2 = this.autoDisable;
      this.time = timeSetting.visibleWhen(() -> autoDisable2.getValue());
      this.timeHelper = new TimeHelper();
   }

   @Override
   public void onEnable() {
      if (mc.player != null) {
         mc.player.velocityY = 0.9;
         this.timeHelper.reset();
         if (this.mode.getSelectedValue().equals("IntaveInstant")) {
            mc.getTimer().tpsScale = 100.0F;
         }
      }
   }

   @Override
   public void onDisable() {
      if (this.mode.getSelectedValue().equals("IntaveInstant")) {
         mc.getTimer().tpsScale = 1.0F;
      }
   }

   @Override
   public void updateEventSubscriptions() {
      this.toggleEventSubscription(32);
      this.toggleEventSubscription(26);
   }

   @Override
   public void onPacketReceive(EventPacket event) {
      Packet packet = event.getPacket();
      if (packet instanceof PlayerMoveS2CPacket && this.mode.getSelectedValue().equals("IntaveInstant")) {
         event.cancel();
      }

      if (packet instanceof PlayerMoveS2CPacket && this.mode.getSelectedValue().equals("Intave1")) {
         ((PlayerMoveS2CPacket)packet).setResponseYOffset(1.0F);
      }

      if (packet instanceof InventoryMenuConfirmS2CPacket
         && (this.mode.getSelectedValue().equals("Intave2") || this.mode.getSelectedValue().equals("IntaveInstant"))) {
         event.cancel();
      }
   }

   @Override
   public void onRender3D(float partialTicks) {
      if (this.autoDisable.getValue() && this.timeHelper.reached(this.time.getValue())) {
         this.timeHelper.reset();
         this.setToggled(false);
      }
   }
}
