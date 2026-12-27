package net.augustus.modules.latency;

import java.awt.Color;
import net.augustus.ClientManagers;
import net.augustus.events.EventGameLoop;
import net.augustus.events.EventPacketDelay;
import net.augustus.events.listeners.GameLoopListener;
import net.augustus.events.listeners.PacketDelayListener;
import net.augustus.modules.Categorys;
import net.augustus.modules.Module;
import net.augustus.modules.latency.helper.TimerRangeV3State;
import net.augustus.settings.BooleanValue;
import net.augustus.settings.DoubleValue;
import net.augustus.utils.combat.CombatTargetUtil;
import net.augustus.utils.player.PlayerUtil;
import net.minecraft.enchantment.EnchantmentHelper;
import net.minecraft.entity.living.LivingEntity;
import net.minecraft.network.packet.c2s.play.PlayerMoveC2SPacket;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;

public class TimerRangeV3 extends Module implements PacketDelayListener, GameLoopListener {
   private final DoubleValue blinkTicks = new DoubleValue(this, "BlinkTicks", 2.0, 0.0, 10.0, 0);
   private final DoubleValue timerTicks = new DoubleValue(this, "TimerTicks", 5.0, 0.0, 10.0, 0);
   private final DoubleValue maxTargetHurttime = new DoubleValue(this, "MaxTargetHurttime", 3.0, 0.0, 10.0, 0);
   private final BooleanValue correct = new BooleanValue(this, "Correct", false);
   private final BooleanValue dynamic = new BooleanValue(this, "Dynamic", true);
   private final BooleanValue debug = new BooleanValue(this, "Debug", false);
   private TimerRangeV3State timerRangeV3State;
   private int gameLagElapsedTicks = 0;
   private int plannedTimerTicks = 0;
   private int plannedConnectionLagTicks = 0;
   private int connectionLagElapsedTicks = 0;

   public TimerRangeV3() {
      super("TimerRangeV3", "ZeitDistanzV3", new Color(23, 233, 123), Categorys.LATENCY);
   }

   @Override
   public void onEnable() {
      this.timerRangeV3State = TimerRangeV3State.NOTHING;
      this.gameLagElapsedTicks = 0;
   }

   @Override
   public void onDisable() {
   }

   @Override
   public void updateEventSubscriptions() {
      this.toggleEventSubscription(16);
      this.toggleEventSubscription(25);
   }

   @Override
   public void onGameLoop(EventGameLoop event) {
      LivingEntity activeTarget = CombatTargetUtil.getActiveTarget();
      event.setAllowSkipRender(this.correct.getValue());
      if (this.timerRangeV3State == TimerRangeV3State.NOTHING && activeTarget != null && event.getElapsedTicks() >= 1) {
         boolean flag = false;
         if (!(this.blinkTicks.getValue() > 0.0)) {
            for (int i = (int)this.timerTicks.getValue(); i > 0; i--) {
               if (this.simulateTimerAdvantage(activeTarget, i, 0, 0)) {
                  this.timerRangeV3State = TimerRangeV3State.TIMER;
                  this.plannedTimerTicks = i;
                  flag = true;
                  break;
               }

               if (!this.dynamic.getValue()) {
                  break;
               }
            }
         } else {
            this.connectionLagElapsedTicks = 0;

            for (int j = (int)((int)this.timerTicks.getValue() + this.blinkTicks.getValue()); j > 0; j--) {
               if (this.simulateTimerAdvantage(
                  activeTarget, (int)Math.min(j, this.timerTicks.getValue()), (int)Math.max(j - this.timerTicks.getValue(), 0.0), 0
               )) {
                  this.timerRangeV3State = TimerRangeV3State.CONNECTION_LAG;
                  this.plannedTimerTicks = (int)Math.min(j, this.timerTicks.getValue());
                  this.plannedConnectionLagTicks = (int)Math.max(j - this.timerTicks.getValue(), 0.0);
                  flag = true;
                  break;
               }

               if (!this.dynamic.getValue()) {
                  break;
               }
            }
         }

         if (!flag) {
            this.timerRangeV3State = TimerRangeV3State.NOTHING;
         }
      }

      if (this.timerRangeV3State == TimerRangeV3State.CONNECTION_LAG) {
         if (activeTarget != null) {
            if (this.connectionLagElapsedTicks >= this.plannedConnectionLagTicks && event.getElapsedTicks() >= 1) {
               this.connectionLagElapsedTicks = 0;
               boolean flag2 = false;

               for (int k = (int)this.timerTicks.getValue(); k > 0; k--) {
                  if (this.simulateTimerAdvantage(activeTarget, k, 0, 0)) {
                     this.timerRangeV3State = TimerRangeV3State.TIMER;
                     this.plannedTimerTicks = k;
                     flag2 = true;
                     break;
                  }

                  if (!this.dynamic.getValue()) {
                     break;
                  }
               }

               if (!flag2) {
                  this.timerRangeV3State = TimerRangeV3State.NOTHING;
                  if (this.debug.getValue()) {
                     this.sendChatMessage("Abort Timer After Connection Lag");
                  }
               }
            } else {
               this.sendChatMessage("LAAG..");
            }

            this.connectionLagElapsedTicks = this.connectionLagElapsedTicks + mc.getTimer().ticksThisFrame;
         } else {
            this.timerRangeV3State = TimerRangeV3State.NOTHING;
            this.connectionLagElapsedTicks = 0;
         }
      }

      if (this.timerRangeV3State == TimerRangeV3State.TIMER) {
         if (activeTarget != null) {
            event.setElapsedTicks(this.plannedTimerTicks);
            this.timerRangeV3State = TimerRangeV3State.GAME_LAG;
            this.gameLagElapsedTicks = 0;
            if (this.debug.getValue()) {
               this.sendChatMessage("TimerSuccessful " + this.plannedTimerTicks);
            }
         } else {
            this.timerRangeV3State = TimerRangeV3State.NOTHING;
         }
      } else if (this.timerRangeV3State == TimerRangeV3State.GAME_LAG) {
         if (this.gameLagElapsedTicks <= this.plannedTimerTicks) {
            event.setElapsedTicks(0);
            event.setRenderPartialTicks(0.0F);
            event.setSkipRender(true);
         } else {
            this.timerRangeV3State = TimerRangeV3State.NOTHING;
            if (this.debug.getValue()) {
               this.sendChatMessage("LastTimerStop");
            }
         }
      }

      this.gameLagElapsedTicks = this.gameLagElapsedTicks + mc.getTimer().ticksThisFrame;
   }

   @Override
   public void onIncomingPacketDelay(EventPacketDelay event) {
   }

   @Override
   public void onOutgoingPacketDelay(EventPacketDelay event) {
      if (this.timerRangeV3State == TimerRangeV3State.CONNECTION_LAG) {
         if (event.getPacket() instanceof PlayerMoveC2SPacket) {
            this.sendChatMessage("C03");
         }

         event.setDelayed(true);
      } else {
         this.connectionLagElapsedTicks = 0;
      }
   }

   private boolean simulateTimerAdvantage(LivingEntity entity, int n, int n2, int n3) {
      Vec3d vec;
      Vec3d vec2;
      if (n2 <= 0) {
         vec2 = new Vec3d(entity.realPosX, entity.realPosY, entity.realPosZ);
         vec = new Vec3d(entity.x, entity.y, entity.z);
      } else {
         double[] doubles = PlayerUtil.predictPlayerPosition(n2 - 1, mc.player);
         vec = new Vec3d(doubles[0], doubles[1], doubles[2]);
         double[] doubles2 = PlayerUtil.predictTargetPosition(entity, n2 - 1);
         vec2 = new Vec3d(doubles2[0], doubles2[1], doubles2[2]);
      }

      double xCoord = vec.x;
      double yCoord = vec.y;
      double zCoord = vec.z;
      int realPosRotationIncrements = entity.realPosRotationIncrements;

      for (int i = 0; i < n - 1; i++) {
         xCoord = vec.x + (vec2.x - vec.x) / Math.max(1, realPosRotationIncrements);
         yCoord = vec.y + (vec2.y - vec.y) / Math.max(1, realPosRotationIncrements);
         zCoord = vec.z + (vec2.z - vec.z) / Math.max(1, realPosRotationIncrements);
         realPosRotationIncrements--;
      }

      float f = entity.width / 2.0F;
      float collisionBorderSize = entity.getPickRadius();
      Box box = new Box(xCoord - f, yCoord, zCoord - f, xCoord + f, yCoord + entity.height, zCoord + f)
         .grown(collisionBorderSize, collisionBorderSize, collisionBorderSize);
      Vec3d serverPos = mc.player.getServerPos();
      Vec3d prevServerPos = mc.player.getPrevServerPos();
      Vec3d vec3 = new Vec3d(
         prevServerPos.x + (serverPos.x - prevServerPos.x) / 2.0,
         prevServerPos.y + (serverPos.y - prevServerPos.y) / 2.0,
         prevServerPos.z + (serverPos.z - prevServerPos.z) / 2.0
      );
      if (n2 > 0 || n3 > 0) {
         vec3 = new Vec3d(serverPos.x, serverPos.y, serverPos.z);
      }

      double[] doubles3 = PlayerUtil.predictPlayerTowardsTarget(n - 1, mc.player, entity);
      Vec3d vec4 = new Vec3d(doubles3[0], doubles3[1], doubles3[2]);
      Vec3d vec5 = new Vec3d(vec3.x + (vec4.x - vec3.x) / 3.0, vec3.y + (vec4.y - vec3.y) / 3.0, vec3.z + (vec4.z - vec3.z) / 3.0);
      float f2 = mc.player.width / 2.0F;
      float collisionBorderSize2 = mc.player.getPickRadius();
      Box box2 = new Box(vec5.x - f2, vec5.y, vec5.z - f2, vec5.x + f2, vec5.y + mc.player.height, vec5.z + f2)
         .grown(collisionBorderSize2, collisionBorderSize2, collisionBorderSize2);
      double[] doubles4 = PlayerUtil.predictTargetPosition(entity, n2);
      boolean flag = doubles4[9] == 1.0;
      Vec3d vec6 = new Vec3d(doubles4[0], doubles4[1], doubles4[2]);
      Vec3d vec7 = new Vec3d(doubles4[3], doubles4[4], doubles4[5]);
      float f3 = 0.91F;
      if (entity.onGround) {
         f3 = entity.entityWorld.getBlockState(new BlockPos(MathHelper.floor(vec6.x), MathHelper.floor(vec6.y) - 1, MathHelper.floor(vec6.z))).getBlock().slipperiness
            * 0.91F;
      }

      double d = vec6.x - vec7.x;
      double d2 = vec6.y - vec7.y;
      double d3 = vec6.z - vec7.z;
      if (mc.world.isClient
         && (!mc.world.isChunkLoaded(new BlockPos((int)vec6.x, 0, (int)vec6.z)) || !mc.world.getChunk(new BlockPos((int)vec6.x, 0, (int)vec6.z)).isLoaded())) {
         if (vec6.y > 0.0) {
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
      double d4 = mc.player.x - entity.x;

      double d5;
      for (d5 = mc.player.z - entity.z; d4 * d4 + d5 * d5 < 1.0E-4; d5 = (Math.random() - Math.random()) * 0.01) {
         d4 = (Math.random() - Math.random()) * 0.01;
      }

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

      Vec3d vec8 = new Vec3d(d, d2, d3);
      Vec3d vec9 = new Vec3d(doubles3[3], doubles3[4] + mc.player.getEyeHeight(), doubles3[5]);
      double d6 = MathHelper.clamp(vec9.x, box.minX, box.maxX);
      double d7 = MathHelper.clamp(vec9.z, box.minZ, box.maxZ);
      double d8 = d6 - doubles3[3];
      float f6 = (float)(MathHelper.fastAtan2(d7 - doubles3[5], d8) * 180.0 / Math.PI - 90.0);
      int n6 = 1 + EnchantmentHelper.getKnockbackLevel(mc.player);
      vec8 = vec8.add(-MathHelper.sin(f6 * (float) Math.PI / 180.0F) * n6 * 0.5F, 0.1, MathHelper.cos(f6 * (float) Math.PI / 180.0F) * n6 * 0.5F);
      f3 = 0.91F;
      if (flag) {
         f3 = entity.entityWorld.getBlockState(new BlockPos(MathHelper.floor(vec6.x), MathHelper.floor(vec6.y) - 1, MathHelper.floor(vec6.z))).getBlock().slipperiness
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
         Vec3d vec10 = new Vec3d(vec6.x, vec6.y + entity.getEyeHeight(), vec6.z);
         new Vec3d(
            MathHelper.clamp(vec10.x, box2.minX, box2.maxX), MathHelper.clamp(vec10.y, box2.minY, box2.maxY), MathHelper.clamp(vec10.z, box2.minZ, box2.maxZ)
         );
         double d10 = vec8.x * -1.0;
         float f12 = (float)(MathHelper.fastAtan2(vec8.z * -1.0, d10) * 180.0 / Math.PI - 90.0);
         float f13 = MathHelper.sin(f12 * (float) Math.PI / 180.0F);
         float f14 = MathHelper.cos(f12 * (float) Math.PI / 180.0F);
         vec8 = vec8.add(f9 * f14 - f10 * f13, 0.0, f10 * f14 + f9 * f13);
      }

      Vec3d vec11 = vec6.add(vec8);
      Vec3d vec12 = new Vec3d(vec11.x, vec11.y + entity.getEyeHeight(), vec11.z);
      Vec3d vec13 = new Vec3d(
         MathHelper.clamp(vec12.x, box2.minX, box2.maxX), MathHelper.clamp(vec12.y, box2.minY, box2.maxY), MathHelper.clamp(vec12.z, box2.minZ, box2.maxZ)
      );
      Vec3d vec14 = new Vec3d(doubles3[3], doubles3[4], doubles3[5]);
      Vec3d vec15 = new Vec3d(vec14.x, vec14.y + mc.player.getEyeHeight(), vec14.z);
      Vec3d vec16 = new Vec3d(
         MathHelper.clamp(vec15.x, box.minX, box.maxX), MathHelper.clamp(vec15.y, box.minY, box.maxY), MathHelper.clamp(vec15.z, box.minZ, box.maxZ)
      );
      double d12 = ClientManagers.moduleManager.killAura.isToggled() && ClientManagers.moduleManager.killAura.target != null
         ? ClientManagers.moduleManager.killAura.currentRange
         : (ClientManagers.moduleManager.range.isCombatRangeActive() ? ClientManagers.moduleManager.range.getCurrentRange() : 3.0);
      if (this.debug.getValue()
         && entity.damagedTimer <= this.maxTargetHurttime.getValue()
         && vec12.distanceTo(vec13) > 3.0
         && vec15.distanceTo(vec16) < d12
         && mc.player.getDistanceToEntityBox(entity) > 3.0F) {
         this.sendChatMessage(vec12.distanceTo(vec13) + "  " + vec15.distanceTo(vec16));
      }

      return entity.damagedTimer <= this.maxTargetHurttime.getValue()
         && vec12.distanceTo(vec13) > 3.0
         && vec15.distanceTo(vec16) < d12
         && mc.player.getDistanceToEntityBox(entity) > 3.0F;
   }
}
