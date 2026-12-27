package net.augustus.modules.render;

import java.awt.Color;
import net.augustus.Augustus;
import net.augustus.ClientManagers;
import net.augustus.events.EventMouseMove;
import net.augustus.events.EventOrientCamera;
import net.augustus.events.EventPlayerView;
import net.augustus.events.listeners.MouseMoveListener;
import net.augustus.events.listeners.OrientCameraListener;
import net.augustus.events.listeners.PlayerViewListener;
import net.augustus.modules.Categorys;
import net.augustus.modules.Module;
import net.augustus.settings.BooleanValue;
import net.minecraft.unmapped.C_45510667;

public class Freelook extends Module implements OrientCameraListener, MouseMoveListener, PlayerViewListener {
   private final BooleanValue thirdPerson = new BooleanValue(this, "ThirdPerson", true);
   private final BooleanValue disableItInFistPerson = new BooleanValue(this, "DisableItInFistPerson", true);
   private final BooleanValue rotateNametags = new BooleanValue(this, "RotateNametags", true);
   private float cameraYaw;
   private float prevCameraYaw;
   private float cameraPitch;
   private float prevCameraPitch;
   private int savedThirdPersonView;

   public Freelook() {
      super("Freelook", "FreiesSchauen", new Color(152, 245, 167), Categorys.RENDER);
   }

   @Override
   public void onEnable() {
      if (mc.f_28396371 != null) {
         this.resetCameraAngles();
         this.savedThirdPersonView = mc.f_58088711.f_33865429;
         if (this.thirdPerson.getValue()) {
            mc.f_58088711.f_33865429 = 1;
         }
      }
   }

   @Override
   public void onDisable() {
      if (this.thirdPerson.getValue()) {
         mc.f_58088711.f_33865429 = this.savedThirdPersonView;
      }
   }

   @Override
   public void updateEventSubscriptions() {
      this.toggleEventSubscription(24);
      this.toggleEventSubscription(19);
      this.toggleEventSubscription(63);
   }

   @Override
   public void onOrientCamera(EventOrientCamera event) {
      if (mc.f_58088711.f_33865429 == 0 && this.disableItInFistPerson.getValue()) {
         this.resetCameraAngles();
      } else {
         event.setYaw(this.cameraYaw);
         event.setPitch(this.cameraPitch);
         event.setOverrideRotation(true);
      }
   }

   @Override
   public void onMouseMove(EventMouseMove event) {
      if (mc.f_58088711.f_33865429 != 0 || !this.disableItInFistPerson.getValue()) {
         if (!ClientManagers.moduleManager.aimAssist.isToggled() && !ClientManagers.moduleManager.aimBot.isToggled()) {
            event.setDeltaX(0);
            event.setDeltaY(0);
         }

         float f = mc.f_58088711.f_92231362 * 0.6F + 0.2F;
         float f2 = f * f * f * 8.0F;
         float f3 = mc.mouseHelper.f_95796491 * f2;
         float f4 = mc.mouseHelper.f_78011092 * f2;
         if (mc.f_58088711.f_86849288) {
            f4 *= -1.0F;
         }

         this.cameraYaw = (float)(this.cameraYaw + f3 * 0.15);
         this.cameraPitch = (float)(this.cameraPitch - f4 * 0.15);
         this.cameraPitch = C_45510667.m_08389758(this.cameraPitch, -90.0F, 90.0F);
      }
   }

   @Override
   public void onPlayerView(EventPlayerView event) {
      if (this.rotateNametags.getValue()) {
         float partialTicks = event.getPartialTicks();
         event.setPlayerViewY(this.prevCameraYaw + (this.cameraYaw - this.prevCameraYaw) * partialTicks);
         event.setPlayerViewX(this.prevCameraPitch + (this.cameraPitch - this.prevCameraPitch) * partialTicks);
         this.prevCameraYaw = this.cameraYaw;
         this.prevCameraPitch = this.cameraPitch;
      }
   }

   private void resetCameraAngles() {
      this.cameraYaw = this.prevCameraYaw = Augustus.getInstance().getYawPitchHelper().realYaw;
      this.cameraPitch = this.prevCameraPitch = Augustus.getInstance().getYawPitchHelper().realPitch;
   }
}
