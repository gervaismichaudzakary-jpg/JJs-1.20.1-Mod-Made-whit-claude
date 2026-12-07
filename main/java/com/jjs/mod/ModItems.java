package com.jjs.mod;

import com.jjs.mod.item.CursedTomeItem;
import com.jjs.mod.item.JJSWeapon;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.item.Tiers;
import net.minecraftforge.event.BuildCreativeModeTabContentsEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

@Mod.EventBusSubscriber(modid = JJSMod.MODID, bus = Mod.EventBusSubscriber.Bus.MOD)
public final class ModItems {
    public static final DeferredRegister<Item> ITEMS = DeferredRegister.create(ForgeRegistries.ITEMS, JJSMod.MODID);

    public static final RegistryObject<Item> TOME = ITEMS.register("cursed_tome",
            () -> new CursedTomeItem(new Item.Properties().stacksTo(1).rarity(Rarity.EPIC)));

    public static final RegistryObject<Item> INVERTED_SPEAR = ITEMS.register("inverted_spear",
            () -> new JJSWeapon(JJSWeapon.Kind.SPEAR, Tiers.NETHERITE, 3, -2.0f,
                    new Item.Properties().rarity(Rarity.EPIC).fireResistant()));

    public static final RegistryObject<Item> SPLIT_SOUL_KATANA = ITEMS.register("split_soul_katana",
            () -> new JJSWeapon(JJSWeapon.Kind.KATANA, Tiers.NETHERITE, 2, -1.8f,
                    new Item.Properties().rarity(Rarity.EPIC).fireResistant()));

    public static final RegistryObject<Item> PLAYFUL_CLOUD = ITEMS.register("playful_cloud",
            () -> new JJSWeapon(JJSWeapon.Kind.CLOUD, Tiers.NETHERITE, 5, -2.8f,
                    new Item.Properties().rarity(Rarity.EPIC).fireResistant()));

    @SubscribeEvent
    public static void onTabs(BuildCreativeModeTabContentsEvent e) {
        if (e.getTabKey() == CreativeModeTabs.COMBAT) {
            e.accept(INVERTED_SPEAR);
            e.accept(SPLIT_SOUL_KATANA);
            e.accept(PLAYFUL_CLOUD);
        }
        if (e.getTabKey() == CreativeModeTabs.TOOLS_AND_UTILITIES) {
            e.accept(TOME);
        }
    }

    private ModItems() {}
}
