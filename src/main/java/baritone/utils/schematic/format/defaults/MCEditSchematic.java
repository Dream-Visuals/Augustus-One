package baritone.utils.schematic.format.defaults;

import baritone.utils.schematic.StaticSchematic;
import net.minecraft.block.Block;
import net.minecraft.block.state.BlockState;
import net.minecraft.nbt.NbtCompound;

public final class MCEditSchematic extends StaticSchematic {
   public MCEditSchematic(NbtCompound tag) {
      String string = tag.getString("Materials");
      if (!string.equals("Alpha")) {
         throw new IllegalStateException("bad schematic " + string);
      }

      this.x = tag.getInt("Width");
      this.y = tag.getInt("Height");
      this.z = tag.getInt("Length");
      byte[] byteArray = tag.getByteArray("Blocks");
      byte[] byteArray2 = tag.getByteArray("Data");
      byte[] bytes = null;
      if (tag.contains("AddBlocks")) {
         byte[] byteArray3 = tag.getByteArray("AddBlocks");
         bytes = new byte[byteArray3.length * 2];

         for (int i = 0; i < byteArray3.length; i++) {
            bytes[i * 2 + 0] = (byte)(byteArray3[i] >> 4 & 15);
            bytes[i * 2 + 1] = (byte)(byteArray3[i] >> 0 & 15);
         }
      }

      this.states = new BlockState[this.x][this.z][this.y];

      for (int j = 0; j < this.y; j++) {
         for (int k = 0; k < this.z; k++) {
            for (int m = 0; m < this.x; m++) {
               int n = (j * this.z + k) * this.x + m;
               int n2 = byteArray[n] & 255;
               if (bytes != null) {
                  n2 |= bytes[n] << 8;
               }

               Block objectById = (Block)Block.REGISTRY.get(n2);
               int n3 = byteArray2[n] & 255;
               this.states[m][k][j] = objectById.getStateFromMetadata(n3);
            }
         }
      }
   }
}
