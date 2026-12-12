package net.reentityoutliner.util;

import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.EntityType;

import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

public class Registries {

    // Entity Ban list (without glowing) without hitbox
    private static final Set<String> BANNED_ENTITY_PATHS = Set.of(
            "marker",
            "ominous_item_spawner"
    );

    //Entity without glowing but can display a hitbox
    private static final Set<String> ENTITY_WITHOUT_GLOWING_PATHS = Set.of(
            "experience_orb",
            "lightning_bolt",
            "area_effect_cloud",
            "interaction",
            "text_display",
            "breeze_wind_charge",
            "wind_charge"
    );

    private static boolean isBanned(Identifier id) {
        return id == null || BANNED_ENTITY_PATHS.contains(id.getPath());
    }

    public static boolean HasNoGlowing(Identifier id) {
        return id != null && ENTITY_WITHOUT_GLOWING_PATHS.contains(id.getPath());
    }

    public static List<EntityType<?>> getAllEntityTypes() {
        return BuiltInRegistries.ENTITY_TYPE.stream()
                .filter(type -> !isBanned(BuiltInRegistries.ENTITY_TYPE.getKey(type)))
                .collect(Collectors.toList());
    }
}
