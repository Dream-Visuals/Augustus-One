package net.augustus.settings.options;

import net.augustus.settings.SelectableOption;
import net.minecraft.unmapped.C_39385348;
import net.minecraft.unmapped.C_40940240;
import net.minecraft.unmapped.C_43232316;
import net.minecraft.unmapped.C_44230573;
import net.minecraft.unmapped.C_77068734;

public enum DisablerPingSpoofPacketOption implements SelectableOption {
   S00PacketKeepAlive("C00KeepAlive", C_40940240.class),
   S32PacketConfirmTransaction("C0FConfirmTransaction", C_77068734.class),
   C0BPacketEntityAction("C0BEntityAction", C_39385348.class),
   C13PacketPlayerAbilities("C13PlayerAbilities", C_44230573.class),
   C16PacketClientStatus("C16ClientStatus", C_43232316.class);

   private String name;
   private boolean selected;
   private Class packetClass;

   private DisablerPingSpoofPacketOption(String str, Class clazz) {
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
