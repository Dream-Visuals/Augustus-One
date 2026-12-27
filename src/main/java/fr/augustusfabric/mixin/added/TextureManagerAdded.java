package fr.augustusfabric.mixin.added;

import fr.augustusfabric.compat.Ctors;
import fr.augustusfabric.compat.optifine.Config;
import fr.augustusfabric.compat.optifine.CustomGuis;
import fr.augustusfabric.compat.optifine.EmissiveTextures;
import fr.augustusfabric.compat.optifine.RandomEntities;
import fr.augustusfabric.compat.optifine.ShadersTex;
import net.augustus.cosmetics.MoreCosmeticsBootstrap;
import net.minecraft.unmapped.C_22168528;
import net.minecraft.unmapped.C_33316712;
import net.minecraft.unmapped.C_65241354;
import net.minecraft.unmapped.C_82920792;
import net.minecraft.unmapped.C_88095733;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(C_82920792.class)
public abstract class TextureManagerAdded extends C_82920792 {
   protected TextureManagerAdded() {
      super((net.minecraft.unmapped.C_52500310)null);
   }

   @Shadow @Final private java.util.List f_40504943;
   @Shadow @Final private java.util.Map f_50449118;

   public C_65241354 boundTexture;
   public C_22168528 boundTextureLocation;

   public void bindTexture(C_22168528 location, boolean flag) {
      if (Config.isRandomEntities()) {
         location = RandomEntities.getTextureLocation(location);
      }

      if (Config.isCustomGuis()) {
         location = CustomGuis.getTextureLocation(location);
      }

      Object obj = (C_65241354)this.f_50449118.get(location);
      if (EmissiveTextures.isActive()) {
         obj = EmissiveTextures.getEmissiveTexture((C_65241354)obj, this.f_50449118);
      }

      if (obj == null) {
         obj = Ctors.new_SimpleTexture(location, flag);
         this.m_33729172(location, (C_65241354)obj);
      }

      if (Config.isShaderPackLoaded()) {
         ShadersTex.bindTexture((C_65241354)obj);
      } else {
         C_88095733.m_95833410(((C_65241354)obj).m_94041999());
      }

      this.boundTexture = (C_65241354)obj;
      this.boundTextureLocation = location;
   }

   public void augustus$patch$TextureManager$tick() {
      MoreCosmeticsBootstrap.tick();

      for (Object obj : this.f_40504943) {
         ((C_33316712)obj).m_45373406();
      }
   }

   @Inject(method = "m_45373406()V", at = @At("HEAD"), cancellable = true, require = 1)
   private void augustus$replace$tick$0(CallbackInfo ci) {
      this.augustus$patch$TextureManager$tick();
      ci.cancel();
   }
}
