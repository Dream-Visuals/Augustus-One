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
import net.minecraft.unmapped.C_03562565;
import net.minecraft.unmapped.C_24866764;
import net.minecraft.unmapped.C_31847740;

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
      if (mc.f_28396371 != null) {
         mc.f_28396371.f_35148123 = 0.9;
         this.timeHelper.reset();
         if (this.mode.getSelectedValue().equals("IntaveInstant")) {
            mc.getTimer().f_18308006 = 100.0F;
         }
      }
   }

   @Override
   public void onDisable() {
      if (this.mode.getSelectedValue().equals("IntaveInstant")) {
         mc.getTimer().f_18308006 = 1.0F;
      }
   }

   @Override
   public void updateEventSubscriptions() {
      this.toggleEventSubscription(32);
      this.toggleEventSubscription(26);
   }

   @Override
   public void onPacketReceive(EventPacket event) {
      C_03562565 packet = event.getPacket();
      if (packet instanceof C_24866764 && this.mode.getSelectedValue().equals("IntaveInstant")) {
         event.cancel();
      }

      if (packet instanceof C_24866764 && this.mode.getSelectedValue().equals("Intave1")) {
         ((C_24866764)packet).setResponseYOffset(1.0F);
      }

      if (packet instanceof C_31847740 && (this.mode.getSelectedValue().equals("Intave2") || this.mode.getSelectedValue().equals("IntaveInstant"))) {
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
