package com.example.renewablecobalt;

import net.minecraft.world.item.Item;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;

/** Holds only the BlockItems for this mod's blocks. Cobalt shards come from Tinkers' Construct. */
public class ModItems {
    public static final DeferredRegister<Item> ITEMS =
            DeferredRegister.create(ForgeRegistries.ITEMS, RenewableCobalt.MODID);
}
