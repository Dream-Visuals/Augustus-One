package net.augustus.modules.render;

import java.awt.Color;
import net.augustus.events.listeners.TickListener;
import net.augustus.modules.Categorys;
import net.augustus.modules.Module;
import net.augustus.render.ObjModelLoader;
import net.augustus.settings.BooleanValue;
import net.augustus.settings.MultiOptionSetting;
import net.augustus.settings.options.ModelRendererTargetOption;
import net.minecraft.client.entity.living.player.LocalClientPlayerEntity;
import net.minecraft.client.render.platform.GlStateManager;
import net.minecraft.entity.Entity;
import net.minecraft.entity.living.player.PlayerEntity;
import org.lwjgl.opengl.GL11;

public class ModelRenderer extends Module implements TickListener {
   public final BooleanValue renderArmor = new BooleanValue(this, "RenderArmor", false);
   private final MultiOptionSetting targets = new MultiOptionSetting(this, "Targets", ModelRendererTargetOption.values());
   private boolean modelLoadPending = false;

   public ModelRenderer() {
      super("ModelRenderer", "ModellZeichner", new Color(255, 234, 140), Categorys.RENDER);
   }

   @Override
   public void onEnable() {
      GlStateManager.bindTexture(GL11.glGenTextures());
      String str = "amongus.mtl";
      ObjModelLoader.loadObjModel("amongus.obj", str);
      this.modelLoadPending = true;
   }

   @Override
   public void onDisable() {
      this.modelLoadPending = false;
   }

   @Override
   public void updateEventSubscriptions() {
      this.toggleEventSubscription(40);
   }

   @Override
   public void onTick() {
      if (this.modelLoadPending) {
         this.modelLoadPending = false;
         ObjModelLoader.compileDisplayLists();
      }
   }

   public boolean shouldRenderCustomModel(Entity entity) {
      if (!this.isToggled()) {
         return false;
      } else if (!(entity instanceof PlayerEntity)) {
         return false;
      } else {
         return entity instanceof LocalClientPlayerEntity && ModelRendererTargetOption.ME.isSelected() ? true : ModelRendererTargetOption.PLAYERS.isSelected();
      }
   }
}
