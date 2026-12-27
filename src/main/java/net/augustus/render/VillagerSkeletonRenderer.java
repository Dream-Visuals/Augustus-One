package net.augustus.render;

import net.minecraft.client.render.model.Model;
import net.minecraft.client.render.model.ModelPart;
import net.minecraft.client.render.model.entity.VillagerModel;

public class VillagerSkeletonRenderer extends AbstractSkeletonRenderer {
   public ModelPart getHead2(VillagerModel modelVillager) {
      return modelVillager.head;
   }

   public ModelPart getBody2(VillagerModel modelVillager) {
      return modelVillager.body;
   }

   public ModelPart getRightLeg2(VillagerModel modelVillager) {
      return modelVillager.rightLeg;
   }

   public ModelPart getLeftLeg2(VillagerModel modelVillager) {
      return modelVillager.leftLeg;
   }

   public ModelPart getRightArm2(VillagerModel modelVillager) {
      return modelVillager.arms;
   }

   public ModelPart getLeftArm2(VillagerModel modelVillager) {
      return modelVillager.arms;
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
   public ModelPart getLeftArm(Model modelBase) {
      return this.getLeftArm2((VillagerModel)modelBase);
   }

   @Override
   public ModelPart getRightArm(Model modelBase) {
      return this.getRightArm2((VillagerModel)modelBase);
   }

   @Override
   public ModelPart getLeftLeg(Model modelBase) {
      return this.getLeftLeg2((VillagerModel)modelBase);
   }

   @Override
   public ModelPart getRightLeg(Model modelBase) {
      return this.getRightLeg2((VillagerModel)modelBase);
   }

   @Override
   public ModelPart getBody(Model modelBase) {
      return this.getBody2((VillagerModel)modelBase);
   }

   @Override
   public ModelPart getHead(Model modelBase) {
      return this.getHead2((VillagerModel)modelBase);
   }
}
