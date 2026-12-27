package net.augustus.modules.movement;

import java.awt.Color;
import net.augustus.events.EventPacket;
import net.augustus.events.listeners.PacketListener;
import net.augustus.modules.Categorys;
import net.augustus.modules.Module;
import net.augustus.settings.BooleanValue;
import net.augustus.settings.DoubleValue;
import net.augustus.utils.TimeHelper;
import net.minecraft.unmapped.C_03562565;
import net.minecraft.unmapped.C_04411667;
import net.minecraft.unmapped.C_27971442;

public class ExplosionModifier extends Module implements PacketListener {
   private final DoubleValue xzMultiplierExplosion = new DoubleValue(this, "XZMultiplierExplosion", 1.0, 0.0, 10.0, 4);
   private final DoubleValue yMultiplierExplosion = new DoubleValue(this, "YMultiplierExplosion", 1.0, 0.0, 10.0, 4);
   private final BooleanValue modifyVelocityAfterExplosion = new BooleanValue(this, "ModifyVelocityAfterExplosion", true);
   private final DoubleValue xzMultiplierVelocity = new DoubleValue(this, "XZMultiplierVelocity", 1.0, 0.0, 10.0, 4);
   private final DoubleValue yMultiplierVelocity = new DoubleValue(this, "YMultiplierVelocity", 1.0, 0.0, 10.0, 4);
   private final TimeHelper timeHelper = new TimeHelper();

   public ExplosionModifier() {
      super("ExplosionModifier", "ExplosionModifizierer", new Color(235, 91, 52), Categorys.MOVEMENT);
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
   public void onPacketReceive(EventPacket event) {
      C_03562565 packet = event.getPacket();
      if (packet instanceof C_04411667) {
         C_04411667 packet2 = (C_04411667)packet;
         if (mc.f_28396371.m_65039111(packet2.m_50487949(), packet2.m_14237130(), packet2.m_40151697()) < 5.0) {
            this.timeHelper.reset();
         }

         packet2.setMotionX((float)(packet2.getMotionX() * this.xzMultiplierExplosion.getValue()));
         packet2.setMotionY((float)(packet2.getMotionY() * this.yMultiplierExplosion.getValue()));
         packet2.setMotionZ((float)(packet2.getMotionZ() * this.xzMultiplierExplosion.getValue()));
      }

      if (packet instanceof C_27971442 && !this.timeHelper.reached(200L) && this.modifyVelocityAfterExplosion.getValue()) {
         C_27971442 packet3 = (C_27971442)packet;
         packet3.setMotionX((int)(packet3.m_07745354() * this.xzMultiplierVelocity.getValue()));
         packet3.setMotionY((int)(packet3.m_20197962() * this.yMultiplierVelocity.getValue()));
         packet3.setMotionZ((int)(packet3.m_21923455() * this.xzMultiplierVelocity.getValue()));
      }
   }
}
