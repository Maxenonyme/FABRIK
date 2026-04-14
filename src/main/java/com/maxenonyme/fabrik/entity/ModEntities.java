package com.maxenonyme.fabrik.entity;

import com.maxenonyme.fabrik.Fabrik;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public class ModEntities {

    public static final DeferredRegister<EntityType<?>> ENTITY_TYPES = DeferredRegister.create(Registries.ENTITY_TYPE,
            Fabrik.MODID);

    public static final DeferredHolder<EntityType<?>, EntityType<TestMobEntity>> TEST_MOB = ENTITY_TYPES
            .register("test_mob", () -> EntityType.Builder.<TestMobEntity>of(TestMobEntity::new, MobCategory.CREATURE)
                    .sized(0.9f, 1.75f)
                    .clientTrackingRange(10)
                    .build("test_mob"));

    public static void register(IEventBus modEventBus) {
        ENTITY_TYPES.register(modEventBus);
    }
}
