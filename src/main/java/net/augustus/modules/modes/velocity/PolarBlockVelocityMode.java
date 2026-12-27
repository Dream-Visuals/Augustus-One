package net.augustus.modules.modes.velocity;

import java.util.function.BiFunction;
import net.augustus.events.EventPacket;
import net.augustus.events.listeners.PacketListener;
import net.augustus.modules.combat.Velocity;
import net.augustus.settings.SettingGroup;
import net.minecraft.unmapped.C_15815210;
import net.minecraft.unmapped.C_27971442;
import net.minecraft.unmapped.C_45510667;
import net.minecraft.unmapped.C_82690114;

public class PolarBlockVelocityMode extends VelocityMode implements PacketListener {
   public PolarBlockVelocityMode(Velocity velocity, SettingGroup doubleValue) {
      super(velocity, doubleValue, "PolarBlock");
   }

   public static BiFunction factory() {
      return (obj, obj2) -> new PolarBlockVelocityMode((Velocity)obj, (SettingGroup)obj2);
   }

   @Override
   public void updateEventSubscriptions() {
      this.toggleEventSubscription(26);
   }

   @Override
   public void onEnable() {
   }

   @Override
   public void onDisable() {
   }

   @Override
   public void onPacketReceive(EventPacket event) {
      if (this.canApplyVelocity()
         && !event.isCancelled()
         && event.getPacket() instanceof C_27971442
         && mc.f_28396371 != null
         && mc.f_26407825 != null
         && mc.f_28396371.f_47825615) {
         int n = C_45510667.m_80489169(mc.f_28396371.f_78826675);
         int n2 = C_45510667.m_80489169(mc.f_28396371.f_31030949 + 2.0);
         int n3 = C_45510667.m_80489169(mc.f_28396371.f_97691941);
         C_15815210 blockState2 = mc.f_26407825.getBlockState2(n, n2, n3);
         C_82690114 collisionBoundingBox = blockState2.m_41958956().getCollisionBoundingBox(mc.f_26407825, blockState2, n, n2, n3);
         if (collisionBoundingBox != null
            && mc.f_28396371.m_41837471() != null
            && mc.f_28396371.m_41837471().m_64578311(0.0, 2.0F - mc.f_28396371.f_80245663 + 0.05, 0.0).m_39770760(collisionBoundingBox)) {
            ((C_27971442)event.getPacket()).setApplyHorizontalVelocity(false);
         }
      }
   }
}
