package net.augustus.modules.latency;

import java.awt.Color;
import java.util.Optional;
import java.util.function.ToDoubleFunction;
import net.augustus.ClientManagers;
import net.augustus.events.EventGameLoop;
import net.augustus.events.EventLoadWorld;
import net.augustus.events.EventPacketDelay;
import net.augustus.events.listeners.GameLoopListener;
import net.augustus.events.listeners.LoadWorldListener;
import net.augustus.events.listeners.PacketDelayListener;
import net.augustus.modules.Categorys;
import net.augustus.modules.Module;
import net.augustus.settings.BooleanValue;
import net.augustus.settings.DoubleValue;
import net.augustus.settings.SettingGroup;
import net.augustus.settings.SettingVisibilityCondition;
import net.augustus.settings.StringValue;
import net.augustus.settings.TargetSelectionSettings;
import net.augustus.utils.TimeHelper;
import net.augustus.utils.combat.CombatTargetUtil;
import net.augustus.utils.combat.EntityTargetSelector;
import net.augustus.utils.combat.TargetFilterPresets;
import net.augustus.utils.math.NumberFormatUtil;
import net.augustus.utils.player.PlayerUtil;
import net.augustus.utils.simulation.EntityMovementPredictor;
import net.minecraft.client.entity.living.player.LocalClientPlayerEntity;
import net.minecraft.enchantment.EnchantmentHelper;
import net.minecraft.entity.Entity;
import net.minecraft.entity.living.LivingEntity;
import net.minecraft.network.packet.Packet;
import net.minecraft.network.packet.c2s.play.PlayerInteractEntityC2SPacket;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;

public class TimerRangeV2 extends Module implements GameLoopListener, PacketDelayListener, LoadWorldListener {
   private final BooleanValue dynamicLagTicks = new BooleanValue(this, "DynamicLagTicks", true);
   private final DoubleValue lagTickDiff;
   private final DoubleValue lagTicks;
   private final DoubleValue timerTicks;
   private final DoubleValue maxTargetHurttime;
   public final DoubleValue delay;
   private final BooleanValue correct;
   private final BooleanValue dynamic;
   private final BooleanValue accurate;
   private final BooleanValue debug;
   private final BooleanValue onlyOnGround;
   private final BooleanValue notInLiquid;
   private final StringValue fixMode;
   private final BooleanValue extreme;
   private final SettingGroup targets;
   private final BooleanValue onlyWhileKillAura;
   private final TargetSelectionSettings targetSelection;
   private final DoubleValue preAimRange;
   public final TimeHelper lastPhaseChangeTimer;
   private final TimeHelper cooldownTimer;
   private boolean delayingIncoming;
   private boolean canTimerTarget;
   private boolean preStopCompleted;
   public int stage;
   private int plannedTimerTicks;
   private int unusedCounter;
   private int configuredLagTicks;
   private int initialPlannedTicks;
   private int elapsedStageTicks;
   private Box predictedTargetBox;
   private boolean extremeDelayActive;

   public TimerRangeV2() {
      super("TimerRangeV2", "ZeitDistanzV2", new Color(23, 233, 123), Categorys.LATENCY);
      DoubleValue lagTickDiffSetting = new DoubleValue(this, "LagTickDiff", 3.0, 0.0, 10.0, 0);
      BooleanValue dynamicLagTicks2 = this.dynamicLagTicks;
      this.lagTickDiff = lagTickDiffSetting.visibleWhen(() -> dynamicLagTicks2.getValue());
      DoubleValue lagTicksSetting = new DoubleValue(this, "LagTicks", 1.0, 0.0, 10.0, 0);
      SettingVisibilityCondition condition2 = () -> !this.dynamicLagTicks.getValue();
      this.lagTicks = lagTicksSetting.visibleWhen(condition2);
      this.timerTicks = new DoubleValue(this, "TimerTicks", 5.0, 0.0, 10.0, 0);
      this.maxTargetHurttime = new DoubleValue(this, "MaxTargetHurttime", 3.0, 0.0, 10.0, 0);
      this.delay = new DoubleValue(this, "Delay", 500.0, 0.0, 4000.0, 0);
      this.correct = new BooleanValue(this, "Correct", false);
      this.dynamic = new BooleanValue(this, "Dynamic", true);
      this.accurate = new BooleanValue(this, "Accurate", false);
      this.debug = new BooleanValue(this, "Debug", false);
      this.onlyOnGround = new BooleanValue(this, "OnlyOnGround", false);
      this.notInLiquid = new BooleanValue(this, "NotInLiquid", false);
      this.fixMode = new StringValue(this, "FixMode", "None", new String[]{"None", "Fix1", "Fix2"});
      this.extreme = new BooleanValue(this, "Extreme", false);
      this.targets = new SettingGroup(this, "Targets");
      this.onlyWhileKillAura = new BooleanValue(this, "OnlyWhileKillAura", true, this.targets);
      TargetSelectionSettings targetSelectionSettings = new TargetSelectionSettings(this, TargetFilterPresets.createCombatFilter(), this.targets).withSorting();
      SettingVisibilityCondition condition3 = () -> !this.onlyWhileKillAura.getValue();
      this.targetSelection = targetSelectionSettings.withVisibility(condition3);
      DoubleValue preAimRangeSetting = new DoubleValue(this, "PreAimRange", 4.0, 0.0, 15.0, 1, this.targets);
      SettingVisibilityCondition condition4 = () -> !this.onlyWhileKillAura.getValue();
      this.preAimRange = preAimRangeSetting.visibleWhen(condition4);
      this.lastPhaseChangeTimer = new TimeHelper();
      this.cooldownTimer = new TimeHelper();
      this.delayingIncoming = false;
      this.canTimerTarget = false;
      this.preStopCompleted = false;
      this.stage = 0;
      this.plannedTimerTicks = 0;
      this.unusedCounter = 0;
      this.configuredLagTicks = 0;
      this.initialPlannedTicks = 0;
      this.elapsedStageTicks = 0;
      this.predictedTargetBox = null;
      this.extremeDelayActive = false;
   }

   @Override
   public void onEnable() {
      this.canTimerTarget = false;
      this.delayingIncoming = false;
      this.preStopCompleted = false;
      this.elapsedStageTicks = 0;
      this.resetStageAndCooldown();
      this.plannedTimerTicks = 0;
      this.configuredLagTicks = 0;
      this.initialPlannedTicks = 0;
   }

   @Override
   public void onDisable() {
      this.targetSelection.setCurrentTarget((Entity)null);
   }

   @Override
   public void updateEventSubscriptions() {
      this.toggleEventSubscription(16);
      this.toggleEventSubscription(25);
      this.toggleEventSubscription(17);
   }

   @Override
   public void onIncomingPacketDelay(EventPacketDelay event) {
      LocalClientPlayerEntity thePlayer = mc.player;
      if (!this.fixMode.getSelectedValue().equals("None") && thePlayer != null && thePlayer.ticks > 10) {
         event.setDelayed(this.delayingIncoming);
      }
   }

   @Override
   public void onOutgoingPacketDelay(EventPacketDelay event) {
      Packet packet = event.getPacket();
      if (!this.extreme.getValue() || this.stage != 3) {
         this.extremeDelayActive = false;
      } else if (packet instanceof PlayerInteractEntityC2SPacket && !this.extremeDelayActive) {
         this.extremeDelayActive = true;
      } else if (this.extremeDelayActive) {
         event.setDelayed(true);
      }
   }

   @Override
   public void onLoadWorld(EventLoadWorld event) {
      this.targetSelection.setCurrentTarget((Entity)null);
   }

   @Override
   public void onGameLoop(EventGameLoop event) {
      LivingEntity entity = this.findTarget();
      event.setAllowSkipRender(this.correct.getValue());
      int value2 = (int)this.timerTicks.getValue();
      this.preStopCompleted = this.lagTicks.getValue() <= 0.0 && !this.dynamicLagTicks.getValue() || this.preStopCompleted;
      if (!this.dynamicLagTicks.getValue()) {
         this.configuredLagTicks = (int)this.lagTicks.getValue();
      }

      if (event.getElapsedTicks() >= 1) {
         if (!this.preStopCompleted) {
            if (this.stage == 0) {
               if (!this.cooldownTimer.reached(this.delay.getValue())) {
                  return;
               }

               int n = (int)(this.dynamicLagTicks.getValue() ? value2 - this.lagTickDiff.getValue() : this.lagTicks.getValue());
               if (entity == null) {
                  this.canTimerTarget = false;
               } else {
                  for (int i = value2; i > Math.max(1, n); i--) {
                     if (this.simulateTimerAdvantage(entity, i, Math.max(0, n))) {
                        this.canTimerTarget = true;
                        this.plannedTimerTicks = i;
                        this.initialPlannedTicks = i;
                        break;
                     }

                     this.canTimerTarget = false;
                     if (!this.dynamic.getValue()) {
                        this.canTimerTarget = false;
                        break;
                     }
                  }
               }

               if (this.canTimerTarget) {
                  this.stage = n > 0 ? 1 : 2;
                  this.elapsedStageTicks = 0;
                  if (this.debug.getValue()) {
                     short s = 13673;
                     this.sendChatMessage("PreStop");
                  }
               }
            }
         } else {
            if (!this.cooldownTimer.reached(this.delay.getValue())) {
               return;
            }

            int n3 = (int)(this.dynamicLagTicks.getValue() ? this.plannedTimerTicks - this.lagTickDiff.getValue() : this.lagTicks.getValue());
            if (this.elapsedStageTicks >= n3 && this.stage != 3) {
               if (entity == null) {
                  this.canTimerTarget = false;
               } else {
                  int n4 = this.dynamicLagTicks.getValue() ? (int)Math.max(this.plannedTimerTicks, this.lagTickDiff.getValue()) : value2;

                  for (int j = n4; j > Math.max(1, n3); j--) {
                     if (this.simulateTimerAdvantage(entity, j, 0)) {
                        this.canTimerTarget = true;
                        this.plannedTimerTicks = j;
                        break;
                     }

                     this.canTimerTarget = false;
                     if (!this.dynamic.getValue()) {
                        this.canTimerTarget = false;
                        break;
                     }
                  }
               }

               this.stage = 2;
            }
         }
      }

      if (this.stage == 1) {
         if (this.canTimerTarget) {
            this.predictedTargetBox = null;
            event.setElapsedTicks(0);
            event.setRenderPartialTicks(0.0F);
            event.setSkipRender(true);
            this.preStopCompleted = true;
            this.delayingIncoming = true;
            this.lastPhaseChangeTimer.reset();
         }
      } else if (this.stage == 2) {
         if (this.canTimerTarget) {
            event.setElapsedTicks(this.plannedTimerTicks);
            this.stage = 3;
            this.elapsedStageTicks = 0;
            this.initialPlannedTicks = 0;
            if (this.debug.getValue()) {
               this.sendChatMessage("TimerSuccessful " + this.plannedTimerTicks);
            }

            this.lastPhaseChangeTimer.reset();
            if (this.fixMode.getSelectedValue().equals("Fix2")) {
               this.delayingIncoming = true;
            }
         } else if (this.dynamicLagTicks.getValue()) {
            if ((int)(this.plannedTimerTicks - this.lagTickDiff.getValue()) > 0) {
               event.setElapsedTicks((int)this.lagTicks.getValue());
               this.resetStageAndCooldown();
               this.preStopCompleted = false;
               this.initialPlannedTicks = 0;
               if (this.debug.getValue()) {
                  this.sendChatMessage("TimerAbort");
               }

               this.lastPhaseChangeTimer.reset();
               this.delayingIncoming = false;
            }
         } else if (this.lagTicks.getValue() > 0.0) {
            event.setElapsedTicks((int)this.lagTicks.getValue());
            this.resetStageAndCooldown();
            this.preStopCompleted = false;
            this.initialPlannedTicks = 0;
            if (this.debug.getValue()) {
               this.sendChatMessage("TimerAbort");
            }

            this.lastPhaseChangeTimer.reset();
            this.delayingIncoming = false;
         }
      } else if (this.stage == 3) {
         int n6 = this.dynamicLagTicks.getValue()
            ? (int)(this.plannedTimerTicks - Math.max(0.0, this.plannedTimerTicks - this.lagTickDiff.getValue()))
            : (int)(this.plannedTimerTicks - this.lagTicks.getValue());
         if (this.elapsedStageTicks <= n6) {
            this.predictedTargetBox = null;
            event.setElapsedTicks(0);
            event.setRenderPartialTicks(0.0F);
            event.setSkipRender(true);
            this.preStopCompleted = false;
            this.lastPhaseChangeTimer.reset();
            this.delayingIncoming = true;
         } else {
            this.resetStageAndCooldown();
            if (this.debug.getValue()) {
               this.sendChatMessage("LastTimerStop");
            }

            this.delayingIncoming = false;
         }
      }

      this.elapsedStageTicks = this.elapsedStageTicks + mc.getTimer().ticksThisFrame;
      this.targetSelection.setCurrentTarget(entity);
   }

   private LivingEntity findTarget() {
      LivingEntity activeTarget = CombatTargetUtil.getActiveTarget();
      if (!this.onlyWhileKillAura.getValue() && activeTarget == null) {
         EntityTargetSelector entityTargetSelector = EntityTargetSelector.of(mc.world.entities);
         entityTargetSelector = entityTargetSelector.withTargetFilter(this.targetSelection.getTargetFilter()).filterFocus();
         entityTargetSelector = entityTargetSelector.maxDistance(this.preAimRange.getValue());
         ToDoubleFunction toDoubleFunction = this.targetSelection
            .createTargetComparatorKey(
               ClientManagers.rotationController.getPreviousRotation(),
               ClientManagers.moduleManager.range.isCombatRangeActive() ? ClientManagers.moduleManager.range.getCurrentRange() : 3.0
            );
         Optional optional = entityTargetSelector.sortBy(toDoubleFunction).findBest();
         return optional.isPresent() && optional.get() instanceof LivingEntity ? (LivingEntity)optional.get() : null;
      } else {
         return activeTarget;
      }
   }

   private boolean simulateTimerAdvantage(LivingEntity entity, int n, int n2) {
      if ((!this.onlyOnGround.getValue() || mc.player.onGround)
         && (!this.notInLiquid.getValue() || !mc.player.isInWater() && !mc.player.isInLava())
         && (
            !ClientManagers.moduleManager.killAura.isToggled()
               || !ClientManagers.moduleManager.killAura.rangeMode.getSelectedValue().equals("Grim")
               || !ClientManagers.moduleManager.killAura.grimRangeActive
         )
         && entity.ticks >= 20) {
         Vec3d vec = new Vec3d(entity.x, entity.y, entity.z);
         Vec3d vec2;
         if (n2 <= 0) {
            vec2 = new Vec3d(entity.realPosX, entity.realPosY, entity.realPosZ);
         } else {
            Vec3d vec3 = EntityMovementPredictor.predictConstantHorizontalPosition(entity, n2);
            vec2 = fr.augustusfabric.compat.Ctors.new_Vec3d(vec3);
         }

         double xCoord = vec.x;
         double yCoord = vec.y;
         double zCoord = vec.z;
         int realPosRotationIncrements = entity.realPosRotationIncrements;

         for (int i = 0; i < n - 1; i++) {
            xCoord += (vec2.x - xCoord) / Math.max(1, realPosRotationIncrements);
            yCoord += (vec2.y - yCoord) / Math.max(1, realPosRotationIncrements);
            zCoord += (vec2.z - zCoord) / Math.max(1, realPosRotationIncrements);
            realPosRotationIncrements--;
         }

         float f = entity.width / 2.0F;
         float collisionBorderSize = entity.getPickRadius();
         Box box = new Box(xCoord - f, yCoord, zCoord - f, xCoord + f, yCoord + entity.height, zCoord + f)
            .grown(collisionBorderSize, collisionBorderSize, collisionBorderSize);
         Vec3d serverPos = mc.player.getServerPos();
         Vec3d prevServerPos = mc.player.getPrevServerPos();
         Vec3d vec4 = new Vec3d(
            prevServerPos.x + (serverPos.x - prevServerPos.x) / 2.0,
            prevServerPos.y + (serverPos.y - prevServerPos.y) / 2.0,
            prevServerPos.z + (serverPos.z - prevServerPos.z) / 2.0
         );
         if (this.initialPlannedTicks > 0 || n2 > 0) {
            vec4 = new Vec3d(serverPos.x, serverPos.y, serverPos.z);
         }

         double[] doubles = PlayerUtil.predictPlayerTowardsTarget(n - 1, mc.player, entity);
         Vec3d vec5 = new Vec3d(doubles[0], doubles[1], doubles[2]);
         double xCoord2 = vec4.x;
         double yCoord2 = vec4.y;
         double zCoord2 = vec4.z;
         int n4 = 3;

         do {
            xCoord2 += (vec5.x - xCoord2) / n4;
            yCoord2 += (vec5.y - yCoord2) / n4;
            zCoord2 += (vec5.z - zCoord2) / n4;
         } while (--n4 >= 2);

         Vec3d vec6 = new Vec3d(xCoord2, yCoord2, zCoord2);
         Vec3d vec7 = new Vec3d(vec4.x + (vec5.x - vec4.x) / 3.0, vec4.y + (vec5.y - vec4.y) / 3.0, vec4.z + (vec5.z - vec4.z) / 3.0);
         float f2 = mc.player.width / 2.0F;
         float collisionBorderSize2 = mc.player.getPickRadius();
         Box box2 = new Box(vec6.x - f2, vec6.y, vec6.z - f2, vec6.x + f2, vec6.y + mc.player.height, vec6.z + f2)
            .grown(collisionBorderSize2, collisionBorderSize2, collisionBorderSize2);
         Box box3 = new Box(vec7.x - f2, vec7.y, vec7.z - f2, vec7.x + f2, vec7.y + mc.player.height, vec7.z + f2)
            .grown(collisionBorderSize2, collisionBorderSize2, collisionBorderSize2);
         Vec3d vec8 = EntityMovementPredictor.predictConstantHorizontalPosition(entity, n2 + 1);
         Vec3d vec9 = EntityMovementPredictor.predictConstantHorizontalPosition(entity, n2);
         boolean flag = EntityMovementPredictor.predictFullState(entity, n2 + 1)[9] == 1.0;
         Vec3d vec10 = fr.augustusfabric.compat.Ctors.new_Vec3d(vec8);
         Vec3d vec11 = fr.augustusfabric.compat.Ctors.new_Vec3d(vec9);
         float f3 = 0.91F;
         if (flag) {
            f3 = entity.entityWorld.getBlockState(new BlockPos(MathHelper.floor(vec10.x), MathHelper.floor(vec10.y) - 1, MathHelper.floor(vec10.z))).getBlock().slipperiness
               * 0.91F;
         }

         double d = vec10.x - vec11.x;
         double d2 = vec10.y - vec11.y;
         double d3 = vec10.z - vec11.z;
         if (mc.world.isClient
            && (
               !mc.world.isChunkLoaded(new BlockPos((int)vec10.x, 0, (int)vec10.z))
                  || !mc.world.getChunk(new BlockPos((int)vec10.x, 0, (int)vec10.z)).isLoaded()
            )) {
            if (vec10.y > 0.0) {
               d2 = -0.1;
            } else {
               d2 = 0.0;
            }
         } else {
            d2 -= 0.08;
         }

         d2 *= 0.98F;
         d *= f3;
         d3 *= f3;
         double d4 = mc.player.x - vec11.x;
         double d5 = mc.player.z - vec11.z;
         float f4 = MathHelper.sqrt(d4 * d4 + d5 * d5);
         float f5 = 0.4F;
         d /= 2.0;
         d2 /= 2.0;
         d3 /= 2.0;
         d -= d4 / f4 * f5;
         d2 += f5;
         d3 -= d5 / f4 * f5;
         if (d2 > 0.4F) {
            d2 = 0.4F;
         }

         Vec3d vec12 = new Vec3d(d, d2, d3);
         Vec3d vec13 = new Vec3d(doubles[3], doubles[4] + mc.player.getEyeHeight(), doubles[5]);
         double d6 = MathHelper.clamp(vec13.x, box.minX, box.maxX);
         double d7 = MathHelper.clamp(vec13.z, box.minZ, box.maxZ);
         double d8 = d6 - doubles[3];
         float f6 = (float)(MathHelper.fastAtan2(d7 - doubles[5], d8) * 180.0 / Math.PI - 90.0);
         int n8 = 1 + EnchantmentHelper.getKnockbackLevel(mc.player);
         vec12 = vec12.add(-MathHelper.sin(f6 * (float) Math.PI / 180.0F) * n8 * 0.5F, 0.1, MathHelper.cos(f6 * (float) Math.PI / 180.0F) * n8 * 0.5F);
         f3 = 0.91F;
         if (flag) {
            f3 = entity.entityWorld.getBlockState(new BlockPos(MathHelper.floor(vec10.x), MathHelper.floor(vec10.y) - 1, MathHelper.floor(vec10.z))).getBlock().slipperiness
               * 0.91F;
         }

         float f7 = 0.16277136F / (f3 * f3 * f3);
         float f8;
         if (flag) {
            f8 = entity.getSpeed() * f7;
         } else {
            f8 = entity.speedInAir;
         }

         float f9 = 0.0F;
         float f10 = 0.98F;
         float f11 = f9 * f9 + f10 * f10;
         if (f11 >= 1.0E-4F) {
            f11 = MathHelper.sqrt(f11);
            if (f11 < 1.0F) {
               f11 = 1.0F;
            }

            f11 = f8 / f11;
            f9 *= f11;
            f10 *= f11;
            Vec3d vec14 = new Vec3d(vec10.x, vec10.y + entity.getEyeHeight(), vec10.z);
            new Vec3d(
               MathHelper.clamp(vec14.x, box2.minX, box2.maxX),
               MathHelper.clamp(vec14.y, box2.minY, box2.maxY),
               MathHelper.clamp(vec14.z, box2.minZ, box2.maxZ)
            );
            double d10 = vec12.x * -1.0;
            float f12 = (float)(MathHelper.fastAtan2(vec12.z * -1.0, d10) * 180.0 / Math.PI - 90.0);
            float f13 = MathHelper.sin(f12 * (float) Math.PI / 180.0F);
            float f14 = MathHelper.cos(f12 * (float) Math.PI / 180.0F);
            vec12 = vec12.add(f9 * f14 - f10 * f13, 0.0, f10 * f14 + f9 * f13);
         }

         Vec3d vec15 = vec10.add(vec12);
         Vec3d vec16 = new Vec3d(vec15.x, vec15.y + entity.getEyeHeight(), vec15.z);
         Vec3d vec17 = new Vec3d(
            MathHelper.clamp(vec16.x, box2.minX, box2.maxX), MathHelper.clamp(vec16.y, box2.minY, box2.maxY), MathHelper.clamp(vec16.z, box2.minZ, box2.maxZ)
         );
         Vec3d vec18 = new Vec3d(vec10.x, vec10.y + entity.getEyeHeight(), vec10.z);
         Vec3d vec19 = new Vec3d(
            MathHelper.clamp(vec18.x, box3.minX, box3.maxX), MathHelper.clamp(vec18.y, box3.minY, box3.maxY), MathHelper.clamp(vec18.z, box3.minZ, box3.maxZ)
         );
         Vec3d vec20 = new Vec3d(doubles[3], doubles[4], doubles[5]);
         Vec3d vec21 = new Vec3d(vec20.x, vec20.y + mc.player.getEyeHeight(), vec20.z);
         Vec3d vec22 = new Vec3d(
            MathHelper.clamp(vec21.x, box.minX, box.maxX), MathHelper.clamp(vec21.y, box.minY, box.maxY), MathHelper.clamp(vec21.z, box.minZ, box.maxZ)
         );
         double d12 = ClientManagers.moduleManager.killAura.isToggled() && ClientManagers.moduleManager.killAura.target != null
            ? ClientManagers.moduleManager.killAura.currentRange
            : (ClientManagers.moduleManager.range.isCombatRangeActive() ? ClientManagers.moduleManager.range.getCurrentRange() : 3.0);
         if (this.debug.getValue()
            && entity.damagedTimer <= this.maxTargetHurttime.getValue()
            && (vec18.distanceTo(vec19) > 3.0 || !this.accurate.getValue())
            && vec16.distanceTo(vec17) > 3.0
            && vec21.distanceTo(vec22) < d12
            && mc.player.getDistanceToEntityBox(entity) > 3.0F) {
            String str = NumberFormatUtil.formatDecimal(vec18.distanceTo(vec19), 4)
               + "  "
               + NumberFormatUtil.formatDecimal(vec16.distanceTo(vec17), 4)
               + "  "
               + NumberFormatUtil.formatDecimal(vec21.distanceTo(vec22), 4);
            this.sendChatMessage(str);
         }

         boolean flag2 = entity.damagedTimer <= this.maxTargetHurttime.getValue()
            && (vec18.distanceTo(vec19) > 3.0 || !this.accurate.getValue())
            && vec16.distanceTo(vec17) > 3.0
            && vec21.distanceTo(vec22) < d12
            && mc.player.getDistanceToEntityBox(entity) > 3.0F;
         this.predictedTargetBox = flag2 ? box : null;
         return flag2;
      } else {
         return false;
      }
   }

   private void resetStageAndCooldown() {
      this.stage = 0;
      this.cooldownTimer.reset();
   }

   public boolean hasPredictedTargetBox() {
      return this.isToggled() && this.predictedTargetBox != null;
   }

   public Box getPredictedTargetBox() {
      return this.predictedTargetBox;
   }
}
