package net.augustus.settings.options;

import fr.augustusfabric.added.cls.network.play.client.CPacketPlayerTryUseItemOnBlock;
import net.augustus.settings.BooleanValue;
import net.augustus.settings.DoubleValue;
import net.augustus.settings.RangeSetting;
import net.augustus.settings.SelectableOption;
import net.augustus.settings.StringValue;
import net.augustus.viaversion.packet.C0APacketSwingHand;
import net.minecraft.unmapped.C_07273679;
import net.minecraft.unmapped.C_10517052;
import net.minecraft.unmapped.C_13347427;
import net.minecraft.unmapped.C_16198061;
import net.minecraft.unmapped.C_18902094;
import net.minecraft.unmapped.C_19596493;
import net.minecraft.unmapped.C_20099658;
import net.minecraft.unmapped.C_21412062;
import net.minecraft.unmapped.C_27747732;
import net.minecraft.unmapped.C_39385348;
import net.minecraft.unmapped.C_40940240;
import net.minecraft.unmapped.C_43232316;
import net.minecraft.unmapped.C_44230573;
import net.minecraft.unmapped.C_45678716;
import net.minecraft.unmapped.C_48895263;
import net.minecraft.unmapped.C_59311987;
import net.minecraft.unmapped.C_74445000;
import net.minecraft.unmapped.C_77068734;
import net.minecraft.unmapped.C_80703883;
import net.minecraft.unmapped.C_88033048;
import net.minecraft.unmapped.C_94816707;
import net.minecraft.unmapped.C_97680019;
import net.minecraft.unmapped.C_98608386;
import net.minecraft.unmapped.C_20099658.C_04602016;
import net.minecraft.unmapped.C_20099658.C_12465969;
import net.minecraft.unmapped.C_20099658.C_80598010;

public enum DisablerOutgoingPacketOption implements SelectableOption {
   C00PacketKeepAlive("C00PacketKeepAlive", C_40940240.class),
   C01PacketChatMessage("C01PacketChatMessage", C_16198061.class),
   C02PacketUseEntity("C02PacketUseEntity", C_94816707.class),
   C03PacketPlayer("C03PacketPlayer", C_20099658.class),
   C03PacketPlayer$C04PacketPlayerPosition("C04PacketPlayerPosition", C_80598010.class),
   C03PacketPlayer$C05PacketPlayerLook("C05PacketPlayerLook", C_04602016.class),
   C03PacketPlayer$C06PacketPlayerPosLook("C06PacketPlayerPosLook", C_12465969.class),
   C07PacketPlayerDigging("C07PacketPlayerDigging", C_98608386.class),
   C08PacketPlayerBlockPlacement("C08PacketPlayerBlockPlacement", C_18902094.class),
   C09PacketHeldItemChange("C09PacketHeldItemChange", C_21412062.class),
   C0APacketAnimation("C0APacketAnimation", C_48895263.class),
   C0BPacketEntityAction("C0BPacketEntityAction", C_39385348.class),
   C0CPacketInput("C0CPacketInput", C_74445000.class),
   C0DPacketCloseWindow("C0DPacketCloseWindow", C_07273679.class),
   C0EPacketClickWindow("C0EPacketClickWindow", C_88033048.class),
   C0FPacketConfirmTransaction("C0FPacketConfirmTransaction", C_77068734.class),
   C10PacketCreativeInventoryAction("C10PacketCreativeInventoryAction", C_13347427.class),
   C11PacketEnchantItem("C11PacketEnchantItem", C_27747732.class),
   C12PacketUpdateSign("C12PacketUpdateSign", C_97680019.class),
   C13PacketPlayerAbilities("C13PacketPlayerAbilities", C_44230573.class),
   C14PacketTabComplete("C14PacketTabComplete", C_59311987.class),
   C15PacketClientSettings("C15PacketClientSettings", C_10517052.class),
   C16PacketClientStatus("C16PacketClientStatus", C_43232316.class),
   C17PacketCustomPayload("C17PacketCustomPayload", C_19596493.class),
   C18PacketSpectate("C18PacketSpectate", C_45678716.class),
   C19PacketResourcePackStatus("C19PacketResourcePackStatus", C_80703883.class),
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

   private DisablerOutgoingPacketOption(String str, Class clazz) {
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
