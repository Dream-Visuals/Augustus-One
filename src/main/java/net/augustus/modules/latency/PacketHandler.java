package net.augustus.modules.latency;

import com.google.common.collect.Queues;
import fr.augustusfabric.added.PacketUtilsStatics;
import fr.augustusfabric.added.cls.network.play.client.CPacketPlayerTryUseItemOnBlock;
import fr.augustusfabric.diag.DiagMenus;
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
import net.minecraft.unmapped.C_01281220;
import net.minecraft.unmapped.C_01827895;
import net.minecraft.unmapped.C_03408293;
import net.minecraft.unmapped.C_03562565;
import net.minecraft.unmapped.C_03836274;
import net.minecraft.unmapped.C_04411667;
import net.minecraft.unmapped.C_04694721;
import net.minecraft.unmapped.C_05062620;
import net.minecraft.unmapped.C_07273679;
import net.minecraft.unmapped.C_10010951;
import net.minecraft.unmapped.C_10517052;
import net.minecraft.unmapped.C_10931475;
import net.minecraft.unmapped.C_11134548;
import net.minecraft.unmapped.C_13347427;
import net.minecraft.unmapped.C_14614014;
import net.minecraft.unmapped.C_16198061;
import net.minecraft.unmapped.C_17555991;
import net.minecraft.unmapped.C_18608044;
import net.minecraft.unmapped.C_18902094;
import net.minecraft.unmapped.C_19596493;
import net.minecraft.unmapped.C_20099658;
import net.minecraft.unmapped.C_20396934;
import net.minecraft.unmapped.C_21412062;
import net.minecraft.unmapped.C_21829382;
import net.minecraft.unmapped.C_23223837;
import net.minecraft.unmapped.C_23459903;
import net.minecraft.unmapped.C_24802826;
import net.minecraft.unmapped.C_24866764;
import net.minecraft.unmapped.C_26036426;
import net.minecraft.unmapped.C_26792765;
import net.minecraft.unmapped.C_27747732;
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
import net.minecraft.unmapped.C_39385348;
import net.minecraft.unmapped.C_40940240;
import net.minecraft.unmapped.C_42232651;
import net.minecraft.unmapped.C_42699272;
import net.minecraft.unmapped.C_43177000;
import net.minecraft.unmapped.C_43232316;
import net.minecraft.unmapped.C_43606595;
import net.minecraft.unmapped.C_44230573;
import net.minecraft.unmapped.C_44609773;
import net.minecraft.unmapped.C_44929569;
import net.minecraft.unmapped.C_45678716;
import net.minecraft.unmapped.C_47185453;
import net.minecraft.unmapped.C_47909326;
import net.minecraft.unmapped.C_48105049;
import net.minecraft.unmapped.C_48216712;
import net.minecraft.unmapped.C_48841935;
import net.minecraft.unmapped.C_48895263;
import net.minecraft.unmapped.C_49472060;
import net.minecraft.unmapped.C_49919963;
import net.minecraft.unmapped.C_52156807;
import net.minecraft.unmapped.C_53729405;
import net.minecraft.unmapped.C_54246344;
import net.minecraft.unmapped.C_55598986;
import net.minecraft.unmapped.C_57778754;
import net.minecraft.unmapped.C_59311987;
import net.minecraft.unmapped.C_61522066;
import net.minecraft.unmapped.C_62858513;
import net.minecraft.unmapped.C_62933986;
import net.minecraft.unmapped.C_64282894;
import net.minecraft.unmapped.C_65195890;
import net.minecraft.unmapped.C_67358769;
import net.minecraft.unmapped.C_68445866;
import net.minecraft.unmapped.C_70193960;
import net.minecraft.unmapped.C_70759607;
import net.minecraft.unmapped.C_74425583;
import net.minecraft.unmapped.C_74445000;
import net.minecraft.unmapped.C_75007057;
import net.minecraft.unmapped.C_75191757;
import net.minecraft.unmapped.C_77048244;
import net.minecraft.unmapped.C_77068734;
import net.minecraft.unmapped.C_78726810;
import net.minecraft.unmapped.C_78776045;
import net.minecraft.unmapped.C_80703883;
import net.minecraft.unmapped.C_81132206;
import net.minecraft.unmapped.C_84972798;
import net.minecraft.unmapped.C_88033048;
import net.minecraft.unmapped.C_89634238;
import net.minecraft.unmapped.C_89996999;
import net.minecraft.unmapped.C_91575016;
import net.minecraft.unmapped.C_92666871;
import net.minecraft.unmapped.C_94584382;
import net.minecraft.unmapped.C_94816707;
import net.minecraft.unmapped.C_96114107;
import net.minecraft.unmapped.C_96959155;
import net.minecraft.unmapped.C_97598839;
import net.minecraft.unmapped.C_97680019;
import net.minecraft.unmapped.C_98608386;
import net.minecraft.unmapped.C_20099658.C_04602016;
import net.minecraft.unmapped.C_20099658.C_12465969;
import net.minecraft.unmapped.C_20099658.C_80598010;
import net.minecraft.unmapped.C_48216712.C_26678328;
import net.minecraft.unmapped.C_48216712.C_47499961;
import net.minecraft.unmapped.C_48216712.C_86577839;

public class PacketHandler extends Module implements PacketDelayListener, TickListener {
   private static final Map<Class, PacketHandlerPacketOption> INCOMING_DELAY_OPTIONS = new HashMap();
   private static final Map<Class, PacketHandlerPacketOption> INCOMING_ABORT_OPTIONS = new HashMap();
   private static final Map<Class, PacketHandlerPacketOption> OUTGOING_DELAY_OPTIONS = new HashMap();
   private static final Map<Class, PacketHandlerPacketOption> OUTGOING_ABORT_OPTIONS = new HashMap();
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
      if (DiagMenus.isMenuPacket(event.getPacket())) {
         DiagMenus.log("PacketHandler RETIENT " + event.getPacket().getClass().getSimpleName() + " (file " + this.incomingPacketQueue.size() + ")");
      }

      if (event.getPacket() instanceof C_04694721) {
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

   public void flushIncomingUntilTargetRange(double d, C_74425583 entity) {
      C_57778754 thePlayer = mc.f_28396371;
      if (!this.incomingPacketQueue.isEmpty() && entity != null && thePlayer != null) {
         LinkedBlockingQueue linkedBlockingQueue = Queues.newLinkedBlockingQueue();
         C_94584382 positionEyes = thePlayer.m_53162711(1.0F);
         Iterator it = this.incomingPacketQueue.iterator();

         while (it.hasNext()) {
            DelayedPacketEntry delayedPacketEntry = (DelayedPacketEntry)it.next();
            C_94584382 vec = this.getRecordedEntityPosForPacket(delayedPacketEntry.getPacket(), entity);
            if (vec == null) {
               linkedBlockingQueue.add(delayedPacketEntry);
            } else {
               if (!(positionEyes.m_74339345(RotationUtil.clampPointToBox(positionEyes, RotationUtil.createEntityBoxAt(entity, vec))) < d)) {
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

   private C_94584382 getRecordedEntityPosForPacket(C_03562565 packet, C_74425583 entity) {
      return this.extractEntityIdFromPacket(packet) != entity.m_27036738() ? null : (C_94584382)entity.packetPositionMap.get(packet);
   }

   private int extractEntityIdFromPacket(C_03562565 packet) {
      if (packet instanceof C_48216712) {
         return ((C_48216712)packet).getEntityId();
      } else {
         return packet instanceof C_14614014 ? ((C_14614014)packet).m_55292927() : -1;
      }
   }

   public boolean shouldHoldTransactionInMacroDelay(C_03562565 packet) {
      boolean flag = !ClientManagers.moduleManager.packetHandler.macroDelayModes.getSelectedValue().equals("Sandwich");
      if (packet instanceof C_31847740) {
         this.consecutiveTransactionCount++;
         if (this.consecutiveTransactionCount >= 2) {
            flag = true;
         }
      }

      if (packet instanceof C_48216712 || packet instanceof C_14614014) {
         this.consecutiveTransactionCount = 0;
      }

      return flag
         && (packet instanceof C_31847740 || packet instanceof C_26036426 || packet instanceof C_89996999)
         && !ClientManagers.moduleManager.packetHandler.macroDelayModes.getSelectedValue().equals("None")
         && Minecraft.m_20213497().f_28396371 != null
         && Minecraft.m_20213497().f_28396371.f_41909716 > 5;
   }

   private void processDelayedIncomingEntry(DelayedPacketEntry delayedPacketEntry) {
      if (delayedPacketEntry != null) {
         C_03562565 packet = delayedPacketEntry.getPacket();
         if (DiagMenus.isMenuPacket(packet)) {
            DiagMenus.log("PacketHandler RELÂCHE " + packet.getClass().getSimpleName());
         }

         try {
            if (!(packet instanceof PacketFlushMarker)) {
               packet.m_04853589(mc.m_55181026().m_35397109().m_00769931());
               this.cleanupTrackedEntityPacket(packet);
            }
         } catch (Exception e) {
         }
      }
   }

   public void cleanupTrackedEntityPacket(C_03562565 packet) {
      if (mc.f_26407825 != null && (packet instanceof C_48216712 || packet instanceof C_14614014)) {
         PacketUtilsStatics.runOnMainThreadImmediate(() -> {
            if (mc.f_26407825 != null) {
               C_42232651 entity;
               if (packet instanceof C_48216712) {
                  entity = mc.f_26407825.m_99124674(((C_48216712)packet).getEntityId());
               } else {
                  entity = mc.f_26407825.m_99124674(((C_14614014)packet).m_55292927());
               }

               if (entity instanceof C_74425583) {
                  ((C_74425583)entity).packetPositionMap.remove(packet);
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

   public boolean shouldDelayIncomingPacket(C_03562565 packet) {
      if (this.pingFix.getValue() && packet instanceof C_26036426) {
         return false;
      } else if (!this.realTimeDamage.getValue() || !(packet instanceof C_11134548) && !(packet instanceof C_65195890) && !(packet instanceof C_81132206)) {
         PacketHandlerPacketOption option = (PacketHandlerPacketOption)INCOMING_DELAY_OPTIONS.get(packet.getClass());
         return option != null ? PacketHandlerPacketOption.isOptionSelected(option) : packet instanceof PacketFlushMarker;
      } else {
         return false;
      }
   }

   public boolean shouldDelayOutgoingPacket(C_03562565 packet) {
      if (this.pingFix.getValue() && packet instanceof C_40940240) {
         return false;
      } else {
         PacketHandlerPacketOption option = (PacketHandlerPacketOption)OUTGOING_DELAY_OPTIONS.get(packet.getClass());
         return option != null ? PacketHandlerPacketOption.isOptionSelected(option) : packet instanceof PacketFlushMarker;
      }
   }

   public boolean shouldAbortIncomingDelay(C_03562565 packet) {
      if (packet instanceof C_04694721) {
         return true;
      } else {
         PacketHandlerPacketOption option = (PacketHandlerPacketOption)INCOMING_ABORT_OPTIONS.get(packet.getClass());
         return option != null ? PacketHandlerPacketOption.isOptionSelected(option) : packet instanceof PacketFlushMarker;
      }
   }

   public boolean shouldAbortOutgoingDelay(C_03562565 packet) {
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
      return Minecraft.m_20213497() != null
         && Minecraft.m_20213497().f_26407825 != null
         && Minecraft.m_20213497().f_28396371 != null
         && Minecraft.m_20213497().f_28396371.f_41909716 > 5;
   }

   private static void registerIncomingPacketOptions(Map<Class, PacketHandlerPacketOption> map) {
      putPacketOption(map, new PacketHandlerPacketOption("S00PacketKeepAlive", C_26036426.class));
      putPacketOption(map, new PacketHandlerPacketOption("S01PacketJoinGame", C_47909326.class));
      putPacketOption(map, new PacketHandlerPacketOption("S02PacketChat", C_47185453.class));
      putPacketOption(map, new PacketHandlerPacketOption("S03PacketTimeUpdate", C_23459903.class));
      putPacketOption(map, new PacketHandlerPacketOption("S04PacketEntityEquipment", C_21829382.class));
      putPacketOption(map, new PacketHandlerPacketOption("S05PacketSpawnPosition", C_91575016.class));
      putPacketOption(map, new PacketHandlerPacketOption("S06PacketUpdateHealth", C_65195890.class));
      putPacketOption(map, new PacketHandlerPacketOption("S07PacketRespawn", C_04694721.class));
      putPacketOption(map, new PacketHandlerPacketOption("S08PacketPlayerPosLook", C_24866764.class));
      putPacketOption(map, new PacketHandlerPacketOption("S09PacketHeldItemChange", C_62933986.class));
      putPacketOption(map, new PacketHandlerPacketOption("S0APacketUseBed", C_29515286.class));
      putPacketOption(map, new PacketHandlerPacketOption("S0BPacketAnimation", C_44929569.class));
      putPacketOption(map, new PacketHandlerPacketOption("S0CPacketSpawnPlayer", C_18608044.class));
      putPacketOption(map, new PacketHandlerPacketOption("S0DPacketCollectItem", C_70193960.class));
      putPacketOption(map, new PacketHandlerPacketOption("S0EPacketSpawnObject", C_03408293.class));
      putPacketOption(map, new PacketHandlerPacketOption("S0FPacketSpawnMob", C_78776045.class));
      putPacketOption(map, new PacketHandlerPacketOption("S10PacketSpawnPainting", C_35509806.class));
      putPacketOption(map, new PacketHandlerPacketOption("S11PacketSpawnExperienceOrb", C_75007057.class));
      putPacketOption(map, new PacketHandlerPacketOption("S12PacketEntityVelocity", C_27971442.class));
      putPacketOption(map, new PacketHandlerPacketOption("S13PacketDestroyEntities", C_97598839.class));
      putPacketOption(map, new PacketHandlerPacketOption("S14PacketEntity", C_48216712.class));
      putPacketOption(map, new PacketHandlerPacketOption("S15PacketEntityRelMove", C_47499961.class));
      putPacketOption(map, new PacketHandlerPacketOption("S16PacketEntityLook", C_26678328.class));
      putPacketOption(map, new PacketHandlerPacketOption("S17PacketEntityLookMove", C_86577839.class));
      putPacketOption(map, new PacketHandlerPacketOption("S18PacketEntityTeleport", C_14614014.class));
      putPacketOption(map, new PacketHandlerPacketOption("S19PacketEntityHeadLook", C_10010951.class));
      putPacketOption(map, new PacketHandlerPacketOption("S19PacketEntityStatus", C_11134548.class));
      putPacketOption(map, new PacketHandlerPacketOption("S1BPacketEntityAttach", C_37334942.class));
      putPacketOption(map, new PacketHandlerPacketOption("S1CPacketEntityMetadata", C_42699272.class));
      putPacketOption(map, new PacketHandlerPacketOption("S1DPacketEntityEffect", C_26792765.class));
      putPacketOption(map, new PacketHandlerPacketOption("S1EPacketRemoveEntityEffect", C_89634238.class));
      putPacketOption(map, new PacketHandlerPacketOption("S1FPacketSetExperience", C_23223837.class));
      putPacketOption(map, new PacketHandlerPacketOption("S20PacketEntityProperties", C_28545193.class));
      putPacketOption(map, new PacketHandlerPacketOption("S21PacketChunkData", C_62858513.class));
      putPacketOption(map, new PacketHandlerPacketOption("S22PacketMultiBlockChange", C_36877109.class));
      putPacketOption(map, new PacketHandlerPacketOption("S23PacketBlockChange", C_92666871.class));
      putPacketOption(map, new PacketHandlerPacketOption("S24PacketBlockAction", C_49472060.class));
      putPacketOption(map, new PacketHandlerPacketOption("S25PacketBlockBreakAnim", C_01281220.class));
      putPacketOption(map, new PacketHandlerPacketOption("S26PacketMapChunkBulk", C_96114107.class));
      putPacketOption(map, new PacketHandlerPacketOption("S27PacketExplosion", C_04411667.class));
      putPacketOption(map, new PacketHandlerPacketOption("S28PacketEffect", C_20396934.class));
      putPacketOption(map, new PacketHandlerPacketOption("S29PacketSoundEffect", C_81132206.class));
      putPacketOption(map, new PacketHandlerPacketOption("S2APacketParticles", C_53729405.class));
      putPacketOption(map, new PacketHandlerPacketOption("S2BPacketChangeGameState", C_35876374.class));
      putPacketOption(map, new PacketHandlerPacketOption("S2CPacketSpawnGlobalEntity", C_55598986.class));
      putPacketOption(map, new PacketHandlerPacketOption("S2DPacketOpenWindow", C_37565076.class));
      putPacketOption(map, new PacketHandlerPacketOption("S2EPacketCloseWindow", C_43177000.class));
      putPacketOption(map, new PacketHandlerPacketOption("S2FPacketSetSlot", C_75191757.class));
      putPacketOption(map, new PacketHandlerPacketOption("S30PacketWindowItems", C_78726810.class));
      putPacketOption(map, new PacketHandlerPacketOption("S31PacketWindowProperty", C_84972798.class));
      putPacketOption(map, new PacketHandlerPacketOption("S32PacketConfirmTransaction", C_31847740.class));
      putPacketOption(map, new PacketHandlerPacketOption("S33PacketUpdateSign", C_64282894.class));
      putPacketOption(map, new PacketHandlerPacketOption("S34PacketMaps", C_17555991.class));
      putPacketOption(map, new PacketHandlerPacketOption("S35PacketUpdateTileEntity", C_01827895.class));
      putPacketOption(map, new PacketHandlerPacketOption("S36PacketSignEditorOpen", C_54246344.class));
      putPacketOption(map, new PacketHandlerPacketOption("S37PacketStatistics", C_49919963.class));
      putPacketOption(map, new PacketHandlerPacketOption("S38PacketPlayerListItem", C_70759607.class));
      putPacketOption(map, new PacketHandlerPacketOption("S39PacketPlayerAbilities", C_52156807.class));
      putPacketOption(map, new PacketHandlerPacketOption("S3APacketTabComplete", C_24802826.class));
      putPacketOption(map, new PacketHandlerPacketOption("S3BPacketScoreboardObjective", C_34303511.class));
      putPacketOption(map, new PacketHandlerPacketOption("S3CPacketUpdateScore", C_61522066.class));
      putPacketOption(map, new PacketHandlerPacketOption("S3DPacketDisplayScoreboard", C_37218927.class));
      putPacketOption(map, new PacketHandlerPacketOption("S3EPacketTeams", C_05062620.class));
      putPacketOption(map, new PacketHandlerPacketOption("S3FPacketCustomPayload", C_96959155.class));
      putPacketOption(map, new PacketHandlerPacketOption("S40PacketDisconnect", C_67358769.class));
      putPacketOption(map, new PacketHandlerPacketOption("S41PacketServerDifficulty", C_48841935.class));
      putPacketOption(map, new PacketHandlerPacketOption("S42PacketCombatEvent", C_44609773.class));
      putPacketOption(map, new PacketHandlerPacketOption("S43PacketCamera", C_43606595.class));
      putPacketOption(map, new PacketHandlerPacketOption("S44PacketWorldBorder", C_68445866.class));
      putPacketOption(map, new PacketHandlerPacketOption("S45PacketTitle", C_10931475.class));
      putPacketOption(map, new PacketHandlerPacketOption("S46PacketSetCompressionLevel", C_77048244.class));
      putPacketOption(map, new PacketHandlerPacketOption("S47PacketPlayerListHeaderFooter", C_48105049.class));
      putPacketOption(map, new PacketHandlerPacketOption("S48PacketResourcePackSend", C_89996999.class));
      putPacketOption(map, new PacketHandlerPacketOption("S49PacketUpdateEntityNBT", C_03836274.class));
   }

   private static void registerOutgoingPacketOptions(Map<Class, PacketHandlerPacketOption> map) {
      putPacketOption(map, new PacketHandlerPacketOption("C00PacketKeepAlive", C_40940240.class));
      putPacketOption(map, new PacketHandlerPacketOption("C01PacketChatMessage", C_16198061.class));
      putPacketOption(map, new PacketHandlerPacketOption("C02PacketUseEntity", C_94816707.class));
      putPacketOption(map, new PacketHandlerPacketOption("C03PacketPlayer", C_20099658.class));
      putPacketOption(map, new PacketHandlerPacketOption("C04PacketPlayerPosition", C_80598010.class));
      putPacketOption(map, new PacketHandlerPacketOption("C05PacketPlayerLook", C_04602016.class));
      putPacketOption(map, new PacketHandlerPacketOption("C06PacketPlayerPosLook", C_12465969.class));
      putPacketOption(map, new PacketHandlerPacketOption("C07PacketPlayerDigging", C_98608386.class));
      putPacketOption(map, new PacketHandlerPacketOption("C08PacketPlayerBlockPlacement", C_18902094.class));
      putPacketOption(map, new PacketHandlerPacketOption("C09PacketHeldItemChange", C_21412062.class));
      putPacketOption(map, new PacketHandlerPacketOption("C0APacketAnimation", C_48895263.class));
      putPacketOption(map, new PacketHandlerPacketOption("C0BPacketEntityAction", C_39385348.class));
      putPacketOption(map, new PacketHandlerPacketOption("C0CPacketInput", C_74445000.class));
      putPacketOption(map, new PacketHandlerPacketOption("C0DPacketCloseWindow", C_07273679.class));
      putPacketOption(map, new PacketHandlerPacketOption("C0EPacketClickWindow", C_88033048.class));
      putPacketOption(map, new PacketHandlerPacketOption("C0FPacketConfirmTransaction", C_77068734.class));
      putPacketOption(map, new PacketHandlerPacketOption("C10PacketCreativeInventoryAction", C_13347427.class));
      putPacketOption(map, new PacketHandlerPacketOption("C11PacketEnchantItem", C_27747732.class));
      putPacketOption(map, new PacketHandlerPacketOption("C12PacketUpdateSign", C_97680019.class));
      putPacketOption(map, new PacketHandlerPacketOption("C13PacketPlayerAbilities", C_44230573.class));
      putPacketOption(map, new PacketHandlerPacketOption("C14PacketTabComplete", C_59311987.class));
      putPacketOption(map, new PacketHandlerPacketOption("C15PacketClientSettings", C_10517052.class));
      putPacketOption(map, new PacketHandlerPacketOption("C16PacketClientStatus", C_43232316.class));
      putPacketOption(map, new PacketHandlerPacketOption("C17PacketCustomPayload", C_19596493.class));
      putPacketOption(map, new PacketHandlerPacketOption("C18PacketSpectate", C_45678716.class));
      putPacketOption(map, new PacketHandlerPacketOption("C19PacketResourcePackStatus", C_80703883.class));
      putPacketOption(map, new PacketHandlerPacketOption("CAnimateHandPacket", C0APacketSwingHand.class));
      putPacketOption(map, new PacketHandlerPacketOption("CPacketPlayerTryUseItemOnBlock", CPacketPlayerTryUseItemOnBlock.class));
   }

   private static void putPacketOption(Map<Class, PacketHandlerPacketOption> map, PacketHandlerPacketOption option) {
      map.put(PacketHandlerPacketOption.getPacketClass(option), option);
   }

   private static PacketHandlerPacketOption[] sortedPacketOptions(Map<Class, PacketHandlerPacketOption> map) {
      return Arrays.stream(map.values().toArray(new PacketHandlerPacketOption[0]))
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
