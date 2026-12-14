package net.zaharenko424.casualties_cubed.mixin.criterion;

import com.google.gson.JsonObject;
import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import com.llamalad7.mixinextras.sugar.Local;
import net.minecraft.advancements.critereon.PlayerPredicate;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.zaharenko424.casualties_cubed.criterion.HealthDataPredicate;
import net.zaharenko424.casualties_cubed.criterion.PlayerPredicateExt;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(PlayerPredicate.class)
public class PlayerPredicateMixin implements PlayerPredicateExt {

    @Unique
    private HealthDataPredicate ccu$healthDataPredicate = HealthDataPredicate.ANY;

    @Override
    public void ccu$healthData(HealthDataPredicate healthDataPredicate) {
        this.ccu$healthDataPredicate = healthDataPredicate;
    }

    @ModifyReturnValue(at = @At("RETURN"), method = "fromJson")
    private static PlayerPredicate readHealthPredicate(PlayerPredicate original, @Local(argsOnly = true) JsonObject obj) {
        if (!obj.has("casualties_cubed:healthData")) return original;

        JsonObject healthData = obj.getAsJsonObject("casualties_cubed:healthData");
        return PlayerPredicateExt.ccu$healthData(original, HealthDataPredicate.fromJson(healthData));
    }

    @ModifyReturnValue(at = @At("RETURN"), method = "serializeCustomData")
    private JsonObject saveHealthPredicate(JsonObject original) {
        if (!ccu$healthDataPredicate.isAny()) {
            original.add("casualties_cubed:healthData", ccu$healthDataPredicate.toJson());
        }

        return original;
    }

    @ModifyReturnValue(at = @At("TAIL"), method = "matches")
    private boolean matchHealthData(boolean original, @Local(argsOnly = true) Entity player) {
        return original && ccu$healthDataPredicate.matches((ServerPlayer) player);
    }
}
