package io.github.xfacthd.contex.client.data;

import com.mojang.serialization.MapCodec;
import io.github.xfacthd.contex.api.type.ConnectionPredicate;
import io.github.xfacthd.contex.api.type.TextureStrategy;
import io.github.xfacthd.contex.api.type.TextureType;
import io.github.xfacthd.contex.api.utils.Constants;
import net.minecraft.core.Registry;
import net.minecraft.resources.ResourceKey;
import net.neoforged.neoforge.registries.RegistryBuilder;

public final class Registries {
    public static final Registry<TextureType> TEXTURE_TYPE = registry(Constants.Registries.TEXTURE_TYPE);
    public static final Registry<MapCodec<? extends ConnectionPredicate>> CONNECTION_PREDICATE = registry(Constants.Registries.CONNECTION_PREDICATE);
    public static final Registry<TextureStrategy> TEXTURE_STRATEGY = registry(Constants.Registries.TEXTURE_STRATEGY);

    private static <T> Registry<T> registry(ResourceKey<Registry<T>> key) {
        return new RegistryBuilder<>(key).create();
    }

    private Registries() { }
}
