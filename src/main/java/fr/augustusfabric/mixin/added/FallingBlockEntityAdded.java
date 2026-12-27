package fr.augustusfabric.mixin.added;

import net.augustus.Augustus;
import net.augustus.modules.misc.ExploitFixer;
import net.minecraft.unmapped.C_53524147;
import net.minecraft.unmapped.C_71700262;
import net.minecraft.unmapped.C_74087615;
import net.minecraft.unmapped.C_81592558;
import net.minecraft.unmapped.C_89604096;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(C_71700262.class)
public abstract class FallingBlockEntityAdded extends C_71700262 {
   protected FallingBlockEntityAdded() {
      super((net.minecraft.unmapped.C_64041439)null);
   }

   @Shadow private float f_14861910;
   @Shadow private int f_38211413;
   @Shadow private net.minecraft.unmapped.C_15815210 f_55141416;
   @Shadow private boolean f_69827231;

   public void augustus$patch$FallingBlockEntity$readCustomNbt(C_74087615 tag) {
      int n = tag.m_84056038("Data") & 255;
      if (tag.m_14958915("Block", 8)) {
         ExploitFixer exploitFixer = Augustus.getInstance().getModuleManager().exploitFixer;
         String string = tag.m_47517355("Block");
         if (!exploitFixer.isToggled() || !exploitFixer.fallingBlockFix.getValue() || !string.isEmpty()) {
            this.f_55141416 = C_81592558.m_58693857(string).m_28027445(n);
         }
      } else if (tag.m_14958915("TileID", 99)) {
         this.f_55141416 = C_81592558.m_64320102(tag.m_35587574("TileID")).m_28027445(n);
      } else {
         this.f_55141416 = C_81592558.m_64320102(tag.m_84056038("Tile") & 255).m_28027445(n);
      }

      this.f_57391945 = tag.m_84056038("Time") & 255;
      C_81592558 block = this.f_55141416.m_41958956();
      if (tag.m_14958915("HurtEntities", 99)) {
         this.f_69827231 = tag.m_25255788("HurtEntities");
         this.f_14861910 = tag.m_93225250("FallHurtAmount");
         this.f_38211413 = tag.m_35587574("FallHurtMax");
      } else if (block == C_53524147.f_05879042) {
         this.f_69827231 = true;
      }

      if (tag.m_14958915("DropItem", 99)) {
         this.f_94173969 = tag.m_25255788("DropItem");
      }

      if (tag.m_14958915("TileEntityData", 10)) {
         this.f_95752958 = tag.m_81819352("TileEntityData");
      }

      if (block == null || block.m_80029306() == C_89604096.f_74758574) {
         this.f_55141416 = C_53524147.f_88657968.m_52891069();
      }
   }

   @Inject(method = "m_30953923(Lnet/minecraft/unmapped/C_74087615;)V", at = @At("HEAD"), cancellable = true, require = 1)
   private void augustus$replace$readCustomNbt$0(C_74087615 value, CallbackInfo ci) {
      this.augustus$patch$FallingBlockEntity$readCustomNbt(value);
      ci.cancel();
   }
}
