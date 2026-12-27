package net.augustus.modules.modes.anticheat.aim;

import net.augustus.modules.ModuleMode;
import net.augustus.modules.modes.anticheat.AntiCheatPlayerData;
import net.augustus.utils.rotation.Rotation;
import net.minecraft.unmapped.C_03562565;
import net.minecraft.unmapped.C_74425583;
import net.minecraft.unmapped.C_94584382;

public abstract class AbstractAimTrackCheck extends ModuleMode {
   public C_94584382 currentPlayerPos;
   public Rotation prevRotationAcceleration;
   public Rotation targetRotationDelta;
   public Rotation currentRotation = new Rotation();
   public Rotation rotationDelta;
   public C_94584382 prevPlayerPos;
   public C_94584382 targetPos;
   public Rotation prevRotation = new Rotation();
   public Rotation prevTargetRotationDelta;
   public Rotation prevRotationDelta;
   public Rotation rotationAcceleration;

   private void trackTarget(C_74425583 entity) {
   }

   public abstract void onTrackSample(
      Rotation rotation, Rotation rotation2, Rotation rotation3, Rotation rotation4, Rotation rotation5, Rotation rotation6, Rotation rotation7, Rotation rotation8, Rotation rotation9
   );

   @Override
   public void onTick() {
      if (this.antiCheatPlayerData.getTargetEntity() != null && !(mc.f_28396371.getDistanceToEntityBox(this.antiCheatPlayerData.getTargetEntity()) > 7.0F)) {
         this.trackTarget(this.antiCheatPlayerData.getTargetEntity());
      } else {
         this.antiCheatPlayerData.resetTarget();
      }
   }

   public AbstractAimTrackCheck(String str, AntiCheatPlayerData antiCheatPlayerData2) {
      super(str, antiCheatPlayerData2);
      this.rotationDelta = new Rotation();
      this.prevRotationDelta = new Rotation();
      this.targetRotationDelta = new Rotation();
      this.prevTargetRotationDelta = new Rotation();
      this.rotationAcceleration = new Rotation();
      this.prevRotationAcceleration = new Rotation();
      this.currentPlayerPos = new C_94584382(0.0, 0.0, 0.0);
      this.prevPlayerPos = new C_94584382(0.0, 0.0, 0.0);
      this.targetPos = new C_94584382(0.0, 0.0, 0.0);
   }

   @Override
   public void onClientPacket(C_03562565 packet) {
   }
}
