package net.augustus.modules.latency;

import java.awt.Color;
import java.util.ArrayList;
import net.augustus.ClientManagers;
import net.augustus.events.EventMotion;
import net.augustus.events.EventMoveInput;
import net.augustus.events.EventPacket;
import net.augustus.events.EventPacketDelay;
import net.augustus.events.EventTimerUpdate;
import net.augustus.events.listeners.MotionListener;
import net.augustus.events.listeners.MoveInputListener;
import net.augustus.events.listeners.PacketDelayListener;
import net.augustus.events.listeners.PacketListener;
import net.augustus.events.listeners.TimerUpdateListener;
import net.augustus.modules.Categorys;
import net.augustus.modules.Module;
import net.augustus.settings.BooleanValue;
import net.augustus.settings.DoubleValue;
import net.augustus.settings.RangeSetting;
import net.augustus.settings.StringValue;
import net.augustus.utils.TimeHelper;
import net.augustus.utils.combat.CombatTargetUtil;
import net.augustus.utils.math.DefaultRandomGenerator;
import net.augustus.utils.player.PlayerUtil;
import net.augustus.utils.world.BlockUtil;
import net.minecraft.client.entity.living.player.LocalClientPlayerEntity;
import net.minecraft.client.entity.living.player.RemoteClientPlayerEntity;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.entity.Entity;
import net.minecraft.entity.living.LivingEntity;
import net.minecraft.network.packet.Packet;
import net.minecraft.network.packet.c2s.play.PlayerInteractEntityC2SPacket;
import net.minecraft.network.packet.c2s.play.PlayerMoveC2SPacket.PositionAndAngles;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;

public class TimerRange extends Module implements PacketDelayListener, MoveInputListener, MotionListener, PacketListener, TimerUpdateListener {
   public long timerBalanceMs = 0L;
   public long lastMotionTimeMs;
   public final TimeHelper balanceRecoveryTimer = new TimeHelper();
   public final TimeHelper activationDelayTimer = new TimeHelper();
   public final TimeHelper worldChangeTimer = new TimeHelper();
   private ClientWorld lastWorld = null;
   public final DoubleValue delay = new DoubleValue(this, "Delay", 0.0, 0.0, 20000.0, 0);
   public final DoubleValue timerTicksForward = new DoubleValue(this, "TimerTicksForward", 5.0, 1.0, 10.0, 0);
   public final DoubleValue tolerance = new DoubleValue(this, "Tolerance", 0.0, -1.0, 1.0, 2);
   public final BooleanValue balanceCheck = new BooleanValue(this, "BalanceCheck", true);
   public final RangeSetting additionalStop = new RangeSetting(this, "AdditionalStop", 1.0, 0.0, 0.0, 300.0, 0);
   public final BooleanValue onlyOnGround = new BooleanValue(this, "OnlyOnGround", false);
   public final BooleanValue dynamic = new BooleanValue(this, "Dynamic", true);
   public final BooleanValue onlyKillAura = new BooleanValue(this, "OnlyKillAura", true);
   public final BooleanValue notInLiquid = new BooleanValue(this, "NotInLiquid", false);
   public final BooleanValue clickCheck = new BooleanValue(this, "ClickCheck", false);
   public final BooleanValue forbiddenSneak = new BooleanValue(this, "ForbiddenSneak", true);
   public final StringValue fixMode = new StringValue(this, "FixMode", "None", new String[]{"None", "Fix1", "Fix2"});
   public int fastAttackScore = 0;
   private long lastPosLookTimeMs = System.currentTimeMillis();
   private boolean delayingIncoming = false;
   private int selectedPatternIndex = 0;
   private int patternTickIndex = 0;
   private int additionalStopMs = 0;
   private final ArrayList forwardMovePatterns = new ArrayList();

   public TimerRange() {
      super("TimerRange", "ZeitDistanz", new Color(23, 233, 123), Categorys.LATENCY);
      this.forwardMovePatterns.add(new float[]{1.0F, 1.0F});
      this.forwardMovePatterns.add(new float[]{0.0F, 1.0F});
      this.forwardMovePatterns.add(new float[]{0.0F, 0.0F});
      this.forwardMovePatterns.add(new float[]{-1.0F, 0.0F});
      this.forwardMovePatterns.add(new float[]{-1.0F, -1.0F});
      this.forwardMovePatterns.add(new float[]{-1.0F, 1.0F});
   }

   @Override
   public void onEnable() {
      this.timerBalanceMs = -1L;
      this.lastMotionTimeMs = System.currentTimeMillis();
   }

   @Override
   public void onDisable() {
      this.lastWorld = null;
   }

   @Override
   public void updateEventSubscriptions() {
      this.toggleEventSubscription(25);
      this.toggleEventSubscription(21);
      this.toggleEventSubscription(18);
      this.toggleEventSubscription(26);
      this.toggleEventSubscription(42);
   }

   @Override
   public void onPreMotion(EventMotion event) {
      if (this.lastWorld == null || this.lastWorld != mc.world) {
         this.worldChangeTimer.reset();
      }

      if (!this.worldChangeTimer.reached(500L)) {
         this.timerBalanceMs = -1L;
         this.lastMotionTimeMs = System.currentTimeMillis();
      }

      this.balanceRecoveryTimer.reset();
      long l2 = System.currentTimeMillis() - this.lastMotionTimeMs;
      this.timerBalanceMs += (l2 - 50L) * -1L;
      this.lastMotionTimeMs = System.currentTimeMillis();
      this.timerBalanceMs = Math.max(-100L, this.timerBalanceMs);
      this.lastWorld = mc.world;
   }

   @Override
   public void onIncomingPacketDelay(EventPacketDelay event) {
      LocalClientPlayerEntity thePlayer = mc.player;
      if (!this.fixMode.getSelectedValue().equals("None") && thePlayer != null && thePlayer.ticks > 10) {
         event.setDelayed(this.delayingIncoming);
      }
   }

   @Override
   public void onPreMoveInput(EventMoveInput event) {
      if (this.patternTickIndex < 2) {
         event.setMoveForward(((float[])this.forwardMovePatterns.get(this.selectedPatternIndex))[this.patternTickIndex] * event.getMoveForward());
      }

      this.patternTickIndex++;
   }

   @Override
   public void onTimerUpdate(EventTimerUpdate event) {
      this.delayingIncoming = false;
      if ((
            !ClientManagers.moduleManager.killAura.isToggled()
               || !ClientManagers.moduleManager.killAura.rangeMode.getSelectedValue().equals("Grim")
               || !ClientManagers.moduleManager.killAura.grimRangeActive
         )
         && !BlockUtil.isScaffoldActiveAndValid()
         && mc.isNotInGui()
         && mc.world != null
         && mc.player != null
         && (!this.notInLiquid.getValue() || !mc.player.isInWater() && !mc.player.isInLava())
         && !ClientManagers.moduleManager.airStuck.isToggled()
         && (!ClientManagers.moduleManager.bugUp.buggingUp || !ClientManagers.moduleManager.bugUp.isToggled())
         && (!this.forbiddenSneak.getValue() || !mc.player.isSneaking())
         && (!this.clickCheck.getValue() || mc.options.attackKey.isPressed())
         && (!this.onlyOnGround.getValue() || mc.player.onGround)
         && this.activationDelayTimer.reached((long)this.delay.getValue())
         && (
            ClientManagers.moduleManager.killAura.isToggled() && ClientManagers.moduleManager.killAura.target != null
               || ClientManagers.moduleManager.aimBot.isToggled() && ClientManagers.moduleManager.aimBot.target != null
               || !this.onlyKillAura.getValue()
         )) {
         for (int i = (int)this.timerTicksForward.getValue(); i >= 1; i--) {
            for (Object obj : mc.world.entities) {
               if (obj instanceof LivingEntity) {
                  if (this.onlyKillAura.getValue()) {
                     obj = CombatTargetUtil.getActiveTargetOrDefault((LivingEntity)obj);
                  }

                  if (obj instanceof RemoteClientPlayerEntity) {
                     RemoteClientPlayerEntity entityOtherPlayerMP = (RemoteClientPlayerEntity)obj;
                     float f = entityOtherPlayerMP.width / 2.0F;
                     float height = entityOtherPlayerMP.height;
                     int n = entityOtherPlayerMP.lerpSteps;
                     double d = entityOtherPlayerMP.x + (entityOtherPlayerMP.lerpX - entityOtherPlayerMP.x) / Math.max(1, n);
                     double d2 = entityOtherPlayerMP.y + (entityOtherPlayerMP.lerpY - entityOtherPlayerMP.y) / Math.max(1, n);
                     double d3 = entityOtherPlayerMP.z + (entityOtherPlayerMP.lerpZ - entityOtherPlayerMP.z) / Math.max(1, n);
                     n--;

                     for (int j = 0; j < i; j++) {
                        d = entityOtherPlayerMP.x + (entityOtherPlayerMP.lerpX - entityOtherPlayerMP.x) / Math.max(1, n);
                        d2 = entityOtherPlayerMP.y + (entityOtherPlayerMP.lerpY - entityOtherPlayerMP.y) / Math.max(1, n);
                        d3 = entityOtherPlayerMP.z + (entityOtherPlayerMP.lerpZ - entityOtherPlayerMP.z) / Math.max(1, n);
                        n--;
                     }

                     float collisionBorderSize = ((Entity)obj).getPickRadius();
                     Box box = new Box(d - f, d2, d3 - f, d + f, d2 + height, d3 + f);
                     box = box.grown(collisionBorderSize, collisionBorderSize, collisionBorderSize);
                     float moveStrafe = mc.player.input.movementSideways;
                     float[] floats = new float[i];
                     float[] floats2 = new float[i];

                     for (int k = 0; k < i; k++) {
                        floats[k] = moveStrafe;
                     }

                     int n2 = -1337;
                     double d4 = 0.0;
                     double d5 = 0.0;
                     double d6 = 0.0;

                     for (int m = 0; m < this.forwardMovePatterns.size(); m++) {
                        for (int idx = 0; idx < i; idx++) {
                           if (idx >= ((float[])this.forwardMovePatterns.get(m)).length) {
                              floats2[idx] = mc.player.input.movementForward;
                           } else {
                              floats2[idx] = mc.player.input.movementForward * ((float[])this.forwardMovePatterns.get(m))[idx];
                           }
                        }

                        double[] doubles = PlayerUtil.predictPlayerWithInputArrays(Math.max(0, i - 1), mc.player, floats2, floats);
                        double d7 = mc.player.getServerPos().x + (doubles[0] - mc.player.getServerPos().x) / 3.0;
                        double d8 = mc.player.getServerPos().y + (doubles[1] - mc.player.getServerPos().y) / 3.0;
                        double d9 = mc.player.getServerPos().z + (doubles[2] - mc.player.getServerPos().z) / 3.0;
                        Vec3d vec = new Vec3d(doubles[3], doubles[4] + mc.player.getEyeHeight(), doubles[5]);
                        Vec3d vec2 = new Vec3d(
                           MathHelper.clamp(vec.x, box.minX, box.maxX),
                           MathHelper.clamp(vec.y, box.minY, box.maxY),
                           MathHelper.clamp(vec.z, box.minZ, box.maxZ)
                        );
                        Box box2 = entityOtherPlayerMP.getShape().grown(collisionBorderSize, collisionBorderSize, collisionBorderSize);
                        Vec3d positionEyes = mc.player.getEyePosition(1.0F);
                        Vec3d vec3 = new Vec3d(
                           MathHelper.clamp(positionEyes.x, box2.minX, box2.maxX),
                           MathHelper.clamp(positionEyes.y, box2.minY, box2.maxY),
                           MathHelper.clamp(positionEyes.z, box2.minZ, box2.maxZ)
                        );
                        Vec3d vec4 = new Vec3d(
                           entityOtherPlayerMP.lerpX, entityOtherPlayerMP.lerpY + entityOtherPlayerMP.getEyeHeight(), entityOtherPlayerMP.lerpZ
                        );
                        double d10 = ClientManagers.moduleManager.killAura.isToggled() && ClientManagers.moduleManager.killAura.target != null
                           ? ClientManagers.moduleManager.killAura.currentRange
                           : (ClientManagers.moduleManager.range.isCombatRangeActive() ? ClientManagers.moduleManager.range.getCurrentRange() : 3.0);
                        Box box3 = new Box(d7 - f, d8, d9 - f, d7 + f, d8 + height, d9 + f)
                           .grown(collisionBorderSize, collisionBorderSize, collisionBorderSize);
                        Vec3d vec5 = new Vec3d(
                           MathHelper.clamp(vec4.x, box3.minX, box3.maxX),
                           MathHelper.clamp(vec4.y, box3.minY, box3.maxY),
                           MathHelper.clamp(vec4.z, box3.minZ, box3.maxZ)
                        );
                        boolean flag = false;
                        if (vec.distanceTo(vec2) < d10 && vec4.distanceTo(vec5) > 3.0 - this.tolerance.getValue() && positionEyes.distanceTo(vec3) > 3.0) {
                           if (m == 0) {
                              flag = true;
                           }

                           if (event.getElapsedTicks() == 1) {
                              double distance = vec4.distanceTo(vec5);
                              if (distance > d4) {
                                 d4 = distance;
                                 n2 = m;
                                 d5 = vec4.distanceTo(vec5);
                                 d6 = vec.distanceTo(vec2);
                              }
                           }
                        }

                        if (!flag || i <= 2) {
                           break;
                        }
                     }

                     if (n2 >= 0) {
                        this.selectedPatternIndex = n2;
                        event.setElapsedPartialTicks(i);
                        this.additionalStopMs = DefaultRandomGenerator.instance.nextInt(this.additionalStop.getMinValue(), this.additionalStop.getMaxValue());
                        if (ClientManagers.moduleManager.debug.isToggled() && ClientManagers.moduleManager.debug.timerRangeDebug.getValue()) {
                           String str = "Timered:  " + d5 + "  " + d6;
                           ClientManagers.moduleManager.debug.outputDebugMessage(str);
                        }

                        this.delayingIncoming = this.fixMode.getSelectedValue().equals("Fix2");
                        this.balanceRecoveryTimer.reset();
                        this.activationDelayTimer.reset();
                        this.patternTickIndex = 0;
                     }

                     if (!this.dynamic.getValue()
                        || this.onlyKillAura.getValue()
                           && (obj == ClientManagers.moduleManager.killAura.target || obj == ClientManagers.moduleManager.aimBot.target)) {
                        break;
                     }
                  }
               }
            }
         }
      }

      if (this.balanceCheck.getValue() && this.timerBalanceMs > 0L) {
         long l = this.timerBalanceMs + this.additionalStopMs;
         if (!this.balanceRecoveryTimer.reached(l)) {
            event.setElapsedPartialTicks(0.0F);
            this.delayingIncoming = true;
         }
      }
   }

   @Override
   public void onPacketSend(EventPacket event) {
      Packet packet = event.getPacket();
      if (packet instanceof PositionAndAngles) {
         this.lastPosLookTimeMs = System.currentTimeMillis();
      }

      if (packet instanceof PlayerInteractEntityC2SPacket) {
         long l = System.currentTimeMillis() - this.lastPosLookTimeMs;
         if (l < 23L && l > 0L) {
            this.fastAttackScore++;
            if (this.fastAttackScore > 10) {
               this.fastAttackScore = 10;
            }
         } else if (this.fastAttackScore > 0) {
            this.fastAttackScore--;
         }
      }
   }
}
