package com.farco.tfc_structures;

import com.mojang.serialization.MapCodec;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderSet;
import net.minecraft.core.registries.Registries;
import net.minecraft.server.MinecraftServer;
import net.minecraft.tags.TagKey;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.levelgen.structure.Structure;
import net.neoforged.neoforge.common.world.ModifiableStructureInfo;
import net.neoforged.neoforge.common.world.StructureModifier;
import net.neoforged.neoforge.server.ServerLifecycleHooks;

public record TFCStructureModifier() implements StructureModifier {

    public static final MapCodec<TFCStructureModifier> CODEC = MapCodec.unit(TFCStructureModifier::new);

    @Override
    public void modify(Holder<Structure> structure, Phase phase, ModifiableStructureInfo.StructureInfo.Builder builder) {
        if (phase != Phase.MODIFY) return;
        if (TFCStructuresMod.worldgenConfig == null) return;

        var structureKey = structure.unwrapKey().orElse(null);
        if (structureKey == null) return;

        TagKey<Biome> biomeTag = TFCStructuresMod.worldgenConfig.getStructureTag(structureKey);
        if (biomeTag == null) return;

        MinecraftServer server = ServerLifecycleHooks.getCurrentServer();
        if (server == null) {
            TFCStructuresMod.LOGGER.error("TFCStructureModifier: no server when modifying {}", structureKey.location());
            return;
        }

        HolderSet.Named<Biome> biomes = server.registryAccess().lookupOrThrow(Registries.BIOME).get(biomeTag).orElse(null);
        if (biomes == null) {
            TFCStructuresMod.LOGGER.error("TFCStructureModifier: biome tag {} not found for {}", biomeTag, structureKey.location());
            return;
        }

        builder.getStructureSettings().setBiomes(biomes);
        TFCStructuresMod.LOGGER.debug("TFCStructureModifier: {} → {}", structureKey.location(), biomeTag);
    }

    @Override
    public MapCodec<? extends StructureModifier> codec() {
        return CODEC;
    }
}
