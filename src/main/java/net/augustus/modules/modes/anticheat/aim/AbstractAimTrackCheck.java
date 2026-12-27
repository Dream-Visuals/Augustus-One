package net.augustus.modules.modes.anticheat.aim;

import net.augustus.modules.ModuleMode;
import net.augustus.modules.modes.anticheat.AntiCheatPlayerData;
import net.augustus.utils.rotation.Rotation;
import net.minecraft.entity.living.LivingEntity;
import net.minecraft.network.packet.Packet;
import net.minecraft.util.math.Vec3d;

public abstract class AbstractAimTrackCheck extends ModuleMode {
   public Vec3d currentPlayerPos;
   public Rotation prevRotationAcceleration;
   public Rotation targetRotationDelta;
   public Rotation currentRotation = new Rotation();
   public Rotation rotationDelta;
   public Vec3d prevPlayerPos;
   public Vec3d targetPos;
   public Rotation prevRotation = new Rotation();
   public Rotation prevTargetRotationDelta;
   public Rotation prevRotationDelta;
   public Rotation rotationAcceleration;

   private void trackTarget(LivingEntity entity) {
   }

   public abstract void onTrackSample(
      Rotation var1, Rotation var2, Rotation var3, Rotation var4, Rotation var5, Rotation var6, Rotation var7, Rotation var8, Rotation var9
   );

   @Override
   public void onTick() {
      if (this.antiCheatPlayerData.getTargetEntity() != null && !(mc.player.getDistanceToEntityBox(this.antiCheatPlayerData.getTargetEntity()) > 7.0F)) {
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
      this.currentPlayerPos = new Vec3d(0.0, 0.0, 0.0);
      this.prevPlayerPos = new Vec3d(0.0, 0.0, 0.0);
      this.targetPos = new Vec3d(0.0, 0.0, 0.0);
   }

   @Override
   public void onClientPacket(Packet packet) {
   }
}
