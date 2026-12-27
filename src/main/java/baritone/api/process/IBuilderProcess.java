package baritone.api.process;

import baritone.api.schematic.ISchematic;
import java.io.File;
import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.unmapped.C_32594356;
import net.minecraft.unmapped.C_93816630;

public interface IBuilderProcess extends IBaritoneProcess {
   String f = "schematics";

   boolean isPaused();

   List getApproxPlaceable();

   void pause();

   boolean build(String str, File file, C_93816630 value);

   void resume();

   @Deprecated
   default boolean build(String str, C_32594356 pos) {
      return this.build(str, new File(new File(Minecraft.m_20213497().f_25803373, "schematics"), str), pos);
   }

   void clearArea(C_32594356 value, C_32594356 value2);

   void build2(String str, ISchematic schematic, C_93816630 value);
}
