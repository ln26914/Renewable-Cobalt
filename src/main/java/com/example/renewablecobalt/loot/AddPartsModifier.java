package com.example.renewablecobalt.loot;

import com.google.common.base.Suppliers;
import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import it.unimi.dsi.fastutil.objects.ObjectArrayList;
import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;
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
 * Adds {@code min_parts..max_parts} distinct Tinkers' Construct tool parts, made of {@code material}
 * (default tconstruct:cobalt), with probability {@code chance}.
 *
 * Candidates = every id in {@code parts} that exists in the registry (missing ids are silently skipped,
 * so you can list alternate spellings), plus - if {@code include_other_addon_parts} - every item outside
 * the tconstruct namespace that implements TC's IToolPart (found by reflection, so there's no hard
 * compile dependency on TC).
 */
public class AddPartsModifier extends TableFilteredModifier {
    public static final Supplier<Codec<AddPartsModifier>> CODEC = Suppliers.memoize(() ->
            RecordCodecBuilder.create(inst -> codecStart(inst).and(inst.group(
                    ResourceLocation.CODEC.listOf().fieldOf("tables").forGetter(m -> m.tables),
                    ResourceLocation.CODEC.listOf().optionalFieldOf("parts", List.of()).forGetter(m -> m.parts),
                    Codec.BOOL.optionalFieldOf("include_other_addon_parts", false).forGetter(m -> m.includeOthers),
                    Codec.floatRange(0f, 1f).fieldOf("chance").forGetter(m -> m.chance),
                    Codec.INT.fieldOf("min_parts").forGetter(m -> m.minParts),
                    Codec.INT.fieldOf("max_parts").forGetter(m -> m.maxParts),
                    ResourceLocation.CODEC.optionalFieldOf("material", new ResourceLocation("tconstruct", "cobalt"))
                            .forGetter(m -> m.material)
            )).apply(inst, AddPartsModifier::new)));

    private static final Class<?> TOOL_PART = findToolPartClass();

    private static Class<?> findToolPartClass() {
        try {
            return Class.forName("slimeknights.tconstruct.library.tools.part.IToolPart");
        } catch (ClassNotFoundException e) {
            return null;
        }
    }

    private final List<ResourceLocation> parts;
    private final boolean includeOthers;
    private final float chance;
    private final int minParts, maxParts;
    private final ResourceLocation material;
    private volatile List<Item> candidates;

    public AddPartsModifier(LootItemCondition[] conditions, List<ResourceLocation> tables,
                            List<ResourceLocation> parts, boolean includeOthers, float chance,
                            int minParts, int maxParts, ResourceLocation material) {
        super(conditions, tables);
        this.parts = parts; this.includeOthers = includeOthers; this.chance = chance;
        this.minParts = minParts; this.maxParts = maxParts; this.material = material;
    }

    private List<Item> candidates() {
        List<Item> c = candidates;
        if (c == null) {
            Set<Item> set = new LinkedHashSet<>();
            for (ResourceLocation id : parts) {
                if (ForgeRegistries.ITEMS.containsKey(id)) set.add(ForgeRegistries.ITEMS.getValue(id));
            }
            if (includeOthers && TOOL_PART != null) {
                for (Item item : ForgeRegistries.ITEMS) {
                    ResourceLocation key = ForgeRegistries.ITEMS.getKey(item);
                    if (key != null && !"tconstruct".equals(key.getNamespace()) && TOOL_PART.isInstance(item)) {
                        set.add(item);
                    }
                }
            }
            candidates = c = new ArrayList<>(set);
        }
        return c;
    }

    @Override
    protected ObjectArrayList<ItemStack> doApply(ObjectArrayList<ItemStack> loot, LootContext ctx) {
        if (!appliesTo(ctx)) return loot;
        RandomSource rand = ctx.getRandom();
        if (rand.nextFloat() >= chance) return loot;
        List<Item> pool = new ArrayList<>(candidates());
        if (pool.isEmpty()) return loot;
        int n = Math.min(pool.size(), minParts + (maxParts > minParts ? rand.nextInt(maxParts - minParts + 1) : 0));
        // partial Fisher-Yates using the loot RNG so results are seed-reproducible
        for (int i = pool.size() - 1; i > 0; i--) Collections.swap(pool, i, rand.nextInt(i + 1));
        for (int i = 0; i < n; i++) {
            ItemStack stack = new ItemStack(pool.get(i));
            stack.getOrCreateTag().putString("Material", material.toString());
            loot.add(stack);
        }
        return loot;
    }

    @Override
    public Codec<? extends IGlobalLootModifier> codec() {
        return CODEC.get();
    }
}
