package net.augustus.modules.legit;

import java.awt.Color;
import net.augustus.ClientManagers;
import net.augustus.events.listeners.RayCastListener;
import net.augustus.modules.Categorys;
import net.augustus.modules.Module;
import net.augustus.settings.BooleanValue;
import net.augustus.settings.DoubleValue;
import net.augustus.utils.rotation.RayCastUtil;
import net.minecraft.entity.Entity;
import net.minecraft.entity.living.LivingEntity;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.HitResult;
import net.minecraft.world.HitResult.Type;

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
      if (this.optifineHitbox.getValue() && (mc.crosshairTarget == null || mc.crosshairTarget.type != Type.ENTITY)) {
         HitResult hit = RayCastUtil.rayCast(1.0F, mc.player.headYaw, mc.player.pitch);
         if (hit != null && hit.type == Type.ENTITY) {
            mc.crosshairTarget = hit;
         }
      }
   }

   public Box getExpandedBoundingBox(Entity entity, float f) {
      Box entityBoundingBox = entity.getShape();
      float f2 = (float)(f + ClientManagers.moduleManager.hitBox.expandXZ.getValue());
      float f3 = (float)(f + ClientManagers.moduleManager.hitBox.expandY.getValue());
      if (ClientManagers.moduleManager.hitBox.serverHitBox.getValue() && entity instanceof LivingEntity) {
         Vec3d vec = new Vec3d(entity.lastKnownX / 32.0, entity.lastKnownY / 32.0, entity.lastKnownZ / 32.0);
         float f4 = entity.width / 2.0F;
         entityBoundingBox = entityBoundingBox.union(new Box(vec.x - f4, vec.y, vec.z - f4, vec.x + f4, vec.y + entity.height, vec.z + f4).grown(f, f, f));
      }

      return entityBoundingBox.grown(f2, f3, f2);
   }
}
