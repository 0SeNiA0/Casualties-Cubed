package net.zaharenko424.casualties_cubed.criterion;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import net.minecraft.Util;
import net.minecraft.advancements.critereon.MinMaxBounds;
import net.minecraft.server.level.ServerPlayer;
import net.zaharenko424.casualties_cubed.limbs.Limb;
import net.zaharenko424.casualties_cubed.limbs.PlayerHealthData;

import java.util.EnumMap;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;
import java.util.function.Predicate;
import java.util.function.ToDoubleFunction;

public class HealthDataPredicate {

    public static final HealthDataPredicate ANY = new HealthDataPredicate(Map.of(), Map.of(), new EnumMap<>(Limb.class));

    private static final Map<String, ToDoubleFunction<PlayerHealthData>> doublesFunc = Util.make(() -> {
        Map<String, ToDoubleFunction<PlayerHealthData>> m = new HashMap<>();
        m.put("bloodVolume", PlayerHealthData::bloodVolume);
        m.put("avgPain", PlayerHealthData::averagePain);
        m.put("consciousness", PlayerHealthData::consciousness);
        m.put("totalBleeding", PlayerHealthData::totalBleedSpeed);
        m.put("hemothorax", PlayerHealthData::hemothorax);
        m.put("internalBleeding", PlayerHealthData::internalBleeding);
        m.put("bloodOxygen", PlayerHealthData::bloodOxygen);
        m.put("heartRate", PlayerHealthData::heartRate);
        m.put("brainHealth", PlayerHealthData::brainHealth);
        m.put("temperature", PlayerHealthData::temperature);
        m.put("sepsis", PlayerHealthData::sepsis);
        m.put("sickness", PlayerHealthData::sickness);
        m.put("venom", PlayerHealthData::venomCurrent);
        m.put("wetness", PlayerHealthData::wetness);
        m.put("bloodPressure", PlayerHealthData::bloodPressure);
        m.put("hunger", PlayerHealthData::hunger);
        m.put("thirst", PlayerHealthData::thirst);
        m.put("energy", PlayerHealthData::energy);
        m.put("happiness", PlayerHealthData::happiness);
        m.put("trauma", PlayerHealthData::trauma);
        m.put("radiationSickness", PlayerHealthData::radiationSickness);
        m.put("weightOffset", PlayerHealthData::weightOffset);
        m.put("terrifiedLevel", PlayerHealthData::terrifiedLevel);
        m.put("focusedLevel", PlayerHealthData::focusedLevel);

        return Map.copyOf(m);
    });

    private static final Map<String, Predicate<PlayerHealthData>> booleansFunc = Util.make(() -> {
        Map<String, Predicate<PlayerHealthData>> m = new HashMap<>();
        m.put("rightEyeBlind", PlayerHealthData::isRightEyeBlind);
        m.put("leftEyeBlind", PlayerHealthData::isLeftEyeBlind);
        m.put("disfigured", PlayerHealthData::disfigured);
        m.put("isLastStand", PlayerHealthData::isLastStand);
        m.put("isCardiacArrest", PlayerHealthData::isCardiacArrest);
        m.put("isDying", PlayerHealthData::isDying);
        m.put("isCriticallyDying", PlayerHealthData::isCriticallyDying);

        return Map.copyOf(m);
    });

    private final Map<String, MinMaxBounds.Doubles> doubles;
    private final Map<String, Boolean> booleans;
    private final EnumMap<Limb, LimbPredicate> limbs;

    HealthDataPredicate(Map<String, MinMaxBounds.Doubles> doubles, Map<String, Boolean> booleans, EnumMap<Limb, LimbPredicate> limbs) {
        this.doubles = doubles;
        this.booleans = booleans;
        this.limbs = limbs;
    }

    public boolean isAny() {
        return doubles.isEmpty() && booleans.isEmpty() && limbs.isEmpty();
    }

    public boolean matches(ServerPlayer player) {
        PlayerHealthData data = PlayerHealthData.of(player).orElse(null);
        if (data == null) return isAny();

        for (Map.Entry<String, MinMaxBounds.Doubles> entry : doubles.entrySet()) {
            if (!doublesFunc.containsKey(entry.getKey())) continue;
            if (!entry.getValue().matches(doublesFunc.get(entry.getKey()).applyAsDouble(data))) return false;
        }

        for (Map.Entry<String, Boolean> entry : booleans.entrySet()) {
            if (!booleansFunc.containsKey(entry.getKey())) continue;
            if (entry.getValue() != booleansFunc.get(entry.getKey()).test(data)) return false;
        }

        for (Map.Entry<Limb, LimbPredicate> entry : limbs.entrySet()) {
            if (!entry.getValue().matches(data.getLimb(entry.getKey()))) return false;
        }
        return true;
    }

    public static HealthDataPredicate fromJson(JsonObject obj) {
        Map<String, MinMaxBounds.Doubles> doubles = new HashMap<>();
        for (String str : doublesFunc.keySet()) {
            if (obj.has(str)) doubles.put(str, MinMaxBounds.Doubles.fromJson(obj.get(str)));
        }

        Map<String, Boolean> booleans = new HashMap<>();
        for (String str : booleansFunc.keySet()) {
            if (obj.has(str)) booleans.put(str, obj.get(str).getAsBoolean());
        }

        EnumMap<Limb, LimbPredicate> limbs = new EnumMap<>(Limb.class);
        if (obj.has("limbs")) {
            JsonObject limbsObj = obj.getAsJsonObject("limbs");
            for (Limb limb : Limb.values()) {
                if (!limbsObj.has(limb.toString().toLowerCase(Locale.ROOT))) continue;

                limbs.put(limb, LimbPredicate.fromJson(limbsObj.getAsJsonObject(limb.toString().toLowerCase(Locale.ROOT))));
            }
        }
        return doubles.isEmpty() && booleans.isEmpty() && limbs.isEmpty() ? ANY : new HealthDataPredicate(Map.copyOf(doubles), Map.copyOf(booleans), limbs);//no immutable enum map...
    }

    public JsonElement toJson() {
        JsonObject obj = new JsonObject();
        for (Map.Entry<String, MinMaxBounds.Doubles> entry : doubles.entrySet()) {
            obj.add(entry.getKey(), entry.getValue().serializeToJson());
        }

        for (Map.Entry<String, Boolean> entry : booleans.entrySet()) {
            obj.addProperty(entry.getKey(), entry.getValue());
        }

        for (Map.Entry<Limb, LimbPredicate> entry : limbs.entrySet()) {
            if (entry.getValue().isAny()) continue;
            obj.add(entry.getKey().toString().toLowerCase(Locale.ROOT), entry.getValue().toJson());
        }
        return obj;
    }

    public static class Builder {

        private final Map<String, MinMaxBounds.Doubles> doubles = new HashMap<>();
        private final Map<String, Boolean> booleans = new HashMap<>();
        private final EnumMap<Limb, LimbPredicate> limbs = new EnumMap<>(Limb.class);

        public static Builder healthData() {
            return new Builder();
        }

        public Builder heartRate(MinMaxBounds.Doubles bounds) {
            return checkFloat("heartRate", bounds);
        }

        //temporary
        public Builder checkFloat(String field, MinMaxBounds.Doubles bounds) {
            if (!doublesFunc.containsKey(field)) throw new IllegalArgumentException("Unsupported HealthDataPredicate field name: " + field);

            doubles.put(field, bounds);
            return this;
        }

        //temporary
        public Builder checkBoolean(String field, boolean value) {
            if (!booleansFunc.containsKey(field)) throw new IllegalArgumentException("Unsupported HealthDataPredicate field name: " + field);

            booleans.put(field, value);
            return this;
        }

        public Builder limb(Limb limb, LimbPredicate predicate) {
            limbs.put(limb, predicate);
            return this;
        }

        public HealthDataPredicate build() {
            return doubles.isEmpty() && booleans.isEmpty() && limbs.isEmpty() ? ANY : new HealthDataPredicate(Map.copyOf(doubles), Map.copyOf(booleans), limbs);
        }
    }
}
