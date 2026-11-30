package net.zaharenko424.casualties_cubed.mixin;

import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.food.FoodData;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.zaharenko424.casualties_cubed.PlayerAwareFoodData;
import net.zaharenko424.casualties_cubed.limbs.PlayerHealthData;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(FoodData.class)
public abstract class FoodDataMixin implements PlayerAwareFoodData {

    @Shadow
    private int foodLevel;

    @Shadow
    private float exhaustionLevel;

    @Shadow
    private float saturationLevel;

    @Unique
    private Player ccu$player;

    @Override
    public void ccu$setPlayer(Player player) {
        if (ccu$player != null) throw new IllegalStateException("Player already initialized");
        ccu$player = player;
    }

    @Inject(at = @At("HEAD"), method = "eat(IF)V", cancellable = true)
    private void onEatNoItem(int foodLevelModifier, float saturationLevelModifier, CallbackInfo ci) {
        if (!(ccu$player instanceof ServerPlayer player)) return;
        if (player.getAbilities().invulnerable) {
            ci.cancel();
            return;
        }

        PlayerHealthData data = PlayerHealthData.of(player).orElse(null);
        if (data == null) return;

        ci.cancel();
        data.eat(player, foodLevelModifier * 2.5f, saturationLevelModifier * 1.5f);
    }

    @Inject(at = @At("HEAD"), method = "eat(Lnet/minecraft/world/item/Item;Lnet/minecraft/world/item/ItemStack;Lnet/minecraft/world/entity/LivingEntity;)V", cancellable = true, remap = false)
    private void onEat(Item item, ItemStack stack, LivingEntity entity, CallbackInfo ci) {
        if (!item.isEdible()) return;
        if (!(entity instanceof ServerPlayer player)) return;

        if (player.getAbilities().invulnerable) {
            ci.cancel();
            return;
        }

        PlayerHealthData data = PlayerHealthData.of(player).orElse(null);
        if (data == null) return;

        FoodProperties food = item.getFoodProperties(stack, entity);
        if (food == null) return;

        ci.cancel();
        data.eat(player, food.getNutrition() * 2.5f, food.getSaturationModifier() * 1.5f);
    }

    @Inject(at = @At("HEAD"), method = "tick", cancellable = true)
    private void setFood(Player player, CallbackInfo ci) {
        PlayerHealthData data = PlayerHealthData.of(player).orElse(null);
        if (data == null) return;

        foodLevel = (int) Mth.map(data.hunger(), -50, 120, 0, 20);
        exhaustionLevel = 0;
        saturationLevel = 0;
        ci.cancel();
    }
}
