package net.augustus.modules.movement;

import fr.augustusfabric.compat.Ctors;
import fr.augustusfabric.compat.optifine.Shaders;
import java.awt.Color;
import net.augustus.Augustus;
import net.augustus.ClientManagers;
import net.augustus.events.EventClick;
import net.augustus.events.EventMoveInput;
import net.augustus.events.EventRenderEntities;
import net.augustus.events.EventShouldRenderEntity;
import net.augustus.events.listeners.ClickListener;
import net.augustus.events.listeners.MoveInputListener;
import net.augustus.events.listeners.RenderEntitiesListener;
import net.augustus.events.listeners.RenderListener;
import net.augustus.events.listeners.ShouldRenderEntityListener;
import net.augustus.events.listeners.TickListener;
import net.augustus.modules.Categorys;
import net.augustus.modules.Module;
import net.augustus.render.RenderUtil;
import net.augustus.settings.BooleanValue;
import net.augustus.settings.ColorSetting;
import net.augustus.settings.DoubleValue;
import net.augustus.utils.MoveUtil;
import net.augustus.utils.rotation.Rotation;
import net.augustus.utils.rotation.RotationUtil;
import net.augustus.utils.rotation.YawPitchHelper;
import net.minecraft.unmapped.C_24654288;
import net.minecraft.unmapped.C_32594356;
import net.minecraft.unmapped.C_37925375;
import net.minecraft.unmapped.C_43718703;
import net.minecraft.unmapped.C_57778754;
import net.minecraft.unmapped.C_94584382;
import org.lwjgl.opengl.GL11;

public class FreeCam
   extends Module
   implements ClickListener,
   MoveInputListener,
   RenderListener,
   RenderEntitiesListener,
   ShouldRenderEntityListener,
   TickListener {
   private final DoubleValue speed = (DoubleValue)new DoubleValue(this, "Speed", 1.0, 0.0, 4.0, 2).markVisualOnly();
   public final BooleanValue spectatorRender = (BooleanValue)new BooleanValue(this, "Spectator Render", false).markVisualOnly();
   public final BooleanValue updateRaytrace = (BooleanValue)new BooleanValue(this, "Update Raytrace", false).markVisualOnly();
   public final BooleanValue showRealPlayerModel = (BooleanValue)new BooleanValue(this, "Show real Player Model", true).markVisualOnly();
   public final DoubleValue minimumDistanceToShowPlayerModel;
   private final BooleanValue displayCoordinates;
   private final ColorSetting highlightColor;
   private final ColorSetting textColor;
   private boolean pendingDisable;
   public C_94584382 cameraPos;
   public C_94584382 prevCameraPos;
   public double realPosX;
   public double realPosY;
   public double realPosZ;
   public double realLastTickPosX;
   public double realLastTickPosY;
   public double realLastTickPosZ;
   public float savedYaw;
   public float savedPitch;
   public float cameraYaw;
   public float cameraPitch;

   public FreeCam() {
      super("FreeCam", "FreieKamera", new Color(235, 116, 52), Categorys.MOVEMENT);
      DoubleValue doubleSetting = new DoubleValue(this, "Minimum distance to show player model", 1.0, 0.0, 10.0, 1);
      BooleanValue showRealPlayerModel2 = this.showRealPlayerModel;
      BooleanValue booleanValue = showRealPlayerModel2;
      this.minimumDistanceToShowPlayerModel = (DoubleValue)doubleSetting.visibleWhen(() -> booleanValue.getValue()).markVisualOnly();
      this.displayCoordinates = (BooleanValue)new BooleanValue(this, "Display Coordinates", false).markVisualOnly();
      ColorSetting colorSetting = new ColorSetting(this, "Highlight Color", new Color(5, 245, 69, 50));
      final BooleanValue displayCoordinates2 = this.displayCoordinates;
      this.highlightColor = (ColorSetting)((ColorSetting)colorSetting.withVisibility(() -> displayCoordinates2.getValue())).markVisualOnly();
      ColorSetting colorSetting2 = new ColorSetting(this, "Text Color", new Color(255, 255, 255, 255));
      final BooleanValue displayCoordinates3 = this.displayCoordinates;
      this.textColor = (ColorSetting)((ColorSetting)colorSetting2.withVisibility(() -> displayCoordinates3.getValue())).markVisualOnly();
      this.pendingDisable = false;
      this.cameraPos = new C_94584382(0.0, 0.0, 0.0);
      this.prevCameraPos = new C_94584382(0.0, 0.0, 0.0);
   }

   @Override
   public void onEnable() {
      if (mc.f_28396371 != null) {
         this.savedYaw = mc.f_28396371.f_80130373;
         this.savedPitch = mc.f_28396371.f_03549461;
         this.cameraYaw = mc.f_28396371.f_80130373;
         this.cameraPitch = mc.f_28396371.f_03549461;
         this.cameraPos = mc.f_28396371.getInterpolatedPos(1.0F);
         this.prevCameraPos = mc.f_28396371.getInterpolatedPos(0.0F);
      }
   }

   @Override
   public void onDisable() {
      if (mc.f_28396371 != null) {
         float rotationYaw = mc.f_28396371.f_80130373;
         float rotationPitch = mc.f_28396371.f_03549461;
         ClientManagers.rotationController.requestRotation(new Rotation(rotationYaw, rotationPitch), 3, this);
         YawPitchHelper yawPitchHelper = Augustus.getInstance().getYawPitchHelper();
         yawPitchHelper.realYaw = rotationYaw;
         yawPitchHelper.realPitch = rotationPitch;
         yawPitchHelper.realLastYaw = rotationYaw;
         yawPitchHelper.realLastPitch = rotationPitch;
         mc.f_28396371.f_80130373 = rotationYaw;
         mc.f_28396371.f_03549461 = rotationPitch;
      }
   }

   @Override
   public void updateEventSubscriptions() {
      this.toggleEventSubscription(7);
      this.toggleEventSubscription(21, 100);
      this.toggleEventSubscription(32);
      this.toggleEventSubscription(57);
      this.toggleEventSubscription(58);
      this.toggleEventSubscription(40);
   }

   @Override
   public void onPreTick() {
      if (mc.f_28396371 == null) {
         this.pendingDisable = true;
      } else {
         ClientManagers.rotationController.requestRotation(new Rotation(mc.f_28396371.f_65100635, mc.f_28396371.f_61765645), -50, this);
         mc.f_28396371.f_80130373 = mc.f_28396371.f_65100635;
         mc.f_28396371.f_03549461 = mc.f_28396371.f_61765645;
      }
   }

   @Override
   public void onPostTick() {
      if (mc.f_28396371 == null) {
         this.pendingDisable = true;
      } else {
         mc.f_28396371.f_80130373 = this.cameraYaw;
         mc.f_28396371.f_03549461 = this.cameraPitch;
      }
   }

   @Override
   public void onPreMoveInput(EventMoveInput event) {
      if (this.pendingDisable) {
         this.pendingDisable = false;
         this.toggle();
      } else {
         double[] doubles = MoveUtil.calculateMotion(0.5, event.getMoveStrafe(), event.getMoveForward(), this.cameraYaw);
         C_94584382 vec = new C_94584382(doubles[0], event.isOriginalJump() ? 0.4 : (event.isOriginalSneak() ? -0.4 : 0.0), doubles[1]);
         vec = vec.scale(this.speed.getValue());
         event.setJump(false);
         event.setSneak(false);
         event.setMoveForward(0.0F);
         event.setMoveStrafe(0.0F);
         this.prevCameraPos = Ctors.new_Vec3d(this.cameraPos);
         this.cameraPos = this.cameraPos.m_88217972(vec);
      }
   }

   @Override
   public void onClick(EventClick event) {
      if (!this.updateRaytrace.getValue()) {
         event.cancel();
         event.setBlockAllClicks(true);
      }
   }

   @Override
   public void onRender3D(float partialTicks) {
      this.cameraYaw = mc.f_28396371.f_80130373;
      this.cameraPitch = mc.f_28396371.f_03549461;
      if (this.displayCoordinates.getValue()) {
         C_94584382 vec = RotationUtil.getLookVector(mc.f_28396371.f_03549461, mc.f_28396371.f_80130373).scale(200.0);
         C_94584382 vec2 = this.prevCameraPos.lerp(this.cameraPos, partialTicks);
         C_24654288 hit = mc.f_26407825
            .rayTraceBlocksFast(
               vec2.f_96140729,
               vec2.f_95060918 + mc.f_28396371.m_75246573(),
               vec2.f_88390642,
               vec.f_96140729 + vec2.f_96140729,
               vec.f_95060918 + vec2.f_95060918 + mc.f_28396371.m_75246573(),
               vec.f_88390642 + vec2.f_88390642
            );
         if (hit != null && hit.f_94083482 != null) {
            RenderUtil.begin3DRender();
            GL11.glPushMatrix();
            GL11.glLineWidth(3.0F);
            GL11.glTranslated(-mc.m_64046137().getRenderPosX(), -mc.m_64046137().getRenderPosY(), -mc.m_64046137().getRenderPosZ());
            C_37925375.m_34926523();
            RenderUtil.setGlColor(this.highlightColor.getColorInt(0));
            C_32594356 blockPos = hit.m_76126067();
            RenderUtil.drawFilledBox(
               (float)blockPos.m_32364273(),
               (float)blockPos.m_62825721(),
               (float)blockPos.m_23514936(),
               (float)(blockPos.m_32364273() + 1),
               (float)(blockPos.m_62825721() + 1),
               (float)(blockPos.m_23514936() + 1)
            );
            GL11.glPopMatrix();
            RenderUtil.end3DRender();
            C_37925375.m_65692258();
            C_37925375.m_64365553(1.0F, 1.0F, 1.0F, 1.0F);
         }
      }
   }

   @Override
   public void onRender2DPost(float partialTicks, C_43718703 sr) {
      if (this.displayCoordinates.getValue()) {
         C_94584382 vec = RotationUtil.getLookVector(mc.f_28396371.f_03549461, mc.f_28396371.f_80130373).scale(200.0);
         C_94584382 vec2 = this.prevCameraPos.lerp(this.cameraPos, partialTicks);
         C_24654288 hit = mc.f_26407825
            .rayTraceBlocksFast(
               vec2.f_96140729,
               vec2.f_95060918 + mc.f_28396371.m_75246573(),
               vec2.f_88390642,
               vec.f_96140729 + vec2.f_96140729,
               vec.f_95060918 + vec2.f_95060918 + mc.f_28396371.m_75246573(),
               vec.f_88390642 + vec2.f_88390642
            );
         if (hit != null && hit.f_94083482 != null) {
            C_32594356 blockPos = hit.m_76126067();
            String str = "x=" + blockPos.m_32364273() + " y=" + blockPos.m_62825721() + " z=" + blockPos.m_23514936();
            mc.f_21497584
               .m_72964882(
                  str, (sr.m_39119333() - mc.f_21497584.m_09235706(str)) / 2, sr.m_16103615() / 2 + mc.f_21497584.f_30706543 * 3, this.textColor.getColorInt(0)
               );
         }

         RenderUtil.resetGlColorState();
      }
   }

   @Override
   public void onRenderEntities(EventRenderEntities event) {
      if (this.showRealPlayerModel.getValue()
         && (
            this.cameraPos == null
               || !(this.cameraPos.distanceTo(this.realPosX, this.realPosY, this.realPosZ) < this.minimumDistanceToShowPlayerModel.getValue())
         )) {
         C_57778754 thePlayer = mc.f_28396371;
         double posX = thePlayer.f_78826675;
         double posY = thePlayer.f_31030949;
         double posZ = thePlayer.f_97691941;
         double lastTickPosX = thePlayer.f_09368719;
         double lastTickPosY = thePlayer.f_93723721;
         double lastTickPosZ = thePlayer.f_84066837;
         thePlayer.f_78826675 = this.realPosX;
         thePlayer.f_31030949 = this.realPosY;
         thePlayer.f_97691941 = this.realPosZ;
         thePlayer.f_09368719 = this.realLastTickPosX;
         thePlayer.f_93723721 = this.realLastTickPosY;
         thePlayer.f_84066837 = this.realLastTickPosZ;
         mc.f_48619021.f_61217664++;
         if (event.isShadersEnabled()) {
            Shaders.nextEntity(thePlayer);
         }

         mc.f_48619021.f_55826321.m_04725208(thePlayer, event.getPartialTicks());
         thePlayer.f_78826675 = posX;
         thePlayer.f_31030949 = posY;
         thePlayer.f_97691941 = posZ;
         thePlayer.f_09368719 = lastTickPosX;
         thePlayer.f_93723721 = lastTickPosY;
         thePlayer.f_84066837 = lastTickPosZ;
      }
   }

   @Override
   public void onShouldRenderEntity(EventShouldRenderEntity event) {
      if (event.getEntity() == mc.f_28396371) {
         event.setShouldRender(true);
      }
   }
}
