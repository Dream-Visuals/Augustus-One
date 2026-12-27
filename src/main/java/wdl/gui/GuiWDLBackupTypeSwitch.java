package wdl.gui;

import wdl.WorldBackupType;

public class GuiWDLBackupTypeSwitch {
   public static final int[] SWITCH_MAP = new int[WorldBackupType.values().length];

   static {
      try {
         SWITCH_MAP[WorldBackupType.NONE.ordinal()] = 1;
      } catch (NoSuchFieldError var3) {
      }

      try {
         SWITCH_MAP[WorldBackupType.FOLDER.ordinal()] = 2;
      } catch (NoSuchFieldError var2) {
      }

      try {
         SWITCH_MAP[WorldBackupType.ZIP.ordinal()] = 3;
      } catch (NoSuchFieldError var1) {
      }
   }
}
