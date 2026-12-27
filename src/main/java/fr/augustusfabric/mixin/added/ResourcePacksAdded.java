package fr.augustusfabric.mixin.added;

import java.io.File;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Objects;
import net.augustus.Augustus;
import net.augustus.utils.file.ClientFileUtil;
import net.minecraft.unmapped.C_02398648;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(C_02398648.class)
public abstract class ResourcePacksAdded extends C_02398648 {
   @Shadow @Final private static java.io.FileFilter f_60111273;
   protected ResourcePacksAdded() {
      super((java.io.File)null, (java.io.File)null, (net.minecraft.unmapped.C_81137139)null, (net.minecraft.unmapped.C_97766904)null, (net.minecraft.unmapped.C_76792751)null);
   }

   @Shadow @Final private java.io.File f_30799771;

   public List augustus$patch$ResourcePacks$discoverAvailablePacks() {
      File file = null;

      try {
         file = new File(System.getProperty("user.dir") + Augustus.getInstance().getName().toLowerCase() + "/packs");
         if (file.exists()) {
            for (File file2 : Objects.requireNonNull(file.listFiles())) {
               file2.delete();
            }
         }
      } catch (Exception e) {
      }

      String str = Augustus.getInstance().getName().toLowerCase() + "/packs";
      ClientFileUtil.extractResource("assets/augustus/packs/AugustusSmoothFont.zip", str, true);
      str = Augustus.getInstance().getName().toLowerCase() + "/packs";
      ClientFileUtil.extractResource("assets/augustus/packs/AugustusAmiFont.zip", str, true);
      str = Augustus.getInstance().getName().toLowerCase() + "/packs";
      ClientFileUtil.extractResource("assets/augustus/packs/AugustusLowFire.zip", str, true);
      ArrayList list = new ArrayList(Collections.emptyList());
      if (this.f_30799771.isDirectory()) {
         list.addAll(Arrays.asList(this.f_30799771.listFiles(f_60111273)));
      }

      if (file != null && file.exists()) {
         for (File file3 : Objects.requireNonNull(file.listFiles())) {
            if (file3.getName().endsWith(".zip")) {
               list.add(file3);
            }
         }
      }

      return list;
   }

   @Inject(method = "m_30972366()Ljava/util/List;", at = @At("HEAD"), cancellable = true, require = 1)
   private void augustus$replace$discoverAvailablePacks$0(CallbackInfoReturnable cir) {
      List list = this.augustus$patch$ResourcePacks$discoverAvailablePacks();
      cir.setReturnValue(list);
   }
}
