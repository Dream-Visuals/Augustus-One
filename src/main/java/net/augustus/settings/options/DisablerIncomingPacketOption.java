package net.augustus.settings.options;

import net.augustus.settings.BooleanValue;
import net.augustus.settings.DoubleValue;
import net.augustus.settings.RangeSetting;
import net.augustus.settings.SelectableOption;
import net.augustus.settings.StringValue;
import net.minecraft.unmapped.C_01281220;
import net.minecraft.unmapped.C_01827895;
import net.minecraft.unmapped.C_03408293;
import net.minecraft.unmapped.C_03836274;
import net.minecraft.unmapped.C_04411667;
import net.minecraft.unmapped.C_04694721;
import net.minecraft.unmapped.C_05062620;
import net.minecraft.unmapped.C_10010951;
import net.minecraft.unmapped.C_10931475;
import net.minecraft.unmapped.C_11134548;
import net.minecraft.unmapped.C_14614014;
import net.minecraft.unmapped.C_17555991;
import net.minecraft.unmapped.C_18608044;
import net.minecraft.unmapped.C_20396934;
import net.minecraft.unmapped.C_21829382;
import net.minecraft.unmapped.C_23223837;
import net.minecraft.unmapped.C_23459903;
import net.minecraft.unmapped.C_24802826;
import net.minecraft.unmapped.C_24866764;
import net.minecraft.unmapped.C_26036426;
import net.minecraft.unmapped.C_26792765;
import net.minecraft.unmapped.C_27971442;
import net.minecraft.unmapped.C_28545193;
import net.minecraft.unmapped.C_29515286;
import net.minecraft.unmapped.C_31847740;
import net.minecraft.unmapped.C_34303511;
import net.minecraft.unmapped.C_35509806;
import net.minecraft.unmapped.C_35876374;
import net.minecraft.unmapped.C_36877109;
import net.minecraft.unmapped.C_37218927;
import net.minecraft.unmapped.C_37334942;
import net.minecraft.unmapped.C_37565076;
import net.minecraft.unmapped.C_42699272;
import net.minecraft.unmapped.C_43177000;
import net.minecraft.unmapped.C_43606595;
import net.minecraft.unmapped.C_44609773;
import net.minecraft.unmapped.C_44929569;
import net.minecraft.unmapped.C_47185453;
import net.minecraft.unmapped.C_48105049;
import net.minecraft.unmapped.C_48216712;
import net.minecraft.unmapped.C_48841935;
import net.minecraft.unmapped.C_49472060;
import net.minecraft.unmapped.C_49919963;
import net.minecraft.unmapped.C_52156807;
import net.minecraft.unmapped.C_53729405;
import net.minecraft.unmapped.C_54246344;
import net.minecraft.unmapped.C_55598986;
import net.minecraft.unmapped.C_61522066;
import net.minecraft.unmapped.C_62858513;
import net.minecraft.unmapped.C_62933986;
import net.minecraft.unmapped.C_64282894;
import net.minecraft.unmapped.C_65195890;
import net.minecraft.unmapped.C_67358769;
import net.minecraft.unmapped.C_68445866;
import net.minecraft.unmapped.C_70193960;
import net.minecraft.unmapped.C_70759607;
import net.minecraft.unmapped.C_75007057;
import net.minecraft.unmapped.C_75191757;
import net.minecraft.unmapped.C_77048244;
import net.minecraft.unmapped.C_78726810;
import net.minecraft.unmapped.C_78776045;
import net.minecraft.unmapped.C_81132206;
import net.minecraft.unmapped.C_84972798;
import net.minecraft.unmapped.C_89634238;
import net.minecraft.unmapped.C_89996999;
import net.minecraft.unmapped.C_91575016;
import net.minecraft.unmapped.C_92666871;
import net.minecraft.unmapped.C_96114107;
import net.minecraft.unmapped.C_96959155;
import net.minecraft.unmapped.C_97598839;
import net.minecraft.unmapped.C_48216712.C_26678328;
import net.minecraft.unmapped.C_48216712.C_47499961;
import net.minecraft.unmapped.C_48216712.C_86577839;

public enum DisablerIncomingPacketOption implements SelectableOption {
   S00PacketKeepAlive("S00PacketKeepAlive", C_26036426.class),
   S02PacketChat("S02PacketChat", C_47185453.class),
   S03PacketTimeUpdate("S03PacketTimeUpdate", C_23459903.class),
   S04PacketEntityEquipment("S04PacketEntityEquipment", C_21829382.class),
   S05PacketSpawnPosition("S05PacketSpawnPosition", C_91575016.class),
   S06PacketUpdateHealth("S06PacketUpdateHealth", C_65195890.class),
   S07PacketRespawn("S07PacketRespawn", C_04694721.class),
   S08PacketPlayerPosLook("S08PacketPlayerPosLook", C_24866764.class),
   S09PacketHeldItemChange("S09PacketHeldItemChange", C_62933986.class),
   S0APacketUseBed("S0APacketUseBed", C_29515286.class),
   S0BPacketAnimation("S0BPacketAnimation", C_44929569.class),
   S0CPacketSpawnPlayer("S0CPacketSpawnPlayer", C_18608044.class),
   S0DPacketCollectItem("S0DPacketCollectItem", C_70193960.class),
   S0EPacketSpawnObject("S0EPacketSpawnObject", C_03408293.class),
   S0FPacketSpawnMob("S0FPacketSpawnMob", C_78776045.class),
   S10PacketSpawnPainting("S10PacketSpawnPainting", C_35509806.class),
   S11PacketSpawnExperienceOrb("S11PacketSpawnExperienceOrb", C_75007057.class),
   S12PacketEntityVelocity("S12PacketEntityVelocity", C_27971442.class),
   S13PacketDestroyEntities("S13PacketDestroyEntities", C_97598839.class),
   S14PacketEntity("S14PacketEntity", C_48216712.class),
   S14PacketEntity$S15PacketEntityRelMove("S15PacketEntityRelMove", C_47499961.class),
   S14PacketEntity$S16PacketEntityLook("S16PacketEntityLook", C_26678328.class),
   S14PacketEntity$S17PacketEntityLookMove("S17PacketEntityLookMove", C_86577839.class),
   S18PacketEntityTeleport("S18PacketEntityTeleport", C_14614014.class),
   S19PacketEntityHeadLook("S19PacketEntityHeadLook", C_10010951.class),
   S19PacketEntityStatus("S19PacketEntityStatus", C_11134548.class),
   S1BPacketEntityAttach("S1BPacketEntityAttach", C_37334942.class),
   S1CPacketEntityMetadata("S1CPacketEntityMetadata", C_42699272.class),
   S1DPacketEntityEffect("S1DPacketEntityEffect", C_26792765.class),
   S1EPacketRemoveEntityEffect("S1EPacketRemoveEntityEffect", C_89634238.class),
   S1FPacketSetExperience("S1FPacketSetExperience", C_23223837.class),
   S20PacketEntityProperties("S20PacketEntityProperties", C_28545193.class),
   S21PacketChunkData("S21PacketChunkData", C_62858513.class),
   S22PacketMultiBlockChange("S22PacketMultiBlockChange", C_36877109.class),
   S23PacketBlockChange("S23PacketBlockChange", C_92666871.class),
   S24PacketBlockAction("S24PacketBlockAction", C_49472060.class),
   S25PacketBlockBreakAnim("S25PacketBlockBreakAnim", C_01281220.class),
   S26PacketMapChunkBulk("S26PacketMapChunkBulk", C_96114107.class),
   S27PacketExplosion("S27PacketExplosion", C_04411667.class),
   S28PacketEffect("S28PacketEffect", C_20396934.class),
   S29PacketSoundEffect("S29PacketSoundEffect", C_81132206.class),
   S2APacketParticles("S2APacketParticles", C_53729405.class),
   S2BPacketChangeGameState("S2BPacketChangeGameState", C_35876374.class),
   S2CPacketSpawnGlobalEntity("S2CPacketSpawnGlobalEntity", C_55598986.class),
   S2DPacketOpenWindow("S2DPacketOpenWindow", C_37565076.class),
   S2EPacketCloseWindow("S2EPacketCloseWindow", C_43177000.class),
   S2FPacketSetSlot("S2FPacketSetSlot", C_75191757.class),
   S30PacketWindowItems("S30PacketWindowItems", C_78726810.class),
   S31PacketWindowProperty("S31PacketWindowProperty", C_84972798.class),
   S32PacketConfirmTransaction("S32PacketConfirmTransaction", C_31847740.class),
   S33PacketUpdateSign("S33PacketUpdateSign", C_64282894.class),
   S34PacketMaps("S34PacketMaps", C_17555991.class),
   S35PacketUpdateTileEntity("S35PacketUpdateTileEntity", C_01827895.class),
   S36PacketSignEditorOpen("S36PacketSignEditorOpen", C_54246344.class),
   S37PacketStatistics("S37PacketStatistics", C_49919963.class),
   S38PacketPlayerListItem("S38PacketPlayerListItem", C_70759607.class),
   S39PacketPlayerAbilities("S39PacketPlayerAbilities", C_52156807.class),
   S3APacketTabComplete("S3APacketTabComplete", C_24802826.class),
   S3BPacketScoreboardObjective("S3BPacketScoreboardObjective", C_34303511.class),
   S3CPacketUpdateScore("S3CPacketUpdateScore", C_61522066.class),
   S3DPacketDisplayScoreboard("S3DPacketDisplayScoreboard", C_37218927.class),
   S3EPacketTeams("S3EPacketTeams", C_05062620.class),
   S3FPacketCustomPayload("S3FPacketCustomPayload", C_96959155.class),
   S40PacketDisconnect("S40PacketDisconnect", C_67358769.class),
   S41PacketServerDifficulty("S41PacketServerDifficulty", C_48841935.class),
   S42PacketCombatEvent("S42PacketCombatEvent", C_44609773.class),
   S43PacketCamera("S43PacketCamera", C_43606595.class),
   S44PacketWorldBorder("S44PacketWorldBorder", C_68445866.class),
   S45PacketTitle("S45PacketTitle", C_10931475.class),
   S46PacketSetCompressionLevel("S46PacketSetCompressionLevel", C_77048244.class),
   S47PacketPlayerListHeaderFooter("S47PacketPlayerListHeaderFooter", C_48105049.class),
   S48PacketResourcePackSend("S48PacketResourcePackSend", C_89996999.class),
   S49PacketUpdateEntityNBT("S49PacketUpdateEntityNBT", C_03836274.class);

   private String name;
   private boolean selected;
   private Class packetClass;
   private DoubleValue intervalSetting;
   private BooleanValue invertIntervalSetting;
   private BooleanValue alwaysSetting;
   private StringValue cancelConditionSetting;
   private RangeSetting tickRangeSetting;
   private int packetCount = 0;

   private DisablerIncomingPacketOption(String str, Class clazz) {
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

   public static String getOptionName(DisablerIncomingPacketOption option) {
      return option.name;
   }

   public static DoubleValue setIntervalSetting(DisablerIncomingPacketOption option, DoubleValue stringValue) {
      return option.intervalSetting = stringValue;
   }

   public static BooleanValue setInvertIntervalSetting(DisablerIncomingPacketOption option, BooleanValue booleanValue) {
      return option.invertIntervalSetting = booleanValue;
   }

   public static BooleanValue setAlwaysSetting(DisablerIncomingPacketOption option, BooleanValue booleanValue) {
      return option.alwaysSetting = booleanValue;
   }

   public static RangeSetting setTickRangeSetting(DisablerIncomingPacketOption option, RangeSetting rangeSetting) {
      return option.tickRangeSetting = rangeSetting;
   }

   public static StringValue setCancelConditionSetting(DisablerIncomingPacketOption option, StringValue booleansSetting) {
      return option.cancelConditionSetting = booleansSetting;
   }

   public static Class getPacketClass(DisablerIncomingPacketOption option) {
      return option.packetClass;
   }

   public static int incrementPacketCount(DisablerIncomingPacketOption option) {
      return option.packetCount++;
   }

   public static boolean isOptionSelected(DisablerIncomingPacketOption option) {
      return option.selected;
   }

   public static StringValue getCancelConditionSetting(DisablerIncomingPacketOption option) {
      return option.cancelConditionSetting;
   }

   public static DoubleValue getIntervalSetting(DisablerIncomingPacketOption option) {
      return option.intervalSetting;
   }

   public static BooleanValue getInvertIntervalSetting(DisablerIncomingPacketOption option) {
      return option.invertIntervalSetting;
   }

   public static int getPacketCount(DisablerIncomingPacketOption option) {
      return option.packetCount;
   }

   public static BooleanValue getAlwaysSetting(DisablerIncomingPacketOption option) {
      return option.alwaysSetting;
   }

   public static RangeSetting getTickRangeSetting(DisablerIncomingPacketOption option) {
      return option.tickRangeSetting;
   }
}
