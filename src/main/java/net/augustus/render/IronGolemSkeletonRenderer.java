package net.augustus.render;

import net.minecraft.client.render.model.Model;
import net.minecraft.client.render.model.ModelPart;
import net.minecraft.client.render.model.entity.IronGolemModel;

public class IronGolemSkeletonRenderer extends AbstractSkeletonRenderer {
   public ModelPart getHead2(IronGolemModel modelIronGolem) {
      return modelIronGolem.head;
   }

   public ModelPart getBody2(IronGolemModel modelIronGolem) {
      return modelIronGolem.body;
   }

   public ModelPart getRightLeg2(IronGolemModel modelIronGolem) {
      return modelIronGolem.leftLeg;
   }

   public ModelPart getLeftLeg2(IronGolemModel modelIronGolem) {
      return modelIronGolem.rightLeg;
   }

   public ModelPart getRightArm2(IronGolemModel modelIronGolem) {
      return modelIronGolem.rightArm;
   }

   public ModelPart getLeftArm2(IronGolemModel modelIronGolem) {
      return modelIronGolem.leftArm;
   }

   @Override
   public ModelPart getLeftArm(Model modelBase) {
      return this.getLeftArm2((IronGolemModel)modelBase);
   }

   @Override
   public ModelPart getRightArm(Model modelBase) {
      return this.getRightArm2((IronGolemModel)modelBase);
   }

   @Override
   public ModelPart getLeftLeg(Model modelBase) {
      return this.getLeftLeg2((IronGolemModel)modelBase);
   }

   @Override
   public ModelPart getRightLeg(Model modelBase) {
      return this.getRightLeg2((IronGolemModel)modelBase);
   }

   @Override
   public ModelPart getBody(Model modelBase) {
      return this.getBody2((IronGolemModel)modelBase);
   }

   @Override
   public ModelPart getHead(Model modelBase) {
      return this.getHead2((IronGolemModel)modelBase);
   }
}
