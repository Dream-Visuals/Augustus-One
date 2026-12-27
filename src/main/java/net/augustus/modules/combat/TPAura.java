package net.augustus.modules.combat;

import java.awt.Color;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.concurrent.ThreadLocalRandom;
import net.augustus.ClientManagers;
import net.augustus.events.EventMoveInput;
import net.augustus.events.listeners.MoveInputListener;
import net.augustus.events.listeners.RenderListener;
import net.augustus.events.listeners.TickListener;
import net.augustus.modules.Categorys;
import net.augustus.modules.Module;
import net.augustus.settings.BooleanValue;
import net.augustus.settings.DoubleValue;
import net.augustus.settings.MultiOptionSetting;
import net.augustus.settings.SettingGroup;
import net.augustus.settings.options.TPAuraTargetOption;
import net.augustus.utils.TimeHelper;
import net.augustus.utils.combat.CombatTargetUtil;
import net.augustus.utils.pathfinding.AStarPathFinder;
import net.augustus.utils.pathfinding.PathBlockPos;
import net.augustus.utils.pathfinding.PathNode;
import net.augustus.utils.rotation.EntityBoundsUtil;
import net.augustus.utils.rotation.Rotation;
import net.augustus.utils.rotation.RotationUtil;
import net.augustus.utils.simulation.EntityMovementPredictor;
import net.minecraft.client.entity.living.player.LocalClientPlayerEntity;
import net.minecraft.client.render.platform.GlStateManager;
import net.minecraft.entity.Entity;
import net.minecraft.entity.living.LivingEntity;
import net.minecraft.network.packet.c2s.play.PlayerInteractEntityC2SPacket;
import net.minecraft.network.packet.c2s.play.PlayerInteractEntityC2SPacket.Action;
import net.minecraft.network.packet.c2s.play.PlayerMoveC2SPacket.Position;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.HitResult;
import net.minecraft.world.HitResult.Type;
import org.lwjgl.opengl.GL11;

public class TPAura extends Module implements TickListener, RenderListener, MoveInputListener {
   public final DoubleValue maxDistance = new DoubleValue(this, "MaxDistance", 50.0, 3.0, 150.0, 0);
   public final DoubleValue maxTeleportDistance = new DoubleValue(this, "MaxTeleportDistance", 5.0, 2.0, 9.0, 0);
   public final DoubleValue attacksPerSecond = new DoubleValue(this, "AttacksPerSecond", 2.0, 1.0, 20.0, 0);
   public final BooleanValue noswing = new BooleanValue(this, "Noswing", false);
   public final BooleanValue fly = new BooleanValue(this, "Fly", true);
   public final SettingGroup target = new SettingGroup(this, "Target");
   public final MultiOptionSetting targets = new MultiOptionSetting(this, "Targets", TPAuraTargetOption.values(), this.target);
   public final DoubleValue maxTargets = new DoubleValue(this, "MaxTargets", 1.0, 1.0, 10.0, 0, this.target);
   public final DoubleValue minhurttime = new DoubleValue(this, "Minhurttime", 3.0, 0.0, 10.0, 0, this.target);
   public final BooleanValue debuglines = new BooleanValue(this, "Debuglines", false);
   public final BooleanValue legit = new BooleanValue(this, "Legit", false);
   public final BooleanValue groundSpoof = new BooleanValue(this, "GroundSpoof", false);
   public final TimeHelper timeHelper = new TimeHelper();
   public ArrayList pathNodes;
   public ArrayList teleportPositions;
   public ArrayList blockedRaySegments = new ArrayList();
   private Rotation currentRotation = new Rotation();
   public boolean teleporting = false;
   public boolean aimingAtTarget = false;

   public TPAura() {
      super("TPAura", "Ferntötung mittels Teleportation", Color.RED, Categorys.COMBAT);
   }

   @Override
   public void onEnable() {
   }

   @Override
   public void onDisable() {
   }

   @Override
   public void updateEventSubscriptions() {
      this.toggleEventSubscription(40);
      this.toggleEventSubscription(32);
      this.toggleEventSubscription(21);
   }

   @Override
   public void onEarlyTick() {
      this.currentRotation = ClientManagers.rotationController.getPreviousRotation();
      if (this.timeHelper.reached(1000.0 / this.attacksPerSecond.getValue())) {
         this.timeHelper.reset();
         this.teleporting = true;
         double d2 = this.maxDistance.getValue() * this.maxDistance.getValue();
         ArrayList list = new ArrayList();

         for (Entity entity : (Iterable<Entity>)(Iterable)mc.world.entities) {
            if (entity != mc.player && entity instanceof LivingEntity) {
               LivingEntity entity2 = (LivingEntity)entity;
               if (!(entity.squaredDistanceTo(mc.player) > d2)
                  && !(entity2.damagedTimer > this.minhurttime.getValue())
                  && !(entity instanceof LocalClientPlayerEntity)
                  && CombatTargetUtil.isValidTarget(
                     entity,
                     TPAuraTargetOption.PLAYER.isSelected(),
                     TPAuraTargetOption.MOB.isSelected(),
                     TPAuraTargetOption.ANIMAL.isSelected(),
                     TPAuraTargetOption.VILLAGER.isSelected(),
                     false,
                     TPAuraTargetOption.INVISIBLE.isSelected(),
                     true,
                     true,
                     true,
                     TPAuraTargetOption.DEAD.isSelected(),
                     true
                  )) {
                  list.add(entity);
               }
            }
         }

         list.sort(Comparator.comparingDouble(obj -> ((Entity)obj).squaredDistanceTo(mc.player)));
         int n = 0;
         if (!list.isEmpty()) {
            Vec3d interpolatedPos = mc.player.getInterpolatedPos(1.0F);
            Vec3d interpolatedPos2 = mc.player.getInterpolatedPos(1.0F);
            PathBlockPos pathBlockPos = new PathBlockPos(
               (int)Math.floor(interpolatedPos2.x), (int)Math.floor(interpolatedPos2.y), (int)Math.floor(interpolatedPos2.z)
            );
            if (mc.player.collidedYBoundingBox != null) {
               pathBlockPos = new PathBlockPos(
                  (int)mc.player.collidedYBoundingBox.minX, (int)mc.player.collidedYBoundingBox.maxY, (int)mc.player.collidedYBoundingBox.minZ
               );
            }

            ArrayList list2 = new ArrayList();
            this.pathNodes = new ArrayList();
            this.teleportPositions = new ArrayList();
            this.blockedRaySegments = new ArrayList();
            this.teleportPositions.add(mc.player.getInterpolatedPos(1.0F));
            int n2 = 100;
            boolean value = this.fly.getValue();
            long l = (long)(100.0 / this.maxTargets.getValue());
            float[] floats = new float[]{mc.player.yaw, mc.player.pitch};

            while (n2 > 0) {
               ArrayList list3 = new ArrayList();

               for (Entity entity3 : (Iterable<Entity>)(Iterable)list) {
                  Vec3d interpolatedPos3 = entity3.getInterpolatedPos(1.0F);
                  PathBlockPos pathBlockPos2 = new PathBlockPos(
                     (int)Math.floor(interpolatedPos3.x), (int)Math.floor(interpolatedPos3.y), (int)Math.floor(interpolatedPos3.z)
                  );
                  AStarPathFinder aStarPathFinder = new AStarPathFinder(pathBlockPos, pathBlockPos2, false, false, value);
                  aStarPathFinder.allowDiagonals = false;
                  ArrayList list4 = aStarPathFinder.computePath(true, l);
                  list3.add(entity3);
                  if (list4 != null && !list4.isEmpty()) {
                     Collections.reverse(list4);
                     int n3 = 0;
                     this.pathNodes.addAll(list4);

                     Vec3d vec;
                     do {
                        n3 = this.findFarthestReachableNode(list4, interpolatedPos2, n3 + 1);
                        vec = ((PathNode)list4.get(n3)).getPos().toVec3().add(0.5, 0.0, 0.5);
                        if (n3 == list4.size() - 1) {
                           vec = interpolatedPos3;
                        }

                        this.moveToWaypoint(vec, entity3);
                        interpolatedPos2 = vec;
                        list2.add(vec);
                     } while (n3 < list4.size() - 1);

                     this.attackTarget(entity3);
                     if (this.legit.getValue()) {
                        this.aimAndTickTarget(entity3);
                     }

                     pathBlockPos = new PathBlockPos((int)Math.round(vec.x), (int)Math.round(vec.y), (int)Math.round(vec.z));
                     if (++n >= this.maxTargets.getValue()) {
                        n2 = 0;
                     }
                     break;
                  }

                  if (++n >= this.maxTargets.getValue()) {
                     n2 = 0;
                     break;
                  }
               }

               if (list.isEmpty()) {
                  break;
               }

               n2--;
               list.removeAll(list3);
               Vec3d vec2 = interpolatedPos2;
               list.sort(Comparator.comparingDouble(obj2 -> ((Entity)obj2).squaredDistanceTo(vec2.x, vec2.y, vec2.z)));
            }

            if (!list2.isEmpty()) {
               this.returnAlongPath(list2, interpolatedPos);
            }

            if (this.legit.getValue()) {
               mc.player.yaw = floats[0];
               mc.player.pitch = floats[1];
            }
         }

         this.teleporting = false;
      }
   }

   @Override
   public void onPreMoveInput(EventMoveInput event) {
      if (this.teleporting || this.aimingAtTarget) {
         event.setMoveForward(this.aimingAtTarget ? 0.0F : 1.0F);
         event.setSneak(false);
         event.setJump(mc.player.collidingHorizontally);
         event.setMoveStrafe(0.0F);
      }
   }

   private void moveToWaypoint(Vec3d vec, Entity entity) {
      if (this.legit.getValue()) {
         int n = this.walkToWaypoint(vec);

         while (n > 0) {
            n--;
            entity.tick();
         }
      } else {
         boolean flag;
         if (!this.groundSpoof.getValue()) {
            if (!EntityMovementPredictor.isOnGroundAtBox(mc.player, EntityBoundsUtil.createPlayerBoundingBox(vec, false))) {
               flag = false;
            } else {
               flag = true;
            }
         } else {
            flag = true;
         }

         boolean flag3 = flag;
         mc.player.networkHandler.sendPacket(new Position(vec.x, vec.y, vec.z, flag3));
         this.teleportPositions.add(vec);
      }
   }

   private void returnAlongPath(ArrayList list, Vec3d vec) {
      Collections.reverse(list);
      list.add(vec);
      if (this.legit.getValue()) {
         for (Vec3d vec2 : (Iterable<Vec3d>)(Iterable)list) {
            this.walkToWaypoint(vec2);
         }
      } else {
         for (Vec3d vec3 : (Iterable<Vec3d>)(Iterable)list) {
            boolean flag;
            if (!this.groundSpoof.getValue()) {
               if (!EntityMovementPredictor.isOnGroundAtBox(mc.player, EntityBoundsUtil.createPlayerBoundingBox(vec3, false))) {
                  flag = false;
               } else {
                  flag = true;
               }
            } else {
               flag = true;
            }

            boolean flag3 = flag;
            mc.player.networkHandler.sendPacket(new Position(vec3.x, vec3.y, vec3.z, flag3));
         }

         mc.player.networkHandler.sendPacket(new Position(mc.player.x, mc.player.y, mc.player.z, this.groundSpoof.getValue() || mc.player.onGround));
      }
   }

   private void attackTarget(Entity entity) {
      if (!this.noswing.getValue()) {
         mc.player.swingArm();
      }

      mc.player.networkHandler.sendPacket(new PlayerInteractEntityC2SPacket(entity, Action.ATTACK));
   }

   private void aimAndTickTarget(Entity entity) {
      this.teleporting = false;
      this.aimingAtTarget = true;
      Vec3d nearestPointOnEntity = RotationUtil.getNearestPointOnEntity(entity);
      double d = nearestPointOnEntity.x - mc.player.x;
      double d2 = nearestPointOnEntity.y - (mc.player.y + mc.player.getEyeHeight());
      double d3 = nearestPointOnEntity.z - mc.player.z;
      this.applySmoothedRotation(
         (float)(MathHelper.fastAtan2(d3, d) * 180.0 / Math.PI - 90.0),
         (float)(-(MathHelper.fastAtan2(d2, MathHelper.sqrt(d * d + d3 * d3)) * 180.0 / Math.PI))
      );
      mc.player.tick();
      entity.tick();
      this.teleporting = true;
      this.aimingAtTarget = false;
   }

   private int walkToWaypoint(Vec3d vec) {
      int n = 0;

      while (n < Math.max(10.0, 15.0 * this.maxTeleportDistance.getValue()) && mc.player.getDistanceToVec(vec) > 0.8) {
         n++;
         double d = vec.x + 0.5 - mc.player.x;
         this.applySmoothedRotation(
            (float)(MathHelper.fastAtan2(vec.z + 0.5 - mc.player.z, d) * 180.0 / Math.PI - 90.0), (float)ThreadLocalRandom.current().nextDouble(-1.0, 1.0)
         );
         mc.player.tick();
         this.teleportPositions.add(new Vec3d(mc.player.x, mc.player.y, mc.player.z));
      }

      return n;
   }

   private void applySmoothedRotation(float f, float f2) {
      Rotation rotation = RotationUtil.applyGcdFix(
         RotationUtil.updateAngle(this.currentRotation.yaw, f, 180.0F),
         RotationUtil.updateAngle(this.currentRotation.pitch, f2, 180.0F),
         this.currentRotation.yaw,
         this.currentRotation.pitch
      );
      this.currentRotation.yaw = rotation.yaw;
      this.currentRotation.pitch = rotation.pitch;
      mc.player.yaw = rotation.yaw;
      mc.player.pitch = rotation.pitch;
   }

   private int findFarthestReachableNode(ArrayList list, Vec3d vec, int n) {
      for (int i = n; i < list.size(); i++) {
         Vec3d vec2 = ((PathNode)list.get(i)).getPos().toVec3().add(0.5, 0.0, 0.5);
         if (vec2.squaredDistanceTo(vec) > this.maxTeleportDistance.getValue() * this.maxTeleportDistance.getValue() || this.isPathBlocked(vec, vec2)) {
            return n == i ? n : i - 1;
         }
      }

      return list.size() - 1;
   }

   public boolean isPathBlocked(Vec3d vec, Vec3d vec2) {
      Vec3d[][] vecsArr = new Vec3d[6][];
      Vec3d vec3 = vec2.subtract(vec).crossProduct(0.0, 1.0, 0.0).normalize().scale(0.6);
      vecsArr[0] = new Vec3d[]{vec, vec2};
      vecsArr[1] = new Vec3d[]{vec.add(0.0, 1.5, 0.0), vec2.add(0.0, 1.5, 0.0)};
      vecsArr[2] = new Vec3d[]{vecsArr[0][0].add(vec3), vecsArr[0][1].add(vec3)};
      vecsArr[3] = new Vec3d[]{vecsArr[1][0].add(vec3), vecsArr[1][1].add(vec3)};
      vecsArr[4] = new Vec3d[]{vecsArr[0][0].subtract(vec3), vecsArr[0][1].subtract(vec3)};
      vecsArr[5] = new Vec3d[]{vecsArr[1][0].subtract(vec3), vecsArr[1][1].subtract(vec3)};

      for (Vec3d[] vecs : vecsArr) {
         Vec3d vec4 = vecs[0];
         Vec3d vec5 = vecs[1];
         HitResult hit = mc.world.rayTraceBlocksCustom(vec4.x, vec4.y, vec4.z, vec5.x, vec5.y, vec5.z, false, false, false);
         if (hit != null && hit.type == Type.BLOCK) {
            this.blockedRaySegments.add(vecsArr);
            return true;
         }
      }

      return false;
   }

   @Override
   public void onRender3D(float partialTicks) {
      GL11.glPushMatrix();
      GL11.glTranslated(
         -mc.getEntityRenderDispatcher().getRenderPosX(), -mc.getEntityRenderDispatcher().getRenderPosY(), -mc.getEntityRenderDispatcher().getRenderPosZ()
      );
      GlStateManager.enableBlend();
      GlStateManager.blendFunc(770, 771);
      GlStateManager.disableAlphaTest();
      GL11.glEnable(2848);
      GlStateManager.disableDepthTest();
      GlStateManager.disableTexture();
      GlStateManager.disableCull();
      GlStateManager.depthMask(false);
      if (this.pathNodes != null) {
         if (this.debuglines.getValue()) {
            GlStateManager.color4f(1.0F, 0.0F, 0.0F, 0.3F);
         } else {
            GlStateManager.color4f(1.0F, 0.0F, 0.0F, 0.15F);
         }

         GL11.glBegin(3);

         for (PathNode pathNode : (Iterable<PathNode>)(Iterable)this.pathNodes) {
            Vec3d vec = pathNode.getPos().toVec3();
            GL11.glVertex3d(vec.x + 0.5, vec.y + 0.01, vec.z + 0.5);
         }

         GL11.glEnd();
         GlStateManager.color4f(1.0F, 1.0F, 1.0F, 0.9F);
         GL11.glBegin(3);

         for (Vec3d vec2 : (Iterable<Vec3d>)(Iterable)this.teleportPositions) {
            GL11.glVertex3d(vec2.x, vec2.y + 0.01, vec2.z);
         }

         GL11.glEnd();
         if (this.debuglines.getValue()) {
            GlStateManager.color4f(0.0F, 0.0F, 1.0F, 0.4F);

            for (Vec3d[][] vecsArr : (Iterable<Vec3d[][]>)(Iterable)this.blockedRaySegments) {
               for (Vec3d[] vecs : vecsArr) {
                  GL11.glBegin(3);
                  GL11.glVertex3d(vecs[0].x, vecs[0].y, vecs[0].z);
                  GL11.glVertex3d(vecs[1].x, vecs[1].y, vecs[1].z);
                  GL11.glEnd();
               }
            }
         }
      }

      GL11.glPopMatrix();
      GlStateManager.depthMask(true);
      GlStateManager.enableCull();
      GlStateManager.enableAlphaTest();
      GlStateManager.enableTexture();
      GlStateManager.enableDepthTest();
      GlStateManager.disableBlend();
      GL11.glDisable(2848);
   }
}
