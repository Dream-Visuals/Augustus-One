package net.augustus.utils.simulation;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import net.augustus.ClientManagers;
import net.augustus.utils.interfaces.MC;
import net.minecraft.unmapped.C_13709197;
import net.minecraft.unmapped.C_14917579;
import net.minecraft.unmapped.C_15815210;
import net.minecraft.unmapped.C_24654288;
import net.minecraft.unmapped.C_29057998;
import net.minecraft.unmapped.C_32594356;
import net.minecraft.unmapped.C_42232651;
import net.minecraft.unmapped.C_45510667;
import net.minecraft.unmapped.C_55297509;
import net.minecraft.unmapped.C_74425583;
import net.minecraft.unmapped.C_76154632;
import net.minecraft.unmapped.C_81592558;
import net.minecraft.unmapped.C_82690114;
import net.minecraft.unmapped.C_88708284;
import net.minecraft.unmapped.C_89604096;
import net.minecraft.unmapped.C_92086655;
import net.minecraft.unmapped.C_94584382;
import net.minecraft.unmapped.C_97448347;
import net.minecraft.unmapped.C_98888256;
import net.minecraft.unmapped.C_24654288.C_25850426;

public class ProjectileSimulator implements MC {
   private double prevPosX;
   private Random random = new Random();
   private C_24654288 hitResult;
   private boolean inWater;
   private boolean firstUpdate;
   private double bbMinY;
   private double posZ;
   private double motionY;
   private C_55297509 throwableEntity;
   private double prevPosY;
   private float height;
   private double bbMinX;
   private double bbMaxY;
   private C_82690114 boundingBox;
   private int ticksInGround;
   private double bbMaxZ;
   private C_74425583 shooter;
   private float width = 0.25F;
   private int shakeTicks;
   private int ticksInAir;
   public int hitTick;
   private double posY;
   private double prevPosZ;
   private boolean inGround;
   private float fallDistance;
   private double motionX;
   private C_29057998 arrowEntity;
   private double bbMaxX;
   private C_88708284 itemStack;
   private double bbMinZ;
   private double motionZ;
   private C_94584382 tilePos;
   private C_81592558 inTile;
   private double posX;

   public void initFromShooter(C_74425583 entity, C_88708284 stack) {
      this.tilePos = new C_94584382(-1.0, -1.0, -1.0);
      this.itemStack = stack;
      C_98888256 item = stack.m_23235460();
      if (item instanceof C_76154632) {
         this.width = 0.5F;
         this.height = 0.5F;
      }

      this.shooter = entity;
      float f = entity.f_74900774 + (entity.f_80130373 - entity.f_74900774) * mc.getTimer().f_09102819;
      float f2 = entity.f_45219594 + (entity.f_03549461 - entity.f_45219594) * mc.getTimer().f_09102819;
      boolean useControllerRot = ClientManagers.moduleManager.bowAimbot.isToggled()
            && ClientManagers.moduleManager.bowAimbot.getTarget() != null
            && ClientManagers.rotationController.isOwnedBy(ClientManagers.moduleManager.bowAimbot)
         || ClientManagers.moduleManager.autoRod.isToggled()
            && ClientManagers.moduleManager.autoRod.getTarget() != null
            && ClientManagers.rotationController.isOwnedBy(ClientManagers.moduleManager.autoRod)
         || ClientManagers.moduleManager.autoRodNew.isToggled()
            && ClientManagers.moduleManager.autoRodNew.getTarget() != null
            && ClientManagers.rotationController.isOwnedBy(ClientManagers.moduleManager.autoRodNew);
      if (useControllerRot) {
         f = ClientManagers.rotationController.getPreviousRotation().yaw
            + (ClientManagers.rotationController.getCurrentRotation().yaw - ClientManagers.rotationController.getPreviousRotation().yaw)
               * mc.getTimer().f_09102819;
         f2 = ClientManagers.rotationController.getPreviousRotation().pitch
            + (ClientManagers.rotationController.getCurrentRotation().pitch - ClientManagers.rotationController.getPreviousRotation().pitch)
               * mc.getTimer().f_09102819;
      }

      this.posX = entity.f_09368719 + (entity.f_78826675 - entity.f_09368719) * mc.getTimer().f_09102819;
      this.posY = entity.f_93723721 + entity.m_75246573() + (entity.f_31030949 - entity.f_93723721) * mc.getTimer().f_09102819;
      this.posZ = entity.f_84066837 + (entity.f_97691941 - entity.f_84066837) * mc.getTimer().f_09102819;
      float f3 = this.width / 2.0F;
      float height2 = this.height;
      this.prevPosX = this.posX;
      this.prevPosY = this.posY;
      this.prevPosZ = this.posZ;
      this.boundingBox = new C_82690114(this.posX - f3, this.posY, this.posZ - f3, this.posX + f3, this.posY + height2, this.posZ + f3);
      this.posX = this.posX + C_45510667.m_64246150(f / 180.0F * (float) Math.PI) * 0.16F * -1.0F;
      this.posY -= 0.1F;
      this.posZ = this.posZ + C_45510667.m_61414107(f / 180.0F * (float) Math.PI) * 0.16F * -1.0F;
      this.boundingBox = new C_82690114(this.posX - f3, this.posY, this.posZ - f3, this.posX + f3, this.posY + height2, this.posZ + f3);
      this.copyBoundingBoxBounds(this.boundingBox);
      float f4 = item instanceof C_76154632 ? 1.0F : 0.4F;
      this.motionX = -C_45510667.m_61414107(f / 180.0F * (float) Math.PI) * C_45510667.m_64246150(f2 / 180.0F * (float) Math.PI) * f4;
      this.motionY = -C_45510667.m_61414107((f2 + this.getPitchOffset(stack)) / 180.0F * (float) Math.PI) * f4;
      this.motionZ = C_45510667.m_64246150(f / 180.0F * (float) Math.PI) * C_45510667.m_64246150(f2 / 180.0F * (float) Math.PI) * f4;
      this.setThrowableHeading(this.motionX, this.motionY, this.motionZ, this.getInitialVelocity(stack), 1.0F);
   }

   public boolean willArrowHitTarget(int n, C_74425583 entity, C_82690114 box, double d, double d2) {
      for (int i = 0; i < n; i++) {
         if (this.motionY < 0.0 && this.posY < box.f_80314167) {
            return false;
         }

         this.handleWaterMovement();
         C_15815210 blockState = mc.f_26407825.getBlockState(this.tilePos.f_96140729, this.tilePos.f_95060918, this.tilePos.f_88390642);
         C_81592558 block = blockState.m_41958956();
         if (block.m_80029306() != C_89604096.f_74758574) {
            int n2 = C_45510667.m_80489169(this.tilePos.f_96140729);
            int n3 = C_45510667.m_80489169(this.tilePos.f_95060918);
            int n4 = C_45510667.m_80489169(this.tilePos.f_88390642);
            block.setBlockBoundsBasedOnState(mc.f_26407825, n2, n3, n4);
            C_82690114 collisionBoundingBox = block.getCollisionBoundingBox(mc.f_26407825, blockState, n2, n3, n4);
            if (collisionBoundingBox != null && collisionBoundingBox.isVecInside(this.posX, this.posY, this.posZ)) {
               this.inGround = true;
            }
         }

         if (this.shakeTicks > 0) {
            this.shakeTicks--;
         }

         if (this.inGround) {
            if (this.ticksInGround > 2) {
               return false;
            }
         } else {
            C_24654288 hit = mc.f_26407825
               .rayTraceBlocksFast(
                  this.posX, this.posY, this.posZ, this.posX + this.motionX, this.posY + this.motionY, this.posZ + this.motionZ, false, true, false
               );
            C_94584382 vec = new C_94584382(this.posX, this.posY, this.posZ);
            C_94584382 vec2 = new C_94584382(this.posX + this.motionX, this.posY + this.motionY, this.posZ + this.motionZ);
            if (hit != null) {
               this.hitResult = hit;
            }

            C_42232651 entity2 = null;
            List list = mc.f_26407825
               .m_31939869(this.arrowEntity, this.boundingBox.m_92810883(this.motionX, this.motionY, this.motionZ).m_76425512(1.0, 1.0, 1.0));
            double d3 = 0.0;

            for (int j = 0; j < list.size(); j++) {
               C_42232651 entity3 = (C_42232651)list.get(j);
               if (this.shooter != null && entity3.m_23617273() && entity3 != this.shooter) {
                  float f = 0.3F;
                  C_24654288 hit2 = entity3.m_41837471().m_76425512(f, f, f).m_06512568(vec2, vec);
                  if (hit2 != null) {
                     double d4 = vec2.m_07468360(hit2.f_94083482);
                     if (d4 < d3 || d3 == 0.0) {
                        entity2 = entity3;
                        d3 = d4;
                     }
                  }
               }
            }

            if (entity2 != null) {
               hit = new C_24654288(entity2);
               this.hitResult = hit;
               return entity2.m_27036738() == entity.m_27036738();
            }

            if (hit != null && hit.f_38514196 == null) {
               return false;
            }
         }

         this.posX = this.posX + this.motionX;
         this.posY = this.posY + this.motionY;
         this.posZ = this.posZ + this.motionZ;
         float f2 = 0.99F;
         float f3 = 0.05F;
         if (this.inWater) {
            f2 = 0.6F;
         }

         this.motionX *= f2;
         this.motionY *= f2;
         this.motionZ *= f2;
         this.motionY -= f3;
         double posZ2 = this.posZ;
         double posY2 = this.posY;
         this.updateBoundingBox(this.posX, posY2, posZ2);
         if (this.posY < 0.0) {
            i = n;
         }
      }

      return false;
   }

   public ArrayList simulateFishingHookTrajectory(int n) {
      ArrayList list = new ArrayList();

      for (int i = 0; i < n; i++) {
         this.prevPosX = this.posX;
         this.prevPosY = this.posY;
         this.prevPosZ = this.posZ;
         this.handleWaterMovement();
         if (this.inGround) {
            if (this.ticksInGround > 2) {
               i = n;
            }
         } else {
            C_24654288 hit = mc.f_26407825
               .rayTraceBlocksFast(
                  this.posX, this.posY, this.posZ, this.posX + this.motionX, this.posY + this.motionY, this.posZ + this.motionZ, false, true, false
               );
            C_94584382 vec = new C_94584382(this.posX, this.posY, this.posZ);
            C_94584382 vec2 = new C_94584382(this.posX + this.motionX, this.posY + this.motionY, this.posZ + this.motionZ);
            if (hit != null) {
               vec2 = new C_94584382(hit.f_94083482.f_96140729, hit.f_94083482.f_95060918, hit.f_94083482.f_88390642);
               this.hitResult = hit;
               i = n;
            }

            C_42232651 entity = null;
            List list2 = mc.f_26407825
               .m_31939869(this.arrowEntity, this.boundingBox.m_92810883(this.motionX, this.motionY, this.motionZ).m_76425512(1.0, 1.0, 1.0));
            double d = 0.0;

            for (int j = 0; j < list2.size(); j++) {
               C_42232651 entity2 = (C_42232651)list2.get(j);
               if (this.shooter != null && entity2.m_23617273() && entity2 != this.shooter) {
                  float f = 0.3F;
                  C_24654288 hit2 = entity2.m_41837471().m_76425512(f, f, f).m_06512568(vec2, vec);
                  if (hit2 != null) {
                     double d2 = vec2.m_07468360(hit2.f_94083482);
                     if (d2 < d || d == 0.0) {
                        entity = entity2;
                        d = d2;
                     }
                  }
               }
            }

            if (entity != null) {
               hit = new C_24654288(entity);
               this.hitResult = hit;
               i = n;
            }

            this.posX = this.posX + this.motionX;
            this.posY = this.posY + this.motionY;
            this.posZ = this.posZ + this.motionZ;
            float f2 = 0.92F;
            byte b = 5;
            double d3 = 0.0;

            for (int k = 0; k < b; k++) {
               C_82690114 boundingBox2 = this.boundingBox;
               double d4 = boundingBox2.f_98553650 - boundingBox2.f_80314167;
               double d5 = boundingBox2.f_80314167 + d4 * k / b;
               double d6 = boundingBox2.f_80314167 + d4 * (k + 1) / b;
               C_82690114 box2 = new C_82690114(boundingBox2.f_87518512, d5, boundingBox2.f_85940458, boundingBox2.f_89130367, d6, boundingBox2.f_24562106);
               if (mc.f_26407825.m_33360396(box2, C_89604096.f_99458234)) {
                  d3 += 1.0 / b;
               }
            }

            double d7 = d3 * 2.0 - 1.0;
            this.motionY += 0.04F * d7;
            if (d3 > 0.0) {
               f2 = (float)(f2 * 0.9);
               this.motionY = this.motionY + this.motionY * 0.8;
            }

            this.motionX *= f2;
            this.motionY *= f2;
            this.motionZ *= f2;
            double posZ2 = this.posZ;
            double posY2 = this.posY;
            this.updateBoundingBox(this.posX, posY2, posZ2);
            list.add(new C_94584382(this.posX, this.posY, this.posZ));
            if (this.posY < 0.0) {
               i = n;
            }
         }
      }

      return list;
   }

   private void updateBoundingBox(double d, double d2, double d3) {
      float f = this.width / 2.0F;
      float height2 = this.height;
      this.boundingBox = new C_82690114(d - f, d2, d3 - f, d + f, d2 + height2, d3 + f);
   }

   public void initFromPosAndAngles(C_74425583 entity, C_88708284 stack, float f, float f2, double d, double d2, double d3) {
      this.tilePos = new C_94584382(-1.0, -1.0, -1.0);
      this.itemStack = stack;
      C_98888256 item = stack.m_23235460();
      if (item instanceof C_76154632) {
         this.width = 0.5F;
         this.height = 0.5F;
      }

      this.shooter = entity;
      this.posX = d;
      this.posY = d2 + entity.m_75246573();
      this.posZ = d3;
      float f3 = this.width / 2.0F;
      float height2 = this.height;
      this.prevPosX = this.posX;
      this.prevPosY = this.posY;
      this.prevPosZ = this.posZ;
      this.boundingBox = new C_82690114(this.posX - f3, this.posY, this.posZ - f3, this.posZ + f3, this.posY + height2, this.posZ + f3);
      this.posX = this.posX + C_45510667.m_64246150(f / 180.0F * (float) Math.PI) * 0.16F * -1.0F;
      this.posY -= 0.1F;
      this.posZ = this.posZ + C_45510667.m_61414107(f / 180.0F * (float) Math.PI) * 0.16F * -1.0F;
      this.boundingBox = new C_82690114(this.posX - f3, this.posY, this.posZ - f3, this.posZ + f3, this.posY + height2, this.posZ + f3);
      this.copyBoundingBoxBounds(this.boundingBox);
      float f4 = item instanceof C_76154632 ? 1.0F : 0.4F;
      this.motionX = -C_45510667.m_61414107(f / 180.0F * (float) Math.PI) * C_45510667.m_64246150(f2 / 180.0F * (float) Math.PI) * f4;
      this.motionY = -C_45510667.m_61414107((f2 + this.getPitchOffset(stack)) / 180.0F * (float) Math.PI) * f4;
      this.motionZ = C_45510667.m_64246150(f / 180.0F * (float) Math.PI) * C_45510667.m_64246150(f2 / 180.0F * (float) Math.PI) * f4;
      this.setThrowableHeading(this.motionX, this.motionY, this.motionZ, this.getInitialVelocity(stack), 1.0F);
   }

   public int simulateArrowHitTick(int n, C_74425583 entity, C_82690114 box) {
      for (int i = 0; i < n; i++) {
         this.prevPosX = this.posX;
         this.prevPosY = this.posY;
         this.prevPosZ = this.posZ;
         this.handleWaterMovementBounds();
         C_15815210 blockState = mc.f_26407825.getBlockState(this.tilePos.f_96140729, this.tilePos.f_95060918, this.tilePos.f_88390642);
         C_81592558 block = blockState.m_41958956();
         if (block.m_80029306() != C_89604096.f_74758574) {
            int n2 = C_45510667.m_80489169(this.tilePos.f_96140729);
            int n3 = C_45510667.m_80489169(this.tilePos.f_95060918);
            int n4 = C_45510667.m_80489169(this.tilePos.f_88390642);
            block.setBlockBoundsBasedOnState(mc.f_26407825, n2, n3, n4);
            C_82690114 collisionBoundingBox = block.getCollisionBoundingBox(mc.f_26407825, blockState, n2, n3, n4);
            if (collisionBoundingBox != null && collisionBoundingBox.isVecInside(this.posX, this.posY, this.posZ)) {
               this.inGround = true;
            }
         }

         if (this.shakeTicks > 0) {
            this.shakeTicks--;
         }

         if (this.inGround) {
            return Integer.MAX_VALUE;
         }

         C_24654288 hit = mc.f_26407825
            .rayTraceBlocksFast(
               this.posX, this.posY, this.posZ, this.posX + this.motionX, this.posY + this.motionY, this.posZ + this.motionZ, false, true, false
            );
         C_94584382 vec = new C_94584382(this.posX, this.posY, this.posZ);
         C_94584382 vec2 = new C_94584382(this.posX + this.motionX, this.posY + this.motionY, this.posZ + this.motionZ);
         if (this.shooter != null && entity.m_23617273() && entity != this.shooter) {
            C_24654288 hit2 = box.m_06512568(vec2, vec);
            if (hit2 != null) {
               if (hit != null && hit.f_92820457 == C_25850426.f_13890456 && vec.m_74339345(hit2.f_94083482) > vec.m_74339345(hit.f_94083482)) {
                  return Integer.MAX_VALUE;
               }

               return i;
            }
         }

         if (hit != null && hit.f_92820457 == C_25850426.f_13890456 && mc.f_26407825.m_77852500(hit.m_76126067()).m_41958956().m_31554219()) {
            return Integer.MAX_VALUE;
         }

         this.posX = this.posX + this.motionX;
         this.posY = this.posY + this.motionY;
         this.posZ = this.posZ + this.motionZ;
         float f = 0.99F;
         float f2 = 0.05F;
         if (this.inWater) {
            f = 0.6F;
         }

         this.motionX *= f;
         this.motionY *= f;
         this.motionZ *= f;
         this.motionY -= f2;
         double posZ2 = this.posZ;
         double posY2 = this.posY;
         this.updateBoundingBoxBounds(this.posX, posY2, posZ2);
         if (this.posY < box.f_80314167 && this.motionY < 0.0) {
            return Integer.MAX_VALUE;
         }
      }

      return Integer.MAX_VALUE;
   }

   private boolean handleWaterMovement() {
      if (this.boundingBox != null
         && this.handleMaterialAcceleration(
            this.boundingBox.f_87518512 + 0.001,
            this.boundingBox.f_80314167 + 0.4F + 0.001,
            this.boundingBox.f_85940458 + 0.001,
            this.boundingBox.f_89130367 - 0.001,
            this.boundingBox.f_98553650 - 0.4F - 0.001,
            this.boundingBox.f_24562106 - 0.001,
            C_89604096.f_99458234
         )) {
         this.fallDistance = 0.0F;
         this.inWater = true;
         return this.inWater;
      } else {
         this.inWater = false;
         return this.inWater;
      }
   }

   private void setThrowableHeading(double d, double d2, double d3, float f, float f2) {
      float f3 = C_45510667.m_14578936(d * d + d2 * d2 + d3 * d3);
      d /= f3;
      d2 /= f3;
      d3 /= f3;
      d *= f;
      d2 *= f;
      d3 *= f;
      this.motionX = d;
      this.motionY = d2;
      this.motionZ = d3;
      this.ticksInGround = 0;
   }

   private C_94584382 modifyAcceleration(C_81592558 block, int n, C_94584382 vec, byte b, int n2, C_32594356 pos) {
      if (block instanceof C_13709197) {
         vec.m_88217972(((C_13709197)block).m_81461875(mc.f_26407825, pos));
      }

      return vec;
   }

   public int simulateFishingHookHitTick(int n, C_74425583 entity, C_82690114 box) {
      for (int i = 0; i < n; i++) {
         this.handleWaterMovement();
         if (this.inGround) {
            return Integer.MAX_VALUE;
         }

         C_24654288 hit = mc.f_26407825
            .rayTraceBlocksFast(
               this.posX, this.posY, this.posZ, this.posX + this.motionX, this.posY + this.motionY, this.posZ + this.motionZ, false, true, false
            );
         C_94584382 vec = new C_94584382(this.posX, this.posY, this.posZ);
         C_94584382 vec2 = new C_94584382(this.posX + this.motionX, this.posY + this.motionY, this.posZ + this.motionZ);
         if (hit != null) {
            this.hitResult = hit;
            return Integer.MAX_VALUE;
         }

         C_74425583 entity2 = null;
         double d = 0.0;
         if (this.shooter != null && entity.m_23617273() && entity != this.shooter) {
            float f = 0.3F;
            C_24654288 hit2 = box.m_76425512(f, f, f).m_06512568(vec2, vec);
            if (hit2 != null && (vec2.m_07468360(hit2.f_94083482) < d || d == 0.0)) {
               entity2 = entity;
            }
         }

         if (entity2 != null) {
            return i;
         }

         this.posX = this.posX + this.motionX;
         this.posY = this.posY + this.motionY;
         this.posZ = this.posZ + this.motionZ;
         float f2 = 0.92F;
         byte b = 5;
         double d3 = 0.0;

         for (int j = 0; j < b; j++) {
            C_82690114 boundingBox2 = this.boundingBox;
            double d4 = boundingBox2.f_98553650 - boundingBox2.f_80314167;
            double d5 = boundingBox2.f_80314167 + d4 * j / b;
            double d6 = boundingBox2.f_80314167 + d4 * (j + 1) / b;
            C_82690114 box3 = new C_82690114(boundingBox2.f_87518512, d5, boundingBox2.f_85940458, boundingBox2.f_89130367, d6, boundingBox2.f_24562106);
            if (mc.f_26407825.m_33360396(box3, C_89604096.f_99458234)) {
               d3 += 1.0 / b;
            }
         }

         double d7 = d3 * 2.0 - 1.0;
         this.motionY += 0.04F * d7;
         if (d3 > 0.0) {
            f2 = (float)(f2 * 0.9);
            this.motionY = this.motionY + this.motionY * 0.8;
         }

         this.motionX *= f2;
         this.motionY *= f2;
         this.motionZ *= f2;
         double posZ2 = this.posZ;
         double posY2 = this.posY;
         this.updateBoundingBox(this.posX, posY2, posZ2);
         if (this.posY < box.f_80314167 && this.motionY < 0.0) {
            return Integer.MAX_VALUE;
         }
      }

      return Integer.MAX_VALUE;
   }

   private float getInitialVelocity(C_88708284 stack) {
      C_98888256 item = stack.m_23235460();
      if (item.equals(C_97448347.f_41250069)) {
         return 0.7F;
      } else if (item.equals(C_97448347.f_31382395) && C_92086655.m_30601251(stack.m_21098843())) {
         return 0.5F;
      } else if (item instanceof C_76154632) {
         float f = (((C_76154632)item).m_35957506(stack) - mc.f_28396371.m_91163182()) / 20.0F;
         f = (f * f + f * 2.0F) / 3.0F;
         if (f < 0.1) {
            return 0.0F;
         } else {
            if (f > 1.0F) {
               f = 1.0F;
            }

            return f * 2.0F * 1.5F;
         }
      } else {
         return 1.5F;
      }
   }

   private boolean handleMaterialAcceleration(double d, double d2, double d3, double d4, double d5, double d6, C_89604096 material) {
      int n = C_45510667.m_80489169(d);
      int n2 = C_45510667.m_80489169(d4 + 1.0);
      int n3 = C_45510667.m_80489169(d2);
      int n4 = C_45510667.m_80489169(d5 + 1.0);
      int n5 = C_45510667.m_80489169(d3);
      int n6 = C_45510667.m_80489169(d6 + 1.0);
      if (!mc.f_26407825.m_49541162(n, n3, n5, n2, n4, n6, true)) {
         return false;
      } else {
         boolean flag = false;
         double d7 = 0.0;
         double d8 = 0.0;
         double d9 = 0.0;
         int n7 = 8000;
         int n8 = n >> 4;
         int n9 = n5 >> 4;
         C_14917579 chunkFromChunkCoords = mc.f_26407825.m_27928573(n8, n9);

         scan:
         for (int i = n; i < n2; i++) {
            for (int j = n5; j < n6; j++) {
               int n10 = i >> 4;
               int n11 = j >> 4;
               if (n10 != n8 || n11 != n9) {
                  chunkFromChunkCoords = mc.f_26407825.m_27928573(n10, n11);
                  n8 = n10;
                  n9 = n11;
               }

               for (int k = n3; k < n4; k++) {
                  C_15815210 blockState = chunkFromChunkCoords.getBlockState(i, k, j);
                  C_81592558 block = blockState.m_41958956();
                  if (block.m_80029306() == material && n4 >= k + 1 - C_13709197.m_11761920((Integer)blockState.m_55588988(C_13709197.f_64120905))) {
                     flag = true;
                     if (block instanceof C_13709197) {
                        C_94584382 flowVector = ((C_13709197)block).getFlowVector(mc.f_26407825, blockState, chunkFromChunkCoords, i, k, j);
                        d7 += flowVector.f_96140729;
                        d8 += flowVector.f_95060918;
                        d9 += flowVector.f_88390642;
                     }
                  }

                  if (--n7 == 0) {
                     break scan;
                  }
               }
            }
         }

         if (this.vectorLength(d7, d8, d9) > 0.0) {
            double d11 = this.vectorLength(d7, d8, d9);
            if (d11 < 1.0E-4) {
               d7 = 0.0;
               d8 = 0.0;
               d9 = 0.0;
            } else {
               d7 /= d11;
               d8 /= d11;
               d9 /= d11;
            }

            double d12 = 0.014;
            this.motionX += d7 * d12;
            this.motionY += d8 * d12;
            this.motionZ += d9 * d12;
         }

         return flag;
      }
   }

   public void initFromArrow(C_29057998 entityArrow) {
      this.shooter = mc.f_28396371;
      this.posX = entityArrow.f_78826675;
      this.posY = entityArrow.f_31030949;
      this.posZ = entityArrow.f_97691941;
      this.prevPosX = entityArrow.f_09368719;
      this.prevPosY = entityArrow.f_93723721;
      this.prevPosZ = entityArrow.f_84066837;
      this.motionX = entityArrow.f_24826402;
      this.motionY = entityArrow.f_35148123;
      this.motionZ = entityArrow.f_21201587;
      this.tilePos = new C_94584382(entityArrow.getXTile(), entityArrow.getYTile(), entityArrow.getZTile());
      this.boundingBox = new C_82690114(
         entityArrow.m_41837471().f_87518512,
         entityArrow.m_41837471().f_80314167,
         entityArrow.m_41837471().f_85940458,
         entityArrow.m_41837471().f_89130367,
         entityArrow.m_41837471().f_98553650,
         entityArrow.m_41837471().f_24562106
      );
      this.copyBoundingBoxBounds(this.boundingBox);
      this.ticksInGround = entityArrow.getTicksInGround();
      this.inWater = entityArrow.m_26067036();
      this.firstUpdate = entityArrow.f_99569181;
      this.fallDistance = entityArrow.f_80036488;
      this.inTile = entityArrow.getInTile();
      this.ticksInAir = entityArrow.getTicksInAir();
      this.inGround = entityArrow.isInGround();
      this.shakeTicks = entityArrow.f_66242390;
      this.width = entityArrow.f_89295741;
      this.height = entityArrow.f_80245663;
      this.arrowEntity = entityArrow;
   }

   private boolean handleWaterMovementBounds() {
      if (this.handleMaterialAcceleration(
         this.bbMinX + 0.001,
         this.bbMinY + 0.4F + 0.001,
         this.bbMinZ + 0.001,
         this.bbMaxX - 0.001,
         this.bbMaxY - 0.4F - 0.001,
         this.bbMaxZ - 0.001,
         C_89604096.f_99458234
      )) {
         this.fallDistance = 0.0F;
         this.inWater = true;
      } else {
         this.inWater = false;
      }

      return this.inWater;
   }

   public ArrayList simulateArrowTrajectoryWithExpand(int n, float f) {
      if (this.arrowEntity == null || !this.arrowEntity.f_47825615 && !this.arrowEntity.isInGround()) {
         ArrayList list = new ArrayList();

         for (int i = 0; i < n; i++) {
            this.prevPosX = this.posX;
            this.prevPosY = this.posY;
            this.prevPosZ = this.posZ;
            this.handleWaterMovement();
            C_15815210 blockState = mc.f_26407825.getBlockState(this.tilePos.f_96140729, this.tilePos.f_95060918, this.tilePos.f_88390642);
            C_81592558 block = blockState.m_41958956();
            if (block.m_80029306() != C_89604096.f_74758574) {
               int n2 = C_45510667.m_80489169(this.tilePos.f_96140729);
               int n3 = C_45510667.m_80489169(this.tilePos.f_95060918);
               int n4 = C_45510667.m_80489169(this.tilePos.f_88390642);
               block.setBlockBoundsBasedOnState(mc.f_26407825, n2, n3, n4);
               C_82690114 collisionBoundingBox = block.getCollisionBoundingBox(mc.f_26407825, blockState, n2, n3, n4);
               if (collisionBoundingBox != null && collisionBoundingBox.isVecInside(this.posX, this.posY, this.posZ)) {
                  this.inGround = true;
               }
            }

            if (this.shakeTicks > 0) {
               this.shakeTicks--;
            }

            if (this.inGround) {
               if (this.ticksInGround > 2) {
                  break;
               }
            } else {
               C_24654288 hit = mc.f_26407825
                  .rayTraceBlocksFast(
                     this.posX, this.posY, this.posZ, this.posX + this.motionX, this.posY + this.motionY, this.posZ + this.motionZ, false, true, false
                  );
               C_94584382 vec = new C_94584382(this.posX, this.posY, this.posZ);
               C_94584382 vec2 = new C_94584382(this.posX + this.motionX, this.posY + this.motionY, this.posZ + this.motionZ);
               if (this.hitResult == null && hit != null && hit.f_92820457 == C_25850426.f_13890456) {
                  this.hitResult = hit;
               }

               C_42232651 entity = null;
               List list2 = mc.f_26407825
                  .m_31939869(this.arrowEntity, this.boundingBox.m_92810883(this.motionX, this.motionY, this.motionZ).m_76425512(1.0, 1.0, 1.0));
               double d = 0.0;

               for (int j = 0; j < list2.size(); j++) {
                  C_42232651 entity2 = (C_42232651)list2.get(j);
                  if (this.shooter != null && entity2.m_23617273()) {
                     float f2 = 0.3F + (entity2 == this.shooter ? f : 0.1F);
                     C_24654288 hit2 = entity2.m_41837471().m_76425512(f2, f2, f2).m_06512568(vec2, vec);
                     if (hit2 != null) {
                        double d2 = vec2.m_07468360(hit2.f_94083482);
                        if (d2 < d || d == 0.0) {
                           entity = entity2;
                           d = d2;
                        }
                     }
                  }
               }

               if (entity != null) {
                  this.hitResult = new C_24654288(entity);
                  this.hitTick = i;
               }
            }

            this.posX = this.posX + this.motionX;
            this.posY = this.posY + this.motionY;
            this.posZ = this.posZ + this.motionZ;
            float f3 = 0.99F;
            float f4 = 0.05F;
            if (this.inWater) {
               f3 = 0.6F;
            }

            this.motionX *= f3;
            this.motionY *= f3;
            this.motionZ *= f3;
            this.motionY -= f4;
            double posZ2 = this.posZ;
            double posY2 = this.posY;
            this.updateBoundingBox(this.posX, posY2, posZ2);
            list.add(new C_94584382(this.posX, this.posY, this.posZ));
            if (this.posY < 0.0) {
               i = n;
            }
         }

         return list;
      } else {
         return null;
      }
   }

   private void copyBoundingBoxBounds(C_82690114 box) {
      this.bbMinX = box.f_87518512;
      this.bbMinY = box.f_80314167;
      this.bbMinZ = box.f_85940458;
      this.bbMaxX = box.f_89130367;
      this.bbMaxY = box.f_98553650;
      this.bbMaxZ = box.f_24562106;
   }

   public void stepThrowableTicks(int n) {
      for (int i = 0; i < n; i++) {
         this.prevPosX = this.posX;
         this.prevPosY = this.posY;
         this.prevPosZ = this.posZ;
         this.handleWaterMovementBounds();
         if (this.inGround) {
            if (mc.f_26407825.getBlockState(this.tilePos.f_96140729, this.tilePos.f_95060918, this.tilePos.f_88390642).m_41958956() == this.inTile) {
               this.ticksInGround++;
               if (this.ticksInGround > 2) {
                  i = n;
               }
            }

            this.inGround = false;
            this.motionX = this.motionX * (this.random.nextFloat() * 0.2F);
            this.motionY = this.motionY * (this.random.nextFloat() * 0.2F);
            this.motionZ = this.motionZ * (this.random.nextFloat() * 0.2F);
            this.ticksInGround = 0;
            this.ticksInAir = 0;
         } else {
            this.ticksInAir++;
         }

         C_24654288 hit = mc.f_26407825
            .rayTraceBlocksFast(this.posX, this.posY, this.posZ, this.posX + this.motionX, this.posY + this.motionY, this.posZ + this.motionZ);
         if (hit != null
            && (
               hit.m_76126067() == null
                  || !(
                     mc.f_26407825.getBlockState2(hit.m_76126067().m_32364273(), hit.m_76126067().m_62825721(), hit.m_76126067().m_23514936()).m_41958956() instanceof C_13709197
                  )
            )) {
            this.hitResult = hit;
            i = n;
         }

         this.posX = this.posX + this.motionX;
         this.posY = this.posY + this.motionY;
         this.posZ = this.posZ + this.motionZ;
         float f = 0.99F;
         float f2;
         if (this.throwableEntity == null) {
            f2 = this.getGravityVelocity(this.itemStack);
         } else {
            f2 = this.throwableEntity.m_64482331();
         }

         if (this.inWater) {
            f = 0.8F;
         }

         this.motionX *= f;
         this.motionY *= f;
         this.motionZ *= f;
         this.motionY -= f2;
         double posZ2 = this.posZ;
         double posY2 = this.posY;
         this.updateBoundingBoxBounds(this.posX, posY2, posZ2);
         if (this.posY < 0.0) {
            i = n;
         }
      }
   }

   public void initFromThrowable(C_55297509 entityThrowable) {
      this.shooter = mc.f_28396371;
      this.posX = entityThrowable.f_78826675;
      this.posY = entityThrowable.f_31030949;
      this.posZ = entityThrowable.f_97691941;
      this.prevPosX = entityThrowable.f_09368719;
      this.prevPosY = entityThrowable.f_93723721;
      this.prevPosZ = entityThrowable.f_84066837;
      this.motionX = entityThrowable.f_24826402;
      this.motionY = entityThrowable.f_35148123;
      this.motionZ = entityThrowable.f_21201587;
      this.tilePos = new C_94584382(entityThrowable.getXTile(), entityThrowable.getYTile(), entityThrowable.getZTile());
      this.boundingBox = new C_82690114(
         entityThrowable.m_41837471().f_87518512,
         entityThrowable.m_41837471().f_80314167,
         entityThrowable.m_41837471().f_85940458,
         entityThrowable.m_41837471().f_89130367,
         entityThrowable.m_41837471().f_98553650,
         entityThrowable.m_41837471().f_24562106
      );
      this.copyBoundingBoxBounds(this.boundingBox);
      this.ticksInGround = entityThrowable.getTicksInGround();
      this.inWater = entityThrowable.m_26067036();
      this.firstUpdate = entityThrowable.f_99569181;
      this.fallDistance = entityThrowable.f_80036488;
      this.inTile = entityThrowable.getInTile();
      this.ticksInAir = entityThrowable.getTicksInAir();
      this.inGround = entityThrowable.isInGround();
      this.shakeTicks = entityThrowable.f_72033148;
      this.width = entityThrowable.f_89295741;
      this.height = entityThrowable.f_80245663;
      this.throwableEntity = entityThrowable;
   }

   private int estimateTicksToHeight(double d, double d2, double d3) {
      for (int i = 0; i < 300; i++) {
         d *= d3;
         if (d + 2.0 > d2 && d - 2.0 < d2) {
            return i;
         }

         d3 = d3 * 0.99F - 0.05F;
      }

      return -1;
   }

   private float getPitchOffset(C_88708284 stack) {
      C_98888256 item = stack.m_23235460();
      return !item.equals(C_97448347.f_41250069) && (!item.equals(C_97448347.f_31382395) || !C_92086655.m_30601251(stack.m_21098843())) ? 0.0F : -20.0F;
   }

   public void initWithAngles(C_74425583 entity, C_88708284 stack, double d, double d2, double d3, float f, float f2) {
      this.tilePos = new C_94584382(-1.0, -1.0, -1.0);
      this.itemStack = stack;
      C_98888256 item = stack.m_23235460();
      if (item instanceof C_76154632) {
         this.width = 0.5F;
         this.height = 0.5F;
      }

      this.shooter = entity;
      this.posX = entity.f_78826675;
      this.posY = entity.f_31030949 + entity.m_75246573();
      this.posZ = entity.f_97691941;
      float f3 = this.width / 2.0F;
      float height2 = this.height;
      this.prevPosX = this.posX;
      this.prevPosY = this.posY;
      this.prevPosZ = this.posZ;
      this.posX = this.posX + C_45510667.m_64246150(f / 180.0F * (float) Math.PI) * 0.16F * -1.0F;
      this.posY -= 0.1F;
      this.posZ = this.posZ + C_45510667.m_61414107(f / 180.0F * (float) Math.PI) * 0.16F * -1.0F;
      this.boundingBox = new C_82690114(this.posX - f3, this.posY, this.posZ - f3, this.posX + f3, this.posY + height2, this.posZ + f3);
      this.copyBoundingBoxBounds(this.boundingBox);
      float f4 = item instanceof C_76154632 ? 1.0F : 0.4F;
      this.motionX = -C_45510667.m_61414107(f / 180.0F * (float) Math.PI) * C_45510667.m_64246150(f2 / 180.0F * (float) Math.PI) * f4;
      this.motionY = -C_45510667.m_61414107((f2 + this.getPitchOffset(stack)) / 180.0F * (float) Math.PI) * f4;
      this.motionZ = C_45510667.m_64246150(f / 180.0F * (float) Math.PI) * C_45510667.m_64246150(f2 / 180.0F * (float) Math.PI) * f4;
      this.setThrowableHeading(this.motionX, this.motionY, this.motionZ, this.getInitialVelocity(stack), 1.0F);
   }

   public ArrayList simulateArrowTrajectory(int n) {
      if (this.arrowEntity == null || !this.arrowEntity.f_47825615 && !this.arrowEntity.isInGround()) {
         ArrayList list = new ArrayList();

         for (int i = 0; i < n; i++) {
            this.prevPosX = this.posX;
            this.prevPosY = this.posY;
            this.prevPosZ = this.posZ;
            this.handleWaterMovement();
            C_15815210 blockState = mc.f_26407825.getBlockState(this.tilePos.f_96140729, this.tilePos.f_95060918, this.tilePos.f_88390642);
            C_81592558 block = blockState.m_41958956();
            if (block.m_80029306() != C_89604096.f_74758574) {
               int n2 = C_45510667.m_80489169(this.tilePos.f_96140729);
               int n3 = C_45510667.m_80489169(this.tilePos.f_95060918);
               int n4 = C_45510667.m_80489169(this.tilePos.f_88390642);
               block.setBlockBoundsBasedOnState(mc.f_26407825, n2, n3, n4);
               C_82690114 collisionBoundingBox = block.getCollisionBoundingBox(mc.f_26407825, blockState, n2, n3, n4);
               if (collisionBoundingBox != null && collisionBoundingBox.isVecInside(this.posX, this.posY, this.posZ)) {
                  this.inGround = true;
               }
            }

            if (this.shakeTicks > 0) {
               this.shakeTicks--;
            }

            if (this.inGround) {
               if (this.ticksInGround > 2) {
                  break;
               }
            } else {
               C_24654288 hit = mc.f_26407825
                  .rayTraceBlocksFast(
                     this.posX, this.posY, this.posZ, this.posX + this.motionX, this.posY + this.motionY, this.posZ + this.motionZ, false, true, false
                  );
               C_94584382 vec = new C_94584382(this.posX, this.posY, this.posZ);
               C_94584382 vec2 = new C_94584382(this.posX + this.motionX, this.posY + this.motionY, this.posZ + this.motionZ);
               if (hit != null) {
                  this.hitResult = hit;
                  break;
               }

               C_42232651 entity = null;
               List list2 = mc.f_26407825
                  .m_31939869(this.arrowEntity, this.boundingBox.m_92810883(this.motionX, this.motionY, this.motionZ).m_76425512(1.0, 1.0, 1.0));
               double d = 0.0;

               for (int j = 0; j < list2.size(); j++) {
                  C_42232651 entity2 = (C_42232651)list2.get(j);
                  if (this.shooter != null && entity2.m_23617273() && entity2 != this.shooter) {
                     float f = 0.3F;
                     C_24654288 hit2 = entity2.m_41837471().m_76425512(f, f, f).m_06512568(vec2, vec);
                     if (hit2 != null) {
                        double d2 = vec2.m_07468360(hit2.f_94083482);
                        if (d2 < d || d == 0.0) {
                           entity = entity2;
                           d = d2;
                        }
                     }
                  }
               }

               if (entity != null) {
                  hit = new C_24654288(entity);
                  this.hitResult = hit;
                  i = n;
               }

               if (hit != null && hit.f_38514196 == null) {
                  C_32594356 blockPos = hit.m_76126067();
                  this.tilePos = new C_94584382(blockPos.m_32364273(), blockPos.m_62825721(), blockPos.m_23514936());
                  this.inTile = mc.f_26407825.getBlockState2(blockPos.m_32364273(), blockPos.m_62825721(), blockPos.m_23514936()).m_41958956();
                  this.motionX = (float)(hit.f_94083482.f_96140729 - this.posX);
                  this.motionY = (float)(hit.f_94083482.f_95060918 - this.posY);
                  this.motionZ = (float)(hit.f_94083482.f_88390642 - this.posZ);
                  float f2 = C_45510667.m_14578936(this.motionX * this.motionX + this.motionY * this.motionY + this.motionZ * this.motionZ);
                  this.posX = this.posX + this.motionX / f2 * 0.05F * -1.0;
                  this.posY = this.posY + this.motionY / f2 * 0.05F * -1.0;
                  this.posZ = this.posZ + this.motionZ / f2 * 0.05F * -1.0;
                  this.inGround = true;
                  this.shakeTicks = 7;
               }
            }

            this.posX = this.posX + this.motionX;
            this.posY = this.posY + this.motionY;
            this.posZ = this.posZ + this.motionZ;
            float f3 = 0.99F;
            float f4 = 0.05F;
            if (this.inWater) {
               f3 = 0.6F;
            }

            this.motionX *= f3;
            this.motionY *= f3;
            this.motionZ *= f3;
            this.motionY -= f4;
            double posZ2 = this.posZ;
            double posY2 = this.posY;
            this.updateBoundingBox(this.posX, posY2, posZ2);
            list.add(new C_94584382(this.posX, this.posY, this.posZ));
            if (this.posY < 0.0) {
               i = n;
            }
         }

         return list;
      } else {
         return new ArrayList();
      }
   }

   public void initFromShooterAngles(C_74425583 entity, C_88708284 stack, float f, float f2) {
      double posZ2 = entity.f_97691941;
      double posY2 = entity.f_31030949;
      this.initWithAngles(entity, stack, entity.f_78826675, posY2, posZ2, f, f2);
   }

   public int simulateThrowableHitTick(int n, C_74425583 entity, C_82690114 box) {
      for (int i = 0; i < n; i++) {
         this.prevPosX = this.posX;
         this.prevPosY = this.posY;
         this.prevPosZ = this.posZ;
         this.handleWaterMovement();
         if (this.shakeTicks > 0) {
            this.shakeTicks--;
         }

         if (this.inGround) {
            return Integer.MAX_VALUE;
         }

         this.ticksInAir++;
         if (this.ticksInGround > 2) {
            return Integer.MAX_VALUE;
         }

         C_24654288 hit = mc.f_26407825
            .rayTraceBlocksFast(
               this.posX, this.posY, this.posZ, this.posX + this.motionX, this.posY + this.motionY, this.posZ + this.motionZ, false, true, false
            );
         C_94584382 vec = new C_94584382(this.posX, this.posY, this.posZ);
         C_94584382 vec2 = new C_94584382(this.posX + this.motionX, this.posY + this.motionY, this.posZ + this.motionZ);
         C_74425583 entity2 = null;
         if (this.shooter != null && entity.m_23617273() && entity != this.shooter && box.m_06512568(vec2, vec) != null) {
            entity2 = entity;
         }

         if (entity2 != null) {
            return i;
         }

         if (hit != null && hit.f_38514196 == null) {
            return Integer.MAX_VALUE;
         }

         this.posX = this.posX + this.motionX;
         this.posY = this.posY + this.motionY;
         this.posZ = this.posZ + this.motionZ;
         float f = 0.99F;
         float f2;
         if (this.throwableEntity == null) {
            f2 = this.getGravityVelocity(this.itemStack);
         } else {
            f2 = this.throwableEntity.m_64482331();
         }

         if (this.inWater) {
            f = 0.8F;
         }

         this.motionX *= f;
         this.motionY *= f;
         this.motionZ *= f;
         this.motionY -= f2;
         double posZ2 = this.posZ;
         double posY2 = this.posY;
         this.updateBoundingBox(this.posX, posY2, posZ2);
         if (this.posY < box.f_80314167 && this.motionY < 0.0) {
            i = n;
         }
      }

      return Integer.MAX_VALUE;
   }

   public boolean willFishingHookHitTarget(int n, C_74425583 entity, C_82690114 box) {
      for (int i = 0; i < n; i++) {
         this.handleWaterMovement();
         if (this.inGround) {
            return false;
         }

         C_24654288 hit = mc.f_26407825
            .rayTraceBlocksFast(
               this.posX, this.posY, this.posZ, this.posX + this.motionX, this.posY + this.motionY, this.posZ + this.motionZ, false, true, false
            );
         C_94584382 vec = new C_94584382(this.posX, this.posY, this.posZ);
         C_94584382 vec2 = new C_94584382(this.posX + this.motionX, this.posY + this.motionY, this.posZ + this.motionZ);
         if (hit != null) {
            this.hitResult = hit;
            return false;
         }

         C_74425583 entity2 = null;
         double d = 0.0;
         if (this.shooter != null && entity.m_23617273() && entity != this.shooter) {
            float f = 0.3F;
            C_24654288 hit2 = box.m_06512568(vec2, vec);
            if (hit2 != null && (vec2.m_07468360(hit2.f_94083482) < d || d == 0.0)) {
               entity2 = entity;
            }
         }

         if (entity2 != null) {
            return true;
         }

         this.posX = this.posX + this.motionX;
         this.posY = this.posY + this.motionY;
         this.posZ = this.posZ + this.motionZ;
         float f2 = 0.92F;
         byte b = 5;
         double d3 = 0.0;

         for (int j = 0; j < b; j++) {
            C_82690114 boundingBox2 = this.boundingBox;
            double d4 = boundingBox2.f_98553650 - boundingBox2.f_80314167;
            double d5 = boundingBox2.f_80314167 + d4 * j / b;
            double d6 = boundingBox2.f_80314167 + d4 * (j + 1) / b;
            C_82690114 box2 = new C_82690114(boundingBox2.f_87518512, d5, boundingBox2.f_85940458, boundingBox2.f_89130367, d6, boundingBox2.f_24562106);
            if (mc.f_26407825.m_33360396(box2, C_89604096.f_99458234)) {
               d3 += 1.0 / b;
            }
         }

         double d7 = d3 * 2.0 - 1.0;
         this.motionY += 0.04F * d7;
         if (d3 > 0.0) {
            f2 = (float)(f2 * 0.9);
            this.motionY = this.motionY + this.motionY * 0.8;
         }

         this.motionX *= f2;
         this.motionY *= f2;
         this.motionZ *= f2;
         double posZ2 = this.posZ;
         double posY2 = this.posY;
         this.updateBoundingBox(this.posX, posY2, posZ2);
         if (this.posY < box.f_80314167 && this.motionY < 0.0) {
            return false;
         }
      }

      return false;
   }

   public C_24654288 getHitResult() {
      return this.hitResult;
   }

   private double computeFallbackOffset(double d, double d2) {
      return 0.0;
   }

   public ArrayList simulateThrowableTrajectory(int n) {
      ArrayList list = new ArrayList();

      for (int i = 0; i < n; i++) {
         this.prevPosX = this.posX;
         this.prevPosY = this.posY;
         this.prevPosZ = this.posZ;
         this.handleWaterMovement();
         if (this.shakeTicks > 0) {
            this.shakeTicks--;
         }

         if (this.inGround) {
            if (mc.f_26407825.getBlockState(this.tilePos.f_96140729, this.tilePos.f_95060918, this.tilePos.f_88390642).m_41958956() == this.inTile) {
               this.ticksInGround++;
               if (this.ticksInGround > 2) {
                  i = n;
               }
            }

            this.inGround = false;
            this.motionX = this.motionX * (this.random.nextFloat() * 0.2F);
            this.motionY = this.motionY * (this.random.nextFloat() * 0.2F);
            this.motionZ = this.motionZ * (this.random.nextFloat() * 0.2F);
            this.ticksInGround = 0;
            this.ticksInAir = 0;
         } else {
            this.ticksInAir++;
         }

         C_24654288 hit = mc.f_26407825
            .rayTraceBlocksFast(this.posX, this.posY, this.posZ, this.posX + this.motionX, this.posY + this.motionY, this.posZ + this.motionZ);
         C_94584382 vec = new C_94584382(this.posX, this.posY, this.posZ);
         C_94584382 vec2 = new C_94584382(this.posX + this.motionX, this.posY + this.motionY, this.posZ + this.motionZ);
         if (hit != null
            && (
               hit.m_76126067() == null
                  || !(
                     mc.f_26407825.getBlockState2(hit.m_76126067().m_32364273(), hit.m_76126067().m_62825721(), hit.m_76126067().m_23514936()).m_41958956() instanceof C_13709197
                  )
            )) {
            vec2 = new C_94584382(hit.f_94083482.f_96140729, hit.f_94083482.f_95060918, hit.f_94083482.f_88390642);
            this.hitResult = hit;
            i = n;
         }

         C_42232651 entity = null;
         List<C_42232651> list2 = mc.f_26407825
            .m_31939869(this.throwableEntity, this.boundingBox.m_92810883(this.motionX, this.motionY, this.motionZ).m_76425512(1.0, 1.0, 1.0));
         double d = 0.0;
         Object obj = this.throwableEntity == null ? mc.f_28396371 : this.throwableEntity.m_13116702();
         if (obj != null) {
            for (C_42232651 entity2 : list2) {
               if (entity2.m_23617273() && (entity2 != obj || this.ticksInAir >= 5)) {
                  float f = 0.3F;
                  C_24654288 hit2 = entity2.m_41837471().m_76425512(f, f, f).m_06512568(vec, vec2);
                  if (hit2 != null) {
                     double d2 = vec.m_07468360(hit2.f_94083482);
                     if (d2 < d || d == 0.0) {
                        entity = entity2;
                        d = d2;
                     }
                  }
               }
            }
         }

         if (entity != null) {
            hit = new C_24654288(entity);
            this.hitResult = hit;
            i = n;
         }

         this.posX = this.posX + this.motionX;
         this.posY = this.posY + this.motionY;
         this.posZ = this.posZ + this.motionZ;
         float f2 = 0.99F;
         float f3;
         if (this.throwableEntity == null) {
            f3 = this.getGravityVelocity(this.itemStack);
         } else {
            f3 = this.throwableEntity.m_64482331();
         }

         if (this.inWater) {
            f2 = 0.8F;
         }

         this.motionX *= f2;
         this.motionY *= f2;
         this.motionZ *= f2;
         this.motionY -= f3;
         double posZ2 = this.posZ;
         double posY2 = this.posY;
         this.updateBoundingBox(this.posX, posY2, posZ2);
         list.add(new C_94584382(this.posX, this.posY, this.posZ));
         if (this.posY < 0.0) {
            i = n;
         }
      }

      return list;
   }

   public ProjectileSimulator() {
      this.height = 0.25F;
      this.hitResult = null;
   }

   private float getGravityVelocity(C_88708284 stack) {
      C_98888256 item = stack.m_23235460();
      if (item.equals(C_97448347.f_41250069)) {
         return 0.07F;
      } else {
         return item.equals(C_97448347.f_31382395) && C_92086655.m_30601251(stack.m_21098843()) ? 0.05F : 0.03F;
      }
   }

   private void updateBoundingBoxBounds(double d, double d2, double d3) {
      float f = this.width / 2.0F;
      float height2 = this.height;
      this.bbMinX = d - f;
      this.bbMinY = d2;
      this.bbMinZ = d3 - f;
      this.bbMaxX = d + f;
      this.bbMaxY = d2 + height2;
      this.bbMaxZ = d3 + f;
   }

   public double vectorLength(double d, double d2, double d3) {
      return C_45510667.m_14578936(d * d + d2 * d2 + d3 * d3);
   }
}
