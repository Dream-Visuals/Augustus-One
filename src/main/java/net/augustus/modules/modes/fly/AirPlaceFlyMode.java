package net.augustus.modules.modes.fly;

import java.util.OptionalInt;
import net.augustus.Augustus;
import net.augustus.events.EventClick;
import net.augustus.events.EventMotion;
import net.augustus.events.EventMoveEntity;
import net.augustus.events.EventMoveInput;
import net.augustus.modules.movement.Fly;
import net.augustus.utils.player.ContainerSlotQuery;
import net.augustus.utils.player.SilentSlotManager;
import net.augustus.utils.rotation.RotationController;
import net.augustus.utils.world.BlockUtil;
import net.minecraft.unmapped.C_28786548;
import net.minecraft.unmapped.C_32594356;
import net.minecraft.unmapped.C_71827890;
import net.minecraft.unmapped.C_88708284;
import net.minecraft.unmapped.C_89604096;
import net.minecraft.unmapped.C_94584382;

public class AirPlaceFlyMode extends FlyMode {
   private int targetYLevel = 0;
   private int verticalStepDir = 0;

   public AirPlaceFlyMode(String str, Fly fly2) {
      super(str, fly2);
   }

   @Override
   public void onEnable() {
      this.targetYLevel = (int)mc.f_28396371.lastGroundY;
   }

   @Override
   public void onDisable() {
   }

   @Override
   public void onPreUpdate() {
   }

   @Override
   public void onMoveInput(EventMoveInput event) {
      if (mc.f_28396371.airTicks == 1) {
         this.targetYLevel = this.targetYLevel + this.verticalStepDir;
         System.out.println(this.verticalStepDir);
      }

      this.verticalStepDir = 0;
      if (event.isJump()) {
         this.verticalStepDir = 1;
      } else if (event.isSneak()) {
         event.setSneak(false);
         this.verticalStepDir = -1;
      }

      event.setJump(true);
   }

   @Override
   public void onClick(EventClick event) {
      event.setBlockAllClicks(true);
      event.setIgnoreVanillaClicks(true);
      if (mc.f_28396371.f_31030949 - 0.5 < this.targetYLevel && !mc.f_28396371.f_47825615 && mc.f_28396371.f_35148123 < 0.0) {
         double d = mc.f_28396371.f_78826675 + mc.f_28396371.lastMotionX * 2.0;
         double d2 = mc.f_28396371.f_97691941 + mc.f_28396371.lastMotionZ * 2.0;
         C_32594356 pos = new C_32594356(d, this.targetYLevel - 1, d2);
         if (mc.f_26407825.m_77852500(pos).m_41958956().m_80029306() == C_89604096.f_74758574
            && mc.f_28396371.m_01577449() != null
            && mc.f_28396371.m_01577449().m_23235460() instanceof C_71827890
            && mc.f_17639899
               .m_10759796(mc.f_28396371, mc.f_26407825, mc.f_28396371.m_01577449(), pos, C_28786548.f_59813843, new C_94584382(d, pos.m_62825721(), d2))) {
            mc.f_28396371.m_68509015();
         }
      }
   }

   @Override
   public void onEarlyTick() {
      RotationController rotationController = Augustus.getInstance().getRotationController();
      Fly fly2 = Augustus.getInstance().getModuleManager().fly;
      rotationController.requestPitch(90.0F, -100, fly2);
   }

   @Override
   public void onMotion(EventMotion event) {
   }

   @Override
   public void onMoveEntity(EventMoveEntity event) {
   }

   @Override
   public void onSilentSlot() {
      int n = this.findBlockHotbarSlot();
      if (n != -1) {
         SilentSlotManager.requestSlot(Augustus.getInstance().getModuleManager().fly, -1000, n);
      }
   }

   private int findBlockHotbarSlot() {
      ContainerSlotQuery containerSlotQuery = ContainerSlotQuery.of(mc.f_28396371.f_67740326);
      containerSlotQuery = containerSlotQuery.fromSlot(36);
      containerSlotQuery = containerSlotQuery.filterItem(obj -> obj instanceof C_71827890);
      OptionalInt optionalInt = containerSlotQuery.filterStackAndSlot((obj2, obj3) -> isValidPlaceableBlock((C_88708284)obj2, (Integer)obj3))
         .findFirstSlotIndex();
      return optionalInt.isPresent() ? optionalInt.getAsInt() - 36 : -1;
   }

   private static boolean isValidPlaceableBlock(C_88708284 stack, Integer num) {
      return stack != null && stack.f_60602012 > 0 && BlockUtil.isValidScaffoldBlock(stack);
   }
}
