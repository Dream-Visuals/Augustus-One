package wdl;

import net.minecraft.unmapped.C_38554624;

public enum WorldBackupType {
   NONE("wdl.backup.none", ""),
   FOLDER("wdl.backup.folder", "wdl.saveProgress.backingUp.title.folder"),
   ZIP("wdl.backup.zip", "wdl.saveProgress.backingUp.title.zip");

   public final String descriptionKey;
   public final String titleKey;

   private WorldBackupType(String str, String str2) {
      this.descriptionKey = str;
      this.titleKey = str2;
   }

   public String getDescription() {
      return C_38554624.m_54126296(this.descriptionKey);
   }

   public String getTitle() {
      return C_38554624.m_54126296(this.titleKey);
   }

   public static WorldBackupType match(String str) {
      for (WorldBackupType worldBackupType : values()) {
         if (worldBackupType.name().equalsIgnoreCase(str)) {
            return worldBackupType;
         }
      }

      return NONE;
   }
}
