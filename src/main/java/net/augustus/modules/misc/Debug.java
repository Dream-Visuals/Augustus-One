package net.augustus.modules.misc;

import com.google.common.collect.Lists;
import java.awt.Color;
import java.io.File;
import java.io.IOException;
import java.lang.reflect.Field;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.StandardOpenOption;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Date;
import java.util.LinkedList;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;
import javax.sound.sampled.AudioSystem;
import javax.sound.sampled.Mixer;
import javax.sound.sampled.SourceDataLine;
import javax.sound.sampled.TargetDataLine;
import javax.sound.sampled.Mixer.Info;
import net.augustus.Augustus;
import net.augustus.events.EventAttackEntity;
import net.augustus.events.EventEntityHurt;
import net.augustus.events.EventMoveInput;
import net.augustus.events.EventPacket;
import net.augustus.events.EventPacketDelay;
import net.augustus.events.EventSound;
import net.augustus.events.listeners.AttackEntityListener;
import net.augustus.events.listeners.EntityHurtListener;
import net.augustus.events.listeners.MoveInputListener;
import net.augustus.events.listeners.PacketDelayListener;
import net.augustus.events.listeners.PacketListener;
import net.augustus.events.listeners.RenderListener;
import net.augustus.events.listeners.SoundListener;
import net.augustus.events.listeners.TickListener;
import net.augustus.modules.Categorys;
import net.augustus.modules.Module;
import net.augustus.modules.combat.KillAura;
import net.augustus.render.RenderUtil;
import net.augustus.settings.BooleanValue;
import net.augustus.settings.DoubleValue;
import net.augustus.settings.SettingGroup;
import net.augustus.settings.StringValue;
import net.augustus.utils.TickCounter;
import net.augustus.utils.TimeHelper;
import net.augustus.utils.file.ClientPaths;
import net.augustus.utils.math.DoubleSampleWindow;
import net.augustus.utils.math.MathStatisticsUtil;
import net.augustus.utils.math.NumberFormatUtil;
import net.augustus.utils.math.StatisticalSampleBuffer;
import net.augustus.utils.network.PacketFlushMarker;
import net.augustus.utils.rotation.RayTraceUtil;
import net.augustus.utils.simulation.EntityMovementPredictor;
import net.minecraft.client.entity.living.player.LocalClientPlayerEntity;
import net.minecraft.client.render.Window;
import net.minecraft.enchantment.Enchantment;
import net.minecraft.enchantment.EnchantmentHelper;
import net.minecraft.entity.Entity;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.data.SyncedData.Entry;
import net.minecraft.entity.living.LivingEntity;
import net.minecraft.entity.living.effect.StatusEffect;
import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.entity.vehicle.BoatEntity;
import net.minecraft.item.ArmorItem;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.SwordItem;
import net.minecraft.item.ToolItem;
import net.minecraft.nbt.NbtList;
import net.minecraft.network.packet.Packet;
import net.minecraft.network.packet.c2s.play.ArmSwingC2SPacket;
import net.minecraft.network.packet.c2s.play.PlayerInteractEntityC2SPacket;
import net.minecraft.network.packet.c2s.play.PlayerMoveC2SPacket;
import net.minecraft.network.packet.c2s.play.PlayerMovementActionC2SPacket;
import net.minecraft.network.packet.c2s.play.PlayerUseC2SPacket;
import net.minecraft.network.packet.c2s.play.PlayerMovementActionC2SPacket.Action;
import net.minecraft.network.packet.s2c.play.AttachEntityS2CPacket;
import net.minecraft.network.packet.s2c.play.BlockEntityUpdateS2CPacket;
import net.minecraft.network.packet.s2c.play.BlockUpdateS2CPacket;
import net.minecraft.network.packet.s2c.play.ChatMessageS2CPacket;
import net.minecraft.network.packet.s2c.play.CommandSuggestionsS2CPacket;
import net.minecraft.network.packet.s2c.play.EntityAnimationS2CPacket;
import net.minecraft.network.packet.s2c.play.EntityAttributesS2CPacket;
import net.minecraft.network.packet.s2c.play.EntityDataS2CPacket;
import net.minecraft.network.packet.s2c.play.EntityEquipmentS2CPacket;
import net.minecraft.network.packet.s2c.play.EntityEventS2CPacket;
import net.minecraft.network.packet.s2c.play.EntityHeadAnglesS2CPacket;
import net.minecraft.network.packet.s2c.play.EntityMoveS2CPacket;
import net.minecraft.network.packet.s2c.play.EntityTeleportS2CPacket;
import net.minecraft.network.packet.s2c.play.EntityVelocityS2CPacket;
import net.minecraft.network.packet.s2c.play.ExplosionS2CPacket;
import net.minecraft.network.packet.s2c.play.GameEventS2CPacket;
import net.minecraft.network.packet.s2c.play.InventoryMenuConfirmS2CPacket;
import net.minecraft.network.packet.s2c.play.InventoryMenuContentS2CPacket;
import net.minecraft.network.packet.s2c.play.InventoryMenuSlotContentS2CPacket;
import net.minecraft.network.packet.s2c.play.KeepAliveS2CPacket;
import net.minecraft.network.packet.s2c.play.ParticleS2CPacket;
import net.minecraft.network.packet.s2c.play.PlayerHealthS2CPacket;
import net.minecraft.network.packet.s2c.play.PlayerInfoS2CPacket;
import net.minecraft.network.packet.s2c.play.PlayerMoveS2CPacket;
import net.minecraft.network.packet.s2c.play.PlayerRespawnS2CPacket;
import net.minecraft.network.packet.s2c.play.RemoveEntitiesS2CPacket;
import net.minecraft.network.packet.s2c.play.ResourcePackS2CPacket;
import net.minecraft.network.packet.s2c.play.SignUpdateS2CPacket;
import net.minecraft.network.packet.s2c.play.SoundEventS2CPacket;
import net.minecraft.network.packet.s2c.play.TeamS2CPacket;
import net.minecraft.network.packet.s2c.play.TitlesS2CPacket;
import net.minecraft.network.packet.s2c.play.WorldChunkS2CPacket;
import net.minecraft.network.packet.s2c.play.WorldTimeS2CPacket;
import net.minecraft.network.packet.s2c.query.ServerStatusS2CPacket;
import net.minecraft.world.HitResult;
import net.minecraft.world.HitResult.Type;

public class Debug
   extends Module
   implements AttackEntityListener,
   PacketListener,
   TickListener,
   RenderListener,
   SoundListener,
   MoveInputListener,
   PacketDelayListener,
   EntityHurtListener {
   public final BooleanValue rangeDebug = (BooleanValue)new BooleanValue(this, "RangeDebug", false).markVisualOnly();
   public final BooleanValue ignoreBackTrack;
   public final DoubleValue minRange;
   public final DoubleValue decimalPlaces;
   public final BooleanValue timerRangeDebug;
   public final BooleanValue lagRangeDebug;
   public final BooleanValue timeManipulation;
   public final BooleanValue hitBug;
   public final BooleanValue serversideChat;
   public final BooleanValue soundName;
   public final BooleanValue blink;
   public final BooleanValue transaction;
   public final BooleanValue onlyDebugChat;
   public final BooleanValue kit1V1Damage;
   public final BooleanValue autoClickerDebug;
   public final BooleanValue placeDebug;
   public final BooleanValue sneakDebug;
   public final BooleanValue lostHitDebug;
   public final BooleanValue motionDebug;
   public final SettingGroup combatDebug;
   public final BooleanValue combatDebugEnabled;
   public final BooleanValue combatDebugOnlyWhenKillaura;
   public BooleanValue devToggleA;
   public BooleanValue devToggleB;
   public BooleanValue devToggleC;
   public BooleanValue healthRoundingDebug;
   public BooleanValue velocityPacketDebug;
   public BooleanValue legitDamageCheck;
   public BooleanValue reducedDamageCheck;
   public BooleanValue reducedDamageAlert;
   public BooleanValue printRawDamageValues;
   public BooleanValue hitCritCounterHud;
   public BooleanValue inputLogEnabled;
   public BooleanValue devToggleD;
   public BooleanValue devToggleE;
   public BooleanValue devToggleF;
   public BooleanValue devToggleG;
   public BooleanValue sprintResetDebug;
   public StringValue packetLoggerMode;
   public BooleanValue entityPredictionDebug;
   public BooleanValue devToggleH;
   public BooleanValue devToggleI;
   public BooleanValue devToggleJ;
   private double lastMotionY;
   private final TimeHelper hitBugTimer;
   private final CopyOnWriteArrayList pendingPacketLogs;
   private final ArrayList actualDamageHistory;
   private final ArrayList expectedDamageHistory;
   private int reducedDamageViolations;
   private int ownHitCount;
   private int ownCritCount;
   private int opponentHitCount;
   private int opponentCritCount;
   private int clicksThisTick;
   private final TimeHelper clickSampleTimer;
   private final ArrayList clicksPerTickHistory;
   private float unusedDamageAccumulatorA;
   private float unusedDamageAccumulatorB;
   private PlayerEntity inputLogTarget;
   private PlayerEntity lastAttackedPlayer;
   private final TimeHelper lastAttackedPlayerTimer;
   private final ArrayList unusedDebugListA;
   private final ArrayList unusedDebugListB;
   private final TimeHelper boatDestroyDelayTimer;
   private final TickCounter tickCounter;
   private int transactionsThisSecond;
   private int transactionsPerSecond;
   private LivingEntity sprintResetTarget;
   private final TimeHelper sprintResetTargetTimer;
   private int sprintResetDurationTicks;
   private int ticksSinceHurtReset;
   private final LinkedList sprintResetTimestamps;
   private final LinkedList sprintResetDurations;
   private long lastTransactionTimeMs;
   private final ArrayList transactionIntervals;
   private LivingEntity lastAttackedEntity;
   private final TimeHelper lastAttackedEntityTimer;
   private PlayerEntity nearestPlayer;
   private int ticksSinceLastPlace;
   private int placesThisTick;
   private final StatisticalSampleBuffer placeRateBuffer;
   private int sneakTicks;
   private int ticksSinceLastSneak;
   private double pendingDamageAmount;
   private float lastHealthValue;
   private float unusedMetricFloat;
   private long unusedTimestampA;
   private long unusedTimestampB;
   private int unusedCounterA;
   private DoubleSampleWindow sampleWindowA;
   private DoubleSampleWindow sampleWindowB;
   private DoubleSampleWindow sampleWindowC;
   private boolean unusedFlagA;
   private int unusedCounterB;
   private final List unusedConcurrentListA;
   private final List unusedConcurrentListB;
   private int unusedCounterC;
   private int lastAttackTick;
   private final StatisticalSampleBuffer statBufferA;
   private final StatisticalSampleBuffer statBufferB;
   private final StatisticalSampleBuffer statBufferC;
   private final StatisticalSampleBuffer statBufferD;
   private final StatisticalSampleBuffer statBufferE;
   private final StatisticalSampleBuffer statBufferF;
   private final StatisticalSampleBuffer statBufferG;
   private int lastAttackedEntityHurtTime;
   private boolean unusedFlagB;
   private int unusedCounterD;
   private double lastRecordedHealth;
   private double lastRecordedAbsorption;
   private static final String[] c = new String[0];
   private static final String[] d = new String[0];

   public Debug() {
      super("Debug", "Fehlersuche", Color.BLACK, Categorys.MISC);
      BooleanValue booleanValue = new BooleanValue(this, "IgnoreBackTrack", false);
      BooleanValue rangeDebug2 = this.rangeDebug;
      BooleanValue booleanValue2 = rangeDebug2;
      this.ignoreBackTrack = (BooleanValue)((BooleanValue)booleanValue.withVisibility(() -> booleanValue2.getValue())).markVisualOnly();
      DoubleValue minRangeSetting = new DoubleValue(this, "MinRange", 3.0, 0.0, 6.0, 2);
      rangeDebug2 = this.rangeDebug;
      BooleanValue booleanValue3 = rangeDebug2;
      this.minRange = (DoubleValue)minRangeSetting.visibleWhen(() -> booleanValue3.getValue()).markVisualOnly();
      DoubleValue decimalPlacesSetting = new DoubleValue(this, "DecimalPlaces", 4.0, 1.0, 10.0, 0);
      rangeDebug2 = this.rangeDebug;
      BooleanValue booleanValue4 = rangeDebug2;
      this.decimalPlaces = (DoubleValue)decimalPlacesSetting.visibleWhen(() -> booleanValue4.getValue()).markVisualOnly();
      this.timerRangeDebug = (BooleanValue)new BooleanValue(this, "TimerRangeDebug", false).markVisualOnly();
      this.lagRangeDebug = (BooleanValue)new BooleanValue(this, "LagRangeDebug", false).markVisualOnly();
      this.timeManipulation = (BooleanValue)new BooleanValue(this, "TimeManipulation", false).markVisualOnly();
      this.hitBug = (BooleanValue)new BooleanValue(this, "HitBug", false).markVisualOnly();
      this.serversideChat = (BooleanValue)new BooleanValue(this, "ServersideChat", false).markVisualOnly();
      this.soundName = (BooleanValue)new BooleanValue(this, "SoundName", false).markVisualOnly();
      this.blink = (BooleanValue)new BooleanValue(this, "Blink", false).markVisualOnly();
      this.transaction = (BooleanValue)new BooleanValue(this, "Transaction", false).markVisualOnly();
      this.onlyDebugChat = (BooleanValue)new BooleanValue(this, "OnlyDebugChat", false).markVisualOnly();
      this.kit1V1Damage = (BooleanValue)new BooleanValue(this, "Kit1V1Damage", false).markVisualOnly();
      this.autoClickerDebug = (BooleanValue)new BooleanValue(this, "AutoClickerDebug", false).markVisualOnly();
      this.placeDebug = (BooleanValue)new BooleanValue(this, "PlaceDebug", false).markVisualOnly();
      this.sneakDebug = (BooleanValue)new BooleanValue(this, "SneakDebug", false).markVisualOnly();
      this.lostHitDebug = (BooleanValue)new BooleanValue(this, "LostHitDebug", false).markVisualOnly();
      this.motionDebug = (BooleanValue)new BooleanValue(this, "Motion Debug", false).markVisualOnly();
      this.combatDebug = new SettingGroup(this, "Combat Debug");
      this.combatDebugEnabled = (BooleanValue)new BooleanValue(this, "CombatDebug", false, this.combatDebug).markVisualOnly();
      BooleanValue booleanValue5 = new BooleanValue(this, "Combat debug only when killaura", false, this.combatDebug);
      rangeDebug2 = this.combatDebugEnabled;
      BooleanValue booleanValue6 = rangeDebug2;
      this.combatDebugOnlyWhenKillaura = (BooleanValue)((BooleanValue)booleanValue5.withVisibility(() -> booleanValue6.getValue())).markVisualOnly();
      this.devToggleA = null;
      this.devToggleB = null;
      this.devToggleC = null;
      this.healthRoundingDebug = null;
      this.velocityPacketDebug = null;
      this.legitDamageCheck = null;
      this.reducedDamageCheck = null;
      this.reducedDamageAlert = null;
      this.printRawDamageValues = null;
      this.hitCritCounterHud = null;
      this.inputLogEnabled = null;
      this.devToggleD = null;
      this.devToggleE = null;
      this.devToggleF = null;
      this.devToggleG = null;
      this.sprintResetDebug = null;
      this.packetLoggerMode = null;
      this.entityPredictionDebug = null;
      this.devToggleH = null;
      this.devToggleI = null;
      this.devToggleJ = null;
      this.lastMotionY = Double.NaN;
      this.hitBugTimer = new TimeHelper();
      this.pendingPacketLogs = new CopyOnWriteArrayList();
      this.actualDamageHistory = new ArrayList();
      this.expectedDamageHistory = new ArrayList();
      this.reducedDamageViolations = 0;
      this.ownHitCount = 0;
      this.ownCritCount = 0;
      this.opponentHitCount = 0;
      this.opponentCritCount = 0;
      this.clicksThisTick = 0;
      this.clickSampleTimer = new TimeHelper();
      this.clicksPerTickHistory = new ArrayList();
      this.lastAttackedPlayerTimer = new TimeHelper();
      this.unusedDebugListA = new ArrayList();
      this.unusedDebugListB = new ArrayList();
      this.boatDestroyDelayTimer = new TimeHelper();
      this.tickCounter = new TickCounter();
      this.transactionsThisSecond = 0;
      this.transactionsPerSecond = 0;
      this.sprintResetTarget = null;
      this.sprintResetTargetTimer = new TimeHelper();
      this.sprintResetDurationTicks = -1;
      this.ticksSinceHurtReset = 0;
      this.sprintResetTimestamps = new LinkedList();
      this.sprintResetDurations = new LinkedList();
      this.lastTransactionTimeMs = 0L;
      this.transactionIntervals = new ArrayList();
      this.lastAttackedEntity = null;
      this.lastAttackedEntityTimer = new TimeHelper();
      this.nearestPlayer = null;
      this.ticksSinceLastPlace = 0;
      this.placesThisTick = 0;
      this.placeRateBuffer = new StatisticalSampleBuffer(20);
      this.sneakTicks = 0;
      this.ticksSinceLastSneak = 0;
      this.pendingDamageAmount = 0.0;
      this.unusedMetricFloat = 0.0F;
      this.unusedTimestampA = 0L;
      this.unusedTimestampB = 0L;
      this.unusedCounterA = 0;
      this.sampleWindowA = new DoubleSampleWindow(100);
      this.sampleWindowB = new DoubleSampleWindow(100);
      this.sampleWindowC = new DoubleSampleWindow(100);
      this.unusedConcurrentListA = Lists.newCopyOnWriteArrayList();
      this.unusedConcurrentListB = Lists.newCopyOnWriteArrayList();
      this.unusedCounterC = 0;
      this.statBufferA = new StatisticalSampleBuffer(20);
      this.statBufferB = new StatisticalSampleBuffer(20);
      this.statBufferC = new StatisticalSampleBuffer(20);
      this.statBufferD = new StatisticalSampleBuffer(20);
      this.statBufferE = new StatisticalSampleBuffer(20);
      this.statBufferF = new StatisticalSampleBuffer(20);
      this.statBufferG = new StatisticalSampleBuffer(20);
      this.lastAttackedEntityHurtTime = 0;
      this.unusedFlagB = false;
      this.unusedCounterD = 0;
      this.lastRecordedHealth = 0.0;
      this.lastRecordedAbsorption = 0.0;
   }

   @Override
   public void onEnable() {
      this.opponentHitCount = 0;
      this.ownHitCount = 0;
      this.ownCritCount = 0;
      this.opponentCritCount = 0;
      this.unusedDamageAccumulatorA = 0.0F;
      this.unusedDamageAccumulatorB = 0.0F;
   }

   @Override
   public void onDisable() {
      this.sprintResetTarget = null;
      this.lastAttackedEntity = null;
      this.inputLogTarget = null;
      this.lastAttackedPlayer = null;
   }

   @Override
   public void updateEventSubscriptions() {
      this.toggleEventSubscription(1);
      this.toggleEventSubscription(26);
      this.toggleEventSubscription(40);
      this.toggleEventSubscription(32);
      this.toggleEventSubscription(35);
      this.toggleEventSubscription(21, 2000);
      this.toggleEventSubscription(25);
      this.toggleEventSubscription(50);
   }

   @Override
   public void onEarlyTick() {
      if (this.placeDebug.getValue()) {
         this.ticksSinceLastPlace++;
         double placesThisTick2 = this.placesThisTick;
         this.placeRateBuffer.add(placesThisTick2);
         this.placesThisTick = 0;
      }

      if (this.motionDebug.getValue()
         && (
            mc.player.velocityX != 0.0
               || mc.player.velocityZ != 0.0
               || mc.player.velocityY != this.lastMotionY
               || this.lastMotionY != -0.0784000015258789
               || mc.player.ticks % 20 == 0
         )) {
         this.sendChatMessage("motion=(x=" + mc.player.velocityX + ", y=" + mc.player.velocityY + ", z=" + mc.player.velocityZ + ")");
         this.lastMotionY = mc.player.velocityY;
      }

      this.nearestPlayer = this.findNearestPlayer();
      if (this.sprintResetTargetTimer.reached(2000L)) {
         this.sprintResetTarget = null;
         this.sprintResetDurationTicks = -1;
      }

      if (this.sprintResetDebug != null && this.sprintResetDebug.getValue() && this.sprintResetTarget != null) {
         this.ticksSinceHurtReset++;
         if (this.sprintResetDurationTicks >= 0) {
            this.sprintResetDurationTicks++;
         }

         if (this.sprintResetTarget.damagedTimer == 9) {
            if (this.sprintResetTimestamps.isEmpty()) {
               this.sendChatMessage("No Sprint Reset");
            } else {
               String str3 = "MoreKBTimes: "
                  + Arrays.toString(this.sprintResetTimestamps.toArray())
                  + ";  MoreKBDurations: "
                  + Arrays.toString(this.sprintResetDurations.toArray())
                  + ";  "
                  + this.ticksSinceHurtReset;
               this.sendChatMessage(str3);
            }

            this.sprintResetTimestamps.clear();
            this.sprintResetDurations.clear();
            this.ticksSinceHurtReset = 0;
         }
      }

      this.tickCounter.increment();
      if (this.tickCounter.hasReached(20)) {
         this.tickCounter.reset();
         this.transactionsPerSecond = this.transactionsThisSecond;
         this.transactionsThisSecond = 0;
      }
   }

   private void checkMissedCombatHits() {
      LocalClientPlayerEntity thePlayer = mc.player;
      KillAura killAura = Augustus.getInstance().getModuleManager().killAura;

      for (PlayerEntity player : (Iterable<PlayerEntity>)(Iterable)mc.world.players) {
         double d2;
         if (player != thePlayer
            && player.damagedTimer == 0
            && thePlayer.squaredDistanceTo(player) <= 36.0
            && (d2 = thePlayer.getDistanceToEntityBox(player)) <= 3.0) {
            if (mc.crosshairTarget.type != Type.ENTITY) {
               HitResult hit = RayTraceUtil.rayTrace(1.0F, mc.player.yaw, mc.player.pitch, 15.0, 15.0, 0.0);
               if (hit.entity == player) {
                  String str = player.getName()
                     + " in reach ("
                     + MathStatisticsUtil.roundToDecimalPlaces(d2, 3)
                     + ") but not in raytrace (tE="
                     + thePlayer.ticks
                     + ", raydist="
                     + MathStatisticsUtil.roundToDecimalPlaces(hit.facePos.distanceTo(mc.player.getEyePosition(1.0F)), 3)
                     + ") "
                     + mc.crosshairTarget.entity;
                  this.sendChatMessage(str);
               } else {
                  String str2 = player.getName()
                     + " in reach ("
                     + MathStatisticsUtil.roundToDecimalPlaces(d2, 3)
                     + ") but not in raytrace (tE="
                     + thePlayer.ticks
                     + ") "
                     + mc.crosshairTarget.entity;
                  this.sendChatMessage(str2);
               }

               return;
            }

            if (mc.crosshairTarget.entity != null && mc.crosshairTarget.entity != player) {
               this.sendChatMessage("Other entity (" + mc.crosshairTarget.entity.getName() + ") in raytrace (tE=" + thePlayer.ticks + ")");
            }

            if (killAura.isToggled() && killAura.target == null) {
               this.sendChatMessage(
                  player.getName()
                     + " in reach ("
                     + MathStatisticsUtil.roundToDecimalPlaces(d2, 3)
                     + ") but isn't a killaura target (tE="
                     + thePlayer.ticks
                     + ")"
               );
               return;
            }

            if (thePlayer.ticks != this.lastAttackTick) {
               String str5 = "No attack this tick but "
                  + player.getName()
                  + " is hittable (tE="
                  + thePlayer.ticks
                  + ", lastAttack="
                  + (thePlayer.ticks - this.lastAttackTick)
                  + ")";
               this.sendChatMessage(str5);
               return;
            }
         }
      }
   }

   @Override
   public void onTick() {
      if (this.combatDebugEnabled.getValue()
         && (!this.combatDebugOnlyWhenKillaura.getValue() || Augustus.getInstance().getModuleManager().killAura.isToggled())) {
         this.checkMissedCombatHits();
      }

      if (this.entityPredictionDebug != null && this.entityPredictionDebug.getValue()) {
         PlayerEntity player = null;
         double d2 = 10000.0;

         for (PlayerEntity player2 : (Iterable<PlayerEntity>)(Iterable)mc.world.players) {
            if (player2 != mc.player) {
               double distanceSqToEntityFloat = player2.getDistanceSqToEntityFloat(mc.player);
               if (distanceSqToEntityFloat < d2) {
                  player = player2;
                  d2 = distanceSqToEntityFloat;
               }
            }
         }

         if (player != null && !EntityMovementPredictor.hasInvalidPositionHistory(player)) {
            this.sendChatMessage(player.getName() + " " + Arrays.toString(EntityMovementPredictor.estimateStrafeForwardFromServerPos(player)));
         }
      }

      if (this.lastAttackedPlayerTimer.reached(3000L)) {
         this.lastAttackedPlayer = null;
      }

      if (this.lastAttackedEntityTimer.reached(4000L)) {
         this.lastAttackedEntity = null;
      }
   }

   public List getInputAudioDevices() {
      return this.getSupportedMixerNames(TargetDataLine.class);
   }

   public List getOutputAudioDevices() {
      return this.getSupportedMixerNames(SourceDataLine.class);
   }

   public TargetDataLine getTargetDataLine(String str) {
      return (TargetDataLine)this.getAudioLine(TargetDataLine.class, str);
   }

   public SourceDataLine getSourceDataLine(String str) {
      return (SourceDataLine)this.getAudioLine(SourceDataLine.class, str);
   }

   public List getSupportedMixerNames(Class clazz) {
      ArrayList list = new ArrayList();

      for (Info info : AudioSystem.getMixerInfo()) {
         if (AudioSystem.getMixer(info).isLineSupported(new javax.sound.sampled.Line.Info(clazz))) {
            list.add(info.getName());
         }
      }

      return list;
   }

   public Object getAudioLine(Class clazz, String str) {
      for (Info info : AudioSystem.getMixerInfo()) {
         Mixer mixer = AudioSystem.getMixer(info);
         javax.sound.sampled.Line.Info info2 = new javax.sound.sampled.Line.Info(clazz);
         if (mixer.isLineSupported(info2) && info.getName().equals(str)) {
            try {
               return clazz.cast(mixer.getLine(info2));
            } catch (Exception var10) {
            }
         }
      }

      return null;
   }

   @Override
   public void onPreMoveInput(EventMoveInput event) {
      if (this.sneakDebug.getValue()) {
         if (event.isSneak()) {
            this.sneakTicks++;
         } else {
            if (this.sneakTicks > 0) {
               this.sendChatMessage("Sneak ticks: " + this.sneakTicks + "; Sneak delay: " + this.ticksSinceLastSneak);
               this.ticksSinceLastSneak = 0;
            }

            this.ticksSinceLastSneak++;
            this.sneakTicks = 0;
         }
      }

      if (this.inputLogEnabled != null && this.inputLogEnabled.getValue()) {
         if (mc.crosshairTarget != null && mc.crosshairTarget.entity instanceof PlayerEntity) {
            this.inputLogTarget = (PlayerEntity)mc.crosshairTarget.entity;
         }

         if (this.inputLogTarget == null) {
            return;
         }

         File file = new File(ClientPaths.CLIENT_DIR + File.separator + "debug" + File.separator + "InputLog.txt");
         if (!Files.exists(file.getParentFile().toPath())) {
            try {
               Files.createDirectories(file.getParentFile().toPath());
            } catch (IOException var6) {
            }
         }

         if (!file.exists()) {
            try {
               file.createNewFile();
            } catch (IOException e2) {
               throw new RuntimeException(e2);
            }
         }

         try {
            Files.write(
               file.toPath(),
               ("Forward: "
                     + event.getMoveForward()
                     + "; Strafe: "
                     + event.getMoveStrafe()
                     + "; TargetHurttime: "
                     + this.inputLogTarget.damagedTimer
                     + "; TargetDistance: "
                     + this.inputLogTarget.getDistanceToEntityBox(mc.player)
                     + "\r")
                  .getBytes(StandardCharsets.UTF_8),
               StandardOpenOption.APPEND
            );
         } catch (IOException e3) {
            throw new RuntimeException(e3);
         }
      }
   }

   @Override
   public void onSound(EventSound event) {
      if (this.hitCritCounterHud != null && this.hitCritCounterHud.getValue() && event.getSoundName().equals("game.player.hurt")) {
         PlayerEntity player = this.findNearestPlayer();
         double x = event.getX();
         double d2 = 0.01;
         if (this.isWithinEpsilon(x, mc.player.x, d2)) {
            double y = event.getY();
            double d4 = 0.01;
            if (this.isWithinEpsilon(y, mc.player.y, d4)) {
               double z = event.getZ();
               double d6 = 0.01;
               if (this.isWithinEpsilon(z, mc.player.z, d6)) {
                  this.opponentHitCount++;
                  return;
               }
            }
         }

         if (player != null) {
            this.ownHitCount++;
         }
      }
   }

   @Override
   public void onRender2DPost(float partialTicks, Window sr) {
      if (this.hitCritCounterHud != null && this.hitCritCounterHud.getValue()) {
         int n = this.ownHitCount - this.opponentHitCount;
         int n2 = this.opponentHitCount - this.ownHitCount;
         int n3 = this.ownCritCount - this.opponentCritCount;
         int n4 = this.opponentCritCount - this.ownCritCount;
         mc.textRenderer
            .draw(
               "MeHits: §7"
                  + this.ownHitCount
                  + "§f "
                  + (n != 0 ? (n < 0 ? "§c" + n : " §a+" + n) : "")
                  + "§f  Crits: §7"
                  + this.ownCritCount
                  + " §f"
                  + (n3 != 0 ? (n3 < 0 ? "§c" + n3 : " §a+" + n3) : "")
                  + "§f",
               0,
               100,
               -1
            );
         mc.textRenderer
            .draw(
               "OpponentHits: §7"
                  + this.opponentHitCount
                  + "§f "
                  + (n2 != 0 ? (n2 < 0 ? "§c" + n2 : " §a+" + n2) : "")
                  + "§f  Crits: §7"
                  + this.opponentCritCount
                  + " §f"
                  + (n4 != 0 ? (n4 < 0 ? "§c" + n4 : " §a+" + n4) : "")
                  + "§f",
               0,
               120,
               -1
            );
      }

      RenderUtil.resetGlColorState();
   }

   @Override
   public void onEntityHurt(EventEntityHurt event) {
   }

   @Override
   public void onAttackEntity(EventAttackEntity event) {
      if (event.getTarget() instanceof LivingEntity) {
         if (this.sprintResetTarget != event.getTarget()) {
            this.lastAttackedEntityHurtTime = -1;
         }

         this.sprintResetTarget = (LivingEntity)event.getTarget();
         this.sprintResetTargetTimer.reset();
      }

      if (event.getTarget() instanceof LivingEntity) {
         this.lastAttackedEntity = (LivingEntity)event.getTarget();
         this.lastAttackedEntityTimer.reset();
      }

      if (this.rangeDebug.getValue()) {
         double d2;
         if (this.ignoreBackTrack.getValue()) {
            d2 = mc.player.getEyePosition(1.0F).distanceTo(mc.crosshairTarget.facePos);
         } else {
            HitResult hit = RayTraceUtil.rayTraceServerPositions();
            d2 = mc.player.getEyePosition(1.0F).distanceTo(hit.facePos);
         }

         if (d2 >= this.minRange.getValue()) {
            this.outputDebugMessage("Attack distance: " + MathStatisticsUtil.formatRounded(d2, (int)this.decimalPlaces.getValue()));
         }
      }

      if (mc.crosshairTarget != null && mc.crosshairTarget.entity instanceof PlayerEntity) {
         this.lastAttackedPlayer = (PlayerEntity)mc.crosshairTarget.entity;
         this.lastAttackedPlayerTimer.reset();
      }
   }

   @Override
   public void onIncomingPacketDelay(EventPacketDelay event) {
      if (!this.boatDestroyDelayTimer.reached(500L)) {
         event.setDelayed(true);
      }
   }

   @Override
   public void onOutgoingPacketDelay(EventPacketDelay event) {
      Packet packet = event.getPacket();
   }

   @Override
   public void onPacketSendNettyDelay(EventPacket event) {
   }

   @Override
   public void onPacketSendNetty(EventPacket event) {
      Packet packet = event.getPacket();
      if (this.packetLoggerMode != null
         && (this.packetLoggerMode.getSelectedValue().equals("Outgoing") || this.packetLoggerMode.getSelectedValue().equals("All"))) {
         this.logPacketToFile(packet, "Outgoing: ");
      }

      if (packet instanceof PlayerInteractEntityC2SPacket) {
         this.lastAttackTick = mc.player.ticks;
      }
   }

   @Override
   public void onPacketSend(EventPacket event) {
      Packet packet = event.getPacket();
      if (this.autoClickerDebug.getValue()) {
         if (this.clickSampleTimer.reached(500L)) {
            this.clicksPerTickHistory.clear();
         }

         if (packet instanceof PlayerMoveC2SPacket && !this.clickSampleTimer.reached(250L)) {
            this.clicksPerTickHistory.add(this.clicksThisTick);

            while (this.clicksPerTickHistory.size() > 20) {
               this.clicksPerTickHistory.remove(0);
            }

            if (this.clicksPerTickHistory.size() > 19) {
               String str = "Clicks: "
                  + this.getClickCountColorCode(this.clicksThisTick)
                  + this.clicksThisTick
                  + "§r CPS: "
                  + NumberFormatUtil.formatDecimal(MathStatisticsUtil.averageInt(this.clicksPerTickHistory) * 20.0, 0);
               this.sendChatMessage(str);
            } else {
               this.sendChatMessage("Clicks: " + this.getClickCountColorCode(this.clicksThisTick) + this.clicksThisTick);
            }

            this.clicksThisTick = 0;
         } else if (packet instanceof ArmSwingC2SPacket && !mc.interactionManager.isMiningBlock) {
            this.clickSampleTimer.reset();
            this.clicksThisTick++;
         }
      }

      if (packet instanceof PlayerMovementActionC2SPacket
         && this.sprintResetDebug != null
         && this.sprintResetDebug.getValue()
         && this.sprintResetTarget != null) {
         Action action = ((PlayerMovementActionC2SPacket)packet).getAction();
         if (action == Action.START_SPRINTING && this.sprintResetDurationTicks >= 0) {
            this.sprintResetTimestamps.add(this.ticksSinceHurtReset);
            this.sprintResetDurations.add(this.sprintResetDurationTicks);
            this.sprintResetDurationTicks = -1;
         }

         if (action == Action.STOP_SPRINTING && !mc.player.collidingHorizontally) {
            this.sprintResetDurationTicks = 0;
         }
      }

      if (packet instanceof PlayerUseC2SPacket && this.placeDebug.getValue()) {
         PlayerUseC2SPacket packet2 = (PlayerUseC2SPacket)packet;
         if (this.placeRateBuffer.isFull()) {
            this.sendChatMessage("Delay: " + this.ticksSinceLastPlace + "  AVG: " + this.placeRateBuffer.mean() * 20.0);
         } else {
            this.sendChatMessage("Delay: " + this.ticksSinceLastPlace);
         }

         this.ticksSinceLastPlace = 0;
         this.placesThisTick++;
      }
   }

   @Override
   public void onPacketReceiveNetty(EventPacket event) {
      Packet packet = event.getPacket();
      if (this.healthRoundingDebug != null && this.healthRoundingDebug.getValue() && mc.player != null && packet instanceof PlayerHealthS2CPacket) {
         float health = ((PlayerHealthS2CPacket)packet).getHealth();
         float f = this.lastHealthValue - health;
         this.lastHealthValue = health;
         if (f > 0.0F) {
            double d2 = MathStatisticsUtil.roundToDecimalPlaces(f, 2);
            double d3 = MathStatisticsUtil.roundToDecimalPlaces(f, 3);
            if (d2 != d3) {
               this.sendChatMessage("Damage: " + f + "; R2: " + d2 + "; R3: " + d3);
            }
         }
      }

      if (this.legitDamageCheck != null && this.legitDamageCheck.getValue() && mc.player != null) {
         if (packet instanceof EntityVelocityS2CPacket && ((EntityVelocityS2CPacket)packet).getId() == mc.player.getNetworkId() && this.nearestPlayer != null) {
            PlayerEntity nearestPlayer2 = this.nearestPlayer;
            ItemStack heldItem = nearestPlayer2.getDisplayItemInHand();
            float f2 = 1.0F;
            float f3 = 0.0F;
            if (heldItem != null) {
               Item item = heldItem.getItem();
               if (item instanceof SwordItem) {
                  SwordItem itemSword = (SwordItem)item;
                  double enchantmentLevel = EnchantmentHelper.getLevel(Enchantment.SHARPNESS.id, heldItem);
                  f2 += net.augustus.utils.player.InventoryUtil.swordDamage(itemSword);
                  f3 = (float)(enchantmentLevel * 1.25);
                  if (item.hasEnchantmentGlint(heldItem)
                     && enchantmentLevel == 0.0
                     && mc.getCurrentServerEntry() != null
                     && mc.getCurrentServerEntry().ip.equals("gommehd.net")) {
                     f3 = this.getGommeCustomSharpnessBonus(heldItem);
                  }
               } else if (item instanceof ToolItem) {
                  ToolItem itemTool = (ToolItem)item;
                  double enchantmentLevel2 = EnchantmentHelper.getLevel(Enchantment.SHARPNESS.id, heldItem);
                  f2 += itemTool.getDamageVsEntity();
                  f3 = (float)(enchantmentLevel2 * 1.25);
                  if (item.hasEnchantmentGlint(heldItem)
                     && enchantmentLevel2 == 0.0
                     && mc.getCurrentServerEntry() != null
                     && mc.getCurrentServerEntry().ip.equals("gommehd.net")) {
                     f3 = this.getGommeCustomSharpnessBonus(heldItem);
                  }
               }
            }

            float f4 = f2 + f3;
            float f5 = f4;
            float f6 = this.calculatePostDefenseDamage(DamageSource.ANVIL, f5, nearestPlayer2, true, false);
            f4 = f2 * 1.5F + f3;
            float f7 = f4;
            float f8 = this.calculatePostDefenseDamage(DamageSource.ANVIL, f7, nearestPlayer2, true, false);
            f4 = f2 * 0.5F;
            float f9 = f4;
            float f10 = this.calculatePostDefenseDamage(DamageSource.ANVIL, f9, nearestPlayer2, true, false);
            if (this.pendingDamageAmount > 0.0) {
               double d4 = f8;
               double d5 = 0.01F;
               boolean isWithinEpsilon = this.isWithinEpsilon(d4, this.pendingDamageAmount, d5);
               double d7 = f6;
               double d8 = 0.01F;
               boolean isWithinEpsilon2 = this.isWithinEpsilon(d7, this.pendingDamageAmount, d8);
               if (!isWithinEpsilon && !isWithinEpsilon2) {
                  this.sendChatMessage(
                     "Maybe no legit Damage " + NumberFormatUtil.formatDecimal(this.pendingDamageAmount, 2) + " " + NumberFormatUtil.formatDecimal(f6, 2)
                  );
               } else if (isWithinEpsilon) {
                  this.sendChatMessage("Crit");
               } else {
                  this.sendChatMessage("Nocrit");
               }
            }
         }

         if (packet instanceof EntityVelocityS2CPacket && ((EntityVelocityS2CPacket)packet).getId() == mc.player.getNetworkId()) {
            this.pendingDamageAmount = -1.0;
         }

         if (packet instanceof PlayerHealthS2CPacket) {
            PlayerHealthS2CPacket packet3 = (PlayerHealthS2CPacket)packet;
            float f11 = this.lastHealthValue - packet3.getHealth();
            if (f11 > 0.0F) {
               if (this.pendingDamageAmount < 0.0) {
                  this.pendingDamageAmount = 0.0;
               }

               System.out.println(f11);
               this.pendingDamageAmount += f11;
            }

            this.lastHealthValue = packet3.getHealth();
         }
      }

      if (this.velocityPacketDebug != null && this.velocityPacketDebug.getValue()) {
         if (packet instanceof EntityVelocityS2CPacket && mc.player != null) {
            EntityVelocityS2CPacket packet4 = (EntityVelocityS2CPacket)packet;
            if (packet4.getId() == mc.player.getNetworkId()) {
               this.sendChatMessage(
                  "Velocity " + 1.25E-4 * Math.sqrt(packet4.getVelocityX() * packet4.getVelocityX() + packet4.getVelocityZ() * packet4.getVelocityZ())
               );
            }
         }

         if (packet instanceof ExplosionS2CPacket && mc.player != null) {
            ExplosionS2CPacket packet5 = (ExplosionS2CPacket)packet;
            if (Math.abs(packet5.getMotionX()) > 0.0F || Math.abs(packet5.getMotionY()) > 0.0F || Math.abs(packet5.getMotionZ()) > 0.0F) {
               this.sendChatMessage("Velocity (S27) " + Math.sqrt(packet5.getMotionX() * packet5.getMotionX() + packet5.getMotionZ() * packet5.getMotionZ()));
            }
         }
      }

      if (packet instanceof RemoveEntitiesS2CPacket && mc.world != null) {
         for (int n : ((RemoveEntitiesS2CPacket)packet).getIds()) {
            if (mc.world.getEntity(n) instanceof BoatEntity) {
               this.boatDestroyDelayTimer.reset();
            }
         }
      }

      if (packet instanceof EntityAnimationS2CPacket && mc.world != null) {
         EntityAnimationS2CPacket packet7 = (EntityAnimationS2CPacket)packet;
         if (packet7.getAction() == 1) {
            Entity entityByID = mc.world.getEntity(packet7.getId());
            if (entityByID instanceof LivingEntity) {
               LivingEntity entity = (LivingEntity)entityByID;
               entity.hurtAnimationCount++;
            }
         }
      }

      if (packet instanceof EntityEventS2CPacket && mc.world != null) {
         EntityEventS2CPacket packet8 = (EntityEventS2CPacket)packet;
         if (packet8.getEvent() == 2) {
            Entity entityByID2 = mc.world.getEntity(packet8.getEntityId());
            if (entityByID2 instanceof LivingEntity) {
               LivingEntity entity2 = (LivingEntity)entityByID2;
               entity2.hurtStatusCount++;
               entity2.totalHurtEvents++;
               entity2.lastHurtStatusTick = entity2.ticks;
            }
         }
      }

      if (packet instanceof InventoryMenuConfirmS2CPacket && mc.world != null) {
         long l = System.currentTimeMillis() - this.lastTransactionTimeMs;
         this.lastTransactionTimeMs = System.currentTimeMillis();
         this.transactionIntervals.add(l);

         while (this.transactionIntervals.size() > 15) {
            this.transactionIntervals.remove(0);
         }
      }

      if (packet instanceof EntityEventS2CPacket && mc.world != null) {
         EntityEventS2CPacket packet9 = (EntityEventS2CPacket)packet;
         if (packet9.getEvent() == 2) {
            Entity entityByID3 = mc.world.getEntity(packet9.getEntityId());
            if (entityByID3 != null
               && this.lastAttackedEntity != null
               && entityByID3.getNetworkId() == this.lastAttackedEntity.getNetworkId()
               && this.lastAttackedEntity.damagedTimer == 0
               && System.currentTimeMillis() - this.lastAttackedEntity.lastDamageAttackTime < 400L
               && !this.transactionIntervals.isEmpty()) {
               long var55 = MathStatisticsUtil.maxLong(this.transactionIntervals);
            }
         }
      }

      if (packet instanceof EntityAnimationS2CPacket && mc.world != null) {
         EntityAnimationS2CPacket packet10 = (EntityAnimationS2CPacket)packet;
         if (packet10.getAction() == 1) {
            Entity entityByID4 = mc.world.getEntity(packet10.getId());
            if (entityByID4 != null
               && this.lastAttackedEntity != null
               && entityByID4.getNetworkId() == this.lastAttackedEntity.getNetworkId()
               && this.lastAttackedEntity.damagedTimer == 0
               && System.currentTimeMillis() - this.lastAttackedEntity.lastDamageAttackTime < 400L
               && !this.transactionIntervals.isEmpty()) {
               long var56 = MathStatisticsUtil.maxLong(this.transactionIntervals);
            }
         }
      }

      if (this.transaction.getValue() && packet instanceof InventoryMenuConfirmS2CPacket) {
         InventoryMenuConfirmS2CPacket packet11 = (InventoryMenuConfirmS2CPacket)packet;
         this.transactionsThisSecond++;
         String str7 = "Transaction debug; WindowID: "
            + packet11.getMenuId()
            + "; ActionNumber: "
            + packet11.getActionId()
            + "; Accepted: "
            + packet11.isAccepted()
            + "; TransPerSec: "
            + this.transactionsPerSecond;
         this.sendChatMessage(str7);
      }

      if (packet instanceof PlayerRespawnS2CPacket) {
         this.expectedDamageHistory.clear();
         this.actualDamageHistory.clear();
         this.reducedDamageViolations = 0;
         if (this.hitCritCounterHud != null && this.hitCritCounterHud.getValue()) {
            if (this.opponentHitCount != 0 || this.ownHitCount != 0 || this.ownCritCount != 0 || this.opponentCritCount != 0) {
               int n2 = this.ownHitCount - this.opponentHitCount;
               int n3 = this.opponentHitCount - this.ownHitCount;
               int n4 = this.ownCritCount - this.opponentCritCount;
               int n5 = this.opponentCritCount - this.ownCritCount;
               String str8 = "MeHits: §7"
                  + this.ownHitCount
                  + "§f "
                  + (n2 != 0 ? (n2 < 0 ? "§c" + n2 : " §a+" + n2) : "")
                  + "§f  Crits: §7"
                  + this.ownCritCount
                  + " §f"
                  + (n4 != 0 ? (n4 < 0 ? "§c" + n4 : " §a+" + n4) : "")
                  + "§f";
               this.outputDebugMessage(str8);
               String str9 = "OpponentHits: §7"
                  + this.opponentHitCount
                  + "§f "
                  + (n3 != 0 ? (n3 < 0 ? "§c" + n3 : " §a+" + n3) : "")
                  + "§f  Crits: §7"
                  + this.opponentCritCount
                  + " §f"
                  + (n5 != 0 ? (n5 < 0 ? "§c" + n5 : " §a+" + n5) : "")
                  + "§f";
               this.outputDebugMessage(str9);
            }

            this.opponentHitCount = 0;
            this.ownHitCount = 0;
            this.ownCritCount = 0;
            this.opponentCritCount = 0;
            this.unusedDamageAccumulatorA = 0.0F;
            this.unusedDamageAccumulatorB = 0.0F;
         }
      }

      if (packet instanceof EntityAnimationS2CPacket) {
         EntityAnimationS2CPacket packet12 = (EntityAnimationS2CPacket)packet;
         if (packet12.getAction() == 4 && mc.player != null && packet12.getId() == mc.player.getNetworkId()) {
            this.opponentCritCount++;
         }

         if (packet12.getAction() == 4 && this.nearestPlayer != null && this.nearestPlayer.getNetworkId() == packet12.getId()) {
            this.ownCritCount++;
         }
      }

      if (packet instanceof PlayerHealthS2CPacket && this.reducedDamageCheck != null && this.reducedDamageCheck.getValue()) {
         this.analyzeIncomingDamage(((PlayerHealthS2CPacket)packet).getHealth(), this.lastRecordedAbsorption);
      }

      if (packet instanceof EntityDataS2CPacket && this.reducedDamageCheck != null && this.reducedDamageCheck.getValue() && mc.player != null) {
         EntityDataS2CPacket packet13 = (EntityDataS2CPacket)packet;
         if (packet13.getId() == mc.player.getNetworkId()) {
            for (Entry watchableObject : (Iterable<Entry>)(Iterable)packet13.getDataManagerEntries()) {
               if (watchableObject.getId() == 17) {
                  this.analyzeIncomingDamage(this.lastRecordedHealth, ((Float)watchableObject.getValue()).floatValue());
               }
            }
         }
      }

      if (this.packetLoggerMode != null
         && (this.packetLoggerMode.getSelectedValue().equals("Incoming") || this.packetLoggerMode.getSelectedValue().equals("All"))) {
         this.logPacketToFile(packet, "Incoming: ");
      }

      if (!(packet instanceof InventoryMenuConfirmS2CPacket)
         && !(packet instanceof EntityMoveS2CPacket)
         && !(packet instanceof ChatMessageS2CPacket)
         && !(packet instanceof EntityHeadAnglesS2CPacket)
         && !(packet instanceof EntityTeleportS2CPacket)
         && !(packet instanceof PlayerInfoS2CPacket)
         && !(packet instanceof CommandSuggestionsS2CPacket)
         && !(packet instanceof PlayerHealthS2CPacket)
         && !(packet instanceof TeamS2CPacket)
         && !(packet instanceof WorldTimeS2CPacket)
         && !(packet instanceof InventoryMenuSlotContentS2CPacket)
         && !(packet instanceof EntityEquipmentS2CPacket)
         && !(packet instanceof EntityAnimationS2CPacket)
         && !(packet instanceof EntityAttributesS2CPacket)
         && !(packet instanceof AttachEntityS2CPacket)
         && !(packet instanceof EntityDataS2CPacket)
         && !(packet instanceof BlockUpdateS2CPacket)
         && !(packet instanceof PlayerMoveS2CPacket)
         && !(packet instanceof PlayerRespawnS2CPacket)
         && !(packet instanceof WorldChunkS2CPacket)
         && !(packet instanceof SignUpdateS2CPacket)
         && !(packet instanceof KeepAliveS2CPacket)
         && !(packet instanceof RemoveEntitiesS2CPacket)
         && !(packet instanceof GameEventS2CPacket)
         && !(packet instanceof BlockEntityUpdateS2CPacket)
         && !(packet instanceof InventoryMenuContentS2CPacket)
         && !(packet instanceof TitlesS2CPacket)
         && !(packet instanceof ResourcePackS2CPacket)) {
      }

      if (!(packet instanceof InventoryMenuConfirmS2CPacket)
         && !(packet instanceof ResourcePackS2CPacket)
         && !(packet instanceof PlayerInfoS2CPacket)
         && !(packet instanceof PlayerHealthS2CPacket)) {
      }

      if (this.kit1V1Damage.getValue() && packet instanceof PlayerHealthS2CPacket && mc.player != null) {
         float f12 = ((PlayerHealthS2CPacket)packet).getHealth() - mc.player.getCurrentHealth();
         if (f12 > -2.58 && f12 < 0.0F) {
            this.outputDebugMessage("HealthDiff: " + NumberFormatUtil.formatDecimal(f12, 2));
         }
      }

      if (packet instanceof SoundEventS2CPacket && this.soundName.getValue()) {
         SoundEventS2CPacket packet15 = (SoundEventS2CPacket)packet;
         this.outputDebugMessage("SoundName: " + packet15.getSound());
      }

      if (packet instanceof ChatMessageS2CPacket
         && this.onlyDebugChat.getValue()
         && !((ChatMessageS2CPacket)packet).getMessage().getString().contains("Augustus")) {
         event.cancel();
      }

      if (packet instanceof EntityEventS2CPacket && this.hitBug.getValue() && mc.player != null) {
         EntityEventS2CPacket packet17 = (EntityEventS2CPacket)packet;
         if (packet17.getEntityId() == mc.player.getNetworkId() && packet17.getEvent() == 2) {
            if (!this.hitBugTimer.reached(450L)) {
               this.outputDebugMessage("Hitbug! " + this.hitBugTimer.getTime());
            }

            this.hitBugTimer.reset();
         }
      }
   }

   private void analyzeIncomingDamage(double d2, double d3) {
      double d4 = this.lastRecordedHealth + this.lastRecordedAbsorption - d2 - d3;
      float f = 1.0F;
      float f2 = 0.0F;
      PlayerEntity nearestPlayer2 = this.nearestPlayer;
      if (nearestPlayer2 != null && d4 > 0.0) {
         ItemStack heldItem = nearestPlayer2.getDisplayItemInHand();
         if (heldItem != null) {
            Item item = heldItem.getItem();
            if (item instanceof SwordItem) {
               SwordItem itemSword = (SwordItem)item;
               double enchantmentLevel = EnchantmentHelper.getLevel(Enchantment.SHARPNESS.id, heldItem);
               f += net.augustus.utils.player.InventoryUtil.swordDamage(itemSword);
               f2 = (float)(enchantmentLevel * 1.25);
               if (item.hasEnchantmentGlint(heldItem)
                  && enchantmentLevel == 0.0
                  && mc.getCurrentServerEntry() != null
                  && mc.getCurrentServerEntry().ip.equals("gommehd.net")) {
                  f2 = this.getGommeCustomSharpnessBonus(heldItem);
               }
            } else if (item instanceof ToolItem) {
               ToolItem itemTool = (ToolItem)item;
               double enchantmentLevel2 = EnchantmentHelper.getLevel(Enchantment.SHARPNESS.id, heldItem);
               f += itemTool.getDamageVsEntity();
               f2 = (float)(enchantmentLevel2 * 1.25);
               if (item.hasEnchantmentGlint(heldItem)
                  && enchantmentLevel2 == 0.0
                  && mc.getCurrentServerEntry() != null
                  && mc.getCurrentServerEntry().ip.equals("gommehd.net")) {
                  f2 = this.getGommeCustomSharpnessBonus(heldItem);
               }
            }
         }

         float f3 = f + f2;
         float f4 = f3;
         float f5 = this.calculatePostDefenseDamage(DamageSource.ANVIL, f4, nearestPlayer2, true, false);
         f3 = f * 1.5F + f2;
         float f6 = f3;
         float f7 = this.calculatePostDefenseDamage(DamageSource.ANVIL, f6, nearestPlayer2, true, false);
         f3 = f * 0.5F;
         float f8 = f3;
         float f9 = this.calculatePostDefenseDamage(DamageSource.ANVIL, f8, nearestPlayer2, true, false);
         f3 = f + f2;
         float f10 = f3;
         float f11 = this.calculatePostDefenseDamage(DamageSource.ANVIL, f10, nearestPlayer2, false, false);
         f3 = f * 1.5F + f2;
         float f12 = f3;
         float f13 = this.calculatePostDefenseDamage(DamageSource.ANVIL, f12, nearestPlayer2, false, false);
         f3 = f * 0.5F;
         float f14 = f3;
         float f15 = this.calculatePostDefenseDamage(DamageSource.ANVIL, f14, nearestPlayer2, false, false);
         if (this.printRawDamageValues != null && this.printRawDamageValues.getValue()) {
            this.outputDebugMessage(d4 + " " + f11 + " " + f13);
         }

         if (this.hasProtectionArmor()) {
            if (this.reducedDamageAlert != null && this.reducedDamageAlert.getValue()) {
               float f18 = this.findClosestExpectedDamage((float)d4, new float[]{f11, f13});
               if (!this.isWithinEpsilon(d4, f18, Math.abs(f11 - f5)) && d4 < f18 && !this.isWithinEpsilon(d4, f9, 0.01F)) {
                  if (this.reducedDamageViolations > 8) {
                     this.outputDebugMessage("Your enemy makes reduced Damage (unsafe) (single)!");
                  }

                  this.reducedDamageViolations += 2;
               }
            }
         } else {
            if (this.isWithinEpsilon(d4, f5, 0.01F)) {
            }

            if (!this.isWithinEpsilon(d4, f5, 0.01F) && !this.isWithinEpsilon(d4, f7, 0.01F) && !this.isWithinEpsilon(d4, f9, 0.01F)) {
               this.outputDebugMessage("Your enemy makes reduced Damage (single)! " + d4 + " " + f11 + " " + f7);
            }
         }

         this.reducedDamageViolations--;
         f3 = (float)d4;
         float[] floats4 = new float[]{f11, f13, f15};
         float f19 = f3;
         this.expectedDamageHistory.add(this.findClosestExpectedDamage(f19, floats4));
         this.actualDamageHistory.add((float)d4);

         while (this.expectedDamageHistory.size() > 10) {
            this.expectedDamageHistory.remove(0);
         }

         while (this.actualDamageHistory.size() > 10) {
            this.actualDamageHistory.remove(0);
         }

         if (this.expectedDamageHistory.size() >= 10 && this.reducedDamageAlert.getValue()) {
            double d23 = this.expectedDamageHistory.stream().mapToDouble(obj -> ((Float)obj).doubleValue()).average().orElse(0.0);
            if (!this.isWithinEpsilon(this.actualDamageHistory.stream().mapToDouble(obj2 -> ((Float)obj2).doubleValue()).average().orElse(0.0), d23, 0.09)) {
               this.outputDebugMessage("Your enemy makes reduced Damage (unsafe) (avg)!");
               this.outputDebugMessage(d4 + " " + f11);
            }
         }
      }

      this.lastRecordedHealth = d2;
      this.lastRecordedAbsorption = d3;
   }

   private double getEffectiveHealth() {
      return mc.player.getCurrentHealth() + mc.player.getAbsorption();
   }

   private String getClickCountColorCode(int n) {
      if (n == 0) {
         return "§3";
      } else if (n == 1) {
         return "§b";
      } else {
         return n >= 3 ? "§c" : "§9";
      }
   }

   private boolean hasProtectionArmor() {
      for (ItemStack stack : mc.player.inventory.armor) {
         if (stack != null && stack.getItem() instanceof ArmorItem && EnchantmentHelper.getLevel(Enchantment.PROTECTION.id, stack) > 0) {
            return true;
         }
      }

      return false;
   }

   private float findClosestExpectedDamage(float f, float[] floats) {
      float maxvalue = Float.MAX_VALUE;
      int n = 0;

      for (int i = 0; i < floats.length; i++) {
         float f3 = Math.abs(floats[i] - f);
         if (f3 < maxvalue) {
            maxvalue = f3;
            n = i;
         }
      }

      return floats[n];
   }

   private float getGommeCustomSharpnessBonus(ItemStack stack) {
      NbtList enchantmentTagList = stack.getEnchantments();
      if (enchantmentTagList != null) {
         for (int i = 0; i < enchantmentTagList.size(); i++) {
            short s = enchantmentTagList.getCompound(i).getShort("id");
            short s2 = enchantmentTagList.getCompound(i).getShort("lvl");
            if (s == 62) {
               return s2 * 1.25F;
            }
         }
      }

      return 0.0F;
   }

   public float calculatePostDefenseDamage(DamageSource damageSource, float f, PlayerEntity player, boolean flag, boolean flag2) {
      if (!damageSource.bypassesArmor() && mc.player.isSwordBlocking() && f > 0.0F) {
         f = (1.0F + f) * 0.5F;
      }

      f = this.applyArmorReduction(damageSource, f, player);
      f = this.applyPotionAndEnchantReduction(damageSource, f, flag, flag2);
      return Math.max(f - mc.player.getAbsorption(), 0.0F);
   }

   public float applyPotionAndEnchantReduction(DamageSource damageSource, float f, boolean flag, boolean flag2) {
      if (damageSource.isUnblockable()) {
         return f;
      }

      if (mc.player.hasStatusEffect(StatusEffect.RESISTANCE) && damageSource != DamageSource.OUT_OF_WORLD) {
         f = f * (25 - (mc.player.getEffectInstance(StatusEffect.RESISTANCE).getAmplifier() + 1) * 5) / 25.0F;
      }

      if (f <= 0.0F) {
         return 0.0F;
      }

      int n3 = 0;
      EnchantmentHelper.PROTECTION_MODIFIER.source = damageSource;
      if (!flag2) {
         for (int i = 0; i < mc.player.inventory.armor.length; i++) {
            ItemStack stack = mc.player.inventory.armor[i];
            if (stack != null && stack.getItem() instanceof ArmorItem) {
               float f3 = 0.0F;
               if (EnchantmentHelper.getLevel(Enchantment.PROTECTION.id, stack) > 0) {
                  int damageModifier = EnchantmentHelper.PROTECTION_MODIFIER
                     .getDamageModifier(Enchantment.PROTECTION, EnchantmentHelper.getLevel(Enchantment.PROTECTION.id, stack));
                  f3 = (damageModifier + 1 >> 1) + ((damageModifier >> 1) + 1) / (flag ? 1.0F : 2.0F);
               }

               n3 = (int)(n3 + f3);
            }
         }
      }

      if (n3 > 20) {
         n3 = 20;
      }

      if (n3 > 0) {
         f = f * (25 - n3) / 25.0F;
      }

      return f;
   }

   private float applyArmorReduction(DamageSource damageSource, float f, PlayerEntity player) {
      if (!damageSource.bypassesArmor()) {
         f = f * (25.0F - this.getTotalArmorPoints()) / 25.0F;
      }

      return f;
   }

   public float getTotalArmorPoints() {
      float f = 0.0F;

      for (int i = 0; i < mc.player.inventory.armor.length; i++) {
         ItemStack stack = mc.player.inventory.armor[i];
         if (stack != null && stack.getItem() instanceof ArmorItem) {
            float damageReduceAmount = ((ArmorItem)stack.getItem()).protection;
            f += damageReduceAmount;
         }
      }

      return f;
   }

   private PlayerEntity findNearestPlayer() {
      double d2 = 1000000.0;
      PlayerEntity player = null;
      if (mc.world == null) {
         return null;
      }

      for (Entity entity : (Iterable<Entity>)(Iterable)mc.world.entities) {
         if (entity instanceof PlayerEntity && entity.getNetworkId() != mc.player.getNetworkId()) {
            double distanceToEntityBox = mc.player.getDistanceToEntityBox(entity);
            if (distanceToEntityBox < d2 && distanceToEntityBox < 6.0) {
               d2 = distanceToEntityBox;
               player = (PlayerEntity)entity;
            }
         }
      }

      return player;
   }

   private boolean isWithinEpsilon(double d2, double d3, double d4) {
      return Math.abs(d2 - d3) <= d4;
   }

   private void logPacketToFile(Packet packet, String str) {
      if (this.pendingPacketLogs.size() > 0) {
         StringBuilder sb = new StringBuilder();

         for (String str2 : (Iterable<String>)(Iterable)this.pendingPacketLogs) {
            if (str2 != null) {
               sb.append(str2);
            }
         }

         this.pendingPacketLogs.clear();

         try {
            File file = new File(ClientPaths.CLIENT_DIR + File.separator + "debug" + File.separator + "PacketLog.txt");
            if (!Files.exists(file.getParentFile().toPath())) {
               try {
                  Files.createDirectories(file.getParentFile().toPath());
               } catch (IOException var13) {
               }
            }

            if (!file.exists()) {
               file.createNewFile();
            }

            Files.write(file.toPath(), sb.toString().getBytes(StandardCharsets.UTF_8), StandardOpenOption.APPEND);
         } catch (IOException var14) {
         }
      }

      if (!(packet instanceof PacketFlushMarker) && !(packet instanceof ServerStatusS2CPacket) && !(packet instanceof ParticleS2CPacket)) {
         StringBuilder sb2 = new StringBuilder(" " + packet.getClass().getSimpleName() + " ");
         Field[] declaredFields = packet.getClass().getDeclaredFields();

         for (Field field : declaredFields) {
            sb2.append(" ");
            sb2.append(field.getName());
            sb2.append(": ");
            field.setAccessible(true);
            Object obj = null;

            try {
               obj = field.get(packet);
            } catch (IllegalAccessException var12) {
            }

            if (obj == null) {
               sb2.append("ERROR");
            } else {
               sb2.append(obj.toString());
            }

            sb2.append(" ");
         }

         try {
            declaredFields = packet.getClass().getSuperclass().getDeclaredFields();

            for (Field field2 : declaredFields) {
               sb2.append(" ");
               sb2.append(field2.getName());
               sb2.append(": ");
               field2.setAccessible(true);
               Object obj2 = null;

               try {
                  obj2 = field2.get(packet);
               } catch (IllegalAccessException var11) {
               }

               if (obj2 == null) {
                  sb2.append("ERROR");
               } else {
                  sb2.append(obj2.toString());
               }

               sb2.append(" ");
            }
         } catch (Exception var15) {
         }

         sb2.append("\r");
         this.pendingPacketLogs.add(str + new SimpleDateFormat().format(new Date()) + sb2.toString());
      }
   }

   public void outputDebugMessage(String str) {
      if (this.serversideChat.getValue()) {
         mc.player.sendChat(Augustus.getInstance().getName() + ": " + str);
      } else {
         this.sendChatMessage(str);
      }
   }

   private boolean isDamageAlertVisible() {
      return this.reducedDamageCheck.getValue();
   }

   private boolean isDamagePrintVisible() {
      return this.reducedDamageCheck.getValue();
   }
}
