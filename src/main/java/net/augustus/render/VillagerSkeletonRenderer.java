package net.augustus.render;

import net.minecraft.unmapped.C_36076665;
import net.minecraft.unmapped.C_45792724;
import net.minecraft.unmapped.C_94760802;

public class VillagerSkeletonRenderer extends AbstractSkeletonRenderer {
   public C_94760802 getHead2(C_45792724 modelVillager) {
      return modelVillager.f_79536173;
   }

   public C_94760802 getBody2(C_45792724 modelVillager) {
      return modelVillager.f_85306552;
   }

   public C_94760802 getRightLeg2(C_45792724 modelVillager) {
      return modelVillager.f_22706836;
   }

   public C_94760802 getLeftLeg2(C_45792724 modelVillager) {
      return modelVillager.f_43233860;
   }

   public C_94760802 getRightArm2(C_45792724 modelVillager) {
      return modelVillager.f_07694132;
   }

   public C_94760802 getLeftArm2(C_45792724 modelVillager) {
      return modelVillager.f_07694132;
   }

   @Override
   public int getRightArmCubeIndex() {
      return 0;
   }

   @Override
   public int getLeftArmCubeIndex() {
      return 1;
   }

   @Override
   public float getBodyBottomOffset() {
      return -0.38F;
   }

   @Override
   public C_94760802 getLeftArm(C_36076665 modelBase) {
      return this.getLeftArm2((C_45792724)modelBase);
   }

   @Override
   public C_94760802 getRightArm(C_36076665 modelBase) {
      return this.getRightArm2((C_45792724)modelBase);
   }

   @Override
   public C_94760802 getLeftLeg(C_36076665 modelBase) {
      return this.getLeftLeg2((C_45792724)modelBase);
   }

   @Override
   public C_94760802 getRightLeg(C_36076665 modelBase) {
      return this.getRightLeg2((C_45792724)modelBase);
   }

   @Override
   public C_94760802 getBody(C_36076665 modelBase) {
      return this.getBody2((C_45792724)modelBase);
   }

   @Override
   public C_94760802 getHead(C_36076665 modelBase) {
      return this.getHead2((C_45792724)modelBase);
   }
}
