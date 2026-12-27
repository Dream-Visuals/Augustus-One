package net.augustus.modules.render;

import java.awt.Color;
import java.util.concurrent.CopyOnWriteArrayList;
import net.augustus.events.listeners.RenderListener;
import net.augustus.events.listeners.UpdateListener;
import net.augustus.modules.Categorys;
import net.augustus.modules.Module;
import net.augustus.render.RenderUtil;
import net.augustus.settings.BooleanValue;
import net.augustus.settings.ColorSetting;
import net.augustus.settings.DoubleValue;
import net.augustus.settings.StringValue;
import net.augustus.utils.MoveUtil;
import net.augustus.utils.animation.AnimationUtil;
import net.minecraft.unmapped.C_37925375;
import net.minecraft.unmapped.C_45510667;
import org.lwjgl.opengl.GL11;

public class MoveCircles extends Module implements RenderListener, UpdateListener {
   private final DoubleValue circleRadius = new DoubleValue(this, "CircleRadius", 1.5, 0.1, 3.0, 2);
   private final DoubleValue circleWidth = new DoubleValue(this, "CircleWidth", 1.0, 0.1, 7.0, 2);
   private final ColorSetting circleColor = new ColorSetting(this, "CircleColor", new Color(75, 209, 242));
   private final StringValue circleAnimation = new StringValue(this, "CircleAnimation", "easeInSine", AnimationUtil.getEasingNames(false));
   private final DoubleValue animationTime = new DoubleValue(this, "AnimationTime", 500.0, 50.0, 1500.0, 0);
   private final BooleanValue fadeOut = new BooleanValue(this, "FadeOut", true);
   private final StringValue fadeOutAnimation;
   private final DoubleValue fadeOutTime;
   private final DoubleValue ticksBetweenCircles;
   private final BooleanValue onlyAfterJump;
   private final CopyOnWriteArrayList<MoveCircleEffect> activeCircles;
   private boolean wasOnGround;
   private int circleCounter;
   private int ticksSinceLastCircle;

   public MoveCircles() {
      super("MoveCircles", "BewegungsKreise", new Color(245, 152, 217), Categorys.RENDER);
      StringValue setting = new StringValue(this, "FadeOutAnimation", "easeInSine", AnimationUtil.getEasingNames(false));
      final BooleanValue fadeOut2 = this.fadeOut;
      this.fadeOutAnimation = (StringValue)setting.withVisibility(() -> fadeOut2.getValue());
      DoubleValue fadeOutTimeSetting = new DoubleValue(this, "FadeOutTime", 500.0, 50.0, 1500.0, 0);
      final BooleanValue fadeOut3 = this.fadeOut;
      this.fadeOutTime = fadeOutTimeSetting.visibleWhen(() -> fadeOut3.getValue());
      this.ticksBetweenCircles = new DoubleValue(this, "TicksBetweenCircles", 5.0, 0.0, 10.0, 0);
      this.onlyAfterJump = new BooleanValue(this, "OnlyAfterJump", false);
      this.activeCircles = new CopyOnWriteArrayList();
      this.circleCounter = 0;
      this.ticksSinceLastCircle = 0;
   }

   @Override
   public void onEnable() {
      this.circleCounter = 0;
      this.ticksSinceLastCircle = 0;
   }

   @Override
   public void onDisable() {
   }

   @Override
   public void updateEventSubscriptions() {
      this.toggleEventSubscription(32);
      this.toggleEventSubscription(43);
   }

   @Override
   public void onPostUpdate() {
      if (mc.f_28396371.f_47825615
         && this.ticksSinceLastCircle >= this.ticksBetweenCircles.getValue()
         && (!this.onlyAfterJump.getValue() || this.wasOnGround != mc.f_28396371.f_47825615)) {
         this.ticksSinceLastCircle = 0;
         CopyOnWriteArrayList activeCircles2 = this.activeCircles;
         double posX = mc.f_28396371.f_78826675;
         double posY = mc.f_28396371.f_31030949;
         double posZ = mc.f_28396371.f_97691941;
         float value = (float)this.circleWidth.getValue();
         float value2 = (float)this.circleRadius.getValue();
         int circleCounter2 = this.circleCounter;
         activeCircles2.add(new MoveCircleEffect(this, posX, posY, posZ, value, value2, this.circleColor.getColorInt(circleCounter2)));
         this.circleCounter++;
      }

      this.wasOnGround = mc.f_28396371.f_47825615;
      if (MoveUtil.hasHorizontalMotion()) {
         this.ticksSinceLastCircle++;
      }
   }

   @Override
   public void onRender3D(float partialTicks) {
      if (!this.activeCircles.isEmpty()) {
         RenderUtil.begin3DRender();

         for (MoveCircleEffect moveCircleEffect : this.activeCircles) {
            if (moveCircleEffect.expandAnimation.getLinearProgress() >= 1.0) {
               if (this.fadeOut.getValue()) {
                  if (moveCircleEffect.lastExpandProgress < 1.0) {
                     moveCircleEffect.fadeOutAnimation
                        .start((int)this.fadeOutTime.getValue(), AnimationUtil.parseEasingType(this.fadeOutAnimation.getSelectedValue()), 0, false);
                  }

                  moveCircleEffect.alpha = C_45510667.m_07556073(moveCircleEffect.alpha * moveCircleEffect.fadeOutAnimation.getEasedProgress(), 0.0, 255.0);
               }

               if (!this.fadeOut.getValue() || moveCircleEffect.fadeOutAnimation.getLinearProgress() >= 1.0) {
                  this.activeCircles.remove(moveCircleEffect);
                  continue;
               }
            }

            moveCircleEffect.lastExpandProgress = moveCircleEffect.expandAnimation.getLinearProgress();
            C_37925375.m_55305366();
            C_37925375.m_89474766(
               moveCircleEffect.posX - mc.m_64046137().getRenderPosX(),
               moveCircleEffect.posY - mc.m_64046137().getRenderPosY(),
               moveCircleEffect.posZ - mc.m_64046137().getRenderPosZ()
            );
            C_37925375.m_51248307(90.0F, 1.0F, 0.0F, 0.0F);
            GL11.glLineWidth(moveCircleEffect.lineWidth);
            RenderUtil.setGlColor(moveCircleEffect.color);
            GL11.glBegin(3);
            float f2 = (float)(moveCircleEffect.maxRadius * moveCircleEffect.expandAnimation.getEasedProgress());

            for (int i = 0; i <= 360; i++) {
               GL11.glVertex2f((float)(f2 * Math.cos(i * Math.PI / 180.0)), (float)(f2 * Math.sin(i * Math.PI / 180.0)));
            }

            GL11.glEnd();
            C_37925375.m_23590488();
         }

         RenderUtil.end3DRender();
      }
   }

   public static DoubleValue getAnimationTimeSetting(MoveCircles moveCircles) {
      return moveCircles.animationTime;
   }

   public static StringValue getCircleAnimationSetting(MoveCircles moveCircles) {
      return moveCircles.circleAnimation;
   }
}
