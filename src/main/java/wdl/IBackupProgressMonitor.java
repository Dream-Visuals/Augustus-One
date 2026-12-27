package wdl;

public interface IBackupProgressMonitor {
   void onNextFile(String var1);

   void setNumberOfFiles(int var1);
}
