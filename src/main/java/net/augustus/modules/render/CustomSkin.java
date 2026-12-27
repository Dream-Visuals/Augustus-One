package net.augustus.modules.render;

import java.awt.Color;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;
import java.nio.file.Path;
import java.util.Comparator;
import java.util.HashMap;
import javax.imageio.ImageIO;
import net.augustus.modules.Categorys;
import net.augustus.modules.Module;
import net.augustus.settings.ActionSetting;
import net.augustus.settings.StringValue;
import net.augustus.utils.file.ClientFileUtil;
import net.augustus.utils.file.ClientPaths;
import net.augustus.utils.file.DirectoryWatchService;
import net.augustus.utils.file.DirectoryWatcher;
import net.minecraft.client.Minecraft;
import net.minecraft.unmapped.C_22168528;
import net.minecraft.unmapped.C_66554568;

public class CustomSkin extends Module {
   private final String customSkinsDir = ClientPaths.CLIENT_DIR + File.separator + "customskins";
   public final StringValue skinMode = new StringValue(this, "SkinMode", "default", new String[]{"default", "slim"});
   public final StringValue skins = (StringValue)new StringValue(this, "Skins", "", new String[0]).withChangeListener(() -> this.reloadPlayerTextures());
   public final ActionSetting openFolder = new ActionSetting(this, "OpenFolder", () -> this.openCustomSkinsFolder());
   public final HashMap<String, Object> skinTextures = new HashMap();

   public CustomSkin() {
      super("CustomSkin", "KundenspezifischeHaut", new Color(67, 209, 174), Categorys.RENDER);
      ClientFileUtil.ensureDirectory(this.customSkinsDir);
      this.loadCustomSkins();
      DirectoryWatcher directoryWatcher = DirectoryWatchService.watch(this.customSkinsDir);
      directoryWatcher = directoryWatcher.onCreate(obj -> this.onSkinFileCreated((Path)obj));
      directoryWatcher = directoryWatcher.onModify(obj2 -> this.onSkinFileModified((Path)obj2));
      directoryWatcher.onDelete(obj3 -> this.onSkinFileDeleted((Path)obj3)).register();
   }

   @Override
   public void onEnable() {
      this.reloadPlayerTextures();
   }

   @Override
   public void onDisable() {
      if (mc.f_28396371 != null && mc.f_28396371.m_96591750() != null) {
         mc.f_28396371.m_96591750().f_91241503 = false;
         mc.f_28396371.m_96591750().m_43711914();
      }
   }

   @Override
   public void updateEventSubscriptions() {
   }

   private void reloadPlayerTextures() {
      if (mc.f_28396371 != null && mc.f_28396371.m_96591750() != null) {
         mc.f_28396371.m_96591750().f_91241503 = false;
         mc.f_28396371.m_96591750().m_43711914();
      }
   }

   public void loadCustomSkins() {
      this.skinTextures.clear();
      File[] files = new File(this.customSkinsDir).listFiles();
      if (files != null) {
         for (File file2 : files) {
            this.loadSkinFile(file2);
         }
      }

      this.updateSkinOptions();
   }

   private void loadSkinFile(File file) {
      String name2 = file.getName();
      if (name2.endsWith(".png")) {
         String str = name2.substring(0, name2.length() - 4);
         if (!str.isEmpty()) {
            try {
               BufferedImage image = ImageIO.read(file.getAbsoluteFile());
               if (image != null && image.getWidth() == 64 && (image.getHeight() == 64 || image.getHeight() == 32)) {
                  C_22168528 location = new C_22168528("customskins/" + str);
                  C_66554568 dynamicTexture = new C_66554568(image);
                  Minecraft.m_20213497().m_65924382().m_33729172(location, dynamicTexture);
                  this.skinTextures.put(str, location);
               }
            } catch (IOException e) {
               e.printStackTrace();
            }
         }
      }
   }

   private void updateSkinOptions() {
      if (!this.skinTextures.keySet().stream().anyMatch(obj -> this.isSelectedSkin((String)obj)) && !this.skinTextures.isEmpty()) {
         this.skins.setSelectedValue((String)this.skinTextures.keySet().iterator().next());
      }

      StringValue skins3 = this.skins;
      String[] strings = this.skinTextures.keySet().stream().sorted(Comparator.comparing(str -> ((String)str).toLowerCase())).toArray(String[]::new);
      skins3.setOptions(strings);
   }

   public C_22168528 getSelectedSkinTexture() {
      return (C_22168528)this.skinTextures.get(this.skins.getSelectedValue());
   }

   public String getSkinModelType() {
      return this.skinMode.getSelectedValue();
   }

   private boolean isSelectedSkin(String str) {
      return this.skins.getSelectedValue().equals(str);
   }

   private void onSkinFileDeleted(Path path) {
      String name2 = path.toFile().getName();
      if (name2.endsWith(".png")) {
         String str = name2.substring(0, name2.length() - 4);
         this.skinTextures.remove(str);
         this.updateSkinOptions();
      }
   }

   private void onSkinFileModified(Path path) {
      this.loadSkinFile(path.toFile());
      this.updateSkinOptions();
   }

   private void onSkinFileCreated(Path path) {
      this.loadSkinFile(path.toFile());
      this.updateSkinOptions();
   }

   private void openCustomSkinsFolder() {
      ClientFileUtil.openFolder(this.customSkinsDir);
   }
}
