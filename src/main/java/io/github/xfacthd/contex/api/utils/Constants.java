package io.github.xfacthd.contex.api.utils;

import com.mojang.serialization.MapCodec;
import io.github.xfacthd.contex.api.type.ConnectionPredicate;
import io.github.xfacthd.contex.api.type.TextureStrategy;
import io.github.xfacthd.contex.api.type.TextureType;
import net.minecraft.client.core.registries.ClientRegistries;
import net.minecraft.core.Direction;
import net.minecraft.core.Registry;
import net.minecraft.resources.ResourceKey;

import java.util.EnumSet;

public final class Constants {
    public static final String MOD_ID = "contex";
    public static final EnumSet<Direction> DIRECTIONS = EnumSet.allOf(Direction.class);
    public static final EnumSet<Direction> HORIZONTAL_DIRECTIONS = EnumSet.range(Direction.NORTH, Direction.EAST);

    public static final class Registries {
        public static final ResourceKey<Registry<TextureType>> TEXTURE_TYPE = create("texture_type");
        public static final ResourceKey<Registry<MapCodec<? extends ConnectionPredicate>>> CONNECTION_PREDICATE = create("connection_predicate");
        public static final ResourceKey<Registry<TextureStrategy>> TEXTURE_STRATEGY = create("texture_strategy");

        private static <T> ResourceKey<Registry<T>> create(String name) {
            return ResourceKey.createRegistryKey(ClientRegistries.ROOT_REGISTRY_NAME, Utils.id(name));
        }

        private Registries() { }
    }

    private Constants() { }
}
