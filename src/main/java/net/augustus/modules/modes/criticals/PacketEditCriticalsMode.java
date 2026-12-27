package net.augustus.modules.modes.criticals;

import java.util.function.BiFunction;
import net.augustus.events.EventPacket;
import net.augustus.events.listeners.PacketListener;
import net.augustus.modules.combat.Criticals;
import net.augustus.settings.BooleanValue;
import net.augustus.settings.RangeSetting;
import net.augustus.settings.SettingGroup;
import net.augustus.utils.math.DefaultRandomGenerator;
import net.minecraft.unmapped.C_03562565;
import net.minecraft.unmapped.C_20099658;

public class PacketEditCriticalsMode extends PacketCriticalsModeBase implements PacketListener {
   private final BooleanValue setOnGroundToFalse = (BooleanValue)new BooleanValue(this.parentModule, "SetOnGroundToFalse", false, this.modeSetting)
      .withVisibility(() -> this.isSelected());
   private final RangeSetting yadd = new RangeSetting(this.parentModule, "Yadd", 1.0E-6, 2.0E-5, 0.0, 1.0, 12, this.modeSetting)
      .visibleWhen(() -> this.isSelected());

   public PacketEditCriticalsMode(Criticals criticals, SettingGroup doubleValue) {
      super(criticals, doubleValue, "PacketEdit");
   }

   @Override
   public void updateEventSubscriptions() {
      super.updateEventSubscriptions();
      this.toggleEventSubscription(26);
   }

   @Override
   public void onDisable() {
   }

   public static BiFunction factory() {
      return (obj, obj2) -> new PacketEditCriticalsMode((Criticals)obj, (SettingGroup)obj2);
   }

   @Override
   public void onPacketSend(EventPacket event) {
      C_03562565 packet = event.getPacket();
      if (packet instanceof C_20099658 && this.shouldCrit()) {
         C_20099658 packet2 = (C_20099658)packet;
         if (this.setOnGroundToFalse.getValue()) {
            packet2.setOnGround(false);
         }

         packet2.setPositionY(packet2.m_73525502() + DefaultRandomGenerator.instance.nextDouble(this.yadd.getMinValue(), this.yadd.getMaxValue()));
      }
   }
}
