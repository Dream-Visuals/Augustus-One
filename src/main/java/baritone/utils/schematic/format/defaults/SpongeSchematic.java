package baritone.utils.schematic.format.defaults;

import baritone.utils.schematic.StaticSchematic;
import baritone.utils.type.VarInt;
import it.unimi.dsi.fastutil.ints.Int2ObjectArrayMap;
import net.minecraft.block.state.BlockState;
import net.minecraft.nbt.NbtCompound;

public final class SpongeSchematic extends StaticSchematic {
   public SpongeSchematic(NbtCompound tag) {
      this.x = tag.getInt("Width");
      this.y = tag.getInt("Height");
      this.z = tag.getInt("Length");
      this.states = new BlockState[this.x][this.z][this.y];
      Int2ObjectArrayMap int2ObjectArrayMap = new Int2ObjectArrayMap();
      NbtCompound compoundTag = tag.getCompound("Palette");

      for (String str : (Iterable<String>)(Iterable)compoundTag.getKeys()) {
         int integer = compoundTag.getInt(str);
         SerializedBlockState serializedBlockState = SerializedBlockState.fromString(str);
         if (serializedBlockState == null) {
            throw new IllegalArgumentException("Unable to parse palette tag");
         }

         BlockState blockState = SerializedBlockState.getBlockState(serializedBlockState);
         if (blockState == null) {
            throw new IllegalArgumentException("Unable to deserialize palette tag");
         }

         int2ObjectArrayMap.put(integer, blockState);
      }

      byte[] byteArray = tag.getByteArray("BlockData");
      int[] ints = new int[this.x * this.y * this.z];
      int n = 0;

      for (int i = 0; i < ints.length; i++) {
         if (n >= byteArray.length) {
            throw new IllegalArgumentException("No remaining bytes in BlockData for complete schematic");
         }

         VarInt varInt = VarInt.read(byteArray, n);
         ints[i] = varInt.getValue();
         n += varInt.getSize();
      }

      for (int j = 0; j < this.y; j++) {
         for (int k = 0; k < this.z; k++) {
            for (int m = 0; m < this.x; m++) {
               int n2 = (j * this.z + k) * this.x + m;
               BlockState state = (BlockState)int2ObjectArrayMap.get(ints[n2]);
               if (state == null) {
                  throw new IllegalArgumentException("Invalid Palette Index " + n2);
               }

               this.states[m][k][j] = state;
            }
         }
      }
   }
}
