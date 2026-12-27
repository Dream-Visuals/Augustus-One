package net.augustus.modules.modes.jesus;

import net.augustus.events.EventLiquidJump;
import net.augustus.events.EventSwim;
import net.augustus.events.listeners.LiquidJumpListener;
import net.augustus.events.listeners.SwimListener;
import net.augustus.modules.movement.Jesus;
import net.augustus.settings.SettingGroup;
import net.minecraft.enchantment.EnchantmentHelper;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;

public class Swim113JesusMode extends AbstractJesusMode implements SwimListener, LiquidJumpListener {
   public Swim113JesusMode(Jesus jesus, SettingGroup doubleValue) {
      super(jesus, doubleValue, "1.13");
   }

   @Override
   public void updateEventSubscriptions() {
      this.toggleEventSubscription(38);
      this.toggleEventSubscription(67);
   }

   @Override
   public void onEnable() {
   }

   @Override
   public void onDisable() {
   }

   @Override
   public void onSwim(EventSwim event) {
      if (this.shouldApplyJesus()) {
         event.cancel();
         boolean flag = mc.player.velocityY <= 0.0;
         double posY = mc.player.y;
         float f = mc.player.isSprinting() ? 0.9F : 0.8F;
         float f2 = 0.02F;
         float depthStriderModifier = EnchantmentHelper.getDepthStriderLevel(mc.player);
         if (depthStriderModifier > 3.0F) {
            depthStriderModifier = 3.0F;
         }

         if (!mc.player.onGround) {
            depthStriderModifier *= 0.5F;
         }

         if (depthStriderModifier > 0.0F) {
            f += (0.54600006F - f) * depthStriderModifier / 3.0F;
            f2 += (mc.player.getSpeed() - f2) * depthStriderModifier / 3.0F;
         }

         this.applyRelativeMovement(f2, new Vec3d(event.getStrafe(), 0.0, event.getForward()));
         mc.player.move(mc.player.velocityX, mc.player.velocityY, mc.player.velocityZ);
         Vec3d vec2 = new Vec3d(mc.player.velocityX, mc.player.velocityY, mc.player.velocityZ);
         if (mc.player.collidingHorizontally && mc.player.isClimbing()) {
            vec2 = new Vec3d(vec2.x, 0.2, vec2.z);
         }

         mc.player.velocityX = vec2.x * f;
         mc.player.velocityY = vec2.y * 0.8F;
         mc.player.velocityZ = vec2.z * f;
         Vec3d vec3 = new Vec3d(mc.player.velocityX, mc.player.velocityY, mc.player.velocityZ);
         Vec3d vec4 = this.applyFluidFallingMovement(0.08F, flag, vec3);
         mc.player.velocityX = vec4.x;
         mc.player.velocityY = vec4.y;
         mc.player.velocityZ = vec4.z;
         if (mc.player.collidingHorizontally && mc.player.canMove(mc.player.velocityX, mc.player.velocityY + 0.6F - mc.player.y + posY, mc.player.velocityZ)) {
            mc.player.velocityY = 0.3F;
         }
      }
   }

   public void applyRelativeMovement(float f, Vec3d vec) {
      Vec3d inputVector = getInputVector(vec, f, mc.player.yaw);
      mc.player.velocityX = mc.player.velocityX + inputVector.x;
      mc.player.velocityY = mc.player.velocityY + inputVector.y;
      mc.player.velocityZ = mc.player.velocityZ + inputVector.z;
   }

   private static Vec3d getInputVector(Vec3d vec, float f, float f2) {
      double d = vec.lengthSquared();
      if (d < 1.0E-7) {
         return new Vec3d(0.0, 0.0, 0.0);
      }

      Vec3d vec2 = (d > 1.0 ? vec.normalize() : vec).scale(f);
      float f3 = MathHelper.sin(f2 * (float) (Math.PI / 180.0));
      float f4 = MathHelper.cos(f2 * (float) (Math.PI / 180.0));
      return new Vec3d(vec2.x * f4 - vec2.z * f3, vec2.y, vec2.z * f4 + vec2.x * f3);
   }

   public Vec3d applyFluidFallingMovement(double d, boolean flag, Vec3d vec) {
      if (mc.player.isSprinting()) {
         return vec;
      }

      double d2;
      if (flag && Math.abs(vec.y - 0.005) >= 0.003 && Math.abs(vec.y - d / 16.0) < 0.003) {
         d2 = -0.003;
      } else {
         d2 = vec.y - d / 16.0;
      }

      return new Vec3d(vec.x, d2, vec.z);
   }

   @Override
   public void onLiquidJump(EventLiquidJump event) {
      event.setWaterMotionY(0.04F);
   }
}
