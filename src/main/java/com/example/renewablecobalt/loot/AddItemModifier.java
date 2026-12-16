package com.example.renewablecobalt.loot;

import com.google.common.base.Suppliers;
import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import it.unimi.dsi.fastutil.objects.ObjectArrayList;
import java.util.List;
import java.util.function.Supplier;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.level.storage.loot.predicates.LootItemCondition;
import net.minecraftforge.registries.ForgeRegistries;

/** With probability {@code chance}, adds min..max of {@code item} to the chest. Unknown items are skipped. */
public class AddItemModifier extends TableFilteredModifier {
    public static final Supplier<Codec<AddItemModifier>> CODEC = Suppliers.memoize(() ->
            RecordCodecBuilder.create(inst -> codecStart(inst).and(inst.group(
                    ResourceLocation.CODEC.listOf().fieldOf("tables").forGetter(m -> m.tables),
                    ResourceLocation.CODEC.fieldOf("item").forGetter(m -> m.item),
                    Codec.INT.fieldOf("min").forGetter(m -> m.min),
                    Codec.INT.fieldOf("max").forGetter(m -> m.max),
                    Codec.floatRange(0f, 1f).fieldOf("chance").forGetter(m -> m.chance)
            )).apply(inst, AddItemModifier::new)));

    private final ResourceLocation item;
    private final int min, max;
    private final float chance;

    public AddItemModifier(LootItemCondition[] conditions, List<ResourceLocation> tables,
                           ResourceLocation item, int min, int max, float chance) {
        super(conditions, tables);
        this.item = item; this.min = min; this.max = max; this.chance = chance;
    }

    @Override
    protected ObjectArrayList<ItemStack> doApply(ObjectArrayList<ItemStack> loot, LootContext ctx) {
        if (!appliesTo(ctx)) return loot;
        RandomSource rand = ctx.getRandom();
        if (rand.nextFloat() >= chance) return loot;
        if (!ForgeRegistries.ITEMS.containsKey(item)) return loot;
        Item it = ForgeRegistries.ITEMS.getValue(item);
        int count = min + (max > min ? rand.nextInt(max - min + 1) : 0);
        loot.add(new ItemStack(it, Math.min(count, it.getMaxStackSize())));
        return loot;
    }

    @Override
    public Codec<? extends net.minecraftforge.common.loot.IGlobalLootModifier> codec() {
        return CODEC.get();
    }
}
