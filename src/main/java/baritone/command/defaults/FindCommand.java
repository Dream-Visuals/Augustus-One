package baritone.command.defaults;

import baritone.api.IBaritone;
import baritone.api.command.Command;
import baritone.api.command.IBaritoneChatControl;
import baritone.api.command.argument.IArgConsumer;
import baritone.api.command.datatypes.BlockById;
import baritone.api.command.exception.CommandException;
import baritone.api.command.helpers.TabCompleteHelper;
import baritone.api.utils.BetterBlockPos;
import baritone.cache.CachedChunk;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.stream.Stream;
import net.minecraft.unmapped.C_22168528;
import net.minecraft.unmapped.C_32594356;
import net.minecraft.unmapped.C_47749898;
import net.minecraft.unmapped.C_49122968;
import net.minecraft.unmapped.C_63482794;
import net.minecraft.unmapped.C_69136080;
import net.minecraft.unmapped.C_81592558;
import net.minecraft.unmapped.C_95231345;
import net.minecraft.unmapped.C_47749898.C_56863378;
import net.minecraft.unmapped.C_63482794.C_03200280;

public class FindCommand extends Command {
   public FindCommand(IBaritone baritone2) {
      super(baritone2, new String[]{"find"});
   }

   @Override
   public String getShortDesc() {
      return "Find positions of a certain block";
   }

   @Override
   public void execute(String str, IArgConsumer argConsumer) throws CommandException {
      argConsumer.requireMin(1);
      ArrayList<C_81592558> list = new ArrayList();

      while (argConsumer.hasAny()) {
         list.add((C_81592558)argConsumer.getDatatypeFor(BlockById.INSTANCE));
      }

      BetterBlockPos betterBlockPos = this.ctx.playerFeet();
      C_95231345[] components = list.stream()
         .flatMap(
            obj -> this.ctx
               .worldData()
               .getCachedWorld()
               .getLocationsOf(((C_22168528)C_81592558.f_83036452.m_55287479(obj)).m_88974028(), Integer.MAX_VALUE, betterBlockPos.x2, betterBlockPos.y2, 4)
               .stream()
         )
         .map(obj2 -> new BetterBlockPos((C_32594356)obj2))
         .map(
            obj3 -> {
               BetterBlockPos var1b = (BetterBlockPos)obj3;
               String str2 = String.format("%s %s %s", var1b.x2, var1b.y2, var1b.z2);
               String str3 = String.format("%sgoal %s", IBaritoneChatControl.FORCE_COMMAND_PREFIX, str2);
               C_69136080 chatComponentText = new C_69136080(obj3.toString());
               C_69136080 chatComponentText2 = new C_69136080("Click to set goal to this position");
               chatComponentText.m_07293437()
                  .m_28212849(C_49122968.f_63112394)
                  .m_16595664(str2)
                  .m_77998104(new C_63482794(C_03200280.f_01872002, str3))
                  .m_34059425(new C_47749898(C_56863378.f_02587035, chatComponentText2));
               return chatComponentText;
            }
         )
         .toArray(size -> new C_95231345[size]);
      if (components.length > 0) {
         Arrays.asList(components).forEach(component -> this.logDirect(new C_95231345[]{component}));
      } else {
         this.logDirect2("No positions known, are you sure the blocks are cached?");
      }
   }

   @Override
   public List getLongDesc() {
      return Arrays.asList(
         "The find command searches through Baritone's cache and attempts to find the location of the block.",
         "Tab completion will suggest only cached blocks and uncached blocks can not be found.",
         "",
         "Usage:",
         "> find <block> [...] - Try finding the listed blocks"
      );
   }

   @Override
   public Stream tabComplete(String str, IArgConsumer argConsumer) throws CommandException {
      return new TabCompleteHelper()
         .append(CachedChunk.BLOCKS_TO_KEEP_TRACK_OF.stream().map(C_81592558.f_83036452::m_55287479).map(Object::toString))
         .filterPrefixNamespaced(argConsumer.getString())
         .sortAlphabetically()
         .getStream();
   }
}
