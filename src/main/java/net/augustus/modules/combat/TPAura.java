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
import net.minecraft.unmapped.C_24654288;
import net.minecraft.unmapped.C_37925375;
import net.minecraft.unmapped.C_42232651;
import net.minecraft.unmapped.C_45510667;
import net.minecraft.unmapped.C_57778754;
import net.minecraft.unmapped.C_74425583;
import net.minecraft.unmapped.C_94584382;
import net.minecraft.unmapped.C_94816707;
import net.minecraft.unmapped.C_20099658.C_80598010;
import net.minecraft.unmapped.C_24654288.C_25850426;
import net.minecraft.unmapped.C_94816707.C_11587539;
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
   public ArrayList<PathNode> pathNodes;
   public ArrayList<C_94584382> teleportPositions;
   public ArrayList<C_94584382[][]> blockedRaySegments = new ArrayList();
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
         ArrayList<C_42232651> list = new ArrayList();

         for (C_42232651 entity : mc.f_26407825.f_97717459) {
            if (entity != mc.f_28396371 && entity instanceof C_74425583) {
               C_74425583 entity2 = (C_74425583)entity;
               if (!(entity.m_10588239(mc.f_28396371) > d2)
                  && !(entity2.f_51635995 > this.minhurttime.getValue())
                  && !(entity instanceof C_57778754)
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

         list.sort(Comparator.comparingDouble(obj -> ((C_42232651)obj).m_10588239(mc.f_28396371)));
         int n = 0;
         if (!list.isEmpty()) {
            C_94584382 interpolatedPos = mc.f_28396371.getInterpolatedPos(1.0F);
            C_94584382 interpolatedPos2 = mc.f_28396371.getInterpolatedPos(1.0F);
            PathBlockPos pathBlockPos = new PathBlockPos(
               (int)Math.floor(interpolatedPos2.f_96140729), (int)Math.floor(interpolatedPos2.f_95060918), (int)Math.floor(interpolatedPos2.f_88390642)
            );
            if (mc.f_28396371.collidedYBoundingBox != null) {
               pathBlockPos = new PathBlockPos(
                  (int)mc.f_28396371.collidedYBoundingBox.f_87518512,
                  (int)mc.f_28396371.collidedYBoundingBox.f_98553650,
                  (int)mc.f_28396371.collidedYBoundingBox.f_85940458
               );
            }

            ArrayList list2 = new ArrayList();
            this.pathNodes = new ArrayList();
            this.teleportPositions = new ArrayList();
            this.blockedRaySegments = new ArrayList();
            this.teleportPositions.add(mc.f_28396371.getInterpolatedPos(1.0F));
            int n2 = 100;
            boolean value = this.fly.getValue();
            long l = (long)(100.0 / this.maxTargets.getValue());
            float[] floats = new float[]{mc.f_28396371.f_80130373, mc.f_28396371.f_03549461};

            while (n2 > 0) {
               ArrayList list3 = new ArrayList();

               for (C_42232651 entity3 : list) {
                  C_94584382 interpolatedPos3 = entity3.getInterpolatedPos(1.0F);
                  PathBlockPos pathBlockPos2 = new PathBlockPos(
                     (int)Math.floor(interpolatedPos3.f_96140729), (int)Math.floor(interpolatedPos3.f_95060918), (int)Math.floor(interpolatedPos3.f_88390642)
                  );
                  AStarPathFinder aStarPathFinder = new AStarPathFinder(pathBlockPos, pathBlockPos2, false, false, value);
                  aStarPathFinder.allowDiagonals = false;
                  ArrayList list4 = aStarPathFinder.computePath(true, l);
                  list3.add(entity3);
                  if (list4 != null && !list4.isEmpty()) {
                     Collections.reverse(list4);
                     int n3 = 0;
                     this.pathNodes.addAll(list4);

                     C_94584382 vec;
                     do {
                        n3 = this.findFarthestReachableNode(list4, interpolatedPos2, n3 + 1);
                        vec = ((PathNode)list4.get(n3)).getPos().toVec3().m_88858529(0.5, 0.0, 0.5);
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

                     pathBlockPos = new PathBlockPos((int)Math.round(vec.f_96140729), (int)Math.round(vec.f_95060918), (int)Math.round(vec.f_88390642));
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
               C_94584382 vec2 = interpolatedPos2;
               list.sort(Comparator.comparingDouble(obj2 -> ((C_42232651)obj2).m_84092620(vec2.f_96140729, vec2.f_95060918, vec2.f_88390642)));
            }

            if (!list2.isEmpty()) {
               this.returnAlongPath(list2, interpolatedPos);
            }

            if (this.legit.getValue()) {
               mc.f_28396371.f_80130373 = floats[0];
               mc.f_28396371.f_03549461 = floats[1];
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
         event.setJump(mc.f_28396371.f_76585361);
         event.setMoveStrafe(0.0F);
      }
   }

   private void moveToWaypoint(C_94584382 vec, C_42232651 entity) {
      if (this.legit.getValue()) {
         int n = this.walkToWaypoint(vec);

         while (n > 0) {
            n--;
            entity.m_24884718();
         }
      } else {
         boolean flag;
         if (!this.groundSpoof.getValue()) {
            if (!EntityMovementPredictor.isOnGroundAtBox(mc.f_28396371, EntityBoundsUtil.createPlayerBoundingBox(vec, false))) {
               flag = false;
            } else {
               flag = true;
            }
         } else {
            flag = true;
         }

         mc.f_28396371.f_92520382.m_43500316(new C_80598010(vec.f_96140729, vec.f_95060918, vec.f_88390642, flag));
         this.teleportPositions.add(vec);
      }
   }

   private void returnAlongPath(ArrayList<C_94584382> list, C_94584382 vec) {
      Collections.reverse(list);
      list.add(vec);
      if (this.legit.getValue()) {
         for (C_94584382 vec2 : list) {
            this.walkToWaypoint(vec2);
         }
      } else {
         for (C_94584382 vec3 : list) {
            boolean flag;
            if (!this.groundSpoof.getValue()) {
               if (!EntityMovementPredictor.isOnGroundAtBox(mc.f_28396371, EntityBoundsUtil.createPlayerBoundingBox(vec3, false))) {
                  flag = false;
               } else {
                  flag = true;
               }
            } else {
               flag = true;
            }

            mc.f_28396371.f_92520382.m_43500316(new C_80598010(vec3.f_96140729, vec3.f_95060918, vec3.f_88390642, flag));
         }

         mc.f_28396371
            .f_92520382
            .m_43500316(
               new C_80598010(
                  mc.f_28396371.f_78826675, mc.f_28396371.f_31030949, mc.f_28396371.f_97691941, this.groundSpoof.getValue() || mc.f_28396371.f_47825615
               )
            );
      }
   }

   private void attackTarget(C_42232651 entity) {
      if (!this.noswing.getValue()) {
         mc.f_28396371.m_68509015();
      }

      mc.f_28396371.f_92520382.m_43500316(new C_94816707(entity, C_11587539.f_13181237));
   }

   private void aimAndTickTarget(C_42232651 entity) {
      this.teleporting = false;
      this.aimingAtTarget = true;
      C_94584382 nearestPointOnEntity = RotationUtil.getNearestPointOnEntity(entity);
      double d = nearestPointOnEntity.f_96140729 - mc.f_28396371.f_78826675;
      double d2 = nearestPointOnEntity.f_95060918 - (mc.f_28396371.f_31030949 + mc.f_28396371.m_75246573());
      double d3 = nearestPointOnEntity.f_88390642 - mc.f_28396371.f_97691941;
      this.applySmoothedRotation(
         (float)(C_45510667.m_25598974(d3, d) * 180.0 / Math.PI - 90.0),
         (float)(-(C_45510667.m_25598974(d2, C_45510667.m_14578936(d * d + d3 * d3)) * 180.0 / Math.PI))
      );
      mc.f_28396371.m_24884718();
      entity.m_24884718();
      this.teleporting = true;
      this.aimingAtTarget = false;
   }

   private int walkToWaypoint(C_94584382 vec) {
      int n = 0;

      while (n < Math.max(10.0, 15.0 * this.maxTeleportDistance.getValue()) && mc.f_28396371.getDistanceToVec(vec) > 0.8) {
         n++;
         double d = vec.f_96140729 + 0.5 - mc.f_28396371.f_78826675;
         this.applySmoothedRotation(
            (float)(C_45510667.m_25598974(vec.f_88390642 + 0.5 - mc.f_28396371.f_97691941, d) * 180.0 / Math.PI - 90.0),
            (float)ThreadLocalRandom.current().nextDouble(-1.0, 1.0)
         );
         mc.f_28396371.m_24884718();
         this.teleportPositions.add(new C_94584382(mc.f_28396371.f_78826675, mc.f_28396371.f_31030949, mc.f_28396371.f_97691941));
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
      mc.f_28396371.f_80130373 = rotation.yaw;
      mc.f_28396371.f_03549461 = rotation.pitch;
   }

   private int findFarthestReachableNode(ArrayList list, C_94584382 vec, int n) {
      for (int i = n; i < list.size(); i++) {
         C_94584382 vec2 = ((PathNode)list.get(i)).getPos().toVec3().m_88858529(0.5, 0.0, 0.5);
         if (vec2.m_07468360(vec) > this.maxTeleportDistance.getValue() * this.maxTeleportDistance.getValue() || this.isPathBlocked(vec, vec2)) {
            return n == i ? n : i - 1;
         }
      }

      return list.size() - 1;
   }

   public boolean isPathBlocked(C_94584382 vec, C_94584382 vec2) {
      C_94584382[][] vecsArr = new C_94584382[6][];
      C_94584382 vec3 = vec2.m_70240096(vec).crossProduct(0.0, 1.0, 0.0).m_46481716().scale(0.6);
      vecsArr[0] = new C_94584382[]{vec, vec2};
      vecsArr[1] = new C_94584382[]{vec.m_88858529(0.0, 1.5, 0.0), vec2.m_88858529(0.0, 1.5, 0.0)};
      vecsArr[2] = new C_94584382[]{vecsArr[0][0].m_88217972(vec3), vecsArr[0][1].m_88217972(vec3)};
      vecsArr[3] = new C_94584382[]{vecsArr[1][0].m_88217972(vec3), vecsArr[1][1].m_88217972(vec3)};
      vecsArr[4] = new C_94584382[]{vecsArr[0][0].m_70240096(vec3), vecsArr[0][1].m_70240096(vec3)};
      vecsArr[5] = new C_94584382[]{vecsArr[1][0].m_70240096(vec3), vecsArr[1][1].m_70240096(vec3)};

      for (C_94584382[] vecs : vecsArr) {
         C_94584382 vec4 = vecs[0];
         C_94584382 vec5 = vecs[1];
         C_24654288 hit = mc.f_26407825
            .rayTraceBlocksCustom(vec4.f_96140729, vec4.f_95060918, vec4.f_88390642, vec5.f_96140729, vec5.f_95060918, vec5.f_88390642, false, false, false);
         if (hit != null && hit.f_92820457 == C_25850426.f_13890456) {
            this.blockedRaySegments.add(vecsArr);
            return true;
         }
      }

      return false;
   }

   @Override
   public void onRender3D(float partialTicks) {
      GL11.glPushMatrix();
      GL11.glTranslated(-mc.m_64046137().getRenderPosX(), -mc.m_64046137().getRenderPosY(), -mc.m_64046137().getRenderPosZ());
      C_37925375.m_94088189();
      C_37925375.m_12614319(770, 771);
      C_37925375.m_34926523();
      GL11.glEnable(2848);
      C_37925375.m_21251773();
      C_37925375.m_52015173();
      C_37925375.m_96682108();
      C_37925375.m_94091499(false);
      if (this.pathNodes != null) {
         if (this.debuglines.getValue()) {
            C_37925375.m_64365553(1.0F, 0.0F, 0.0F, 0.3F);
         } else {
            C_37925375.m_64365553(1.0F, 0.0F, 0.0F, 0.15F);
         }

         GL11.glBegin(3);

         for (PathNode pathNode : this.pathNodes) {
            C_94584382 vec = pathNode.getPos().toVec3();
            GL11.glVertex3d(vec.f_96140729 + 0.5, vec.f_95060918 + 0.01, vec.f_88390642 + 0.5);
         }

         GL11.glEnd();
         C_37925375.m_64365553(1.0F, 1.0F, 1.0F, 0.9F);
         GL11.glBegin(3);

         for (C_94584382 vec2 : this.teleportPositions) {
            GL11.glVertex3d(vec2.f_96140729, vec2.f_95060918 + 0.01, vec2.f_88390642);
         }

         GL11.glEnd();
         if (this.debuglines.getValue()) {
            C_37925375.m_64365553(0.0F, 0.0F, 1.0F, 0.4F);

            for (C_94584382[][] vecsArr : this.blockedRaySegments) {
               for (C_94584382[] vecs : vecsArr) {
                  GL11.glBegin(3);
                  GL11.glVertex3d(vecs[0].f_96140729, vecs[0].f_95060918, vecs[0].f_88390642);
                  GL11.glVertex3d(vecs[1].f_96140729, vecs[1].f_95060918, vecs[1].f_88390642);
                  GL11.glEnd();
               }
            }
         }
      }

      GL11.glPopMatrix();
      C_37925375.m_94091499(true);
      C_37925375.m_15324905();
      C_37925375.m_65692258();
      C_37925375.m_33736929();
      C_37925375.m_62426402();
      C_37925375.m_72824863();
      GL11.glDisable(2848);
   }
}
