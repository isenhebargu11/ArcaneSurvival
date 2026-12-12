package net.arcanesurvival;

import net.fabricmc.fabric.api.itemgroup.v1.FabricItemGroup;
import net.minecraft.item.ItemGroup;
import net.minecraft.item.ItemStack;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.text.Text;

public class ModItemGroup {
    public static ItemGroup GROUP;

    public static void init() {
        GROUP = Registry.register(Registries.ITEM_GROUP, ArcaneSurvival.id("main"),
                FabricItemGroup.builder()
                        .icon(() -> new ItemStack(ModItems.MANA_CRYSTAL))
                        .displayName(Text.translatable("itemGroup.arcanesurvival.main"))
                        .entries((context, entries) -> {
                            entries.add(ModItems.FIRE_STAFF);
                            entries.add(ModItems.ICE_STAFF);
                            entries.add(ModItems.LIGHTNING_STAFF);
                            entries.add(ModItems.WIND_STAFF);
                            entries.add(ModItems.HEAL_STAFF);
                            entries.add(ModItems.MANA_CRYSTAL);
                            entries.add(ModBlocks.CRYSTAL_ORE);
                            entries.add(ModBlocks.CRYSTAL_BLOCK);
                            entries.add(ModItems.MEDKIT);
                            entries.add(ModItems.ENERGY_RATION);
                        })
                        .build());
    }
}
