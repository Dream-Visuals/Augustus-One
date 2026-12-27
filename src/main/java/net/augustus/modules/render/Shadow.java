package net.augustus.modules.render;

import com.google.gson.JsonObject;
import fr.augustusfabric.compat.optifine.Config;
import java.awt.Color;
import net.augustus.ClientManagers;
import net.augustus.events.EventRenderEntity;
import net.augustus.events.listeners.RenderEntityListener;
import net.augustus.events.listeners.TickListener;
import net.augustus.modules.Categorys;
import net.augustus.modules.Module;
import net.augustus.render.FramebufferStack;
import net.augustus.render.RenderPassTask;
import net.augustus.render.StencilUtil;
import net.augustus.settings.BooleanValue;
import net.augustus.settings.ColorSetting;
import net.augustus.settings.DoubleValue;
import net.augustus.settings.MultiOptionSetting;
import net.augustus.settings.StringValue;
import net.augustus.settings.TargetSelectionSettings;
import net.augustus.settings.options.EspRenderModeOption;
import net.augustus.settings.options.ShadowItemOption;
import net.augustus.settings.property.ConfigSerializerProvider;
import net.augustus.utils.UnaryFunction;
import net.augustus.utils.combat.TargetFilterPresets;
import net.augustus.utils.render.BlurShadowManager;
import net.augustus.utils.render.ResizableFramebuffer;
import net.augustus.utils.shader.ResourceShaderProgram;
import net.minecraft.unmapped.C_06196994;
import net.minecraft.unmapped.C_29058632;
import net.minecraft.unmapped.C_37925375;
import net.minecraft.unmapped.C_43718703;
import net.minecraft.unmapped.C_71252617;
import net.minecraft.unmapped.C_74425583;
import org.lwjgl.opengl.Display;
import org.lwjgl.opengl.GL11;
import org.lwjgl.opengl.GL20;

public class Shadow extends Module implements TickListener, RenderEntityListener {
   public final StringValue shadowMode = new StringValue(this, "ShadowMode", "Gaussian", new String[]{"Gaussian", "Box"});
   public final BooleanValue customColor = new BooleanValue(this, "CustomColor", true);
   public final ColorSetting shadowColor;
   public final DoubleValue sigma;
   public final BooleanValue shadowEntities;
   private final TargetSelectionSettings entities;
   private final MultiOptionSetting itemsToShadow;
   private final C_06196994 horizontalPassFramebuffer;
   private final C_06196994 verticalPassFramebuffer;
   public final C_06196994 shadowMaskFramebuffer;
   private ResourceShaderProgram shadowShader;
   private boolean lastCustomColorEnabled;
   private String lastShadowMode;

   public Shadow() {
      super("Shadow", "Schatten", new Color(170, 181, 182, 255), Categorys.RENDER);
      ColorSetting colorSetting = new ColorSetting(this, "Color", new Color(0, 0, 0, 1));
      final BooleanValue customColor2 = this.customColor;
      this.shadowColor = (ColorSetting)colorSetting.withVisibility(() -> customColor2.getValue());
      this.sigma = new DoubleValue(this, "Sigma", 5.0, 0.0, 30.0, 1);
      this.shadowEntities = new BooleanValue(this, "ShadowEntities", false);
      TargetSelectionSettings targetSelectionSettings2 = new TargetSelectionSettings(this, TargetFilterPresets.createRenderFilterWithSelf())
         .withTargetsDisplayName("Entities");
      final BooleanValue shadowEntities2 = this.shadowEntities;
      this.entities = targetSelectionSettings2.withVisibility(() -> shadowEntities2.getValue());
      this.itemsToShadow = new MultiOptionSetting(this, "ItemsToShadow", ShadowItemOption.values());
      this.horizontalPassFramebuffer = new ResizableFramebuffer(mc.f_31800787, mc.f_74192110, false);
      this.verticalPassFramebuffer = new ResizableFramebuffer(mc.f_31800787, mc.f_74192110, false);
      this.shadowMaskFramebuffer = new ResizableFramebuffer(mc.f_31800787, mc.f_74192110, true);
      this.lastShadowMode = "";
      this.shadowShader = new ResourceShaderProgram("vertex.vert", this.getFragmentShaderPath());
   }

   private String getFragmentShaderPath() {
      if (this.shadowMode.getSelectedValue().equals("Box")) {
         String str;
         if (this.customColor.getValue()) {
            str = "boxShadow2.glsl";
         } else {
            short s = 15295;
            str = "boxShadow.glsl";
         }

         return str;
      } else {
         return this.customColor.getValue() ? "alphaBlur2.glsl" : "alphaBlur.glsl";
      }
   }

   private String getShadowMode() {
      return this.shadowMode.getSelectedValue();
   }

   @Override
   public void onEnable() {
      this.shadowShader = new ResourceShaderProgram("vertex.vert", this.getFragmentShaderPath());
      BlurShadowManager.shouldWarnIncompatibleSettings = true;
   }

   @Override
   public void onDisable() {
   }

   @Override
   public void updateEventSubscriptions() {
      this.toggleEventSubscription(40);
      this.toggleEventSubscription(31);
   }

   @Override
   public JsonObject serialize(ConfigSerializerProvider configSerializerProvider, JsonObject json, UnaryFunction unaryFunction) {
      JsonObject json2 = super.serialize(configSerializerProvider, json, unaryFunction);
      if (!mc.m_33616981()) {
         return json2;
      } else {
         this.shadowShader = new ResourceShaderProgram("vertex.vert", this.getFragmentShaderPath());
         return json2;
      }
   }

   @Override
   public void deserialize(ConfigSerializerProvider configSerializerProvider, JsonObject json, boolean flag, UnaryFunction unaryFunction) {
      super.deserialize(configSerializerProvider, json, flag, unaryFunction);
      if (mc.m_33616981()) {
         this.shadowShader = new ResourceShaderProgram("vertex.vert", this.getFragmentShaderPath());
      }
   }

   @Override
   public void onTick() {
      String shadowMode2 = this.getShadowMode();
      if (this.lastCustomColorEnabled != this.customColor.getValue() || !this.lastShadowMode.equals(shadowMode2)) {
         this.shadowShader = new ResourceShaderProgram("vertex.vert", this.getFragmentShaderPath());
         this.lastShadowMode = shadowMode2;
      }

      this.lastCustomColorEnabled = this.customColor.getValue();
   }

   @Override
   public void onRenderEntity(EventRenderEntity event) {
      if (this.shadowEntities.getValue() && (!ClientManagers.moduleManager.esp.isToggled() || !EspRenderModeOption.VANILLA.isSelected())) {
         C_74425583 entity = event.getEntity();
         if (this.entities.getTargetFilter().matches(entity)) {
            BlurShadowManager.enableShadowOnce();
            BlurShadowManager.disableNormalPass();
            C_74425583 entity2 = event.getEntity();
            C_71252617 renderer = event.getRenderer();
            boolean flag = !entity.isRenderNameTag();
            RenderPassTask renderPassTask = shaderRenderPass -> {
               event.renderEntityModel(
                  entity2,
                  renderer,
                  entity.f_09368719 + (entity.f_78826675 - entity.f_09368719) * mc.getTimer().f_09102819,
                  entity.f_93723721 + (entity.f_31030949 - entity.f_93723721) * mc.getTimer().f_09102819,
                  entity.f_84066837 + (entity.f_97691941 - entity.f_84066837) * mc.getTimer().f_09102819,
                  true
               );
               BlurShadowManager.disableNormalPass();
            };
            BlurShadowManager.submitRenderTask(flag, renderPassTask);
         }
      }
   }

   private void renderToShadowMask(Runnable runnable, boolean flag) {
      if (Display.isActive()) {
         this.bindShadowMaskFramebuffer();
         runnable.run();
         this.unbindShadowMaskFramebuffer();
         if (flag) {
            runnable.run();
         }
      }
   }

   public void bindShadowMaskFramebuffer() {
      if (Config.isShaderPackLoaded()) {
         FramebufferStack.pushFramebuffer();
      }

      this.shadowMaskFramebuffer.m_33031986(false);
   }

   public void unbindShadowMaskFramebuffer() {
      if (Config.isShaderPackLoaded()) {
         FramebufferStack.popFramebuffer();
      } else {
         mc.m_17688331().m_33031986(true);
      }
   }

   public void renderShadowOverlay(C_43718703 sr) {
      if (Display.isActive()) {
         this.renderToShadowMask(() -> C_29058632.m_57734177(-2001, -2001, -2000, -2000, Color.red.getRGB()), false);
         C_37925375.m_64365553(1.0F, 1.0F, 1.0F, 1.0F);
         C_37925375.m_55305366();
         C_37925375.m_65692258();
         C_37925375.m_65380947(516, 0.0F);
         C_37925375.m_12614319(770, 771);
         C_37925375.m_62426402();
         C_37925375.m_33736929();
         C_37925375.m_04437956();
         double scaledWidthDouble = sr.m_31221441();
         double scaledHeightDouble = sr.m_98453558();
         C_37925375.m_64365553(1.0F, 1.0F, 1.0F, 1.0F);
         this.shadowShader.bind();
         this.uploadShaderUniforms();
         int n = (int)scaledWidthDouble;
         int n2 = (int)scaledHeightDouble;
         C_06196994 framebuffer = this.horizontalPassFramebuffer;
         this.renderBlurPass(0, this.shadowMaskFramebuffer.f_20238287, framebuffer, n, n2);
         n = (int)scaledWidthDouble;
         int n4 = (int)scaledHeightDouble;
         C_06196994 framebuffer2 = this.verticalPassFramebuffer;
         this.renderBlurPass(1, this.horizontalPassFramebuffer.f_20238287, framebuffer2, n, n4);
         this.shadowShader.unbind();
         StencilUtil.initStencilToWrite();
         StencilUtil.beginStencilWrite();
         this.drawFullscreenTexture(this.shadowMaskFramebuffer.f_20238287, scaledWidthDouble, scaledHeightDouble);
         StencilUtil.readStencilBuffer(0);
         this.drawFullscreenTexture(this.verticalPassFramebuffer.f_20238287, scaledWidthDouble, scaledHeightDouble);
         StencilUtil.uninitStencilBuffer();
         C_37925375.m_20466433(0);
         C_37925375.m_65380947(516, 0.2F);
         C_37925375.m_34926523();
         C_37925375.m_23590488();
         C_37925375.m_72824863();
         this.shadowMaskFramebuffer.m_28431709();
         mc.m_17688331().m_33031986(false);
         C_37925375.m_46595713();
      }
   }

   public void renderBlurPass(int n, int n2, C_06196994 framebuffer, int n3, int n4) {
      framebuffer.m_28431709();
      framebuffer.m_33031986(false);
      String str = "direction";
      GL20.glUniform2f(this.shadowShader.getUniformLocation(str), 1 - n, n);
      GL11.glBindTexture(3553, n2);
      float f = n3;
      float f3 = n4;
      this.shadowShader.drawFullscreenQuad(f, f3);
   }

   public void uploadShaderUniforms() {
      String str = "texelSize";
      GL20.glUniform2f(this.shadowShader.getUniformLocation(str), 1.0F / mc.f_31800787, 1.0F / mc.f_74192110);
      String str2 = "texture";
      GL20.glUniform1i(this.shadowShader.getUniformLocation(str2), 0);
      float value = (float)this.sigma.getValue();
      String shadowMode2 = this.getShadowMode();
      if (shadowMode2.equals("Box")) {
         String str3 = "radius";
         GL20.glUniform1f(this.shadowShader.getUniformLocation(str3), value);
         if (this.customColor.getValue()) {
            this.shadowColor.getColorInt(0);
            String str4 = "startColor";
            GL20.glUniform3f(
               this.shadowShader.getUniformLocation(str4), this.shadowColor.getRedFloat(), this.shadowColor.getGreenFloat(), this.shadowColor.getBlueFloat()
            );
         }
      } else if (shadowMode2.equals("Gaussian")) {
         String str5 = "sigma";
         GL20.glUniform1f(this.shadowShader.getUniformLocation(str5), value);
         if (this.customColor.getValue()) {
            this.shadowColor.getColorInt(0);
            String str6 = "startColor";
            GL20.glUniform3f(
               this.shadowShader.getUniformLocation(str6), this.shadowColor.getRedFloat(), this.shadowColor.getGreenFloat(), this.shadowColor.getBlueFloat()
            );
         }
      }
   }

   private void drawFullscreenTexture(int n, double d, double d2) {
      C_37925375.m_94088189();
      GL11.glBindTexture(3553, n);
      GL11.glBegin(7);
      GL11.glTexCoord2d(0.0, 1.0);
      GL11.glVertex2d(0.0, 0.0);
      GL11.glTexCoord2d(0.0, 0.0);
      GL11.glVertex2d(0.0, d2);
      GL11.glTexCoord2d(1.0, 0.0);
      GL11.glVertex2d(d, d2);
      GL11.glTexCoord2d(1.0, 1.0);
      GL11.glVertex2d(d, 0.0);
      GL11.glEnd();
   }
}
