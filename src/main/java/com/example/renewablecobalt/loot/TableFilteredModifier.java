package com.example.renewablecobalt.loot;

import java.util.List;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.level.storage.loot.predicates.LootItemCondition;
import net.minecraftforge.common.loot.LootModifier;

/** Base class: only acts when the loot table being rolled is one of {@code tables}. */
public abstract class TableFilteredModifier extends LootModifier {
    protected final List<ResourceLocation> tables;

    protected TableFilteredModifier(LootItemCondition[] conditions, List<ResourceLocation> tables) {
        super(conditions);
        this.tables = tables;
    }

    protected boolean appliesTo(LootContext ctx) {
        return tables.contains(ctx.getQueriedLootTableId());
    }
}
