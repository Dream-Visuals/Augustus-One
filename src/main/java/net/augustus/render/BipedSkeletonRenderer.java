package net.augustus.render;

import net.minecraft.unmapped.C_36076665;
import net.minecraft.unmapped.C_82280655;
import net.minecraft.unmapped.C_94760802;

public class BipedSkeletonRenderer extends AbstractSkeletonRenderer {
   public C_94760802 getHead2(C_82280655 modelBiped) {
      return modelBiped.f_82157217;
   }

   public C_94760802 getBody2(C_82280655 modelBiped) {
      return modelBiped.f_07735729;
   }

   public C_94760802 getRightLeg2(C_82280655 modelBiped) {
      return modelBiped.f_61082756;
   }

   public C_94760802 getLeftLeg2(C_82280655 modelBiped) {
      return modelBiped.f_06162269;
   }

   public C_94760802 getRightArm2(C_82280655 modelBiped) {
      return modelBiped.f_05228680;
   }

   public C_94760802 getLeftArm2(C_82280655 modelBiped) {
      return modelBiped.f_24290848;
   }

   @Override
   public C_94760802 getLeftArm(C_36076665 modelBase) {
      return this.getLeftArm2((C_82280655)modelBase);
   }

   @Override
   public C_94760802 getRightArm(C_36076665 modelBase) {
      return this.getRightArm2((C_82280655)modelBase);
   }

   @Override
   public C_94760802 getLeftLeg(C_36076665 modelBase) {
      return this.getLeftLeg2((C_82280655)modelBase);
   }

   @Override
   public C_94760802 getRightLeg(C_36076665 modelBase) {
      return this.getRightLeg2((C_82280655)modelBase);
   }

   @Override
   public C_94760802 getBody(C_36076665 modelBase) {
      return this.getBody2((C_82280655)modelBase);
   }

   @Override
   public C_94760802 getHead(C_36076665 modelBase) {
      return this.getHead2((C_82280655)modelBase);
   }
}
