package com.maxenonyme.fabrik;

import com.maxenonyme.fabrik.entity.ModEntities;
import com.maxenonyme.fabrik.entity.TestMobEntity;
import net.neoforged.neoforge.event.entity.EntityAttributeCreationEvent;

/**
 * Common (both-sides) event listeners. Registered programmatically in Fabrik.java.
 */
public class CommonEvents {

    public static void onAttributeCreation(EntityAttributeCreationEvent event) {
        event.put(ModEntities.TEST_MOB.get(), TestMobEntity.createAttributes().build());
    }
}
