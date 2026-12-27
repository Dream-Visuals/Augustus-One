package baritone.utils.schematic.format;

import baritone.api.schematic.IStaticSchematic;
import baritone.api.schematic.format.ISchematicFormat;
import baritone.utils.schematic.format.defaults.MCEditSchematic;
import baritone.utils.schematic.format.defaults.SpongeSchematic;
import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import net.minecraft.unmapped.C_08565163;
import net.minecraft.unmapped.C_74087615;
import org.apache.commons.io.FilenameUtils;

public enum DefaultSchematicFormats implements ISchematicFormat {
   MCEDIT("schematic") {
      @Override
      public IStaticSchematic parse(InputStream in) throws IOException {
         return new MCEditSchematic(C_08565163.m_38706312(in));
      }
   },
   SPONGE("schem") {
      @Override
      public IStaticSchematic parse(InputStream in) throws IOException {
         C_74087615 tag = C_08565163.m_38706312(in);
         switch (tag.m_35587574("Version")) {
            case 1:
            case 2:
               return new SpongeSchematic(tag);
            default:
               throw new UnsupportedOperationException("Unsupported Version of a Sponge Schematic");
         }
      }
   },
   LITEMATICA("litematic") {
      @Override
      public IStaticSchematic parse(InputStream in) throws IOException {
         switch (C_08565163.m_38706312(in).m_35587574("Version")) {
            case 5:
            case 6:
               throw new UnsupportedOperationException("This litematic Verion is too new.");
            default:
               throw new UnsupportedOperationException("Unsuported Version of a Litematica Schematic");
         }
      }
   };

   private final String fileExtension;

   private DefaultSchematicFormats(String str) {
      this.fileExtension = str;
   }

   @Override
   public boolean isFileType(File file) {
      return this.fileExtension.equalsIgnoreCase(FilenameUtils.getExtension(file.getAbsolutePath()));
   }
}
