package net.augustus.render;

import net.augustus.render.esp.AbstractEspBox;
import net.minecraft.block.entity.BlockEntity;

public class TileEntityEspBounds extends AbstractEspBox {
   private final BlockEntity tileEntity;

   public static TileEntityEspBounds of(BlockEntity tileEntity2) {
      return new TileEntityEspBounds(tileEntity2);
   }

   private TileEntityEspBounds(BlockEntity tileEntity2) {
      this.tileEntity = tileEntity2;
   }

   @Override
   public void updateBounds(float f) {
      this.x = (float)(this.tileEntity.getPos().getX() - mc.getEntityRenderDispatcher().cameraX);
      this.y = (float)(this.tileEntity.getPos().getY() - mc.getEntityRenderDispatcher().cameraY);
      this.z = (float)(this.tileEntity.getPos().getZ() - mc.getEntityRenderDispatcher().cameraZ);
      this.halfWidth = 0.5F;
      this.height = 1.0F;
      this.widthExpand = 0.0F;
      this.topExpand = 0.0F;
   }
}
