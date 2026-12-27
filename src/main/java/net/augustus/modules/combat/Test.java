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
import net.minecraft.unmapped.C_24654288;
import net.minecraft.unmapped.C_32594356;
import net.minecraft.unmapped.C_57778754;
import net.minecraft.unmapped.C_74425583;
import net.minecraft.unmapped.C_81592558;
import net.minecraft.unmapped.C_82690114;
import net.minecraft.unmapped.C_89604096;
import net.minecraft.unmapped.C_94584382;
import net.minecraft.unmapped.C_98888256;
import net.minecraft.unmapped.C_24654288.C_25850426;

public class Test extends Module implements TickListener, ClickListener, SilentSlotListener {
   private C_74425583 target = null;
   private C_32594356 targetBlockPos = null;
   private C_32594356 previousBlockPos = null;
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
      C_74425583 target2 = this.target;
      this.target = null;
      this.target = this.findTarget();
      if (this.target != target2) {
         this.lavaPlaced = false;
         this.ticksSinceClick = 0;
      }

      if (this.target != null && this.hasRequiredBucket()) {
         C_94584382 rawServerPos = this.target.rawServerPos;
         this.previousBlockPos = this.targetBlockPos;
         this.targetBlockPos = this.lavaPlaced
            ? this.targetBlockPos
            : new C_32594356(rawServerPos.f_96140729, rawServerPos.f_95060918 - 0.75, rawServerPos.f_88390642);
         C_81592558 block = mc.f_26407825.m_77852500(this.targetBlockPos).m_41958956();
         if (block.m_80029306() != C_89604096.f_74758574) {
            C_82690114 box = new C_82690114(
               this.targetBlockPos.m_32364273() + 0.05,
               this.targetBlockPos.m_62825721() + block.m_34246495(),
               this.targetBlockPos.m_23514936() + 0.05,
               this.targetBlockPos.m_32364273() + 0.95,
               this.targetBlockPos.m_62825721() + block.m_34246495(),
               this.targetBlockPos.m_23514936() + 0.95
            );
            C_94584382 nearestPointInBox = RotationUtil.getNearestPointInBox(box);
            double xCoord = nearestPointInBox.f_96140729;
            double yCoord = nearestPointInBox.f_95060918;
            double zCoord = nearestPointInBox.f_88390642;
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
         ContainerSlotQuery containerSlotQuery = ContainerSlotQuery.of(mc.f_28396371.f_67740326);
         containerSlotQuery = containerSlotQuery.fromSlot(36);
         OptionalInt optionalInt = containerSlotQuery.filterItemExact(C_98888256.m_06629599(this.lavaPlaced ? 325 : 327)).findFirstSlotIndex();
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
         && mc.f_81460813 != null
         && mc.f_81460813.f_92820457 == C_25850426.f_13890456
         && mc.f_81460813.m_76126067().equals(this.targetBlockPos)
         && mc.previousObjectMouseOver != null
         && mc.previousObjectMouseOver.f_92820457 == C_25850426.f_13890456
         && mc.previousObjectMouseOver.m_76126067().equals(this.targetBlockPos)) {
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
      C_24654288 hit = RayTraceUtil.rayTraceDefaultReach(1.0F, rotation.yaw, rotation.pitch);
      if (hit != null && hit.m_76126067() != null && hit.m_76126067().equalsPos(this.targetBlockPos)) {
         return rotation;
      } else {
         for (float i = this.targetBlockPos.m_32364273() + 0.03F; i < this.targetBlockPos.m_32364273() + 0.97; i += 0.05F) {
            for (float j = this.targetBlockPos.m_23514936() + 0.03F; j < this.targetBlockPos.m_23514936() + 0.97; j += 0.05F) {
               double d = i;
               double d2 = this.targetBlockPos.m_62825721() + 1;
               double d3 = j;
               Rotation previousRotation = ClientManagers.rotationController.getPreviousRotation();
               float f = 180.0F;
               Rotation rotationsToPos = RotationUtil.getRotationsToPos(d, d2, d3, previousRotation, 180.0F, f, false);
               rotationsToPos = RotationUtil.applyGcdFix(rotationsToPos, ClientManagers.rotationController.getPreviousRotation());
               hit = RayTraceUtil.rayTraceDefaultReach(1.0F, rotationsToPos.yaw, rotationsToPos.pitch);
               if (hit != null && hit.m_76126067() != null && hit.m_76126067().equals(this.targetBlockPos)) {
                  return rotationsToPos;
               }
            }
         }

         return null;
      }
   }

   private C_74425583 findTarget() {
      return mc.f_26407825
         .f_97717459
         .stream()
         .filter(
            obj -> {
               if (obj instanceof C_74425583 && !(obj instanceof C_57778754) && mc.f_28396371 != null && mc.f_28396371.m_22973163(obj) < 8.0F) {
                  boolean isOptionSelected = TestModuleTargetOption.isOptionSelected(TestModuleTargetOption.PLAYER);
                  boolean isOptionSelected2 = TestModuleTargetOption.isOptionSelected(TestModuleTargetOption.MOB);
                  boolean isSelected = TestModuleTargetOption.ANIMAL.isSelected();
                  boolean isOptionSelected3 = TestModuleTargetOption.isOptionSelected(TestModuleTargetOption.VILLAGER);
                  boolean isOptionSelected4 = TestModuleTargetOption.isOptionSelected(TestModuleTargetOption.INVISIBLE);
                  boolean isOptionSelected5 = TestModuleTargetOption.isOptionSelected(TestModuleTargetOption.DEAD);
                  if (CombatTargetUtil.isValidTarget(
                     obj,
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
         .map(obj3 -> (C_74425583)obj3)
         .min(Comparator.comparingDouble(obj2 -> mc.f_28396371.m_22973163(obj2)))
         .orElse(null);
   }

   private boolean hasRequiredBucket() {
      ContainerSlotQuery containerSlotQuery = ContainerSlotQuery.of(mc.f_28396371.f_67740326);
      containerSlotQuery = containerSlotQuery.fromSlot(36);
      return containerSlotQuery.hasAnyOfItem(C_98888256.m_06629599(this.lavaPlaced ? 325 : 327));
   }
}
