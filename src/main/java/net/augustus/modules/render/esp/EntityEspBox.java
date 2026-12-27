package net.augustus.modules.render.esp;

import net.augustus.ClientManagers;
import net.augustus.render.esp.AbstractEspBox;
import net.minecraft.unmapped.C_32232284;
import net.minecraft.unmapped.C_40996800;
import net.minecraft.unmapped.C_42232651;

public class EntityEspBox extends AbstractEspBox {
   private final C_42232651 entity;

   public float getYawHead() {
      return this.entity.m_11917745();
   }

   @Override
   public void updateBounds(float f) {
      C_32232284 renderManager = mc.m_64046137();
      this.x = (float)(this.entity.f_09368719 + (this.entity.f_78826675 - this.entity.f_09368719) * f - renderManager.getRenderPosX());
      this.y = (float)(this.entity.f_93723721 + (this.entity.f_31030949 - this.entity.f_93723721) * f - renderManager.getRenderPosY());
      this.z = (float)(this.entity.f_84066837 + (this.entity.f_97691941 - this.entity.f_84066837) * f - renderManager.getRenderPosZ());
      this.halfWidth = this.entity.f_89295741 / 2.0F;
      this.height = ClientManagers.moduleManager.child.isToggled() && this.entity instanceof C_40996800
         ? this.entity.f_80245663 / 1.7F
         : this.entity.f_80245663;
      this.widthExpand = 0.0F;
      this.topExpand = 0.0F;
   }

   private EntityEspBox(C_42232651 entity2) {
      this.entity = entity2;
   }

   public static EntityEspBox fromEntity(C_42232651 entity2) {
      return new EntityEspBox(entity2);
   }
}
