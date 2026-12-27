package net.augustus.render;

import net.augustus.render.esp.AbstractEspBox;
import net.minecraft.unmapped.C_40735137;

public class TileEntityEspBounds extends AbstractEspBox {
   private final C_40735137 tileEntity;

   public static TileEntityEspBounds of(C_40735137 tileEntity2) {
      return new TileEntityEspBounds(tileEntity2);
   }

   private TileEntityEspBounds(C_40735137 tileEntity2) {
      this.tileEntity = tileEntity2;
   }

   @Override
   public void updateBounds(float f) {
      this.x = (float)(this.tileEntity.m_98430793().m_32364273() - mc.m_64046137().f_38088493);
      this.y = (float)(this.tileEntity.m_98430793().m_62825721() - mc.m_64046137().f_85335818);
      this.z = (float)(this.tileEntity.m_98430793().m_23514936() - mc.m_64046137().f_51446732);
      this.halfWidth = 0.5F;
      this.height = 1.0F;
      this.widthExpand = 0.0F;
      this.topExpand = 0.0F;
   }
}
