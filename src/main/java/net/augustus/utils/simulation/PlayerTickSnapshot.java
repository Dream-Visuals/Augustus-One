package net.augustus.utils.simulation;

import net.minecraft.unmapped.C_57778754;
import net.minecraft.unmapped.C_82690114;
import net.minecraft.unmapped.C_94584382;

public class PlayerTickSnapshot {
   public float pitch;
   public float moveStrafe;
   public float moveForward;
   public boolean sneaking;
   public C_94584382 position;
   public boolean onGround;
   public float aiMoveSpeed;
   public boolean sprinting;
   public C_94584382 motion;
   public int ticksExisted;
   public C_82690114 boundingBox;
   public boolean jumping;
   public float yaw;

   private PlayerTickSnapshot() {
   }

   public PlayerTickSnapshot(C_57778754 player) {
      this.position = player.getInterpolatedPos(1.0F);
      this.motion = new C_94584382(player.f_24826402, player.f_35148123, player.f_21201587);
      this.yaw = player.f_80130373;
      this.pitch = player.f_03549461;
      this.moveStrafe = player.f_92990329.f_81168741;
      this.moveForward = player.f_92990329.f_54482307;
      this.onGround = player.f_47825615;
      this.sprinting = player.m_27780286();
      this.sneaking = player.f_92990329.f_28813338;
      this.jumping = player.f_92990329.f_92317429;
      this.ticksExisted = player.f_41909716;
      this.aiMoveSpeed = player.m_77759738();
      this.boundingBox = player.m_41837471();
   }

   public PlayerTickSnapshot(C_94584382 vec, int n) {
      this.position = vec;
      this.ticksExisted = n;
   }
}
