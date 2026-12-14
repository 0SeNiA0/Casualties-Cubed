package net.zaharenko424.casualties_cubed.criterion;

import net.minecraft.advancements.critereon.PlayerPredicate;

public interface PlayerPredicateExt {
    
    static PlayerPredicate ccu$healthData(PlayerPredicate predicate, HealthDataPredicate healthDataPredicate) {
        ((PlayerPredicateExt)predicate).ccu$healthData(healthDataPredicate);
        return predicate;
    }

    void ccu$healthData(HealthDataPredicate healthDataPredicate);
}
