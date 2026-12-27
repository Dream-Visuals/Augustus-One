package net.augustus.render;

import net.minecraft.unmapped.C_11961040;
import net.minecraft.unmapped.C_36076665;
import net.minecraft.unmapped.C_94760802;

public class IronGolemSkeletonRenderer extends AbstractSkeletonRenderer {
   public C_94760802 getHead2(C_11961040 modelIronGolem) {
      return modelIronGolem.f_93753543;
   }

   public C_94760802 getBody2(C_11961040 modelIronGolem) {
      return modelIronGolem.f_66103749;
   }

   public C_94760802 getRightLeg2(C_11961040 modelIronGolem) {
      return modelIronGolem.f_56045802;
   }

   public C_94760802 getLeftLeg2(C_11961040 modelIronGolem) {
      return modelIronGolem.f_41319694;
   }

   public C_94760802 getRightArm2(C_11961040 modelIronGolem) {
      return modelIronGolem.f_22887591;
   }

   public C_94760802 getLeftArm2(C_11961040 modelIronGolem) {
      return modelIronGolem.f_55787605;
   }

   @Override
   public C_94760802 getLeftArm(C_36076665 modelBase) {
      return this.getLeftArm2((C_11961040)modelBase);
   }

   @Override
   public C_94760802 getRightArm(C_36076665 modelBase) {
      return this.getRightArm2((C_11961040)modelBase);
   }

   @Override
   public C_94760802 getLeftLeg(C_36076665 modelBase) {
      return this.getLeftLeg2((C_11961040)modelBase);
   }

   @Override
   public C_94760802 getRightLeg(C_36076665 modelBase) {
      return this.getRightLeg2((C_11961040)modelBase);
   }

   @Override
   public C_94760802 getBody(C_36076665 modelBase) {
      return this.getBody2((C_11961040)modelBase);
   }

   @Override
   public C_94760802 getHead(C_36076665 modelBase) {
      return this.getHead2((C_11961040)modelBase);
   }
}
