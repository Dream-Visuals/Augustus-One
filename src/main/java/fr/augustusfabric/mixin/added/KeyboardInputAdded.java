package fr.augustusfabric.mixin.added;

import fr.augustusfabric.added.KeyBindingStatics;
import net.augustus.Augustus;
import net.augustus.events.EventMoveInput;
import net.augustus.events.MoveInputStage;
import net.augustus.events.listeners.MoveInputListener;
import net.augustus.utils.interfaces.MC;
import net.augustus.utils.player.PlayerUtil;
import net.augustus.utils.rotation.MoveFixMode;
import net.augustus.utils.rotation.RotationUtil;
import net.minecraft.client.Minecraft;
import net.minecraft.unmapped.C_08381405;
import net.minecraft.unmapped.C_23708450;
import net.minecraft.unmapped.C_45510667;
import net.minecraft.unmapped.C_76792751;
import net.minecraft.unmapped.C_94584382;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(C_08381405.class)
public abstract class KeyboardInputAdded extends C_08381405 implements MC {
   protected KeyboardInputAdded() {
      super((net.minecraft.unmapped.C_76792751)null);
   }

   @Shadow @Final private net.minecraft.unmapped.C_76792751 f_29295226;
   @Shadow private float rawMoveForward;
   @Shadow private float rawMoveStrafe;

   public boolean moveFixActive;
   public float targetPitch;
   public float targetYaw;
   public float yawDriftOffset;

   public void updatePlayerMoveState(float f, float f2) {
      this.targetYaw = f;
      this.targetPitch = f2;
      if (Augustus.getInstance().getModuleManager().snapTap.isToggled()
         && !KeyBindingStatics.getPressedMovementKeys().isEmpty()
         && mc.f_70816363 == null) {
         this.updateNullMovementKeys();
      } else {
         this.updateVanillaMovementKeys();
      }

      this.rawMoveForward = super.f_81168741;
      this.rawMoveStrafe = super.f_54482307;
      super.f_92317429 = this.f_29295226.f_94470987.m_70603120();
      super.f_28813338 = this.f_29295226.f_89071996.m_70603120();
      EventMoveInput event = MoveInputListener.postMoveInput(super.f_54482307, super.f_81168741, super.f_92317429, super.f_28813338, MoveInputStage.PRE);
      super.f_54482307 = event.getMoveStrafe();
      super.f_81168741 = event.getMoveForward();
      super.f_92317429 = event.isJump();
      super.f_28813338 = event.isSneak();
      double sneakForwardMultiplier = event.getSneakForwardMultiplier();
      double sneakStrafeMultiplier = event.getSneakStrafeMultiplier();
      if (super.f_28813338) {
         super.f_54482307 = (float)(super.f_54482307 * sneakStrafeMultiplier);
         super.f_81168741 = (float)(super.f_81168741 * sneakForwardMultiplier);
      }

      float moveForward2 = super.f_81168741;
      float moveStrafe2 = super.f_54482307;
      if (!this.moveFixActive && event.getMoveFixMode() == MoveFixMode.NONE) {
         this.yawDriftOffset = 0.0F;
      } else {
         float yaw = event.getYaw();
         if (moveForward2 < 0.0F) {
            yaw += 180.0F;
         }

         float f3 = 1.0F;
         if (moveForward2 < 0.0F) {
            f3 = -0.5F;
         } else if (moveForward2 > 0.0F) {
            f3 = 0.5F;
         }

         if (moveStrafe2 > 0.0F) {
            yaw -= 90.0F * f3;
         }

         if (moveStrafe2 < 0.0F) {
            yaw += 90.0F * f3;
         }

         float f4 = C_45510667.m_83449261(event.getYaw() + this.yawDriftOffset - Minecraft.m_20213497().f_28396371.f_80130373);
         float f5 = 0.0F;
         float f6 = 0.0F;
         if (f4 >= 22.5 && f4 < 67.5) {
            f6 += super.f_54482307;
            f5 += super.f_81168741;
            f6 -= super.f_81168741;
            f5 += super.f_54482307;
         } else if (f4 >= 67.5 && f4 < 112.5) {
            f6 -= super.f_81168741;
            f5 += super.f_54482307;
         } else if (f4 >= 112.5 && f4 < 157.5) {
            f6 -= super.f_54482307;
            f5 -= super.f_81168741;
            f6 -= super.f_81168741;
            f5 += super.f_54482307;
         } else if (f4 >= 157.5 || f4 <= -157.5) {
            f6 -= super.f_54482307;
            f5 -= super.f_81168741;
         } else if (f4 > -157.5 && f4 <= -112.5) {
            f6 -= super.f_54482307;
            f5 -= super.f_81168741;
            f6 += super.f_81168741;
            f5 -= super.f_54482307;
         } else if (f4 > -112.5 && f4 <= -67.5) {
            f6 += super.f_81168741;
            f5 -= super.f_54482307;
         } else if (f4 > -67.5 && f4 <= -22.5) {
            f6 += super.f_54482307;
            f5 += super.f_81168741;
            f6 += super.f_81168741;
            f5 -= super.f_54482307;
         } else {
            f6 += super.f_54482307;
            f5 += super.f_81168741;
         }

         if (super.f_28813338) {
            super.f_81168741 = (float)C_45510667.m_07556073(f5, -sneakForwardMultiplier, sneakForwardMultiplier);
            super.f_54482307 = (float)C_45510667.m_07556073(f6, -sneakStrafeMultiplier, sneakStrafeMultiplier);
         } else {
            f5 = (float)C_45510667.m_07556073(f5, -1.0, 1.0);
            f6 = (float)C_45510667.m_07556073(f6, -1.0, 1.0);
            if (event.isPreventInstantReverse()) {
               float f7 = f - f5;
               if (f7 >= 2.0F) {
                  f5 = 0.0F;
               }

               if (f7 <= -2.0F) {
                  f5 = 0.0F;
               }
            }

            super.f_81168741 = f5;
            super.f_54482307 = f6;
         }

         if (event.getMoveFixMode() == MoveFixMode.ADVANCED) {
            double[] doubles = PlayerUtil.predictPlayerPosition(0, mc.f_28396371);
            C_94584382 vec = new C_94584382(doubles[0], doubles[1], doubles[2]);
            double d = vec.f_96140729 - mc.f_28396371.f_78826675;
            float f8 = RotationUtil.updateAngle(
               yaw, (float)(Math.atan2(vec.f_88390642 - mc.f_28396371.f_97691941, d) * 180.0 / Math.PI - 90.0), 180.0F
            );
            this.yawDriftOffset += yaw - f8;
         } else {
            this.yawDriftOffset = 0.0F;
         }
      }

      this.moveFixActive = event.getMoveFixMode() != MoveFixMode.NONE;
   }

   public void updateNullMovementKeys() {
      super.f_54482307 = 0.0F;
      super.f_81168741 = 0.0F;
      int keyCode = this.f_29295226.f_15607202.m_31350030();
      int keyCode2 = this.f_29295226.f_25268871.m_31350030();
      int keyCode3 = this.f_29295226.f_20678369.m_31350030();
      int keyCode4 = this.f_29295226.f_46759128.m_31350030();
      boolean flag = false;
      boolean flag2 = false;

      for (int i = KeyBindingStatics.getPressedMovementKeys().size() - 1; i >= 0; i--) {
         int keyCode5 = ((C_23708450)KeyBindingStatics.getPressedMovementKeys().get(i)).m_31350030();
         if (!flag && (keyCode5 == keyCode || keyCode5 == keyCode4)) {
            if (keyCode5 == keyCode) {
               super.f_81168741 = 1.0F;
            } else if (this.f_29295226.f_46759128.m_70603120()) {
               super.f_81168741 = -1.0F;
            }

            flag = true;
         }

         if (!flag2 && (keyCode5 == keyCode3 || keyCode5 == keyCode2)) {
            if (keyCode5 == keyCode3) {
               super.f_54482307 = 1.0F;
            } else if (this.f_29295226.f_25268871.m_70603120()) {
               super.f_54482307 = -1.0F;
            }

            flag2 = true;
         }
      }
   }

   public void updateVanillaMovementKeys() {
      super.f_54482307 = 0.0F;
      super.f_81168741 = 0.0F;
      if (this.f_29295226.f_15607202.m_70603120()) {
         super.f_81168741++;
      }

      if (this.f_29295226.f_46759128.m_70603120()) {
         super.f_81168741--;
      }

      if (this.f_29295226.f_20678369.m_70603120()) {
         super.f_54482307++;
      }

      if (this.f_29295226.f_25268871.m_70603120()) {
         super.f_54482307--;
      }
   }

   @Inject(method = "<init>(Lnet/minecraft/unmapped/C_76792751;)V", at = @At("CTOR_HEAD"), require = 0)
   private void augustus$initFields$0(C_76792751 value, CallbackInfo ci) {
      this.moveFixActive = false;
      this.yawDriftOffset = 0.0F;
   }
}
