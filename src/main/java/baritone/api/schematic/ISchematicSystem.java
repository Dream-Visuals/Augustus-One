package baritone.api.schematic;

import baritone.api.command.registry.Registry;
import java.io.File;
import java.util.Optional;
import baritone.api.schematic.format.ISchematicFormat;

public interface ISchematicSystem {
   Registry<ISchematicFormat> getFileFormats();

   Optional getByFile(File file);
}
