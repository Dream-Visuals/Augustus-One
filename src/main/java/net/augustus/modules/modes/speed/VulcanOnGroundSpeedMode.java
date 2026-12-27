package net.augustus.modules.modes.speed;

import net.augustus.Augustus;
import net.augustus.events.EventMotion;
import net.augustus.events.EventMoveEntity;
import net.augustus.events.EventMoveInput;
import net.augustus.events.EventPacket;
import net.augustus.modules.movement.Speed;
import net.augustus.utils.MoveUtil;
import net.augustus.utils.math.Vec2d;
import net.minecraft.entity.living.attribute.EntityAttributes;
import net.minecraft.entity.living.effect.StatusEffect;
import net.minecraft.network.packet.c2s.play.PlayerMoveC2SPacket;

public class VulcanOnGroundSpeedMode extends SpeedMode {
   private boolean spoofingAirGround = false;

   public VulcanOnGroundSpeedMode(String str, Speed speed2) {
      super(str, speed2);
   }

   @Override
   public void onEnable() {
   }

   @Override
   public void onDisable() {
   }

   @Override
   public void onPreUpdate() {
   }

   @Override
   public void onPostUpdate() {
   }

   @Override
   public void onMotion(EventMotion event) {
   }

   @Override
   public void onMoveEntity(EventMoveEntity event) {
      if (mc.player.onGround
         && !(mc.world.getBlockState(mc.player.x, mc.player.y - 1.0, mc.player.z).getBlock().slipperiness > 0.601)
         && mc.player.damagedTimer <= 0
         && !mc.player.input.jumping) {
         float rawMoveStrafe = mc.player.input.rawMoveStrafe;
         float rawMoveForward = mc.player.input.rawMoveForward;
         double[] doubles = MoveUtil.calculateMotion(1.0, rawMoveStrafe, rawMoveForward, Augustus.getInstance().getYawPitchHelper().realYaw);
         Vec2d vec2d = new Vec2d(doubles[0], doubles[1]);
         if (vec2d.length() != 0.0) {
            vec2d = vec2d.normalize();
            double d = 0.0;
            if (mc.player.getEffectInstance(StatusEffect.SPEED) != null) {
               d = 4.0;
            }

            double d2 = 0.2975 + d * 0.075F + (mc.player.getAttribute(EntityAttributes.MOVEMENT_SPEED).get() - 0.2F) * 3.5;
            if (d2 < 0.2975) {
               d2 = 0.2975 + d * 0.075F;
            }

            if (mc.player.ticks % 2 == 0) {
               vec2d = vec2d.scale(d2 + 0.323);
            } else {
               vec2d = vec2d.scale(d2);
            }

            event.setX(vec2d.x);
            event.setZ(vec2d.y);
         }
      }
   }

   @Override
   public void onSendPacket(EventPacket event) {
      if (event.getPacket() instanceof PlayerMoveC2SPacket
         && mc.player.onGround
         && (mc.player.input.rawMoveStrafe != 0.0F || mc.player.input.rawMoveForward != 0.0F)) {
         if (mc.player.damagedTimer > 0) {
            return;
         }

         if (mc.player.input.jumping) {
            return;
         }

         PlayerMoveC2SPacket packet = (PlayerMoveC2SPacket)event.getPacket();
         if (packet.getMinY() % 0.015625 == 0.0) {
            if (mc.world.getBlockState(mc.player.x, mc.player.y - 1.0, mc.player.z).getBlock().slipperiness > 0.601) {
               return;
            }

            packet.setPositionY(packet.getMinY() + 1.0E-4);
            if (mc.player.ticks % 2 == 0) {
               packet.setOnGround(false);
               this.spoofingAirGround = true;
            } else {
               this.spoofingAirGround = false;
            }
         }
      }
   }

   @Override
   public void onPreMoveInput(EventMoveInput event) {
      if (this.spoofingAirGround) {
         event.setJump(false);
      }
   }
}
