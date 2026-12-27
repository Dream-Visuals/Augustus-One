package net.augustus.settings.options;

import net.augustus.settings.BooleanValue;
import net.augustus.settings.DoubleValue;
import net.augustus.settings.RangeSetting;
import net.augustus.settings.SelectableOption;
import net.augustus.settings.StringValue;
import net.minecraft.network.packet.s2c.play.AddEntityS2CPacket;
import net.minecraft.network.packet.s2c.play.AddExperienceOrbS2CPacket;
import net.minecraft.network.packet.s2c.play.AddGlobalEntityS2CPacket;
import net.minecraft.network.packet.s2c.play.AddMobS2CPacket;
import net.minecraft.network.packet.s2c.play.AddPaintingS2CPacket;
import net.minecraft.network.packet.s2c.play.AddPlayerS2CPacket;
import net.minecraft.network.packet.s2c.play.AttachEntityS2CPacket;
import net.minecraft.network.packet.s2c.play.BlockEntityUpdateS2CPacket;
import net.minecraft.network.packet.s2c.play.BlockEventS2CPacket;
import net.minecraft.network.packet.s2c.play.BlockMiningProgressS2CPacket;
import net.minecraft.network.packet.s2c.play.BlockUpdateS2CPacket;
import net.minecraft.network.packet.s2c.play.BlocksUpdateS2CPacket;
import net.minecraft.network.packet.s2c.play.CameraS2CPacket;
import net.minecraft.network.packet.s2c.play.ChatMessageS2CPacket;
import net.minecraft.network.packet.s2c.play.CloseInventoryMenuS2CPacket;
import net.minecraft.network.packet.s2c.play.CommandSuggestionsS2CPacket;
import net.minecraft.network.packet.s2c.play.CompressionThresholdS2CPacket;
import net.minecraft.network.packet.s2c.play.CustomPayloadS2CPacket;
import net.minecraft.network.packet.s2c.play.DifficultyS2CPacket;
import net.minecraft.network.packet.s2c.play.DisconnectS2CPacket;
import net.minecraft.network.packet.s2c.play.EntityAnimationS2CPacket;
import net.minecraft.network.packet.s2c.play.EntityAttributesS2CPacket;
import net.minecraft.network.packet.s2c.play.EntityDataS2CPacket;
import net.minecraft.network.packet.s2c.play.EntityEquipmentS2CPacket;
import net.minecraft.network.packet.s2c.play.EntityEventS2CPacket;
import net.minecraft.network.packet.s2c.play.EntityHeadAnglesS2CPacket;
import net.minecraft.network.packet.s2c.play.EntityMoveS2CPacket;
import net.minecraft.network.packet.s2c.play.EntityPickupS2CPacket;
import net.minecraft.network.packet.s2c.play.EntityRemoveStatusEffectS2CPacket;
import net.minecraft.network.packet.s2c.play.EntityStatusEffectS2CPacket;
import net.minecraft.network.packet.s2c.play.EntitySyncS2CPacket;
import net.minecraft.network.packet.s2c.play.EntityTeleportS2CPacket;
import net.minecraft.network.packet.s2c.play.EntityVelocityS2CPacket;
import net.minecraft.network.packet.s2c.play.ExplosionS2CPacket;
import net.minecraft.network.packet.s2c.play.GameEventS2CPacket;
import net.minecraft.network.packet.s2c.play.InventoryMenuConfirmS2CPacket;
import net.minecraft.network.packet.s2c.play.InventoryMenuContentS2CPacket;
import net.minecraft.network.packet.s2c.play.InventoryMenuDataS2CPacket;
import net.minecraft.network.packet.s2c.play.InventoryMenuSlotContentS2CPacket;
import net.minecraft.network.packet.s2c.play.KeepAliveS2CPacket;
import net.minecraft.network.packet.s2c.play.MapDataS2CPacket;
import net.minecraft.network.packet.s2c.play.OpenInventoryMenuS2CPacket;
import net.minecraft.network.packet.s2c.play.OpenSignEditorS2CPacket;
import net.minecraft.network.packet.s2c.play.ParticleS2CPacket;
import net.minecraft.network.packet.s2c.play.PlayerAbilitiesS2CPacket;
import net.minecraft.network.packet.s2c.play.PlayerCombatS2CPacket;
import net.minecraft.network.packet.s2c.play.PlayerHealthS2CPacket;
import net.minecraft.network.packet.s2c.play.PlayerInfoS2CPacket;
import net.minecraft.network.packet.s2c.play.PlayerMoveS2CPacket;
import net.minecraft.network.packet.s2c.play.PlayerRespawnS2CPacket;
import net.minecraft.network.packet.s2c.play.PlayerSleepS2CPacket;
import net.minecraft.network.packet.s2c.play.PlayerXpS2CPacket;
import net.minecraft.network.packet.s2c.play.RemoveEntitiesS2CPacket;
import net.minecraft.network.packet.s2c.play.ResourcePackS2CPacket;
import net.minecraft.network.packet.s2c.play.ScoreboardDisplayS2CPacket;
import net.minecraft.network.packet.s2c.play.ScoreboardObjectiveS2CPacket;
import net.minecraft.network.packet.s2c.play.ScoreboardScoreS2CPacket;
import net.minecraft.network.packet.s2c.play.SelectSlotS2CPacket;
import net.minecraft.network.packet.s2c.play.SignUpdateS2CPacket;
import net.minecraft.network.packet.s2c.play.SoundEventS2CPacket;
import net.minecraft.network.packet.s2c.play.SpawnPointS2CPacket;
import net.minecraft.network.packet.s2c.play.StatsS2CPacket;
import net.minecraft.network.packet.s2c.play.TabListS2CPacket;
import net.minecraft.network.packet.s2c.play.TeamS2CPacket;
import net.minecraft.network.packet.s2c.play.TitlesS2CPacket;
import net.minecraft.network.packet.s2c.play.WorldBorderS2CPacket;
import net.minecraft.network.packet.s2c.play.WorldChunkS2CPacket;
import net.minecraft.network.packet.s2c.play.WorldChunksS2CPacket;
import net.minecraft.network.packet.s2c.play.WorldEventS2CPacket;
import net.minecraft.network.packet.s2c.play.WorldTimeS2CPacket;
import net.minecraft.network.packet.s2c.play.EntityMoveS2CPacket.Angles;
import net.minecraft.network.packet.s2c.play.EntityMoveS2CPacket.Position;
import net.minecraft.network.packet.s2c.play.EntityMoveS2CPacket.PositionAndAngles;

public enum DisablerIncomingPacketOption implements SelectableOption {
   S00PacketKeepAlive("S00PacketKeepAlive", KeepAliveS2CPacket.class),
   S02PacketChat("S02PacketChat", ChatMessageS2CPacket.class),
   S03PacketTimeUpdate("S03PacketTimeUpdate", WorldTimeS2CPacket.class),
   S04PacketEntityEquipment("S04PacketEntityEquipment", EntityEquipmentS2CPacket.class),
   S05PacketSpawnPosition("S05PacketSpawnPosition", SpawnPointS2CPacket.class),
   S06PacketUpdateHealth("S06PacketUpdateHealth", PlayerHealthS2CPacket.class),
   S07PacketRespawn("S07PacketRespawn", PlayerRespawnS2CPacket.class),
   S08PacketPlayerPosLook("S08PacketPlayerPosLook", PlayerMoveS2CPacket.class),
   S09PacketHeldItemChange("S09PacketHeldItemChange", SelectSlotS2CPacket.class),
   S0APacketUseBed("S0APacketUseBed", PlayerSleepS2CPacket.class),
   S0BPacketAnimation("S0BPacketAnimation", EntityAnimationS2CPacket.class),
   S0CPacketSpawnPlayer("S0CPacketSpawnPlayer", AddPlayerS2CPacket.class),
   S0DPacketCollectItem("S0DPacketCollectItem", EntityPickupS2CPacket.class),
   S0EPacketSpawnObject("S0EPacketSpawnObject", AddEntityS2CPacket.class),
   S0FPacketSpawnMob("S0FPacketSpawnMob", AddMobS2CPacket.class),
   S10PacketSpawnPainting("S10PacketSpawnPainting", AddPaintingS2CPacket.class),
   S11PacketSpawnExperienceOrb("S11PacketSpawnExperienceOrb", AddExperienceOrbS2CPacket.class),
   S12PacketEntityVelocity("S12PacketEntityVelocity", EntityVelocityS2CPacket.class),
   S13PacketDestroyEntities("S13PacketDestroyEntities", RemoveEntitiesS2CPacket.class),
   S14PacketEntity("S14PacketEntity", EntityMoveS2CPacket.class),
   S14PacketEntity$S15PacketEntityRelMove("S15PacketEntityRelMove", Position.class),
   S14PacketEntity$S16PacketEntityLook("S16PacketEntityLook", Angles.class),
   S14PacketEntity$S17PacketEntityLookMove("S17PacketEntityLookMove", PositionAndAngles.class),
   S18PacketEntityTeleport("S18PacketEntityTeleport", EntityTeleportS2CPacket.class),
   S19PacketEntityHeadLook("S19PacketEntityHeadLook", EntityHeadAnglesS2CPacket.class),
   S19PacketEntityStatus("S19PacketEntityStatus", EntityEventS2CPacket.class),
   S1BPacketEntityAttach("S1BPacketEntityAttach", AttachEntityS2CPacket.class),
   S1CPacketEntityMetadata("S1CPacketEntityMetadata", EntityDataS2CPacket.class),
   S1DPacketEntityEffect("S1DPacketEntityEffect", EntityStatusEffectS2CPacket.class),
   S1EPacketRemoveEntityEffect("S1EPacketRemoveEntityEffect", EntityRemoveStatusEffectS2CPacket.class),
   S1FPacketSetExperience("S1FPacketSetExperience", PlayerXpS2CPacket.class),
   S20PacketEntityProperties("S20PacketEntityProperties", EntityAttributesS2CPacket.class),
   S21PacketChunkData("S21PacketChunkData", WorldChunkS2CPacket.class),
   S22PacketMultiBlockChange("S22PacketMultiBlockChange", BlocksUpdateS2CPacket.class),
   S23PacketBlockChange("S23PacketBlockChange", BlockUpdateS2CPacket.class),
   S24PacketBlockAction("S24PacketBlockAction", BlockEventS2CPacket.class),
   S25PacketBlockBreakAnim("S25PacketBlockBreakAnim", BlockMiningProgressS2CPacket.class),
   S26PacketMapChunkBulk("S26PacketMapChunkBulk", WorldChunksS2CPacket.class),
   S27PacketExplosion("S27PacketExplosion", ExplosionS2CPacket.class),
   S28PacketEffect("S28PacketEffect", WorldEventS2CPacket.class),
   S29PacketSoundEffect("S29PacketSoundEffect", SoundEventS2CPacket.class),
   S2APacketParticles("S2APacketParticles", ParticleS2CPacket.class),
   S2BPacketChangeGameState("S2BPacketChangeGameState", GameEventS2CPacket.class),
   S2CPacketSpawnGlobalEntity("S2CPacketSpawnGlobalEntity", AddGlobalEntityS2CPacket.class),
   S2DPacketOpenWindow("S2DPacketOpenWindow", OpenInventoryMenuS2CPacket.class),
   S2EPacketCloseWindow("S2EPacketCloseWindow", CloseInventoryMenuS2CPacket.class),
   S2FPacketSetSlot("S2FPacketSetSlot", InventoryMenuSlotContentS2CPacket.class),
   S30PacketWindowItems("S30PacketWindowItems", InventoryMenuContentS2CPacket.class),
   S31PacketWindowProperty("S31PacketWindowProperty", InventoryMenuDataS2CPacket.class),
   S32PacketConfirmTransaction("S32PacketConfirmTransaction", InventoryMenuConfirmS2CPacket.class),
   S33PacketUpdateSign("S33PacketUpdateSign", SignUpdateS2CPacket.class),
   S34PacketMaps("S34PacketMaps", MapDataS2CPacket.class),
   S35PacketUpdateTileEntity("S35PacketUpdateTileEntity", BlockEntityUpdateS2CPacket.class),
   S36PacketSignEditorOpen("S36PacketSignEditorOpen", OpenSignEditorS2CPacket.class),
   S37PacketStatistics("S37PacketStatistics", StatsS2CPacket.class),
   S38PacketPlayerListItem("S38PacketPlayerListItem", PlayerInfoS2CPacket.class),
   S39PacketPlayerAbilities("S39PacketPlayerAbilities", PlayerAbilitiesS2CPacket.class),
   S3APacketTabComplete("S3APacketTabComplete", CommandSuggestionsS2CPacket.class),
   S3BPacketScoreboardObjective("S3BPacketScoreboardObjective", ScoreboardObjectiveS2CPacket.class),
   S3CPacketUpdateScore("S3CPacketUpdateScore", ScoreboardScoreS2CPacket.class),
   S3DPacketDisplayScoreboard("S3DPacketDisplayScoreboard", ScoreboardDisplayS2CPacket.class),
   S3EPacketTeams("S3EPacketTeams", TeamS2CPacket.class),
   S3FPacketCustomPayload("S3FPacketCustomPayload", CustomPayloadS2CPacket.class),
   S40PacketDisconnect("S40PacketDisconnect", DisconnectS2CPacket.class),
   S41PacketServerDifficulty("S41PacketServerDifficulty", DifficultyS2CPacket.class),
   S42PacketCombatEvent("S42PacketCombatEvent", PlayerCombatS2CPacket.class),
   S43PacketCamera("S43PacketCamera", CameraS2CPacket.class),
   S44PacketWorldBorder("S44PacketWorldBorder", WorldBorderS2CPacket.class),
   S45PacketTitle("S45PacketTitle", TitlesS2CPacket.class),
   S46PacketSetCompressionLevel("S46PacketSetCompressionLevel", CompressionThresholdS2CPacket.class),
   S47PacketPlayerListHeaderFooter("S47PacketPlayerListHeaderFooter", TabListS2CPacket.class),
   S48PacketResourcePackSend("S48PacketResourcePackSend", ResourcePackS2CPacket.class),
   S49PacketUpdateEntityNBT("S49PacketUpdateEntityNBT", EntitySyncS2CPacket.class);

   private String name;
   private boolean selected;
   private Class packetClass;
   private DoubleValue intervalSetting;
   private BooleanValue invertIntervalSetting;
   private BooleanValue alwaysSetting;
   private StringValue cancelConditionSetting;
   private RangeSetting tickRangeSetting;
   private int packetCount = 0;

   DisablerIncomingPacketOption(String str, Class clazz) {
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
