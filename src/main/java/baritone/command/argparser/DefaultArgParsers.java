package baritone.command.argparser;

import java.util.Arrays;
import java.util.List;
import baritone.api.command.argparser.IArgParser;

public class DefaultArgParsers {
   public static final List<IArgParser> ALL = Arrays.asList(
      IntArgumentParser.INSTANCE, LongArgumentParser.INSTANCE, FloatArgumentParser.INSTANCE, DoubleArgumentParser.INSTANCE, BooleanArgumentParser.INSTANCE
   );
}
