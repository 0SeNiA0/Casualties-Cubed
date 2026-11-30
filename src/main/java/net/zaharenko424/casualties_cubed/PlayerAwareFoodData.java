package net.zaharenko424.casualties_cubed;

import net.minecraft.world.entity.player.Player;
import net.minecraft.world.food.FoodData;

public interface PlayerAwareFoodData {

    static void ccu$setPlayer(FoodData data, Player player) {
        ((PlayerAwareFoodData)data).ccu$setPlayer(player);
    }

    void ccu$setPlayer(Player player);
}
