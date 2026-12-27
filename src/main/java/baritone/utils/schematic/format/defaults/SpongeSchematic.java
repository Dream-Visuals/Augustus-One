package baritone.utils.schematic.format.defaults;

import baritone.utils.schematic.StaticSchematic;
import baritone.utils.type.VarInt;
import it.unimi.dsi.fastutil.ints.Int2ObjectArrayMap;
import net.minecraft.unmapped.C_15815210;
import net.minecraft.unmapped.C_74087615;

public final class SpongeSchematic extends StaticSchematic {
   public SpongeSchematic(C_74087615 tag) {
      this.x = tag.m_35587574("Width");
      this.y = tag.m_35587574("Height");
      this.z = tag.m_35587574("Length");
      this.states = new C_15815210[this.x][this.z][this.y];
      Int2ObjectArrayMap int2ObjectArrayMap = new Int2ObjectArrayMap();
      C_74087615 compoundTag = tag.m_81819352("Palette");

      for (String str : compoundTag.m_02596842()) {
         int integer = compoundTag.m_35587574(str);
         SerializedBlockState serializedBlockState = SerializedBlockState.fromString(str);
         if (serializedBlockState == null) {
            throw new IllegalArgumentException("Unable to parse palette tag");
         }

         C_15815210 blockState = SerializedBlockState.getBlockState(serializedBlockState);
         if (blockState == null) {
            throw new IllegalArgumentException("Unable to deserialize palette tag");
         }

         int2ObjectArrayMap.put(integer, blockState);
      }

      byte[] byteArray = tag.m_32985640("BlockData");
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
               C_15815210 state = (C_15815210)int2ObjectArrayMap.get(ints[n2]);
               if (state == null) {
                  throw new IllegalArgumentException("Invalid Palette Index " + n2);
               }

               this.states[m][k][j] = state;
            }
         }
      }
   }
}
