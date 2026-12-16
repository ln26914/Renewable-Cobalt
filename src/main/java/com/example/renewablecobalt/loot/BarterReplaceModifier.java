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
import net.minecraftforge.common.loot.IGlobalLootModifier;
import net.minecraftforge.registries.ForgeRegistries;

/**
 * Makes our items behave like extra entries of the piglin bartering table: with probability
 * {@code replace_chance} the vanilla result is replaced by one weighted pick from {@code entries}.
 * (Vanilla's table has a total weight of roughly 460, so replace_chance 0.048 ~= "weight 22".)
 */
public class BarterReplaceModifier extends TableFilteredModifier {
    public record Entry(ResourceLocation item, int min, int max, int weight) {
        public static final Codec<Entry> CODEC = RecordCodecBuilder.create(i -> i.group(
                ResourceLocation.CODEC.fieldOf("item").forGetter(Entry::item),
                Codec.INT.fieldOf("min").forGetter(Entry::min),
                Codec.INT.fieldOf("max").forGetter(Entry::max),
                Codec.INT.fieldOf("weight").forGetter(Entry::weight)
        ).apply(i, Entry::new));
    }

    public static final Supplier<Codec<BarterReplaceModifier>> CODEC = Suppliers.memoize(() ->
            RecordCodecBuilder.create(inst -> codecStart(inst).and(inst.group(
                    ResourceLocation.CODEC.listOf().fieldOf("tables").forGetter(m -> m.tables),
                    Codec.floatRange(0f, 1f).fieldOf("replace_chance").forGetter(m -> m.replaceChance),
                    Entry.CODEC.listOf().fieldOf("entries").forGetter(m -> m.entries)
            )).apply(inst, BarterReplaceModifier::new)));

    private final float replaceChance;
    private final List<Entry> entries;

    public BarterReplaceModifier(LootItemCondition[] conditions, List<ResourceLocation> tables,
                                 float replaceChance, List<Entry> entries) {
        super(conditions, tables);
        this.replaceChance = replaceChance;
        this.entries = entries;
    }

    @Override
    protected ObjectArrayList<ItemStack> doApply(ObjectArrayList<ItemStack> loot, LootContext ctx) {
        if (!appliesTo(ctx)) return loot;
        RandomSource rand = ctx.getRandom();
        if (rand.nextFloat() >= replaceChance) return loot;
        int total = entries.stream().mapToInt(Entry::weight).sum();
        if (total <= 0) return loot;
        int roll = rand.nextInt(total);
        for (Entry e : entries) {
            roll -= e.weight();
            if (roll < 0) {
                if (!ForgeRegistries.ITEMS.containsKey(e.item())) return loot;
                Item item = ForgeRegistries.ITEMS.getValue(e.item());
                int count = e.min() + (e.max() > e.min() ? rand.nextInt(e.max() - e.min() + 1) : 0);
                loot.clear();
                loot.add(new ItemStack(item, count));
                return loot;
            }
        }
        return loot;
    }

    @Override
    public Codec<? extends IGlobalLootModifier> codec() {
        return CODEC.get();
    }
}
