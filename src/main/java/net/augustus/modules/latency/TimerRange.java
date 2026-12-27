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
import net.minecraft.unmapped.C_03562565;
import net.minecraft.unmapped.C_34399650;
import net.minecraft.unmapped.C_42232651;
import net.minecraft.unmapped.C_45510667;
import net.minecraft.unmapped.C_54810664;
import net.minecraft.unmapped.C_57778754;
import net.minecraft.unmapped.C_74425583;
import net.minecraft.unmapped.C_82690114;
import net.minecraft.unmapped.C_94584382;
import net.minecraft.unmapped.C_94816707;
import net.minecraft.unmapped.C_20099658.C_12465969;

public class TimerRange extends Module implements PacketDelayListener, MoveInputListener, MotionListener, PacketListener, TimerUpdateListener {
   public long timerBalanceMs = 0L;
   public long lastMotionTimeMs;
   public final TimeHelper balanceRecoveryTimer = new TimeHelper();
   public final TimeHelper activationDelayTimer = new TimeHelper();
   public final TimeHelper worldChangeTimer = new TimeHelper();
   private C_34399650 lastWorld = null;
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
      if (this.lastWorld == null || this.lastWorld != mc.f_26407825) {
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
      this.lastWorld = mc.f_26407825;
   }

   @Override
   public void onIncomingPacketDelay(EventPacketDelay event) {
      C_57778754 thePlayer = mc.f_28396371;
      if (!this.fixMode.getSelectedValue().equals("None") && thePlayer != null && thePlayer.f_41909716 > 10) {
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
         && mc.f_26407825 != null
         && mc.f_28396371 != null
         && (!this.notInLiquid.getValue() || !mc.f_28396371.m_26067036() && !mc.f_28396371.m_16897760())
         && !ClientManagers.moduleManager.airStuck.isToggled()
         && (!ClientManagers.moduleManager.bugUp.buggingUp || !ClientManagers.moduleManager.bugUp.isToggled())
         && (!this.forbiddenSneak.getValue() || !mc.f_28396371.m_40164672())
         && (!this.clickCheck.getValue() || mc.f_58088711.f_16700522.m_70603120())
         && (!this.onlyOnGround.getValue() || mc.f_28396371.f_47825615)
         && this.activationDelayTimer.reached((long)this.delay.getValue())
         && (
            ClientManagers.moduleManager.killAura.isToggled() && ClientManagers.moduleManager.killAura.target != null
               || ClientManagers.moduleManager.aimBot.isToggled() && ClientManagers.moduleManager.aimBot.target != null
               || !this.onlyKillAura.getValue()
         )) {
         for (int i = (int)this.timerTicksForward.getValue(); i >= 1; i--) {
            for (Object obj : mc.f_26407825.f_97717459) {
               if (obj instanceof C_74425583) {
                  if (this.onlyKillAura.getValue()) {
                     obj = CombatTargetUtil.getActiveTargetOrDefault((C_74425583)obj);
                  }

                  if (obj instanceof C_54810664) {
                     C_54810664 entityOtherPlayerMP = (C_54810664)obj;
                     float f = entityOtherPlayerMP.f_89295741 / 2.0F;
                     float height = entityOtherPlayerMP.f_80245663;
                     int n = entityOtherPlayerMP.f_00652100;
                     double d = entityOtherPlayerMP.f_78826675 + (entityOtherPlayerMP.f_13718234 - entityOtherPlayerMP.f_78826675) / Math.max(1, n);
                     double d2 = entityOtherPlayerMP.f_31030949 + (entityOtherPlayerMP.f_98729689 - entityOtherPlayerMP.f_31030949) / Math.max(1, n);
                     double d3 = entityOtherPlayerMP.f_97691941 + (entityOtherPlayerMP.f_25686687 - entityOtherPlayerMP.f_97691941) / Math.max(1, n);
                     n--;

                     for (int j = 0; j < i; j++) {
                        d = entityOtherPlayerMP.f_78826675 + (entityOtherPlayerMP.f_13718234 - entityOtherPlayerMP.f_78826675) / Math.max(1, n);
                        d2 = entityOtherPlayerMP.f_31030949 + (entityOtherPlayerMP.f_98729689 - entityOtherPlayerMP.f_31030949) / Math.max(1, n);
                        d3 = entityOtherPlayerMP.f_97691941 + (entityOtherPlayerMP.f_25686687 - entityOtherPlayerMP.f_97691941) / Math.max(1, n);
                        n--;
                     }

                     float collisionBorderSize = ((C_42232651)obj).m_27118460();
                     C_82690114 box = new C_82690114(d - f, d2, d3 - f, d + f, d2 + height, d3 + f);
                     box = box.m_76425512(collisionBorderSize, collisionBorderSize, collisionBorderSize);
                     float moveStrafe = mc.f_28396371.f_92990329.f_54482307;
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
                              floats2[idx] = mc.f_28396371.f_92990329.f_81168741;
                           } else {
                              floats2[idx] = mc.f_28396371.f_92990329.f_81168741 * ((float[])this.forwardMovePatterns.get(m))[idx];
                           }
                        }

                        double[] doubles = PlayerUtil.predictPlayerWithInputArrays(Math.max(0, i - 1), mc.f_28396371, floats2, floats);
                        double d7 = mc.f_28396371.getServerPos().f_96140729 + (doubles[0] - mc.f_28396371.getServerPos().f_96140729) / 3.0;
                        double d8 = mc.f_28396371.getServerPos().f_95060918 + (doubles[1] - mc.f_28396371.getServerPos().f_95060918) / 3.0;
                        double d9 = mc.f_28396371.getServerPos().f_88390642 + (doubles[2] - mc.f_28396371.getServerPos().f_88390642) / 3.0;
                        C_94584382 vec = new C_94584382(doubles[3], doubles[4] + mc.f_28396371.m_75246573(), doubles[5]);
                        C_94584382 vec2 = new C_94584382(
                           C_45510667.m_07556073(vec.f_96140729, box.f_87518512, box.f_89130367),
                           C_45510667.m_07556073(vec.f_95060918, box.f_80314167, box.f_98553650),
                           C_45510667.m_07556073(vec.f_88390642, box.f_85940458, box.f_24562106)
                        );
                        C_82690114 box2 = entityOtherPlayerMP.m_41837471().m_76425512(collisionBorderSize, collisionBorderSize, collisionBorderSize);
                        C_94584382 positionEyes = mc.f_28396371.m_53162711(1.0F);
                        C_94584382 vec3 = new C_94584382(
                           C_45510667.m_07556073(positionEyes.f_96140729, box2.f_87518512, box2.f_89130367),
                           C_45510667.m_07556073(positionEyes.f_95060918, box2.f_80314167, box2.f_98553650),
                           C_45510667.m_07556073(positionEyes.f_88390642, box2.f_85940458, box2.f_24562106)
                        );
                        C_94584382 vec4 = new C_94584382(
                           entityOtherPlayerMP.f_13718234, entityOtherPlayerMP.f_98729689 + entityOtherPlayerMP.m_75246573(), entityOtherPlayerMP.f_25686687
                        );
                        double d10 = ClientManagers.moduleManager.killAura.isToggled() && ClientManagers.moduleManager.killAura.target != null
                           ? ClientManagers.moduleManager.killAura.currentRange
                           : (ClientManagers.moduleManager.range.isCombatRangeActive() ? ClientManagers.moduleManager.range.getCurrentRange() : 3.0);
                        C_82690114 box3 = new C_82690114(d7 - f, d8, d9 - f, d7 + f, d8 + height, d9 + f)
                           .m_76425512(collisionBorderSize, collisionBorderSize, collisionBorderSize);
                        C_94584382 vec5 = new C_94584382(
                           C_45510667.m_07556073(vec4.f_96140729, box3.f_87518512, box3.f_89130367),
                           C_45510667.m_07556073(vec4.f_95060918, box3.f_80314167, box3.f_98553650),
                           C_45510667.m_07556073(vec4.f_88390642, box3.f_85940458, box3.f_24562106)
                        );
                        boolean flag = false;
                        if (vec.m_74339345(vec2) < d10 && vec4.m_74339345(vec5) > 3.0 - this.tolerance.getValue() && positionEyes.m_74339345(vec3) > 3.0) {
                           if (m == 0) {
                              flag = true;
                           }

                           if (event.getElapsedTicks() == 1) {
                              double distance = vec4.m_74339345(vec5);
                              if (distance > d4) {
                                 d4 = distance;
                                 n2 = m;
                                 d5 = vec4.m_74339345(vec5);
                                 d6 = vec.m_74339345(vec2);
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
      C_03562565 packet = event.getPacket();
      if (packet instanceof C_12465969) {
         this.lastPosLookTimeMs = System.currentTimeMillis();
      }

      if (packet instanceof C_94816707) {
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
