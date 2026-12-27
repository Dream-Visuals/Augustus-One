package wdl.api;

public interface IWDLMod {
   boolean isValidEnvironment(String var1);

   String getEnvironmentErrorMessage(String var1);
}
