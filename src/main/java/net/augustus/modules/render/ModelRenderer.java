package net.augustus.modules.render;

import java.awt.Color;
import net.augustus.events.listeners.TickListener;
import net.augustus.modules.Categorys;
import net.augustus.modules.Module;
import net.augustus.render.ObjModelLoader;
import net.augustus.settings.BooleanValue;
import net.augustus.settings.MultiOptionSetting;
import net.augustus.settings.options.ModelRendererTargetOption;
import net.minecraft.unmapped.C_37925375;
import net.minecraft.unmapped.C_40996800;
import net.minecraft.unmapped.C_42232651;
import net.minecraft.unmapped.C_57778754;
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
      C_37925375.m_20466433(GL11.glGenTextures());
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

   public boolean shouldRenderCustomModel(C_42232651 entity) {
      if (!this.isToggled()) {
         return false;
      } else if (!(entity instanceof C_40996800)) {
         return false;
      } else {
         return entity instanceof C_57778754 && ModelRendererTargetOption.ME.isSelected() ? true : ModelRendererTargetOption.PLAYERS.isSelected();
      }
   }
}
