package baritone.utils;

import baritone.Baritone;
import baritone.api.utils.IPlayerContext;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.world.HitResult;
import net.minecraft.world.HitResult.Type;

public class BlockPlaceHelper {
   private final IPlayerContext ctx;
   private int rightClickTimer;

   public void tick(boolean flag) {
      if (this.rightClickTimer > 0) {
         this.rightClickTimer--;
      } else {
         HitResult hit = this.ctx.objectMouseOver();
         if (flag && hit != null && hit.getPos() != null && hit.type == Type.BLOCK) {
            this.rightClickTimer = (Integer)Baritone.settings().rightClickSpeed.value;
            if (this.ctx
               .playerController()
               .processRightClickBlock(this.ctx.player(), (ClientWorld)this.ctx.world(), this.ctx.player().getItemInHand(), hit.getPos(), hit.face, hit.facePos)
               )
             {
               this.ctx.player().swingArm();
            } else if (this.ctx.player().getDisplayItemInHand().getItem() != null
               && !this.ctx.playerController().processRightClick(this.ctx.player(), this.ctx.world(), this.ctx.player().getItemInHand())) {
            }
         }
      }
   }

   public BlockPlaceHelper(IPlayerContext playerContext) {
      this.ctx = playerContext;
   }
}
