package net.augustus.modules.combat;

import java.awt.Color;
import java.util.Comparator;
import java.util.OptionalInt;
import net.augustus.ClientManagers;
import net.augustus.events.EventClick;
import net.augustus.events.listeners.ClickListener;
import net.augustus.events.listeners.SilentSlotListener;
import net.augustus.events.listeners.TickListener;
import net.augustus.modules.Categorys;
import net.augustus.modules.Module;
import net.augustus.settings.options.TestModuleTargetOption;
import net.augustus.utils.combat.CombatTargetUtil;
import net.augustus.utils.player.ContainerSlotQuery;
import net.augustus.utils.player.SilentSlotManager;
import net.augustus.utils.rotation.RayTraceUtil;
import net.augustus.utils.rotation.Rotation;
import net.augustus.utils.rotation.RotationUtil;
import net.minecraft.block.Block;
import net.minecraft.block.material.Material;
import net.minecraft.client.entity.living.player.LocalClientPlayerEntity;
import net.minecraft.entity.Entity;
import net.minecraft.entity.living.LivingEntity;
import net.minecraft.item.Item;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.HitResult;
import net.minecraft.world.HitResult.Type;

public class Test extends Module implements TickListener, ClickListener, SilentSlotListener {
   private LivingEntity target = null;
   private BlockPos targetBlockPos = null;
   private BlockPos previousBlockPos = null;
   private boolean lavaPlaced = false;
   private int ticksSinceClick = 0;

   public Test() {
      super("Test", "test", Color.black, Categorys.COMBAT);
   }

   @Override
   public void onEnable() {
      this.lavaPlaced = false;
      this.ticksSinceClick = 0;
   }

   @Override
   public void onDisable() {
   }

   @Override
   public void updateEventSubscriptions() {
      this.toggleEventSubscription(40);
      this.toggleEventSubscription(7);
      this.toggleEventSubscription(34);
   }

   @Override
   public void onEarlyTick() {
      LivingEntity target2 = this.target;
      this.target = null;
      this.target = this.findTarget();
      if (this.target != target2) {
         this.lavaPlaced = false;
         this.ticksSinceClick = 0;
      }

      if (this.target != null && this.hasRequiredBucket()) {
         Vec3d rawServerPos = this.target.rawServerPos;
         this.previousBlockPos = this.targetBlockPos;
         this.targetBlockPos = this.lavaPlaced ? this.targetBlockPos : new BlockPos(rawServerPos.x, rawServerPos.y - 0.75, rawServerPos.z);
         Block block = mc.world.getBlockState(this.targetBlockPos).getBlock();
         if (block.getMaterial() != Material.AIR) {
            Box box = new Box(
               this.targetBlockPos.getX() + 0.05,
               this.targetBlockPos.getY() + block.getMaxY(),
               this.targetBlockPos.getZ() + 0.05,
               this.targetBlockPos.getX() + 0.95,
               this.targetBlockPos.getY() + block.getMaxY(),
               this.targetBlockPos.getZ() + 0.95
            );
            Vec3d nearestPointInBox = RotationUtil.getNearestPointInBox(box);
            double xCoord = nearestPointInBox.x;
            double yCoord = nearestPointInBox.y;
            double zCoord = nearestPointInBox.z;
            Rotation previousRotation = ClientManagers.rotationController.getPreviousRotation();
            float f = 180.0F;
            Rotation rotationsToPos = RotationUtil.getRotationsToPos(xCoord, yCoord, zCoord, previousRotation, 180.0F, f, false);
            rotationsToPos = RotationUtil.applyGcdFix(rotationsToPos, ClientManagers.rotationController.getPreviousRotation());
            rotationsToPos = this.findValidBlockRotation(rotationsToPos);
            if (rotationsToPos == null) {
               return;
            }

            ClientManagers.rotationController.requestRotation(rotationsToPos, -10, this);
         }
      }
   }

   @Override
   public void onPostSilentSlot() {
      if (this.target != null && ClientManagers.rotationController.isOwnedBy(this)) {
         ContainerSlotQuery containerSlotQuery = ContainerSlotQuery.of(mc.player.playerMenu);
         containerSlotQuery = containerSlotQuery.fromSlot(36);
         OptionalInt optionalInt = containerSlotQuery.filterItemExact(Item.byId(this.lavaPlaced ? 325 : 327)).findFirstSlotIndex();
         if (optionalInt.isPresent()) {
            SilentSlotManager.requestSlot(this, -10, optionalInt.getAsInt() - 36);
         }
      }
   }

   @Override
   public void onClick(EventClick event) {
      if (this.target != null
         && ClientManagers.rotationController.isOwnedBy(this)
         && this.previousBlockPos != null
         && this.targetBlockPos != null
         && this.previousBlockPos.equalsPos(this.targetBlockPos)
         && mc.crosshairTarget != null
         && mc.crosshairTarget.type == Type.BLOCK
         && mc.crosshairTarget.getPos().equals(this.targetBlockPos)
         && mc.previousObjectMouseOver != null
         && mc.previousObjectMouseOver.type == Type.BLOCK
         && mc.previousObjectMouseOver.getPos().equals(this.targetBlockPos)) {
         event.addRightClicks(1);
         event.setRightMouseDown(true);
         if (this.lavaPlaced) {
            this.toggle();
         }

         this.lavaPlaced = true;
         this.ticksSinceClick = 0;
      }

      this.ticksSinceClick++;
   }

   private Rotation findValidBlockRotation(Rotation rotation) {
      HitResult hit = RayTraceUtil.rayTraceDefaultReach(1.0F, rotation.yaw, rotation.pitch);
      if (hit != null && hit.getPos() != null && hit.getPos().equalsPos(this.targetBlockPos)) {
         return rotation;
      }

      for (float i = this.targetBlockPos.getX() + 0.03F; i < this.targetBlockPos.getX() + 0.97; i += 0.05F) {
         for (float j = this.targetBlockPos.getZ() + 0.03F; j < this.targetBlockPos.getZ() + 0.97; j += 0.05F) {
            double d = i;
            double d2 = this.targetBlockPos.getY() + 1;
            double d3 = j;
            Rotation previousRotation = ClientManagers.rotationController.getPreviousRotation();
            float f = 180.0F;
            Rotation rotationsToPos = RotationUtil.getRotationsToPos(d, d2, d3, previousRotation, 180.0F, f, false);
            rotationsToPos = RotationUtil.applyGcdFix(rotationsToPos, ClientManagers.rotationController.getPreviousRotation());
            hit = RayTraceUtil.rayTraceDefaultReach(1.0F, rotationsToPos.yaw, rotationsToPos.pitch);
            if (hit != null && hit.getPos() != null && hit.getPos().equals(this.targetBlockPos)) {
               return rotationsToPos;
            }
         }
      }

      return null;
   }

   private LivingEntity findTarget() {
      return (LivingEntity)((java.util.List<net.minecraft.entity.Entity>)(java.util.List)mc.world.entities).stream()
         .filter(
            obj -> {
               if (obj instanceof LivingEntity && !(obj instanceof LocalClientPlayerEntity) && mc.player != null && mc.player.distanceTo((Entity)obj) < 8.0F) {
                  boolean isOptionSelected = TestModuleTargetOption.isOptionSelected(TestModuleTargetOption.PLAYER);
                  boolean isOptionSelected2 = TestModuleTargetOption.isOptionSelected(TestModuleTargetOption.MOB);
                  boolean isSelected = TestModuleTargetOption.ANIMAL.isSelected();
                  boolean isOptionSelected3 = TestModuleTargetOption.isOptionSelected(TestModuleTargetOption.VILLAGER);
                  boolean isOptionSelected4 = TestModuleTargetOption.isOptionSelected(TestModuleTargetOption.INVISIBLE);
                  boolean isOptionSelected5 = TestModuleTargetOption.isOptionSelected(TestModuleTargetOption.DEAD);
                  if (CombatTargetUtil.isValidTarget(
                     (Entity)obj,
                     isOptionSelected,
                     isOptionSelected2,
                     isSelected,
                     isOptionSelected3,
                     false,
                     isOptionSelected4,
                     true,
                     true,
                     true,
                     isOptionSelected5,
                     true
                  )) {
                     return true;
                  }
               }

               return false;
            }
         )
         .min(Comparator.comparingDouble(obj2 -> mc.player.distanceTo((Entity)obj2)))
         .orElse(null);
   }

   private boolean hasRequiredBucket() {
      ContainerSlotQuery containerSlotQuery = ContainerSlotQuery.of(mc.player.playerMenu);
      containerSlotQuery = containerSlotQuery.fromSlot(36);
      return containerSlotQuery.hasAnyOfItem(Item.byId(this.lavaPlaced ? 325 : 327));
   }
}
