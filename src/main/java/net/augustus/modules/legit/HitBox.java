package net.augustus.modules.legit;

import java.awt.Color;
import net.augustus.ClientManagers;
import net.augustus.events.listeners.RayCastListener;
import net.augustus.modules.Categorys;
import net.augustus.modules.Module;
import net.augustus.settings.BooleanValue;
import net.augustus.settings.DoubleValue;
import net.augustus.utils.rotation.RayCastUtil;
import net.minecraft.unmapped.C_24654288;
import net.minecraft.unmapped.C_42232651;
import net.minecraft.unmapped.C_74425583;
import net.minecraft.unmapped.C_82690114;
import net.minecraft.unmapped.C_94584382;
import net.minecraft.unmapped.C_24654288.C_25850426;

public class HitBox extends Module implements RayCastListener {
   public final DoubleValue expandXZ = new DoubleValue(this, "ExpandXZ", 0.0, 0.0, 1.0, 2);
   public final DoubleValue expandY = new DoubleValue(this, "ExpandY", 0.0, 0.0, 1.0, 2);
   public final BooleanValue serverHitBox = new BooleanValue(this, "ServerHitBox", false);
   public final BooleanValue n18Hitbox = new BooleanValue(this, "1.8 Hitbox", true);
   public final BooleanValue optifineHitbox = new BooleanValue(this, "OptifineHitbox", false);

   public HitBox() {
      super("HitBox", "SchlagBox", new Color(180, 207, 130), Categorys.LEGIT);
   }

   @Override
   public void onEnable() {
   }

   @Override
   public void onDisable() {
   }

   @Override
   public void updateEventSubscriptions() {
      this.toggleEventSubscription(29);
   }

   @Override
   public void onRayCast() {
      if (this.optifineHitbox.getValue() && (mc.f_81460813 == null || mc.f_81460813.f_92820457 != C_25850426.f_19478796)) {
         C_24654288 hit = RayCastUtil.rayCast(1.0F, mc.f_28396371.f_50412996, mc.f_28396371.f_03549461);
         if (hit != null && hit.f_92820457 == C_25850426.f_19478796) {
            mc.f_81460813 = hit;
         }
      }
   }

   public C_82690114 getExpandedBoundingBox(C_42232651 entity, float f) {
      C_82690114 entityBoundingBox = entity.m_41837471();
      float f2 = (float)(f + ClientManagers.moduleManager.hitBox.expandXZ.getValue());
      float f3 = (float)(f + ClientManagers.moduleManager.hitBox.expandY.getValue());
      if (ClientManagers.moduleManager.hitBox.serverHitBox.getValue() && entity instanceof C_74425583) {
         C_94584382 vec = new C_94584382(entity.f_16319839 / 32.0, entity.f_59722398 / 32.0, entity.f_79826809 / 32.0);
         float f4 = entity.f_89295741 / 2.0F;
         entityBoundingBox = entityBoundingBox.m_15856033(
            new C_82690114(
                  vec.f_96140729 - f4, vec.f_95060918, vec.f_88390642 - f4, vec.f_96140729 + f4, vec.f_95060918 + entity.f_80245663, vec.f_88390642 + f4
               )
               .m_76425512(f, f, f)
         );
      }

      return entityBoundingBox.m_76425512(f2, f3, f2);
   }
}
