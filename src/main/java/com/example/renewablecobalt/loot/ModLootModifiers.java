package com.example.renewablecobalt.loot;

import com.example.renewablecobalt.RenewableCobalt;
import com.mojang.serialization.Codec;
import net.minecraftforge.common.loot.IGlobalLootModifier;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;

public class ModLootModifiers {
    public static final DeferredRegister<Codec<? extends IGlobalLootModifier>> SERIALIZERS =
            DeferredRegister.create(ForgeRegistries.Keys.GLOBAL_LOOT_MODIFIER_SERIALIZERS, RenewableCobalt.MODID);

    static {
        SERIALIZERS.register("add_item", AddItemModifier.CODEC);
        SERIALIZERS.register("add_parts", AddPartsModifier.CODEC);
        SERIALIZERS.register("barter_replace", BarterReplaceModifier.CODEC);
    }
}
