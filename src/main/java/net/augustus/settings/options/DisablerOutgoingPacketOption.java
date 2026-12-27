package net.augustus.settings.options;

import net.augustus.settings.BooleanValue;
import net.augustus.settings.DoubleValue;
import net.augustus.settings.RangeSetting;
import net.augustus.settings.SelectableOption;
import net.augustus.settings.StringValue;
import net.augustus.viaversion.packet.C0APacketSwingHand;
import net.minecraft.network.packet.c2s.play.ArmSwingC2SPacket;
import net.minecraft.network.packet.c2s.play.ChatMessageC2SPacket;
import net.minecraft.network.packet.c2s.play.ClientSettingsC2SPacket;
import net.minecraft.network.packet.c2s.play.ClientStatusC2SPacket;
import net.minecraft.network.packet.c2s.play.CloseInventoryMenuC2SPacket;
import net.minecraft.network.packet.c2s.play.CommandSuggestionsC2SPacket;
import net.minecraft.network.packet.c2s.play.CreativeMenuSlotC2SPacket;
import net.minecraft.network.packet.c2s.play.CustomPayloadC2SPacket;
import net.minecraft.network.packet.c2s.play.InventoryMenuClickSlotC2SPacket;
import net.minecraft.network.packet.c2s.play.InventoryMenuConfirmC2SPacket;
import net.minecraft.network.packet.c2s.play.KeepAliveC2SPacket;
import net.minecraft.network.packet.c2s.play.MenuClickButtonC2SPacket;
import net.minecraft.network.packet.c2s.play.PlayerAbilitiesC2SPacket;
import net.minecraft.network.packet.c2s.play.PlayerHandActionC2SPacket;
import net.minecraft.network.packet.c2s.play.PlayerInputC2SPacket;
import net.minecraft.network.packet.c2s.play.PlayerInteractEntityC2SPacket;
import net.minecraft.network.packet.c2s.play.PlayerMoveC2SPacket;
import net.minecraft.network.packet.c2s.play.PlayerMovementActionC2SPacket;
import net.minecraft.network.packet.c2s.play.PlayerSpectateC2SPacket;
import net.minecraft.network.packet.c2s.play.PlayerUseC2SPacket;
import net.minecraft.network.packet.c2s.play.ResourcePackC2SPacket;
import net.minecraft.network.packet.c2s.play.SelectSlotC2SPacket;
import net.minecraft.network.packet.c2s.play.SignUpdateC2SPacket;
import net.minecraft.network.packet.c2s.play.PlayerMoveC2SPacket.Angles;
import net.minecraft.network.packet.c2s.play.PlayerMoveC2SPacket.Position;
import net.minecraft.network.packet.c2s.play.PlayerMoveC2SPacket.PositionAndAngles;
import net.minecraft.network.play.client.CPacketPlayerTryUseItemOnBlock;

public enum DisablerOutgoingPacketOption implements SelectableOption {
   C00PacketKeepAlive("C00PacketKeepAlive", KeepAliveC2SPacket.class),
   C01PacketChatMessage("C01PacketChatMessage", ChatMessageC2SPacket.class),
   C02PacketUseEntity("C02PacketUseEntity", PlayerInteractEntityC2SPacket.class),
   C03PacketPlayer("C03PacketPlayer", PlayerMoveC2SPacket.class),
   C03PacketPlayer$C04PacketPlayerPosition("C04PacketPlayerPosition", Position.class),
   C03PacketPlayer$C05PacketPlayerLook("C05PacketPlayerLook", Angles.class),
   C03PacketPlayer$C06PacketPlayerPosLook("C06PacketPlayerPosLook", PositionAndAngles.class),
   C07PacketPlayerDigging("C07PacketPlayerDigging", PlayerHandActionC2SPacket.class),
   C08PacketPlayerBlockPlacement("C08PacketPlayerBlockPlacement", PlayerUseC2SPacket.class),
   C09PacketHeldItemChange("C09PacketHeldItemChange", SelectSlotC2SPacket.class),
   C0APacketAnimation("C0APacketAnimation", ArmSwingC2SPacket.class),
   C0BPacketEntityAction("C0BPacketEntityAction", PlayerMovementActionC2SPacket.class),
   C0CPacketInput("C0CPacketInput", PlayerInputC2SPacket.class),
   C0DPacketCloseWindow("C0DPacketCloseWindow", CloseInventoryMenuC2SPacket.class),
   C0EPacketClickWindow("C0EPacketClickWindow", InventoryMenuClickSlotC2SPacket.class),
   C0FPacketConfirmTransaction("C0FPacketConfirmTransaction", InventoryMenuConfirmC2SPacket.class),
   C10PacketCreativeInventoryAction("C10PacketCreativeInventoryAction", CreativeMenuSlotC2SPacket.class),
   C11PacketEnchantItem("C11PacketEnchantItem", MenuClickButtonC2SPacket.class),
   C12PacketUpdateSign("C12PacketUpdateSign", SignUpdateC2SPacket.class),
   C13PacketPlayerAbilities("C13PacketPlayerAbilities", PlayerAbilitiesC2SPacket.class),
   C14PacketTabComplete("C14PacketTabComplete", CommandSuggestionsC2SPacket.class),
   C15PacketClientSettings("C15PacketClientSettings", ClientSettingsC2SPacket.class),
   C16PacketClientStatus("C16PacketClientStatus", ClientStatusC2SPacket.class),
   C17PacketCustomPayload("C17PacketCustomPayload", CustomPayloadC2SPacket.class),
   C18PacketSpectate("C18PacketSpectate", PlayerSpectateC2SPacket.class),
   C19PacketResourcePackStatus("C19PacketResourcePackStatus", ResourcePackC2SPacket.class),
   CAnimateHandPacket("CAnimateHandPacket", C0APacketSwingHand.class),
   CPacketPlayerTryUseItemOnBlock("CPacketPlayerTryUseItemOnBlock", CPacketPlayerTryUseItemOnBlock.class);

   private String name;
   private boolean selected;
   private Class packetClass;
   private DoubleValue intervalSetting;
   private BooleanValue invertIntervalSetting;
   private BooleanValue alwaysSetting;
   private StringValue cancelConditionSetting;
   private RangeSetting tickRangeSetting;
   private int packetCount = 0;

   DisablerOutgoingPacketOption(String str, Class clazz) {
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

   public static String getOptionName(DisablerOutgoingPacketOption option) {
      return option.name;
   }

   public static DoubleValue setIntervalSetting(DisablerOutgoingPacketOption option, DoubleValue stringValue) {
      return option.intervalSetting = stringValue;
   }

   public static BooleanValue setInvertIntervalSetting(DisablerOutgoingPacketOption option, BooleanValue booleanValue) {
      return option.invertIntervalSetting = booleanValue;
   }

   public static BooleanValue setAlwaysSetting(DisablerOutgoingPacketOption option, BooleanValue booleanValue) {
      return option.alwaysSetting = booleanValue;
   }

   public static RangeSetting setTickRangeSetting(DisablerOutgoingPacketOption option, RangeSetting rangeSetting) {
      return option.tickRangeSetting = rangeSetting;
   }

   public static StringValue setCancelConditionSetting(DisablerOutgoingPacketOption option, StringValue booleansSetting) {
      return option.cancelConditionSetting = booleansSetting;
   }

   public static Class getPacketClass(DisablerOutgoingPacketOption option) {
      return option.packetClass;
   }

   public static int incrementPacketCount(DisablerOutgoingPacketOption option) {
      return option.packetCount++;
   }

   public static boolean isOptionSelected(DisablerOutgoingPacketOption option) {
      return option.selected;
   }

   public static StringValue getCancelConditionSetting(DisablerOutgoingPacketOption option) {
      return option.cancelConditionSetting;
   }

   public static DoubleValue getIntervalSetting(DisablerOutgoingPacketOption option) {
      return option.intervalSetting;
   }

   public static BooleanValue getInvertIntervalSetting(DisablerOutgoingPacketOption option) {
      return option.invertIntervalSetting;
   }

   public static int getPacketCount(DisablerOutgoingPacketOption option) {
      return option.packetCount;
   }

   public static BooleanValue getAlwaysSetting(DisablerOutgoingPacketOption option) {
      return option.alwaysSetting;
   }

   public static RangeSetting getTickRangeSetting(DisablerOutgoingPacketOption option) {
      return option.tickRangeSetting;
   }
}
