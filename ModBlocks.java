package net.arcanesurvival;

import net.minecraft.block.AbstractBlock;
import net.minecraft.block.Block;
import net.minecraft.block.ExperienceDroppingBlock;
import net.minecraft.block.MapColor;
import net.minecraft.item.BlockItem;
import net.minecraft.item.Item;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.registry.RegistryKey;
import net.minecraft.registry.RegistryKeys;
import net.minecraft.sound.BlockSoundGroup;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.intprovider.UniformIntProvider;

public class ModBlocks {
    public static Block CRYSTAL_ORE;
    public static Block CRYSTAL_BLOCK;

    public static void init() {
        CRYSTAL_ORE = register("crystal_ore", key -> new ExperienceDroppingBlock(
                UniformIntProvider.create(1, 4),
                AbstractBlock.Settings.create()
                        .mapColor(MapColor.STONE_GRAY)
                        .strength(3.0f, 3.0f)
                        .requiresTool()
                        .luminance(state -> 4)
                        .sounds(BlockSoundGroup.AMETHYST_BLOCK)
                        .registryKey(key)));

        CRYSTAL_BLOCK = register("crystal_block", key -> new Block(
                AbstractBlock.Settings.create()
                        .mapColor(MapColor.CYAN)
                        .strength(3.0f, 6.0f)
                        .requiresTool()
                        .luminance(state -> 8)
                        .sounds(BlockSoundGroup.AMETHYST_BLOCK)
                        .registryKey(key)));
    }

    private static Block register(String name, java.util.function.Function<RegistryKey<Block>, Block> factory) {
        Identifier id = ArcaneSurvival.id(name);
        RegistryKey<Block> blockKey = RegistryKey.of(RegistryKeys.BLOCK, id);
        RegistryKey<Item> itemKey = RegistryKey.of(RegistryKeys.ITEM, id);
        Block block = Registry.register(Registries.BLOCK, blockKey, factory.apply(blockKey));
        Registry.register(Registries.ITEM, itemKey, new BlockItem(block,
                new Item.Settings().registryKey(itemKey).useBlockPrefixedTranslationKey()));
        return block;
    }
}
