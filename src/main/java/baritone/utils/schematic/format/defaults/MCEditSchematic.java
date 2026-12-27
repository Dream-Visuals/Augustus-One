package baritone.utils.schematic.format.defaults;

import baritone.utils.schematic.StaticSchematic;
import net.minecraft.unmapped.C_15815210;
import net.minecraft.unmapped.C_74087615;
import net.minecraft.unmapped.C_81592558;

public final class MCEditSchematic extends StaticSchematic {
   public MCEditSchematic(C_74087615 tag) {
      String string = tag.m_47517355("Materials");
      if (!string.equals("Alpha")) {
         throw new IllegalStateException("bad schematic " + string);
      } else {
         this.x = tag.m_35587574("Width");
         this.y = tag.m_35587574("Height");
         this.z = tag.m_35587574("Length");
         byte[] byteArray = tag.m_32985640("Blocks");
         byte[] byteArray2 = tag.m_32985640("Data");
         byte[] bytes = null;
         if (tag.m_97612750("AddBlocks")) {
            byte[] byteArray3 = tag.m_32985640("AddBlocks");
            bytes = new byte[byteArray3.length * 2];

            for (int i = 0; i < byteArray3.length; i++) {
               bytes[i * 2 + 0] = (byte)(byteArray3[i] >> 4 & 15);
               bytes[i * 2 + 1] = (byte)(byteArray3[i] >> 0 & 15);
            }
         }

         this.states = new C_15815210[this.x][this.z][this.y];

         for (int j = 0; j < this.y; j++) {
            for (int k = 0; k < this.z; k++) {
               for (int m = 0; m < this.x; m++) {
                  int n = (j * this.z + k) * this.x + m;
                  int n2 = byteArray[n] & 255;
                  if (bytes != null) {
                     n2 |= bytes[n] << 8;
                  }

                  C_81592558 objectById = (C_81592558)C_81592558.f_83036452.m_15378046(n2);
                  int n3 = byteArray2[n] & 255;
                  this.states[m][k][j] = objectById.m_28027445(n3);
               }
            }
         }
      }
   }
}
