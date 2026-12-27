package net.augustus.settings.options;

import net.augustus.settings.SelectableOption;
import net.minecraft.network.packet.c2s.play.ClientStatusC2SPacket;
import net.minecraft.network.packet.c2s.play.InventoryMenuConfirmC2SPacket;
import net.minecraft.network.packet.c2s.play.KeepAliveC2SPacket;
import net.minecraft.network.packet.c2s.play.PlayerAbilitiesC2SPacket;
import net.minecraft.network.packet.c2s.play.PlayerMovementActionC2SPacket;

public enum DisablerPingSpoofPacketOption implements SelectableOption {
   S00PacketKeepAlive("C00KeepAlive", KeepAliveC2SPacket.class),
   S32PacketConfirmTransaction("C0FConfirmTransaction", InventoryMenuConfirmC2SPacket.class),
   C0BPacketEntityAction("C0BEntityAction", PlayerMovementActionC2SPacket.class),
   C13PacketPlayerAbilities("C13PlayerAbilities", PlayerAbilitiesC2SPacket.class),
   C16PacketClientStatus("C16ClientStatus", ClientStatusC2SPacket.class);

   private String name;
   private boolean selected;
   private Class packetClass;

   DisablerPingSpoofPacketOption(String str, Class clazz) {
      this.name = str;
      this.packetClass = clazz;
   }

   @Override
   public String getName() {
      return this.name;
   }

   @Override
   public boolean isSelected() {
      return this.selected;
   }

   @Override
   public void setSelected(boolean flag) {
      this.selected = flag;
   }

   public static Class getPacketClass(DisablerPingSpoofPacketOption option) {
      return option.packetClass;
   }

   public static boolean isOptionSelected(DisablerPingSpoofPacketOption option) {
      return option.selected;
   }
}
