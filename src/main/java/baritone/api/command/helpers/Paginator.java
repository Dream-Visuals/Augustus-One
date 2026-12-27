package baritone.api.command.helpers;

import baritone.api.command.argument.IArgConsumer;
import baritone.api.command.exception.CommandException;
import baritone.api.command.exception.CommandInvalidTypeException;
import baritone.api.utils.Helper;
import java.util.Arrays;
import java.util.List;
import java.util.function.Function;
import net.minecraft.unmapped.C_47749898;
import net.minecraft.unmapped.C_49122968;
import net.minecraft.unmapped.C_63482794;
import net.minecraft.unmapped.C_69136080;
import net.minecraft.unmapped.C_95231345;
import net.minecraft.unmapped.C_47749898.C_56863378;
import net.minecraft.unmapped.C_63482794.C_03200280;

public class Paginator implements Helper {
   public final List entries;
   public int pageSize = 8;
   public int page = 1;

   public void display(Function function, String str) {
      int n = (this.page - 1) * this.pageSize;

      for (int j = n; j < n + this.pageSize; j++) {
         if (j < this.entries.size()) {
            this.logDirect(new C_95231345[]{(C_95231345)function.apply(this.entries.get(j))});
         } else {
            this.logDirect3("--", C_49122968.f_66329312);
         }
      }

      boolean flag = str != null && this.validPage(this.page - 1);
      boolean flag2 = str != null && this.validPage(this.page + 1);
      C_69136080 chatComponentText = new C_69136080("<<");
      if (flag) {
         chatComponentText.m_07293437()
            .m_77998104(new C_63482794(C_03200280.f_01872002, String.format("%s %d", str, this.page - 1)))
            .m_34059425(new C_47749898(C_56863378.f_02587035, new C_69136080("Click to view previous page")));
      } else {
         chatComponentText.m_07293437().m_28212849(C_49122968.f_66329312);
      }

      C_69136080 chatComponentText2 = new C_69136080(">>");
      if (flag2) {
         chatComponentText2.m_07293437()
            .m_77998104(new C_63482794(C_03200280.f_01872002, String.format("%s %d", str, this.page + 1)))
            .m_34059425(new C_47749898(C_56863378.f_02587035, new C_69136080("Click to view next page")));
      } else {
         chatComponentText2.m_07293437().m_28212849(C_49122968.f_66329312);
      }

      C_69136080 chatComponentText3 = new C_69136080("");
      chatComponentText3.m_07293437().m_28212849(C_49122968.f_63112394);
      chatComponentText3.m_17670681(chatComponentText);
      chatComponentText3.m_37287536(" | ");
      chatComponentText3.m_17670681(chatComponentText2);
      chatComponentText3.m_37287536(String.format(" %d/%d", this.page, this.getMaxPage()));
      this.logDirect(new C_95231345[]{chatComponentText3});
   }

   public void display(Function function) {
      this.display(function, null);
   }

   public static void paginate(IArgConsumer argConsumer, List list, Runnable runnable, Function function) throws CommandException {
      paginate3(argConsumer, new Paginator(list), runnable, function, null);
   }

   public static void paginate5(IArgConsumer argConsumer, Object[] array, Function function, String str) throws CommandException {
      paginate2(argConsumer, Arrays.asList(array), null, function, str);
   }

   public boolean validPage(int n) {
      return n > 0 && n <= this.getMaxPage();
   }

   public Paginator skipPages(int n) {
      this.page += n;
      return this;
   }

   public static void paginate3(IArgConsumer argConsumer, List list, Function function) throws CommandException {
      paginate3(argConsumer, new Paginator(list), null, function, null);
   }

   public static void paginate2(IArgConsumer argConsumer, Paginator paginator, Function function) throws CommandException {
      paginate3(argConsumer, paginator, null, function, null);
   }

   public static void paginate(IArgConsumer argConsumer, Object[] array, Function function) throws CommandException {
      paginate2(argConsumer, Arrays.asList(array), null, function, null);
   }

   public static void paginate6(IArgConsumer argConsumer, Paginator paginator, Runnable runnable, Function function) throws CommandException {
      paginate3(argConsumer, paginator, runnable, function, null);
   }

   public static void paginate3(IArgConsumer argConsumer, Paginator paginator, Runnable runnable, Function function, String str) throws CommandException {
      int n = 1;
      argConsumer.requireMax(1);
      if (argConsumer.hasAny()) {
         n = (Integer)argConsumer.getAs(Integer.class);
         if (!paginator.validPage(n)) {
            throw new CommandInvalidTypeException(
               argConsumer.consumed(), String.format("a valid page (1-%d)", paginator.getMaxPage()), argConsumer.consumed().getValue()
            );
         }
      }

      paginator.skipPages(n - paginator.page);
      if (runnable != null) {
         runnable.run();
      }

      paginator.display(function, str);
   }

   public Paginator setPageSize(int n) {
      this.pageSize = n;
      return this;
   }

   public Paginator(List list) {
      this.entries = list;
   }

   public static void paginate(IArgConsumer argConsumer, Object[] array, Runnable runnable, Function function, String str) throws CommandException {
      paginate2(argConsumer, Arrays.asList(array), runnable, function, str);
   }

   public static void paginate4(IArgConsumer argConsumer, Object[] array, Runnable runnable, Function function) throws CommandException {
      paginate2(argConsumer, Arrays.asList(array), runnable, function, null);
   }

   public static void paginate2(IArgConsumer argConsumer, Paginator paginator, Function function, String str) throws CommandException {
      paginate3(argConsumer, paginator, null, function, str);
   }

   public static void paginate2(IArgConsumer argConsumer, List list, Runnable runnable, Function function, String str) throws CommandException {
      paginate3(argConsumer, new Paginator(list), runnable, function, str);
   }

   public Paginator(Object[] array) {
      this.entries = Arrays.asList(array);
   }

   public int getMaxPage() {
      return (this.entries.size() - 1) / this.pageSize + 1;
   }

   public static void paginate3(IArgConsumer argConsumer, List list, Function function, String str) throws CommandException {
      paginate3(argConsumer, new Paginator(list), null, function, str);
   }
}
