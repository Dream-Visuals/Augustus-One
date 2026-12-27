package net.augustus.settings.options;

import net.augustus.settings.DoubleValue;
import net.augustus.settings.SelectableOption;
import net.augustus.settings.StringValue;
import net.minecraft.network.packet.s2c.play.InventoryMenuConfirmS2CPacket;
import net.minecraft.network.packet.s2c.play.KeepAliveS2CPacket;
import net.minecraft.network.packet.s2c.play.ResourcePackS2CPacket;

public enum VelocityCancelPacketOption implements SelectableOption {
   S00PacketKeepAlive("S00PacketKeepAlive", KeepAliveS2CPacket.class),
   S32PacketConfirmTransaction("S32PacketConfirmTransaction", InventoryMenuConfirmS2CPacket.class),
   S48PacketResourcePackSend("S48PacketResourcePackSend", ResourcePackS2CPacket.class);

   private String name;
   private boolean selected;
   private Class packetClass;
   private StringValue cancelTypeSetting;
   private DoubleValue packetCountSetting;
   private int remainingCancelCount = 0;

   VelocityCancelPacketOption(String str, Class clazz) {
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

   public static StringValue setCancelTypeSetting(VelocityCancelPacketOption option, StringValue booleansSetting) {
      return option.cancelTypeSetting = booleansSetting;
   }

   public static DoubleValue setPacketCountSetting(VelocityCancelPacketOption option, DoubleValue stringValue) {
      return option.packetCountSetting = stringValue;
   }

   public static int setRemainingCancelCount(VelocityCancelPacketOption option, int n) {
      return option.remainingCancelCount = n;
   }

   public static DoubleValue getPacketCountSetting(VelocityCancelPacketOption option) {
      return option.packetCountSetting;
   }

   public static Class getPacketClass(VelocityCancelPacketOption option) {
      return option.packetClass;
   }

   public static int getRemainingCancelCount(VelocityCancelPacketOption option) {
      return option.remainingCancelCount;
   }

   public static int decrementRemainingCancelCount(VelocityCancelPacketOption option) {
      return option.remainingCancelCount--;
   }

   public static StringValue getCancelTypeSetting(VelocityCancelPacketOption option) {
      return option.cancelTypeSetting;
   }
}
