package com.example.renewablecobalt;

import com.example.renewablecobalt.loot.ModLootModifiers;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;

@Mod(RenewableCobalt.MODID)
public class RenewableCobalt {
    public static final String MODID = "renewable_cobalt";

    public RenewableCobalt() {
        IEventBus bus = FMLJavaModLoadingContext.get().getModEventBus();
        ModBlocks.BLOCKS.register(bus);
        ModItems.ITEMS.register(bus);
        ModCreativeTabs.TABS.register(bus);
        ModLootModifiers.SERIALIZERS.register(bus);
    }
}
