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
import net.minecraft.unmapped.C_20099658;
import net.minecraft.unmapped.C_32594356;
import net.minecraft.unmapped.C_45510667;
import net.minecraft.unmapped.C_47465897;
import net.minecraft.unmapped.C_74425583;
import net.minecraft.unmapped.C_82690114;
import net.minecraft.unmapped.C_94584382;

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
      C_74425583 activeTarget = CombatTargetUtil.getActiveTarget();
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
                  activeTarget, (int)Math.min((double)j, this.timerTicks.getValue()), (int)Math.max(j - this.timerTicks.getValue(), 0.0), 0
               )) {
                  this.timerRangeV3State = TimerRangeV3State.CONNECTION_LAG;
                  this.plannedTimerTicks = (int)Math.min((double)j, this.timerTicks.getValue());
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

            this.connectionLagElapsedTicks = this.connectionLagElapsedTicks + mc.getTimer().f_92994442;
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

      this.gameLagElapsedTicks = this.gameLagElapsedTicks + mc.getTimer().f_92994442;
   }

   @Override
   public void onIncomingPacketDelay(EventPacketDelay event) {
   }

   @Override
   public void onOutgoingPacketDelay(EventPacketDelay event) {
      if (this.timerRangeV3State == TimerRangeV3State.CONNECTION_LAG) {
         if (event.getPacket() instanceof C_20099658) {
            this.sendChatMessage("C03");
         }

         event.setDelayed(true);
      } else {
         this.connectionLagElapsedTicks = 0;
      }
   }

   private boolean simulateTimerAdvantage(C_74425583 entity, int n, int n2, int n3) {
      C_94584382 vec;
      C_94584382 vec2;
      if (n2 <= 0) {
         vec2 = new C_94584382(entity.realPosX, entity.realPosY, entity.realPosZ);
         vec = new C_94584382(entity.f_78826675, entity.f_31030949, entity.f_97691941);
      } else {
         double[] doubles = PlayerUtil.predictPlayerPosition(n2 - 1, mc.f_28396371);
         vec = new C_94584382(doubles[0], doubles[1], doubles[2]);
         double[] doubles2 = PlayerUtil.predictTargetPosition(entity, n2 - 1);
         vec2 = new C_94584382(doubles2[0], doubles2[1], doubles2[2]);
      }

      double xCoord = vec.f_96140729;
      double yCoord = vec.f_95060918;
      double zCoord = vec.f_88390642;
      int realPosRotationIncrements = entity.realPosRotationIncrements;

      for (int i = 0; i < n - 1; i++) {
         xCoord = vec.f_96140729 + (vec2.f_96140729 - vec.f_96140729) / Math.max(1, realPosRotationIncrements);
         yCoord = vec.f_95060918 + (vec2.f_95060918 - vec.f_95060918) / Math.max(1, realPosRotationIncrements);
         zCoord = vec.f_88390642 + (vec2.f_88390642 - vec.f_88390642) / Math.max(1, realPosRotationIncrements);
         realPosRotationIncrements--;
      }

      float f = entity.f_89295741 / 2.0F;
      float collisionBorderSize = entity.m_27118460();
      C_82690114 box = new C_82690114(xCoord - f, yCoord, zCoord - f, xCoord + f, yCoord + entity.f_80245663, zCoord + f)
         .m_76425512(collisionBorderSize, collisionBorderSize, collisionBorderSize);
      C_94584382 serverPos = mc.f_28396371.getServerPos();
      C_94584382 prevServerPos = mc.f_28396371.getPrevServerPos();
      C_94584382 vec3 = new C_94584382(
         prevServerPos.f_96140729 + (serverPos.f_96140729 - prevServerPos.f_96140729) / 2.0,
         prevServerPos.f_95060918 + (serverPos.f_95060918 - prevServerPos.f_95060918) / 2.0,
         prevServerPos.f_88390642 + (serverPos.f_88390642 - prevServerPos.f_88390642) / 2.0
      );
      if (n2 > 0 || n3 > 0) {
         vec3 = new C_94584382(serverPos.f_96140729, serverPos.f_95060918, serverPos.f_88390642);
      }

      double[] doubles3 = PlayerUtil.predictPlayerTowardsTarget(n - 1, mc.f_28396371, entity);
      C_94584382 vec4 = new C_94584382(doubles3[0], doubles3[1], doubles3[2]);
      C_94584382 vec5 = new C_94584382(
         vec3.f_96140729 + (vec4.f_96140729 - vec3.f_96140729) / 3.0,
         vec3.f_95060918 + (vec4.f_95060918 - vec3.f_95060918) / 3.0,
         vec3.f_88390642 + (vec4.f_88390642 - vec3.f_88390642) / 3.0
      );
      float f2 = mc.f_28396371.f_89295741 / 2.0F;
      float collisionBorderSize2 = mc.f_28396371.m_27118460();
      C_82690114 box2 = new C_82690114(
            vec5.f_96140729 - f2, vec5.f_95060918, vec5.f_88390642 - f2, vec5.f_96140729 + f2, vec5.f_95060918 + mc.f_28396371.f_80245663, vec5.f_88390642 + f2
         )
         .m_76425512(collisionBorderSize2, collisionBorderSize2, collisionBorderSize2);
      double[] doubles4 = PlayerUtil.predictTargetPosition(entity, n2);
      boolean flag = doubles4[9] == 1.0;
      C_94584382 vec6 = new C_94584382(doubles4[0], doubles4[1], doubles4[2]);
      C_94584382 vec7 = new C_94584382(doubles4[3], doubles4[4], doubles4[5]);
      float f3 = 0.91F;
      if (entity.f_47825615) {
         f3 = entity.f_94306729
               .m_77852500(
                  new C_32594356(C_45510667.m_80489169(vec6.f_96140729), C_45510667.m_80489169(vec6.f_95060918) - 1, C_45510667.m_80489169(vec6.f_88390642))
               )
               .m_41958956()
               .f_87235200
            * 0.91F;
      }

      double d = vec6.f_96140729 - vec7.f_96140729;
      double d2 = vec6.f_95060918 - vec7.f_95060918;
      double d3 = vec6.f_88390642 - vec7.f_88390642;
      if (mc.f_26407825.f_50876584
         && (
            !mc.f_26407825.m_09893682(new C_32594356((int)vec6.f_96140729, 0, (int)vec6.f_88390642))
               || !mc.f_26407825.m_41814513(new C_32594356((int)vec6.f_96140729, 0, (int)vec6.f_88390642)).m_78175674()
         )) {
         if (vec6.f_95060918 > 0.0) {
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
      double d4 = mc.f_28396371.f_78826675 - entity.f_78826675;

      double d5;
      for (d5 = mc.f_28396371.f_97691941 - entity.f_97691941; d4 * d4 + d5 * d5 < 1.0E-4; d5 = (Math.random() - Math.random()) * 0.01) {
         d4 = (Math.random() - Math.random()) * 0.01;
      }

      float f4 = C_45510667.m_14578936(d4 * d4 + d5 * d5);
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

      C_94584382 vec8 = new C_94584382(d, d2, d3);
      C_94584382 vec9 = new C_94584382(doubles3[3], doubles3[4] + mc.f_28396371.m_75246573(), doubles3[5]);
      double d6 = C_45510667.m_07556073(vec9.f_96140729, box.f_87518512, box.f_89130367);
      double d7 = C_45510667.m_07556073(vec9.f_88390642, box.f_85940458, box.f_24562106);
      double d8 = d6 - doubles3[3];
      float f6 = (float)(C_45510667.m_25598974(d7 - doubles3[5], d8) * 180.0 / Math.PI - 90.0);
      int n6 = 1 + C_47465897.m_81396724(mc.f_28396371);
      vec8 = vec8.m_88858529(
         -C_45510667.m_61414107(f6 * (float) Math.PI / 180.0F) * n6 * 0.5F, 0.1, C_45510667.m_64246150(f6 * (float) Math.PI / 180.0F) * n6 * 0.5F
      );
      f3 = 0.91F;
      if (flag) {
         f3 = entity.f_94306729
               .m_77852500(
                  new C_32594356(C_45510667.m_80489169(vec6.f_96140729), C_45510667.m_80489169(vec6.f_95060918) - 1, C_45510667.m_80489169(vec6.f_88390642))
               )
               .m_41958956()
               .f_87235200
            * 0.91F;
      }

      float f7 = 0.16277136F / (f3 * f3 * f3);
      float f8;
      if (flag) {
         f8 = entity.m_77759738() * f7;
      } else {
         f8 = entity.f_12506421;
      }

      float f9 = 0.0F;
      float f10 = 0.98F;
      float f11 = f9 * f9 + f10 * f10;
      if (f11 >= 1.0E-4F) {
         f11 = C_45510667.m_51290972(f11);
         if (f11 < 1.0F) {
            f11 = 1.0F;
         }

         f11 = f8 / f11;
         f9 *= f11;
         f10 *= f11;
         C_94584382 vec10 = new C_94584382(vec6.f_96140729, vec6.f_95060918 + entity.m_75246573(), vec6.f_88390642);
         new C_94584382(
            C_45510667.m_07556073(vec10.f_96140729, box2.f_87518512, box2.f_89130367),
            C_45510667.m_07556073(vec10.f_95060918, box2.f_80314167, box2.f_98553650),
            C_45510667.m_07556073(vec10.f_88390642, box2.f_85940458, box2.f_24562106)
         );
         double d10 = vec8.f_96140729 * -1.0;
         float f12 = (float)(C_45510667.m_25598974(vec8.f_88390642 * -1.0, d10) * 180.0 / Math.PI - 90.0);
         float f13 = C_45510667.m_61414107(f12 * (float) Math.PI / 180.0F);
         float f14 = C_45510667.m_64246150(f12 * (float) Math.PI / 180.0F);
         vec8 = vec8.m_88858529(f9 * f14 - f10 * f13, 0.0, f10 * f14 + f9 * f13);
      }

      C_94584382 vec11 = vec6.m_88217972(vec8);
      C_94584382 vec12 = new C_94584382(vec11.f_96140729, vec11.f_95060918 + entity.m_75246573(), vec11.f_88390642);
      C_94584382 vec13 = new C_94584382(
         C_45510667.m_07556073(vec12.f_96140729, box2.f_87518512, box2.f_89130367),
         C_45510667.m_07556073(vec12.f_95060918, box2.f_80314167, box2.f_98553650),
         C_45510667.m_07556073(vec12.f_88390642, box2.f_85940458, box2.f_24562106)
      );
      C_94584382 vec14 = new C_94584382(doubles3[3], doubles3[4], doubles3[5]);
      C_94584382 vec15 = new C_94584382(vec14.f_96140729, vec14.f_95060918 + mc.f_28396371.m_75246573(), vec14.f_88390642);
      C_94584382 vec16 = new C_94584382(
         C_45510667.m_07556073(vec15.f_96140729, box.f_87518512, box.f_89130367),
         C_45510667.m_07556073(vec15.f_95060918, box.f_80314167, box.f_98553650),
         C_45510667.m_07556073(vec15.f_88390642, box.f_85940458, box.f_24562106)
      );
      double d12 = ClientManagers.moduleManager.killAura.isToggled() && ClientManagers.moduleManager.killAura.target != null
         ? ClientManagers.moduleManager.killAura.currentRange
         : (ClientManagers.moduleManager.range.isCombatRangeActive() ? ClientManagers.moduleManager.range.getCurrentRange() : 3.0);
      if (this.debug.getValue()
         && entity.f_51635995 <= this.maxTargetHurttime.getValue()
         && vec12.m_74339345(vec13) > 3.0
         && vec15.m_74339345(vec16) < d12
         && mc.f_28396371.getDistanceToEntityBox(entity) > 3.0F) {
         this.sendChatMessage(vec12.m_74339345(vec13) + "  " + vec15.m_74339345(vec16));
      }

      return entity.f_51635995 <= this.maxTargetHurttime.getValue()
         && vec12.m_74339345(vec13) > 3.0
         && vec15.m_74339345(vec16) < d12
         && mc.f_28396371.getDistanceToEntityBox(entity) > 3.0F;
   }
}
