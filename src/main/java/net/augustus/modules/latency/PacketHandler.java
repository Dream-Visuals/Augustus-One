package net.augustus.modules.latency;

import com.google.common.collect.Queues;
import java.awt.Color;
import java.util.Arrays;
import java.util.Comparator;
import java.util.HashMap;
import java.util.Iterator;
import java.util.Map;
import java.util.Queue;
import java.util.concurrent.LinkedBlockingQueue;
import java.util.concurrent.locks.ReentrantReadWriteLock;
import net.augustus.ClientManagers;
import net.augustus.events.EventManager;
import net.augustus.events.EventPacketDelay;
import net.augustus.events.listeners.PacketDelayListener;
import net.augustus.events.listeners.TickListener;
import net.augustus.modules.Categorys;
import net.augustus.modules.Module;
import net.augustus.modules.latency.helper.DelayedOutboundPacket;
import net.augustus.modules.latency.helper.DelayedPacketEntry;
import net.augustus.settings.BooleanValue;
import net.augustus.settings.MultiOptionSetting;
import net.augustus.settings.SettingGroup;
import net.augustus.settings.StringValue;
import net.augustus.settings.options.PacketHandlerPacketOption;
import net.augustus.utils.network.PacketFlushMarker;
import net.augustus.utils.rotation.RotationUtil;
import net.augustus.viaversion.packet.C0APacketSwingHand;
import net.minecraft.client.Minecraft;
import net.minecraft.client.entity.living.player.LocalClientPlayerEntity;
import net.minecraft.entity.Entity;
import net.minecraft.entity.living.LivingEntity;
import net.minecraft.network.PacketUtils;
import net.minecraft.network.packet.Packet;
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
import net.minecraft.network.packet.s2c.play.LoginS2CPacket;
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
import net.minecraft.network.play.client.CPacketPlayerTryUseItemOnBlock;
import net.minecraft.util.math.Vec3d;

public class PacketHandler extends Module implements PacketDelayListener, TickListener {
   private static final Map INCOMING_DELAY_OPTIONS = new HashMap();
   private static final Map INCOMING_ABORT_OPTIONS = new HashMap();
   private static final Map OUTGOING_DELAY_OPTIONS = new HashMap();
   private static final Map OUTGOING_ABORT_OPTIONS = new HashMap();
   public Queue incomingPacketQueue = Queues.newConcurrentLinkedQueue();
   public Queue outgoingPacketQueue = Queues.newConcurrentLinkedQueue();
   private final BooleanValue pingFix = new BooleanValue(this, "PingFix", false);
   public final SettingGroup incoming = new SettingGroup(this, "Incoming", true);
   public final StringValue macroDelayModes = new StringValue(
      this, "MacroDelayModes", "None", new String[]{"None", "MacroDelay", "OtherMacroDelay", "ExperimentalMacroDelay", "Sandwich"}, this.incoming
   );
   private final BooleanValue realTimeDamage = new BooleanValue(this, "RealTimeDamage", true, this.incoming);
   public final StringValue eventToHandlePacket = new StringValue(this, "EventToHandlePacket", "Vanilla", new String[]{"Vanilla", "Tick"}, this.incoming);
   public final MultiOptionSetting incomingPacketsToDelay = new MultiOptionSetting(
         this, "IncomingPacketsToDelay", sortedPacketOptions(INCOMING_DELAY_OPTIONS), this.incoming
      )
      .named("PacketsToDelay");
   private final SettingGroup abortIncoming = new SettingGroup(this, "AbortIncoming", this.incoming);
   public final MultiOptionSetting incomingPacketsToDelayAbort = new MultiOptionSetting(
         this, "IncomingPacketsToDelayAbort", sortedPacketOptions(INCOMING_ABORT_OPTIONS), this.abortIncoming
      )
      .named("PacketsToAbortDelay");
   public final SettingGroup outgoing = new SettingGroup(this, "Outgoing", true);
   public final MultiOptionSetting outGoingPacketsToDelay = new MultiOptionSetting(
         this, "OutGoingPacketsToDelay", sortedPacketOptions(OUTGOING_DELAY_OPTIONS), this.outgoing
      )
      .named("PacketsToDelay");
   private final SettingGroup abortOutgoing = new SettingGroup(this, "AbortOutgoing", this.outgoing);
   public final MultiOptionSetting outGoingPacketsToDelayAbort = new MultiOptionSetting(
         this, "OutGoingPacketsToDelayAbort", sortedPacketOptions(OUTGOING_ABORT_OPTIONS), this.abortOutgoing
      )
      .named("PacketsToAbortDelay");
   private boolean flushingPackets = false;
   private volatile boolean delayingIncoming;
   private volatile int consecutiveTransactionCount = 2;

   public PacketHandler() {
      super("PacketHandler", "PacketHandler", true, Color.red, Categorys.LATENCY);
      EventManager.getEventBus().subscribe(25, this, 2147483640);
      EventManager.getEventBus().subscribe(40, this);
   }

   @Override
   public void onEnable() {
   }

   @Override
   public void onDisable() {
   }

   @Override
   public void updateEventSubscriptions() {
   }

   @Override
   public void onTick() {
   }

   @Override
   public void onIncomingPacketDelay(EventPacketDelay event) {
      this.delayingIncoming = event.isDelayed() || event.getIncomingDelayMs() > 0;
   }

   public void enqueueIncomingPacket(EventPacketDelay event) {
      DelayedPacketEntry delayedPacketEntry = new DelayedPacketEntry(event.getPacket());
      this.incomingPacketQueue.add(delayedPacketEntry);
      if (fr.augustusfabric.diag.DiagMenus.isMenuPacket(event.getPacket())) {
         fr.augustusfabric.diag.DiagMenus.log("PacketHandler RETIENT " + event.getPacket().getClass().getSimpleName() + " (file " + this.incomingPacketQueue.size() + ")");
      }
      if (event.getPacket() instanceof PlayerRespawnS2CPacket) {
         this.flushAllIncomingPackets();
      }
   }

   public void enqueueOutgoingPacket(EventPacketDelay event) {
      this.outgoingPacketQueue.add(new DelayedOutboundPacket(event.getPacket(), null));
   }

   public boolean isDelayingIncoming() {
      return this.delayingIncoming;
   }

   public boolean hasQueuedOutgoingPackets() {
      return !this.outgoingPacketQueue.isEmpty();
   }

   public void flushAllIncomingPackets() {
      while (!this.incomingPacketQueue.isEmpty()) {
         this.processDelayedIncomingEntry((DelayedPacketEntry)this.incomingPacketQueue.poll());
      }
   }

   public void flushExpiredIncomingPackets(int n) {
      if (!this.incomingPacketQueue.isEmpty()) {
         LinkedBlockingQueue linkedBlockingQueue = Queues.newLinkedBlockingQueue();
         Iterator it = this.incomingPacketQueue.iterator();

         while (it.hasNext()) {
            DelayedPacketEntry delayedPacketEntry = (DelayedPacketEntry)it.next();
            if (delayedPacketEntry.isExpired(n)) {
               if (this.shouldHoldTransactionInMacroDelay(delayedPacketEntry.getPacket())) {
                  linkedBlockingQueue.add(delayedPacketEntry);
               } else {
                  while (!linkedBlockingQueue.isEmpty()) {
                     DelayedPacketEntry delayedPacketEntry2 = (DelayedPacketEntry)linkedBlockingQueue.poll();
                     this.processDelayedIncomingEntry(delayedPacketEntry2);
                     this.incomingPacketQueue.remove(delayedPacketEntry2);
                  }

                  this.processDelayedIncomingEntry(delayedPacketEntry);
                  it.remove();
               }
            }
         }
      }
   }

   public void flushIncomingUntilTargetRange(double d, LivingEntity entity) {
      LocalClientPlayerEntity thePlayer = mc.player;
      if (!this.incomingPacketQueue.isEmpty() && entity != null && thePlayer != null) {
         LinkedBlockingQueue linkedBlockingQueue = Queues.newLinkedBlockingQueue();
         Vec3d positionEyes = thePlayer.getEyePosition(1.0F);
         Iterator it = this.incomingPacketQueue.iterator();

         while (it.hasNext()) {
            DelayedPacketEntry delayedPacketEntry = (DelayedPacketEntry)it.next();
            Vec3d vec = this.getRecordedEntityPosForPacket(delayedPacketEntry.getPacket(), entity);
            if (vec == null) {
               linkedBlockingQueue.add(delayedPacketEntry);
            } else {
               if (!(positionEyes.distanceTo(RotationUtil.clampPointToBox(positionEyes, RotationUtil.createEntityBoxAt(entity, vec))) < d)) {
                  return;
               }

               while (!linkedBlockingQueue.isEmpty()) {
                  DelayedPacketEntry delayedPacketEntry2 = (DelayedPacketEntry)linkedBlockingQueue.poll();
                  this.processDelayedIncomingEntry(delayedPacketEntry2);
                  this.incomingPacketQueue.remove(delayedPacketEntry2);
               }

               this.processDelayedIncomingEntry(delayedPacketEntry);
               it.remove();
            }
         }
      }
   }

   private Vec3d getRecordedEntityPosForPacket(Packet packet, LivingEntity entity) {
      return this.extractEntityIdFromPacket(packet) != entity.getNetworkId() ? null : (Vec3d)entity.packetPositionMap.get(packet);
   }

   private int extractEntityIdFromPacket(Packet packet) {
      if (packet instanceof EntityMoveS2CPacket) {
         return ((EntityMoveS2CPacket)packet).getEntityId();
      } else {
         return packet instanceof EntityTeleportS2CPacket ? ((EntityTeleportS2CPacket)packet).getId() : -1;
      }
   }

   public boolean shouldHoldTransactionInMacroDelay(Packet packet) {
      boolean flag = !ClientManagers.moduleManager.packetHandler.macroDelayModes.getSelectedValue().equals("Sandwich");
      if (packet instanceof InventoryMenuConfirmS2CPacket) {
         this.consecutiveTransactionCount++;
         if (this.consecutiveTransactionCount >= 2) {
            flag = true;
         }
      }

      if (packet instanceof EntityMoveS2CPacket || packet instanceof EntityTeleportS2CPacket) {
         this.consecutiveTransactionCount = 0;
      }

      return flag
         && (packet instanceof InventoryMenuConfirmS2CPacket || packet instanceof KeepAliveS2CPacket || packet instanceof ResourcePackS2CPacket)
         && !ClientManagers.moduleManager.packetHandler.macroDelayModes.getSelectedValue().equals("None")
         && Minecraft.getInstance().player != null
         && Minecraft.getInstance().player.ticks > 5;
   }

   private void processDelayedIncomingEntry(DelayedPacketEntry delayedPacketEntry) {
      if (delayedPacketEntry != null) {
         Packet packet = delayedPacketEntry.getPacket();
         if (fr.augustusfabric.diag.DiagMenus.isMenuPacket(packet)) {
            fr.augustusfabric.diag.DiagMenus.log("PacketHandler RELÂCHE " + packet.getClass().getSimpleName());
         }

         try {
            if (!(packet instanceof PacketFlushMarker)) {
               packet.handle(mc.getNetworkHandler().getConnection().getListener());
               this.cleanupTrackedEntityPacket(packet);
            }
         } catch (Exception var4) {
         }
      }
   }

   public void cleanupTrackedEntityPacket(Packet packet) {
      if (mc.world != null && (packet instanceof EntityMoveS2CPacket || packet instanceof EntityTeleportS2CPacket)) {
         PacketUtils.runOnMainThreadImmediate(() -> {
            if (mc.world != null) {
               Entity entity;
               if (packet instanceof EntityMoveS2CPacket) {
                  entity = mc.world.getEntity(((EntityMoveS2CPacket)packet).getEntityId());
               } else {
                  entity = mc.world.getEntity(((EntityTeleportS2CPacket)packet).getId());
               }

               if (entity instanceof LivingEntity) {
                  ((LivingEntity)entity).packetPositionMap.remove(packet);
               }
            }
         });
      }
   }

   public void flushAllOutgoingPackets(Queue queue, ReentrantReadWriteLock reentrantReadWriteLock) {
      reentrantReadWriteLock.writeLock().lock();

      DelayedOutboundPacket packet;
      while ((packet = (DelayedOutboundPacket)this.outgoingPacketQueue.poll()) != null) {
         queue.add(packet.toInboundHandlerTuple());
      }

      reentrantReadWriteLock.writeLock().unlock();
   }

   public void flushExpiredOutgoingPackets(EventPacketDelay event, int n) {
      if (!this.outgoingPacketQueue.isEmpty()) {
         event.getQueueLock().writeLock().lock();
         Iterator it = this.outgoingPacketQueue.iterator();

         while (it.hasNext()) {
            DelayedOutboundPacket packet = (DelayedOutboundPacket)it.next();
            if (packet.isExpired(n)) {
               event.getOutboundQueue().add(packet.toInboundHandlerTuple());
               it.remove();
            }
         }

         event.getQueueLock().writeLock().unlock();
      }
   }

   public boolean shouldDelayIncomingPacket(Packet packet) {
      if (this.pingFix.getValue() && packet instanceof KeepAliveS2CPacket) {
         return false;
      } else if (!this.realTimeDamage.getValue()
         || !(packet instanceof EntityEventS2CPacket) && !(packet instanceof PlayerHealthS2CPacket) && !(packet instanceof SoundEventS2CPacket)) {
         PacketHandlerPacketOption option = (PacketHandlerPacketOption)INCOMING_DELAY_OPTIONS.get(packet.getClass());
         return option != null ? PacketHandlerPacketOption.isOptionSelected(option) : packet instanceof PacketFlushMarker;
      } else {
         return false;
      }
   }

   public boolean shouldDelayOutgoingPacket(Packet packet) {
      if (this.pingFix.getValue() && packet instanceof KeepAliveC2SPacket) {
         return false;
      }

      PacketHandlerPacketOption option = (PacketHandlerPacketOption)OUTGOING_DELAY_OPTIONS.get(packet.getClass());
      return option != null ? PacketHandlerPacketOption.isOptionSelected(option) : packet instanceof PacketFlushMarker;
   }

   public boolean shouldAbortIncomingDelay(Packet packet) {
      if (packet instanceof PlayerRespawnS2CPacket) {
         return true;
      }

      PacketHandlerPacketOption option = (PacketHandlerPacketOption)INCOMING_ABORT_OPTIONS.get(packet.getClass());
      return option != null ? PacketHandlerPacketOption.isOptionSelected(option) : packet instanceof PacketFlushMarker;
   }

   public boolean shouldAbortOutgoingDelay(Packet packet) {
      PacketHandlerPacketOption option = (PacketHandlerPacketOption)OUTGOING_ABORT_OPTIONS.get(packet.getClass());
      return option != null ? PacketHandlerPacketOption.isOptionSelected(option) : packet instanceof PacketFlushMarker;
   }

   public synchronized boolean isFlushingPackets() {
      return this.flushingPackets;
   }

   public synchronized void setFlushingPackets(boolean flag) {
      this.flushingPackets = flag;
   }

   public boolean isWorldAndPlayerReady() {
      return Minecraft.getInstance() != null
         && Minecraft.getInstance().world != null
         && Minecraft.getInstance().player != null
         && Minecraft.getInstance().player.ticks > 5;
   }

   private static void registerIncomingPacketOptions(Map map) {
      putPacketOption(map, new PacketHandlerPacketOption("S00PacketKeepAlive", KeepAliveS2CPacket.class));
      putPacketOption(map, new PacketHandlerPacketOption("S01PacketJoinGame", LoginS2CPacket.class));
      putPacketOption(map, new PacketHandlerPacketOption("S02PacketChat", ChatMessageS2CPacket.class));
      putPacketOption(map, new PacketHandlerPacketOption("S03PacketTimeUpdate", WorldTimeS2CPacket.class));
      putPacketOption(map, new PacketHandlerPacketOption("S04PacketEntityEquipment", EntityEquipmentS2CPacket.class));
      putPacketOption(map, new PacketHandlerPacketOption("S05PacketSpawnPosition", SpawnPointS2CPacket.class));
      putPacketOption(map, new PacketHandlerPacketOption("S06PacketUpdateHealth", PlayerHealthS2CPacket.class));
      putPacketOption(map, new PacketHandlerPacketOption("S07PacketRespawn", PlayerRespawnS2CPacket.class));
      putPacketOption(map, new PacketHandlerPacketOption("S08PacketPlayerPosLook", PlayerMoveS2CPacket.class));
      putPacketOption(map, new PacketHandlerPacketOption("S09PacketHeldItemChange", SelectSlotS2CPacket.class));
      putPacketOption(map, new PacketHandlerPacketOption("S0APacketUseBed", PlayerSleepS2CPacket.class));
      putPacketOption(map, new PacketHandlerPacketOption("S0BPacketAnimation", EntityAnimationS2CPacket.class));
      putPacketOption(map, new PacketHandlerPacketOption("S0CPacketSpawnPlayer", AddPlayerS2CPacket.class));
      putPacketOption(map, new PacketHandlerPacketOption("S0DPacketCollectItem", EntityPickupS2CPacket.class));
      putPacketOption(map, new PacketHandlerPacketOption("S0EPacketSpawnObject", AddEntityS2CPacket.class));
      putPacketOption(map, new PacketHandlerPacketOption("S0FPacketSpawnMob", AddMobS2CPacket.class));
      putPacketOption(map, new PacketHandlerPacketOption("S10PacketSpawnPainting", AddPaintingS2CPacket.class));
      putPacketOption(map, new PacketHandlerPacketOption("S11PacketSpawnExperienceOrb", AddExperienceOrbS2CPacket.class));
      putPacketOption(map, new PacketHandlerPacketOption("S12PacketEntityVelocity", EntityVelocityS2CPacket.class));
      putPacketOption(map, new PacketHandlerPacketOption("S13PacketDestroyEntities", RemoveEntitiesS2CPacket.class));
      putPacketOption(map, new PacketHandlerPacketOption("S14PacketEntity", EntityMoveS2CPacket.class));
      putPacketOption(map, new PacketHandlerPacketOption("S15PacketEntityRelMove", Position.class));
      putPacketOption(map, new PacketHandlerPacketOption("S16PacketEntityLook", Angles.class));
      putPacketOption(map, new PacketHandlerPacketOption("S17PacketEntityLookMove", PositionAndAngles.class));
      putPacketOption(map, new PacketHandlerPacketOption("S18PacketEntityTeleport", EntityTeleportS2CPacket.class));
      putPacketOption(map, new PacketHandlerPacketOption("S19PacketEntityHeadLook", EntityHeadAnglesS2CPacket.class));
      putPacketOption(map, new PacketHandlerPacketOption("S19PacketEntityStatus", EntityEventS2CPacket.class));
      putPacketOption(map, new PacketHandlerPacketOption("S1BPacketEntityAttach", AttachEntityS2CPacket.class));
      putPacketOption(map, new PacketHandlerPacketOption("S1CPacketEntityMetadata", EntityDataS2CPacket.class));
      putPacketOption(map, new PacketHandlerPacketOption("S1DPacketEntityEffect", EntityStatusEffectS2CPacket.class));
      putPacketOption(map, new PacketHandlerPacketOption("S1EPacketRemoveEntityEffect", EntityRemoveStatusEffectS2CPacket.class));
      putPacketOption(map, new PacketHandlerPacketOption("S1FPacketSetExperience", PlayerXpS2CPacket.class));
      putPacketOption(map, new PacketHandlerPacketOption("S20PacketEntityProperties", EntityAttributesS2CPacket.class));
      putPacketOption(map, new PacketHandlerPacketOption("S21PacketChunkData", WorldChunkS2CPacket.class));
      putPacketOption(map, new PacketHandlerPacketOption("S22PacketMultiBlockChange", BlocksUpdateS2CPacket.class));
      putPacketOption(map, new PacketHandlerPacketOption("S23PacketBlockChange", BlockUpdateS2CPacket.class));
      putPacketOption(map, new PacketHandlerPacketOption("S24PacketBlockAction", BlockEventS2CPacket.class));
      putPacketOption(map, new PacketHandlerPacketOption("S25PacketBlockBreakAnim", BlockMiningProgressS2CPacket.class));
      putPacketOption(map, new PacketHandlerPacketOption("S26PacketMapChunkBulk", WorldChunksS2CPacket.class));
      putPacketOption(map, new PacketHandlerPacketOption("S27PacketExplosion", ExplosionS2CPacket.class));
      putPacketOption(map, new PacketHandlerPacketOption("S28PacketEffect", WorldEventS2CPacket.class));
      putPacketOption(map, new PacketHandlerPacketOption("S29PacketSoundEffect", SoundEventS2CPacket.class));
      putPacketOption(map, new PacketHandlerPacketOption("S2APacketParticles", ParticleS2CPacket.class));
      putPacketOption(map, new PacketHandlerPacketOption("S2BPacketChangeGameState", GameEventS2CPacket.class));
      putPacketOption(map, new PacketHandlerPacketOption("S2CPacketSpawnGlobalEntity", AddGlobalEntityS2CPacket.class));
      putPacketOption(map, new PacketHandlerPacketOption("S2DPacketOpenWindow", OpenInventoryMenuS2CPacket.class));
      putPacketOption(map, new PacketHandlerPacketOption("S2EPacketCloseWindow", CloseInventoryMenuS2CPacket.class));
      putPacketOption(map, new PacketHandlerPacketOption("S2FPacketSetSlot", InventoryMenuSlotContentS2CPacket.class));
      putPacketOption(map, new PacketHandlerPacketOption("S30PacketWindowItems", InventoryMenuContentS2CPacket.class));
      putPacketOption(map, new PacketHandlerPacketOption("S31PacketWindowProperty", InventoryMenuDataS2CPacket.class));
      putPacketOption(map, new PacketHandlerPacketOption("S32PacketConfirmTransaction", InventoryMenuConfirmS2CPacket.class));
      putPacketOption(map, new PacketHandlerPacketOption("S33PacketUpdateSign", SignUpdateS2CPacket.class));
      putPacketOption(map, new PacketHandlerPacketOption("S34PacketMaps", MapDataS2CPacket.class));
      putPacketOption(map, new PacketHandlerPacketOption("S35PacketUpdateTileEntity", BlockEntityUpdateS2CPacket.class));
      putPacketOption(map, new PacketHandlerPacketOption("S36PacketSignEditorOpen", OpenSignEditorS2CPacket.class));
      putPacketOption(map, new PacketHandlerPacketOption("S37PacketStatistics", StatsS2CPacket.class));
      putPacketOption(map, new PacketHandlerPacketOption("S38PacketPlayerListItem", PlayerInfoS2CPacket.class));
      putPacketOption(map, new PacketHandlerPacketOption("S39PacketPlayerAbilities", PlayerAbilitiesS2CPacket.class));
      putPacketOption(map, new PacketHandlerPacketOption("S3APacketTabComplete", CommandSuggestionsS2CPacket.class));
      putPacketOption(map, new PacketHandlerPacketOption("S3BPacketScoreboardObjective", ScoreboardObjectiveS2CPacket.class));
      putPacketOption(map, new PacketHandlerPacketOption("S3CPacketUpdateScore", ScoreboardScoreS2CPacket.class));
      putPacketOption(map, new PacketHandlerPacketOption("S3DPacketDisplayScoreboard", ScoreboardDisplayS2CPacket.class));
      putPacketOption(map, new PacketHandlerPacketOption("S3EPacketTeams", TeamS2CPacket.class));
      putPacketOption(map, new PacketHandlerPacketOption("S3FPacketCustomPayload", CustomPayloadS2CPacket.class));
      putPacketOption(map, new PacketHandlerPacketOption("S40PacketDisconnect", DisconnectS2CPacket.class));
      putPacketOption(map, new PacketHandlerPacketOption("S41PacketServerDifficulty", DifficultyS2CPacket.class));
      putPacketOption(map, new PacketHandlerPacketOption("S42PacketCombatEvent", PlayerCombatS2CPacket.class));
      putPacketOption(map, new PacketHandlerPacketOption("S43PacketCamera", CameraS2CPacket.class));
      putPacketOption(map, new PacketHandlerPacketOption("S44PacketWorldBorder", WorldBorderS2CPacket.class));
      putPacketOption(map, new PacketHandlerPacketOption("S45PacketTitle", TitlesS2CPacket.class));
      putPacketOption(map, new PacketHandlerPacketOption("S46PacketSetCompressionLevel", CompressionThresholdS2CPacket.class));
      putPacketOption(map, new PacketHandlerPacketOption("S47PacketPlayerListHeaderFooter", TabListS2CPacket.class));
      putPacketOption(map, new PacketHandlerPacketOption("S48PacketResourcePackSend", ResourcePackS2CPacket.class));
      putPacketOption(map, new PacketHandlerPacketOption("S49PacketUpdateEntityNBT", EntitySyncS2CPacket.class));
   }

   private static void registerOutgoingPacketOptions(Map map) {
      putPacketOption(map, new PacketHandlerPacketOption("C00PacketKeepAlive", KeepAliveC2SPacket.class));
      putPacketOption(map, new PacketHandlerPacketOption("C01PacketChatMessage", ChatMessageC2SPacket.class));
      putPacketOption(map, new PacketHandlerPacketOption("C02PacketUseEntity", PlayerInteractEntityC2SPacket.class));
      putPacketOption(map, new PacketHandlerPacketOption("C03PacketPlayer", PlayerMoveC2SPacket.class));
      putPacketOption(map, new PacketHandlerPacketOption("C04PacketPlayerPosition", net.minecraft.network.packet.c2s.play.PlayerMoveC2SPacket.Position.class));
      putPacketOption(map, new PacketHandlerPacketOption("C05PacketPlayerLook", net.minecraft.network.packet.c2s.play.PlayerMoveC2SPacket.Angles.class));
      putPacketOption(
         map, new PacketHandlerPacketOption("C06PacketPlayerPosLook", net.minecraft.network.packet.c2s.play.PlayerMoveC2SPacket.PositionAndAngles.class)
      );
      putPacketOption(map, new PacketHandlerPacketOption("C07PacketPlayerDigging", PlayerHandActionC2SPacket.class));
      putPacketOption(map, new PacketHandlerPacketOption("C08PacketPlayerBlockPlacement", PlayerUseC2SPacket.class));
      putPacketOption(map, new PacketHandlerPacketOption("C09PacketHeldItemChange", SelectSlotC2SPacket.class));
      putPacketOption(map, new PacketHandlerPacketOption("C0APacketAnimation", ArmSwingC2SPacket.class));
      putPacketOption(map, new PacketHandlerPacketOption("C0BPacketEntityAction", PlayerMovementActionC2SPacket.class));
      putPacketOption(map, new PacketHandlerPacketOption("C0CPacketInput", PlayerInputC2SPacket.class));
      putPacketOption(map, new PacketHandlerPacketOption("C0DPacketCloseWindow", CloseInventoryMenuC2SPacket.class));
      putPacketOption(map, new PacketHandlerPacketOption("C0EPacketClickWindow", InventoryMenuClickSlotC2SPacket.class));
      putPacketOption(map, new PacketHandlerPacketOption("C0FPacketConfirmTransaction", InventoryMenuConfirmC2SPacket.class));
      putPacketOption(map, new PacketHandlerPacketOption("C10PacketCreativeInventoryAction", CreativeMenuSlotC2SPacket.class));
      putPacketOption(map, new PacketHandlerPacketOption("C11PacketEnchantItem", MenuClickButtonC2SPacket.class));
      putPacketOption(map, new PacketHandlerPacketOption("C12PacketUpdateSign", SignUpdateC2SPacket.class));
      putPacketOption(map, new PacketHandlerPacketOption("C13PacketPlayerAbilities", PlayerAbilitiesC2SPacket.class));
      putPacketOption(map, new PacketHandlerPacketOption("C14PacketTabComplete", CommandSuggestionsC2SPacket.class));
      putPacketOption(map, new PacketHandlerPacketOption("C15PacketClientSettings", ClientSettingsC2SPacket.class));
      putPacketOption(map, new PacketHandlerPacketOption("C16PacketClientStatus", ClientStatusC2SPacket.class));
      putPacketOption(map, new PacketHandlerPacketOption("C17PacketCustomPayload", CustomPayloadC2SPacket.class));
      putPacketOption(map, new PacketHandlerPacketOption("C18PacketSpectate", PlayerSpectateC2SPacket.class));
      putPacketOption(map, new PacketHandlerPacketOption("C19PacketResourcePackStatus", ResourcePackC2SPacket.class));
      putPacketOption(map, new PacketHandlerPacketOption("CAnimateHandPacket", C0APacketSwingHand.class));
      putPacketOption(map, new PacketHandlerPacketOption("CPacketPlayerTryUseItemOnBlock", CPacketPlayerTryUseItemOnBlock.class));
   }

   private static void putPacketOption(Map map, PacketHandlerPacketOption option) {
      map.put(PacketHandlerPacketOption.getPacketClass(option), option);
   }

   private static PacketHandlerPacketOption[] sortedPacketOptions(Map map) {
      return Arrays.stream((PacketHandlerPacketOption[])map.values().toArray(new PacketHandlerPacketOption[0]))
         .sorted(Comparator.comparing(PacketHandlerPacketOption::getName))
         .toArray(PacketHandlerPacketOption[]::new);
   }

   static {
      registerIncomingPacketOptions(INCOMING_DELAY_OPTIONS);
      registerIncomingPacketOptions(INCOMING_ABORT_OPTIONS);
      registerOutgoingPacketOptions(OUTGOING_DELAY_OPTIONS);
      registerOutgoingPacketOptions(OUTGOING_ABORT_OPTIONS);
   }
}
