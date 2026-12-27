package net.augustus.modules.render;

import java.awt.Color;
import net.augustus.ClientManagers;
import net.augustus.events.EventRenderEntity;
import net.augustus.events.listeners.RenderEntityListener;
import net.augustus.modules.Categorys;
import net.augustus.modules.Module;
import net.augustus.settings.BooleanValue;
import net.augustus.settings.DoubleValue;
import net.augustus.settings.MultiOptionSetting;
import net.augustus.settings.StringValue;
import net.augustus.settings.TargetSelectionSettings;
import net.augustus.settings.options.BlurItemOption;
import net.augustus.settings.options.EspRenderModeOption;
import net.augustus.utils.combat.TargetFilterPresets;
import net.augustus.utils.render.BlurShadowManager;
import net.augustus.utils.render.ShaderRenderPass;
import net.minecraft.unmapped.C_42232651;
import net.minecraft.unmapped.C_71252617;
import net.minecraft.unmapped.C_74425583;

public class Blur extends Module implements RenderEntityListener {
   public final StringValue modesNew = (StringValue)new StringValue(this, "ModesNew", "Kawase", new String[]{"Kawase", "Gaussian", "Box"})
      .withDisplayName("Modes");
   public final DoubleValue sigma = new DoubleValue(this, "Sigma", 7.0, 4.0, 30.0, 1);
   public final BooleanValue inScreens = new BooleanValue(this, "InScreens", true);
   public final BooleanValue blurEntities = new BooleanValue(this, "BlurEntities", false);
   private final TargetSelectionSettings entities;
   private final MultiOptionSetting itemsToBlur;

   public Blur() {
      super("Blur", "Unschärfe", new Color(170, 181, 182, 255), Categorys.RENDER);
      TargetSelectionSettings targetSelectionSettings2 = new TargetSelectionSettings(this, TargetFilterPresets.createRenderFilterWithSelf())
         .withTargetsDisplayName("Entities");
      BooleanValue blurEntities2 = this.blurEntities;
      this.entities = targetSelectionSettings2.withVisibility(() -> blurEntities2.getValue());
      this.itemsToBlur = new MultiOptionSetting(this, "ItemsToBlur", BlurItemOption.values());
   }

   @Override
   public void onEnable() {
      BlurShadowManager.shouldWarnIncompatibleSettings = true;
   }

   @Override
   public void onDisable() {
   }

   @Override
   public void updateEventSubscriptions() {
      this.toggleEventSubscription(31);
   }

   @Override
   public void onRenderEntity(EventRenderEntity event) {
      if (this.blurEntities.getValue() && (!ClientManagers.moduleManager.esp.isToggled() || !EspRenderModeOption.VANILLA.isSelected())) {
         C_74425583 entity = event.getEntity();
         if (this.entities.getTargetFilter().matches(entity)) {
            BlurShadowManager.enableBlurOnce();
            BlurShadowManager.disableNormalPass();
            C_71252617 renderer = event.getRenderer();
            C_74425583 entity2 = event.getEntity();
            BlurShadowManager.submitRenderTask(
               !entity.isRenderNameTag(), shaderRenderPass -> renderEntityBlurPass(event, entity2, renderer, entity, shaderRenderPass)
            );
         }
      }
   }

   private static void renderEntityBlurPass(
      EventRenderEntity event, C_74425583 entity, C_71252617 rendererLivingEntity, C_42232651 entity2, ShaderRenderPass shaderRenderPass
   ) {
      event.renderEntityModel(
         entity,
         rendererLivingEntity,
         entity2.f_09368719 + (entity2.f_78826675 - entity2.f_09368719) * mc.getTimer().f_09102819,
         entity2.f_93723721 + (entity2.f_31030949 - entity2.f_93723721) * mc.getTimer().f_09102819,
         entity2.f_84066837 + (entity2.f_97691941 - entity2.f_84066837) * mc.getTimer().f_09102819,
         true
      );
   }
}
