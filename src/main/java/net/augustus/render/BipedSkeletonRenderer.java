package net.augustus.render;

import net.minecraft.client.render.model.Model;
import net.minecraft.client.render.model.ModelPart;
import net.minecraft.client.render.model.entity.HumanoidModel;

public class BipedSkeletonRenderer extends AbstractSkeletonRenderer {
   public ModelPart getHead2(HumanoidModel modelBiped) {
      return modelBiped.head;
   }

   public ModelPart getBody2(HumanoidModel modelBiped) {
      return modelBiped.body;
   }

   public ModelPart getRightLeg2(HumanoidModel modelBiped) {
      return modelBiped.rightLeg;
   }

   public ModelPart getLeftLeg2(HumanoidModel modelBiped) {
      return modelBiped.leftLeg;
   }

   public ModelPart getRightArm2(HumanoidModel modelBiped) {
      return modelBiped.rightArm;
   }

   public ModelPart getLeftArm2(HumanoidModel modelBiped) {
      return modelBiped.leftArm;
   }

   @Override
   public ModelPart getLeftArm(Model modelBase) {
      return this.getLeftArm2((HumanoidModel)modelBase);
   }

   @Override
   public ModelPart getRightArm(Model modelBase) {
      return this.getRightArm2((HumanoidModel)modelBase);
   }

   @Override
   public ModelPart getLeftLeg(Model modelBase) {
      return this.getLeftLeg2((HumanoidModel)modelBase);
   }

   @Override
   public ModelPart getRightLeg(Model modelBase) {
      return this.getRightLeg2((HumanoidModel)modelBase);
   }

   @Override
   public ModelPart getBody(Model modelBase) {
      return this.getBody2((HumanoidModel)modelBase);
   }

   @Override
   public ModelPart getHead(Model modelBase) {
      return this.getHead2((HumanoidModel)modelBase);
   }
}
