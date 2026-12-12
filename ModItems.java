package net.arcanesurvival;

import net.minecraft.component.type.FoodComponent;
import net.minecraft.item.Item;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.registry.RegistryKey;
import net.minecraft.registry.RegistryKeys;
import net.minecraft.util.Identifier;

import java.util.function.Function;

public class ModItems {
    public static Item MANA_CRYSTAL;
    public static Item FIRE_STAFF;
    public static Item ICE_STAFF;
    public static Item LIGHTNING_STAFF;
    public static Item WIND_STAFF;
    public static Item HEAL_STAFF;
    public static Item MEDKIT;
    public static Item ENERGY_RATION;

    public static void init() {
        MANA_CRYSTAL = register("mana_crystal", Item::new, new Item.Settings());

        FIRE_STAFF = register("fire_staff",
                s -> new StaffItem(s, StaffItem.Kind.FIRE, 20), new Item.Settings().maxDamage(250));
        ICE_STAFF = register("ice_staff",
                s -> new StaffItem(s, StaffItem.Kind.ICE, 30), new Item.Settings().maxDamage(250));
        LIGHTNING_STAFF = register("lightning_staff",
                s -> new StaffItem(s, StaffItem.Kind.LIGHTNING, 60), new Item.Settings().maxDamage(150));
        WIND_STAFF = register("wind_staff",
                s -> new StaffItem(s, StaffItem.Kind.WIND, 40), new Item.Settings().maxDamage(200));
        HEAL_STAFF = register("heal_staff",
                s -> new StaffItem(s, StaffItem.Kind.HEAL, 100), new Item.Settings().maxDamage(120));

        MEDKIT = register("medkit", MedkitItem::new, new Item.Settings().maxCount(8));
        ENERGY_RATION = register("energy_ration", Item::new, new Item.Settings()
                .food(new FoodComponent.Builder().nutrition(8).saturationModifier(0.9f).build()));
    }

    private static Item register(String name, Function<Item.Settings, Item> factory, Item.Settings settings) {
        Identifier id = ArcaneSurvival.id(name);
        RegistryKey<Item> key = RegistryKey.of(RegistryKeys.ITEM, id);
        return Registry.register(Registries.ITEM, key, factory.apply(settings.registryKey(key)));
    }
}
