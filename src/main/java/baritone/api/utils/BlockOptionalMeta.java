package baritone.api.utils;

import com.google.common.collect.ImmutableSet;
import java.util.Collections;
import java.util.HashMap;
import java.util.Map;
import java.util.Random;
import java.util.Set;
import java.util.function.Consumer;
import java.util.regex.MatchResult;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Collectors;
import net.minecraft.unmapped.C_06226047;
import net.minecraft.unmapped.C_10672040;
import net.minecraft.unmapped.C_11340426;
import net.minecraft.unmapped.C_15815210;
import net.minecraft.unmapped.C_18719811;
import net.minecraft.unmapped.C_22168528;
import net.minecraft.unmapped.C_23969718;
import net.minecraft.unmapped.C_25781992;
import net.minecraft.unmapped.C_28786548;
import net.minecraft.unmapped.C_32290952;
import net.minecraft.unmapped.C_34225397;
import net.minecraft.unmapped.C_35946071;
import net.minecraft.unmapped.C_37707730;
import net.minecraft.unmapped.C_42812253;
import net.minecraft.unmapped.C_44922783;
import net.minecraft.unmapped.C_51265047;
import net.minecraft.unmapped.C_66522575;
import net.minecraft.unmapped.C_67691656;
import net.minecraft.unmapped.C_71405804;
import net.minecraft.unmapped.C_75957563;
import net.minecraft.unmapped.C_81592558;
import net.minecraft.unmapped.C_88708284;
import net.minecraft.unmapped.C_89914243;
import net.minecraft.unmapped.C_96081713;
import net.minecraft.unmapped.C_97987537;
import net.minecraft.unmapped.C_02333628.C_21994671;
import net.minecraft.unmapped.C_03243459.C_99390024;
import net.minecraft.unmapped.C_03839261.C_29522474;
import net.minecraft.unmapped.C_13231860.C_00718292;
import net.minecraft.unmapped.C_13231860.C_68797768;
import net.minecraft.unmapped.C_23969718.C_19981591;
import net.minecraft.unmapped.C_23969718.C_62326222;
import net.minecraft.unmapped.C_28786548.C_08529626;
import net.minecraft.unmapped.C_47681290.C_78736975;
import net.minecraft.unmapped.C_60248056.C_85190492;
import net.minecraft.unmapped.C_65583979.C_07750259;
import net.minecraft.unmapped.C_69835601.C_91868603;
import net.minecraft.unmapped.C_75957563.C_68309369;

public final class BlockOptionalMeta {
   private final C_81592558 block;
   private final int meta;
   private final boolean noMeta;
   private final Set blockstates;
   private final ImmutableSet stateHashes;
   private final ImmutableSet stackHashes;
   private static final Pattern pattern = Pattern.compile("^(.+?)(?::(\\d+))?$");
   private static final Map normalizations;

   public BlockOptionalMeta(C_81592558 block2) {
      this(block2, null);
   }

   public Set getStackHashes() {
      return this.stackHashes;
   }

   public static Comparable castToValue(C_35946071 property, Object obj) {
      return (Comparable)obj;
   }

   private static ImmutableSet getStateHashes(Set set) {
      return ImmutableSet.copyOf(set.stream().map(Object::hashCode).toArray(size -> new Integer[size]));
   }

   private static ImmutableSet getStackHashes(Set set) {
      return ImmutableSet.copyOf(
         set.stream()
            .map(
               obj -> new C_88708284(
                  ((C_15815210)obj).m_41958956().m_78174230((C_15815210)obj, new Random(), 0), ((C_15815210)obj).m_41958956().m_40479460((C_15815210)obj)
               )
            )
            .map(obj2 -> ((C_88708284)obj2).getCachedItemHash())
            .toArray(size -> new Integer[size])
      );
   }

   public C_81592558 getBlock() {
      return this.block;
   }

   public Integer getMeta() {
      return this.noMeta ? null : this.meta;
   }

   public BlockOptionalMeta(String str) {
      Matcher matcher = pattern.matcher(str);
      if (!matcher.find()) {
         throw new IllegalArgumentException("invalid block selector");
      } else {
         MatchResult matchResult = matcher.toMatchResult();
         this.noMeta = matchResult.group(2) == null;
         C_22168528 location = new C_22168528(matchResult.group(1));
         if (!C_81592558.f_83036452.m_72615648(location)) {
            throw new IllegalArgumentException("Invalid block ID");
         } else {
            this.block = (C_81592558)C_81592558.f_83036452.m_65457132(location);
            this.meta = this.noMeta ? 0 : Integer.parseInt(matchResult.group(2));
            this.blockstates = getStates(this.block, this.getMeta());
            this.stateHashes = getStateHashes(this.blockstates);
            this.stackHashes = getStackHashes(this.blockstates);
         }
      }
   }

   public static C_35946071 castToIProperty(Object obj) {
      return (C_35946071)obj;
   }

   public static C_15815210 normalize(C_15815210 state) {
      C_15815210 state2 = state;

      for (C_35946071 property : state.m_74675380().keySet()) {
         Class valueClass = property.m_80780380();
         if (normalizations.containsKey(property)) {
            try {
               state2 = state2.m_58033855(castToIProperty(property), castToValue(property, normalizations.get(property)));
            } catch (IllegalArgumentException e) {
            }
         } else if (normalizations.containsKey(state.m_55588988(property))) {
            try {
               state2 = state2.m_58033855(castToIProperty(property), castToValue(property, normalizations.get(state.m_55588988(property))));
            } catch (IllegalArgumentException e) {
            }
         } else if (normalizations.containsKey(valueClass)) {
            try {
               state2 = state2.m_58033855(castToIProperty(property), castToValue(property, normalizations.get(valueClass)));
            } catch (IllegalArgumentException e) {
            }
         }
      }

      return state2;
   }

   public C_15815210 getAnyBlockState() {
      return this.blockstates.size() > 0 ? (C_15815210)this.blockstates.iterator().next() : null;
   }

   private static Set getStates(C_81592558 block2, Integer num) {
      return block2.m_15783862().m_23519405().stream().filter(obj -> num == null || stateMeta((C_15815210)obj) == num).collect(Collectors.toSet());
   }

   public boolean matches3(C_15815210 state) {
      return state.m_41958956() == this.block && this.stateHashes.contains(state.hashCode());
   }

   public boolean matches(C_81592558 block2) {
      return block2 == this.block;
   }

   public static C_15815210 blockStateFromStack(C_88708284 stack) {
      return C_81592558.m_39854697(stack.m_23235460()).m_28027445(stack.m_21098843());
   }

   @Override
   public String toString() {
      return String.format("BlockOptionalMeta{block=%s,meta=%s}", this.block, this.getMeta());
   }

   public boolean matches2(C_88708284 stack) {
      int cachedItemHash = stack.getCachedItemHash();
      if (this.noMeta) {
         cachedItemHash -= stack.m_30227787();
      }

      return this.stackHashes.contains(cachedItemHash);
   }

   public BlockOptionalMeta(C_81592558 block2, Integer num) {
      this.block = block2;
      this.noMeta = num == null;
      this.meta = this.noMeta ? 0 : num;
      this.blockstates = getStates(block2, num);
      this.stateHashes = getStateHashes(this.blockstates);
      this.stackHashes = getStackHashes(this.blockstates);
   }

   public static int stateMeta(C_15815210 state) {
      return state.m_41958956().m_14593609(normalize(state));
   }

   static {
      HashMap map = new HashMap();
      Consumer consumer = obj -> map.put(obj.getClass(), obj);
      consumer.accept(C_28786548.f_85894169);
      consumer.accept(C_08529626.f_23042298);
      consumer.accept(C_78736975.f_79414191);
      consumer.accept(C_00718292.f_84745454);
      consumer.accept(C_68797768.f_79685834);
      consumer.accept(C_29522474.f_80855709);
      consumer.accept(C_07750259.f_07049922);
      consumer.accept(C_85190492.f_93683456);
      consumer.accept(C_62326222.f_74484695);
      consumer.accept(C_19981591.f_49482066);
      consumer.accept(C_68309369.f_16643053);
      consumer.accept(C_21994671.f_12742350);
      consumer.accept(C_91868603.f_93586039);
      map.put(C_06226047.f_75636094, 0);
      map.put(C_75957563.f_65472434, false);
      map.put(C_71405804.f_63255692[0], false);
      map.put(C_71405804.f_63255692[1], false);
      map.put(C_71405804.f_63255692[2], false);
      map.put(C_66522575.f_13720452, false);
      map.put(C_11340426.f_43773576, false);
      map.put(C_23969718.f_54670962, false);
      map.put(C_23969718.f_69140480, false);
      map.put(C_89914243.f_15126853, false);
      map.put(C_89914243.f_72188588, false);
      map.put(C_89914243.f_04764861, false);
      map.put(C_89914243.f_87080121, false);
      map.put(C_32290952.f_77547037, 0);
      map.put(C_32290952.f_07874830, false);
      map.put(C_32290952.f_94106511, false);
      map.put(C_32290952.f_49481664, false);
      map.put(C_32290952.f_06170264, false);
      map.put(C_32290952.f_63809960, false);
      map.put(C_18719811.f_62518576, false);
      map.put(C_44922783.f_34859960, false);
      map.put(C_10672040.f_13411396, false);
      map.put(C_10672040.f_77979698, false);
      map.put(C_10672040.f_60812000, false);
      map.put(C_10672040.f_35083202, false);
      map.put(C_99390024.f_05200214, C_99390024.f_39066251);
      map.put(C_99390024.f_79594161, C_99390024.f_39066251);
      map.put(C_51265047.f_29284377, false);
      map.put(C_51265047.f_76292122, false);
      map.put(C_51265047.f_20995629, false);
      map.put(C_51265047.f_72415420, false);
      map.put(C_34225397.f_85093702, 0);
      map.put(C_42812253.f_52785636, false);
      map.put(C_37707730.f_04857805, 0);
      map.put(C_96081713.f_25100886, 0);
      map.put(C_25781992.f_71259854, false);
      map.put(C_25781992.f_60451672, false);
      map.put(C_25781992.f_53739526, false);
      map.put(C_25781992.f_79989994, false);
      map.put(C_67691656.f_43580489, false);
      map.put(C_67691656.f_65525451, false);
      map.put(C_67691656.f_66098201, false);
      map.put(C_67691656.f_80453995, false);
      map.put(C_67691656.f_09260191, false);
      map.put(C_97987537.f_91639399, false);
      map.put(C_97987537.f_20636220, false);
      map.put(C_97987537.f_24097213, false);
      map.put(C_97987537.f_02646622, false);
      map.put(C_97987537.f_20351599, false);
      normalizations = Collections.unmodifiableMap(map);
   }
}
