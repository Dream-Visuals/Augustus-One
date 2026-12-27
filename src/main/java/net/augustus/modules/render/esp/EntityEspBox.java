package net.augustus.modules.render.esp;

import net.augustus.ClientManagers;
import net.augustus.render.esp.AbstractEspBox;
import net.minecraft.client.render.entity.EntityRenderDispatcher;
import net.minecraft.entity.Entity;
import net.minecraft.entity.living.player.PlayerEntity;

public class EntityEspBox extends AbstractEspBox {
   private final Entity entity;

   public float getYawHead() {
      return this.entity.getHeadYaw();
   }

   @Override
   public void updateBounds(float f) {
      EntityRenderDispatcher renderManager = mc.getEntityRenderDispatcher();
      this.x = (float)(this.entity.prevX + (this.entity.x - this.entity.prevX) * f - renderManager.getRenderPosX());
      this.y = (float)(this.entity.prevY + (this.entity.y - this.entity.prevY) * f - renderManager.getRenderPosY());
      this.z = (float)(this.entity.prevZ + (this.entity.z - this.entity.prevZ) * f - renderManager.getRenderPosZ());
      this.halfWidth = this.entity.width / 2.0F;
      this.height = ClientManagers.moduleManager.child.isToggled() && this.entity instanceof PlayerEntity ? this.entity.height / 1.7F : this.entity.height;
      this.widthExpand = 0.0F;
      this.topExpand = 0.0F;
   }

   private EntityEspBox(Entity entity2) {
      this.entity = entity2;
   }

   public static EntityEspBox fromEntity(Entity entity2) {
      return new EntityEspBox(entity2);
   }
}
