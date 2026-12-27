package net.augustus.modules.modes.anticheat.autoclicker;

import java.util.ArrayList;
import java.util.HashMap;
import net.augustus.modules.ModuleMode;
import net.augustus.modules.modes.anticheat.AntiCheatPlayerData;
import net.augustus.utils.TimeHelper;
import net.augustus.utils.combat.CombatTargetUtil;
import net.minecraft.entity.living.LivingEntity;
import net.minecraft.network.packet.Packet;
import net.minecraft.network.packet.c2s.play.PlayerInteractEntityC2SPacket;
import net.minecraft.network.packet.c2s.play.PlayerMoveC2SPacket;
import net.minecraft.network.packet.c2s.play.PlayerInteractEntityC2SPacket.Action;
import net.minecraft.world.HitResult.Type;

public abstract class AbstractHurtTimeClickCheck extends ModuleMode {
   private LivingEntity currentTarget;
   private final TimeHelper timeHelper;
   private int attacksThisTick;
   private int sampleWindowSize;
   private final HashMap hurtTimeAttackSamples = new HashMap();
   private int lastTargetHurtTime;

   @Override
   public void onClientPacket(Packet packet) {
      if (packet instanceof PlayerMoveC2SPacket) {
         LivingEntity lookedAtTarget = this.getLookedAtTarget();
         if (lookedAtTarget != null) {
            this.currentTarget = lookedAtTarget;
            this.timeHelper.reset();
         }

         if (this.timeHelper.reached(3000L)) {
            this.currentTarget = null;
         }

         if (this.currentTarget != null) {
            if (mc.crosshairTarget != null && mc.crosshairTarget.entity instanceof LivingEntity && this.currentTarget.damagedTimer != this.lastTargetHurtTime) {
               ((ArrayList)this.hurtTimeAttackSamples.get(this.currentTarget.damagedTimer)).add(this.attacksThisTick);
            }

            this.lastTargetHurtTime = this.currentTarget.damagedTimer;
         }

         this.attacksThisTick = 0;
         if (this.hurtTimeAttackSamples.isEmpty()) {
            this.resetHurtTimeSamples();
         }

         for (int i = 0; i < 11; i++) {
            ArrayList list2 = (ArrayList)this.hurtTimeAttackSamples.get(i);

            while (list2.size() > this.sampleWindowSize) {
               list2.remove(0);
            }
         }

         this.analyzeHurtTimeSamples(this.hurtTimeAttackSamples);
      } else if (packet instanceof PlayerInteractEntityC2SPacket && ((PlayerInteractEntityC2SPacket)packet).getAction() == Action.ATTACK) {
         this.attacksThisTick++;
      }
   }

   private void resetHurtTimeSamples() {
      this.hurtTimeAttackSamples.clear();

      for (int i = 0; i < 11; i++) {
         this.hurtTimeAttackSamples.put(i, new ArrayList());
      }
   }

   private LivingEntity getLookedAtTarget() {
      LivingEntity entity = null;
      if (mc.crosshairTarget != null && mc.crosshairTarget.type == Type.ENTITY && mc.crosshairTarget.entity instanceof LivingEntity) {
         entity = (LivingEntity)mc.crosshairTarget.entity;
      }

      return CombatTargetUtil.getActiveTargetOrDefault(entity);
   }

   @Override
   public void onTick() {
   }

   @Override
   public void onClearTarget() {
      this.currentTarget = null;
   }

   public abstract void analyzeHurtTimeSamples(HashMap var1);

   @Override
   public void resetState() {
      this.resetHurtTimeSamples();
   }

   public AbstractHurtTimeClickCheck(String str, AntiCheatPlayerData antiCheatPlayerData2, int n) {
      super(str, antiCheatPlayerData2);
      this.timeHelper = new TimeHelper();
      this.lastTargetHurtTime = 0;
      this.sampleWindowSize = n;
      this.visibleInGui = true;
   }
}
