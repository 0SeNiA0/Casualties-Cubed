package net.zaharenko424.casualties_cubed.criterion;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import net.minecraft.Util;
import net.minecraft.advancements.critereon.MinMaxBounds;
import net.zaharenko424.casualties_cubed.limbs.LimbStatistics;

import java.util.HashMap;
import java.util.Map;
import java.util.function.Predicate;
import java.util.function.ToDoubleFunction;

public class LimbPredicate {

    public static final LimbPredicate ANY = new LimbPredicate(Map.of(), Map.of());

    private static final Map<String, ToDoubleFunction<LimbStatistics>> doublesFunc = Util.make(() -> {
        Map<String, ToDoubleFunction<LimbStatistics>> m = new HashMap<>();
        m.put("skinHealth", LimbStatistics::skinHealth);
        m.put("muscleHealth", LimbStatistics::muscleHealth);
        m.put("burn", LimbStatistics::burn);
        m.put("disinfectionTime", LimbStatistics::disinfectionTime);
        m.put("infection", LimbStatistics::infection);
        m.put("boneHealTimer", LimbStatistics::boneHealTimer);
        m.put("dislocationTimer", LimbStatistics::dislocationTimer);
        m.put("bleedRate", LimbStatistics::bleedRate);
        m.put("pain", LimbStatistics::pain);
        m.put("tourniquetTimer", LimbStatistics::tourniquetTimer);
        m.put("regrowthProgress", LimbStatistics::regrowthProgress);

        return Map.copyOf(m);
    });

    private static final Map<String, Predicate<LimbStatistics>> booleansFunc = Util.make(() -> {
        Map<String, Predicate<LimbStatistics>> m = new HashMap<>();
        m.put("hasSplint", LimbStatistics::hasSplint);
        m.put("tourniquet", LimbStatistics::hasTourniquet);
        m.put("amputated", LimbStatistics::isAmputated);
        m.put("chilled", LimbStatistics::isChilled);

        return Map.copyOf(m);
    });

    private final Map<String, MinMaxBounds.Doubles> doubles;
    private final Map<String, Boolean> booleans;

    LimbPredicate(Map<String, MinMaxBounds.Doubles> doubles, Map<String, Boolean> booleans) {
        this.doubles = doubles;
        this.booleans = booleans;
    }

    public boolean isAny() {
        return doubles.isEmpty() && booleans.isEmpty();
    }

    public boolean matches(LimbStatistics limb) {
        for (Map.Entry<String, MinMaxBounds.Doubles> entry : doubles.entrySet()) {
            if (!doublesFunc.containsKey(entry.getKey())) continue;
            if (!entry.getValue().matches(doublesFunc.get(entry.getKey()).applyAsDouble(limb))) return false;
        }

        for (Map.Entry<String, Boolean> entry : booleans.entrySet()) {
            if (!booleansFunc.containsKey(entry.getKey())) continue;
            if (entry.getValue() != booleansFunc.get(entry.getKey()).test(limb)) return false;
        }

        return true;
    }

    public static LimbPredicate fromJson(JsonObject obj) {
        Map<String, MinMaxBounds.Doubles> doubles = new HashMap<>();
        for (String str : doublesFunc.keySet()) {
            if (obj.has(str)) doubles.put(str, MinMaxBounds.Doubles.fromJson(obj.get(str)));
        }

        Map<String, Boolean> booleans = new HashMap<>();
        for (String str : booleansFunc.keySet()) {
            if (obj.has(str)) booleans.put(str, obj.get(str).getAsBoolean());
        }

        return doubles.isEmpty() && booleans.isEmpty() ? ANY : new LimbPredicate(Map.copyOf(doubles), Map.copyOf(booleans));
    }

    public JsonElement toJson() {
        JsonObject obj = new JsonObject();
        for (Map.Entry<String, MinMaxBounds.Doubles> entry : doubles.entrySet()) {
            obj.add(entry.getKey(), entry.getValue().serializeToJson());
        }

        for (Map.Entry<String, Boolean> entry : booleans.entrySet()) {
            obj.addProperty(entry.getKey(), entry.getValue());
        }
        return obj;
    }

    public static class Builder {

        private final Map<String, MinMaxBounds.Doubles> doubles = new HashMap<>();
        private final Map<String, Boolean> booleans = new HashMap<>();

        public static LimbPredicate.Builder limb() {
            return new LimbPredicate.Builder();
        }

        //temporary
        public LimbPredicate.Builder checkFloat(String field, MinMaxBounds.Doubles bounds) {
            if (!doublesFunc.containsKey(field)) throw new IllegalArgumentException("Unsupported LimbPredicate field name: " + field);

            doubles.put(field, bounds);
            return this;
        }

        public LimbPredicate.Builder amputated(boolean value) {
            return checkBoolean("amputated", value);
        }

        //temporary
        public LimbPredicate.Builder checkBoolean(String field, boolean value) {
            if (!booleansFunc.containsKey(field)) throw new IllegalArgumentException("Unsupported LimbPredicate field name: " + field);

            booleans.put(field, value);
            return this;
        }

        public LimbPredicate build() {
            return doubles.isEmpty() && booleans.isEmpty() ? ANY : new LimbPredicate(Map.copyOf(doubles), Map.copyOf(booleans));
        }
    }
}
