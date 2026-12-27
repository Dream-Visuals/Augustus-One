package baritone.process;

public interface IChunkFilter {
   ExploreProcess.Status isAlreadyExplored(int var1, int var2);

   int countRemain();
}
