package baritone.api.process;

import baritone.api.schematic.ISchematic;
import java.io.File;
import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Vec3i;

public interface IBuilderProcess extends IBaritoneProcess {
   String f = "schematics";

   boolean isPaused();

   List getApproxPlaceable();

   void pause();

   boolean build(String var1, File var2, Vec3i var3);

   void resume();

   @Deprecated
   default boolean build(String str, BlockPos pos) {
      return this.build(str, new File(new File(Minecraft.getInstance().gameDir, "schematics"), str), pos);
   }

   void clearArea(BlockPos var1, BlockPos var2);

   void build2(String var1, ISchematic var2, Vec3i var3);
}
