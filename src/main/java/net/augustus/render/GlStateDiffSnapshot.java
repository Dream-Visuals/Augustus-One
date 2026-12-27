package net.augustus.render;

import java.util.HashMap;
import java.util.Map;

public class GlStateDiffSnapshot {
   public Map<Object, Boolean> capabilities = new HashMap();
   public Map<Object, Integer> integers = new HashMap();
   public Map<Object, Float> floats = new HashMap();
}
