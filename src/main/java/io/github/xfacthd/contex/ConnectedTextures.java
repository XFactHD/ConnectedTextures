package io.github.xfacthd.contex;

import com.mojang.serialization.MapCodec;
import io.github.xfacthd.contex.api.texture.ConTexSpriteSource;
import io.github.xfacthd.contex.api.type.ConnectionPredicate;
import io.github.xfacthd.contex.api.type.TextureStrategy;
import io.github.xfacthd.contex.api.type.TextureType;
import io.github.xfacthd.contex.api.utils.Constants;
import io.github.xfacthd.contex.api.utils.Utils;
import io.github.xfacthd.contex.client.compat.CompatHandler;
import io.github.xfacthd.contex.client.data.Registries;
import io.github.xfacthd.contex.client.model.ConTexBlockModelDefinition;
import io.github.xfacthd.contex.client.predicate.MatchBlockPredicate;
import io.github.xfacthd.contex.client.predicate.MatchStatePredicate;
import io.github.xfacthd.contex.client.predicate.MatchTagPredicate;
import io.github.xfacthd.contex.client.predicate.SameBlockPredicate;
import io.github.xfacthd.contex.client.predicate.SameStatePredicate;
import io.github.xfacthd.contex.client.strategy.CompactTextureStrategy;
import io.github.xfacthd.contex.client.strategy.FullTextureStrategy;
import io.github.xfacthd.contex.client.type.FullCarpetTextureType;
import io.github.xfacthd.contex.client.type.FullTextureType;
import io.github.xfacthd.contex.client.type.OmniPillarTextureType;
import io.github.xfacthd.contex.client.type.PillarTextureType;
import io.github.xfacthd.contex.client.type.RotatingPillarTextureType;
import io.github.xfacthd.contex.client.type.SimpleCarpetTextureType;
import io.github.xfacthd.contex.client.type.SimpleTextureType;
import io.github.xfacthd.contex.client.util.ConTexCommand;
import net.minecraft.client.core.registries.ClientRegistries;
import net.minecraft.client.renderer.texture.atlas.SpriteSource;
import net.minecraft.core.Direction;
import net.minecraft.core.Registry;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.packs.PackType;
import net.minecraft.server.packs.repository.Pack;
import net.minecraft.server.packs.repository.PackSource;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.loading.FMLLoader;
import net.neoforged.neoforge.client.event.RegisterClientCommandsEvent;
import net.neoforged.neoforge.client.model.block.CustomBlockModelDefinition;
import net.neoforged.neoforge.client.registries.NeoForgeClientRegistries;
import net.neoforged.neoforge.client.registries.NewClientRegistryEvent;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.AddPackFindersEvent;
import net.neoforged.neoforge.registries.DeferredRegister;

@Mod(value = Constants.MOD_ID, dist = Dist.CLIENT)
@SuppressWarnings("UtilityClassWithPublicConstructor")
public final class ConnectedTextures {
    public static final Identifier BUILTIN_RP_ID = Utils.id("builtin_glass_ct");
    public static final Component BUILTIN_RP_DESC = Component.literal("ConTex Built-In Connected Glass");
    private static final DeferredRegister<MapCodec<? extends SpriteSource>> SPRITE_SOURCES = register(ClientRegistries.SPRITE_SOURCE_TYPE);
    private static final DeferredRegister<MapCodec<? extends CustomBlockModelDefinition>> BLOCK_STATE_MODEL_DISPATCHERS = register(NeoForgeClientRegistries.Keys.BLOCK_STATE_MODEL_DISPATCHER_TYPE);
    private static final DeferredRegister<TextureType> TEXTURE_TYPES = register(Constants.Registries.TEXTURE_TYPE);
    private static final DeferredRegister<MapCodec<? extends ConnectionPredicate>> CONNECTION_PREDICATES = register(Constants.Registries.CONNECTION_PREDICATE);
    private static final DeferredRegister<TextureStrategy> TEXTURE_STRATEGIES = register(Constants.Registries.TEXTURE_STRATEGY);

    public ConnectedTextures(IEventBus modBus) {
        SPRITE_SOURCES.register(modBus);
        BLOCK_STATE_MODEL_DISPATCHERS.register(modBus);
        TEXTURE_TYPES.register(modBus);
        CONNECTION_PREDICATES.register(modBus);
        TEXTURE_STRATEGIES.register(modBus);

        modBus.addListener(ConnectedTextures::onRegisterRegistries);
        modBus.addListener(ConnectedTextures::onAddPackFinders);

        NeoForge.EVENT_BUS.addListener(ConnectedTextures::onRegisterClientCommands);

        CompatHandler.init(modBus);
    }

    static {
        SPRITE_SOURCES.register("ctm", () -> ConTexSpriteSource.CODEC);

        BLOCK_STATE_MODEL_DISPATCHERS.register("definition", () -> ConTexBlockModelDefinition.CODEC);

        TEXTURE_TYPES.register("simple", () -> SimpleTextureType.INSTANCE);
        TEXTURE_TYPES.register("full", () -> FullTextureType.INSTANCE);
        TEXTURE_TYPES.register("pillar_x", () -> PillarTextureType.X);
        TEXTURE_TYPES.register("pillar_y", () -> PillarTextureType.Y);
        TEXTURE_TYPES.register("pillar_z", () -> PillarTextureType.Z);
        TEXTURE_TYPES.register("pillar_rot_x", () -> RotatingPillarTextureType.X);
        TEXTURE_TYPES.register("pillar_rot_y", () -> RotatingPillarTextureType.Y);
        TEXTURE_TYPES.register("pillar_rot_z", () -> RotatingPillarTextureType.Z);
        TEXTURE_TYPES.register("pillar_omni", () -> OmniPillarTextureType.INSTANCE);
        TEXTURE_TYPES.register("carpet_simple", () -> SimpleCarpetTextureType.TYPES[Direction.DOWN.ordinal()]);
        TEXTURE_TYPES.register("carpet_simple_west", () -> SimpleCarpetTextureType.TYPES[Direction.WEST.ordinal()]);
        TEXTURE_TYPES.register("carpet_simple_east", () -> SimpleCarpetTextureType.TYPES[Direction.EAST.ordinal()]);
        TEXTURE_TYPES.register("carpet_simple_north", () -> SimpleCarpetTextureType.TYPES[Direction.NORTH.ordinal()]);
        TEXTURE_TYPES.register("carpet_simple_south", () -> SimpleCarpetTextureType.TYPES[Direction.SOUTH.ordinal()]);
        TEXTURE_TYPES.register("carpet_simple_up", () -> SimpleCarpetTextureType.TYPES[Direction.UP.ordinal()]);
        TEXTURE_TYPES.register("carpet_full", () -> FullCarpetTextureType.TYPES[Direction.DOWN.ordinal()]);
        TEXTURE_TYPES.register("carpet_full_west", () -> FullCarpetTextureType.TYPES[Direction.WEST.ordinal()]);
        TEXTURE_TYPES.register("carpet_full_east", () -> FullCarpetTextureType.TYPES[Direction.EAST.ordinal()]);
        TEXTURE_TYPES.register("carpet_full_north", () -> FullCarpetTextureType.TYPES[Direction.NORTH.ordinal()]);
        TEXTURE_TYPES.register("carpet_full_south", () -> FullCarpetTextureType.TYPES[Direction.SOUTH.ordinal()]);
        TEXTURE_TYPES.register("carpet_full_up", () -> FullCarpetTextureType.TYPES[Direction.UP.ordinal()]);

        CONNECTION_PREDICATES.register("same_block", () -> SameBlockPredicate.CODEC);
        CONNECTION_PREDICATES.register("same_state", () -> SameStatePredicate.CODEC);
        CONNECTION_PREDICATES.register("match_block", () -> MatchBlockPredicate.CODEC);
        CONNECTION_PREDICATES.register("match_state", () -> MatchStatePredicate.CODEC);
        CONNECTION_PREDICATES.register("match_tag", () -> MatchTagPredicate.CODEC);

        TEXTURE_STRATEGIES.register("compact", () -> CompactTextureStrategy.INSTANCE);
        TEXTURE_STRATEGIES.register("full", () -> FullTextureStrategy.INSTANCE);
    }

    private static void onRegisterRegistries(NewClientRegistryEvent event) {
        event.register(Registries.TEXTURE_TYPE);
        event.register(Registries.CONNECTION_PREDICATE);
        event.register(Registries.TEXTURE_STRATEGY);
    }

    private static void onAddPackFinders(AddPackFindersEvent event) {
        boolean forceEnable = !FMLLoader.getCurrent().isProduction() && Boolean.getBoolean("contex.force_builtin");
        event.addPackFinders(
                BUILTIN_RP_ID,
                PackType.CLIENT_RESOURCES,
                BUILTIN_RP_DESC,
                PackSource.DEFAULT,
                forceEnable,
                Pack.Position.TOP
        );
    }

    private static void onRegisterClientCommands(RegisterClientCommandsEvent event) {
        ConTexCommand.register(event.getDispatcher());
    }

    private static <T> DeferredRegister<T> register(ResourceKey<Registry<T>> key) {
        return DeferredRegister.create(key, Constants.MOD_ID);
    }
}
