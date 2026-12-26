//? if emi {
package io.github.suel_ki.uei.compat.emi;

import dev.emi.emi.api.recipe.EmiRecipe;
import dev.emi.emi.api.recipe.EmiRecipeCategory;
import dev.emi.emi.api.stack.EmiIngredient;
import dev.emi.emi.api.stack.EmiStack;
import dev.emi.emi.api.widget.Bounds;
import dev.emi.emi.api.widget.WidgetHolder;
import io.github.suel_ki.uei.client.render.EnchantmentUIRenderer;
import io.github.suel_ki.uei.client.scroll.EnchantmentScrollContent;
import io.github.suel_ki.uei.compat.emi.widget.EmiEnchantmentScrollWidget;
import io.github.suel_ki.uei.compat.emi.widget.EmiScrollingTextWidget;
import io.github.suel_ki.uei.compat.emi.widget.ScrollSlotWidget;
import io.github.suel_ki.uei.config.Config;
import io.github.suel_ki.uei.ench.EnchantmentRecipeData;
//? if >=1.21 {
import net.minecraft.core.Holder;
//?}
import net.minecraft.resources.Identifier;
//? if >=1.21 {
import net.minecraft.world.item.Item;
//?}
import org.jetbrains.annotations.Nullable;

//? if >=1.21 {
import java.util.IdentityHashMap;
//?}
import java.util.List;
//? if >=1.21 {
import java.util.Map;
//?}
import java.util.stream.Stream;

public class EmiEnchantmentRecipe implements EmiRecipe {
    private final EnchantmentRecipeData recipe;
    private final Identifier id;

    private final List<EmiIngredient> inputs;
    private final List<EmiStack> outputs;
    private final List<EmiIngredient> applicableSlotIngredients;
    private final List<EmiIngredient> exclusiveEmiIngredients;

    public EnchantmentRecipeData data() {
        return recipe;
    }

    public EmiEnchantmentRecipe(Identifier id, EnchantmentRecipeData recipe) {
        this.recipe = recipe;
        this.id = id;

        //? if <=1.20.1 {
        /*List<EmiStack> applicableEmiStacks = recipe.applicableStacks().stream()
                .map(EmiStack::of)
                .toList();
        *///?} else {
        List<Holder<Item>> applicableHolders = recipe.applicableItems();
        List<EmiStack> applicableEmiStacks = applicableHolders.stream()
                .map(holder -> EmiStack.of(holder.value()))
                .toList();
        //?}

        this.exclusiveEmiIngredients = recipe.exclusiveStacks().stream()
                .map(list -> EmiIngredient.of(list.stream().map(EmiStack::of).toList()))
                .toList();

        if (Config.get().lookupEnchantmentsByItem) {
            this.inputs = Stream.concat(
                    exclusiveEmiIngredients.stream(),
                    applicableEmiStacks.stream().<EmiIngredient>map(s -> s)
            ).toList();
        } else {
            this.inputs = exclusiveEmiIngredients;
        }

        this.outputs = recipe.allLevelBooks().stream().map(EmiStack::of).toList();

        //? if >=1.21 {
        Map<Item, EmiStack> itemToEmi = new IdentityHashMap<>();
        for (int i = 0; i < applicableHolders.size(); i++) {
            itemToEmi.put(applicableHolders.get(i).value(), applicableEmiStacks.get(i));
        }

        this.applicableSlotIngredients = EnchantmentScrollContent.batchApplicableItems(recipe).stream()
                .map(batch -> EmiIngredient.of(batch.stream()
                        .map(stack -> itemToEmi.getOrDefault(stack.getItem(), EmiStack.of(stack)))
                        .toList()))
                .toList();
        //?} else {
        /*this.applicableSlotIngredients = EnchantmentScrollContent.batchApplicableItems(recipe).stream()
                .map(batch -> EmiIngredient.of(batch.stream()
                        .map(EmiStack::of)
                        .toList()))
                .toList();
        *///?}
    }

    @Override
    public EmiRecipeCategory getCategory() {
        return EMIPlugin.ENCHANTMENT_CATEGORY;
    }

    @Override
    public @Nullable Identifier getId() {
        return id;
    }

    @Override
    public List<EmiIngredient> getInputs() {
        return inputs;
    }

    @Override
    public List<EmiStack> getOutputs() {
        return outputs;
    }

    @Override
    public int getDisplayWidth() {
        return EnchantmentUIRenderer.PANEL_WIDTH;
    }

    @Override
    public int getDisplayHeight() {
        return EnchantmentUIRenderer.PANEL_HEIGHT;
    }

    @Override
    public void addWidgets(WidgetHolder widgets) {
        widgets.addDrawable(0, EnchantmentUIRenderer.UPPER_HEIGHT,
                getDisplayWidth(), 1,
                (g, mouseX, mouseY, delta) -> g.fill(0, 0, getDisplayWidth(), 1, 0xFF555555));

        widgets.add(new EmiScrollingTextWidget(recipe.localizedName().copy(),
                EnchantmentUIRenderer.NAME_X, EnchantmentUIRenderer.NAME_Y,
                EnchantmentUIRenderer.PANEL_WIDTH - EnchantmentUIRenderer.PADDING, true,
                EnchantmentScrollContent.nameTooltip(recipe)));
        widgets.add(new EmiScrollingTextWidget(recipe.modName().copy(),
                EnchantmentUIRenderer.MOD_NAME_X, EnchantmentUIRenderer.MOD_NAME_Y,
                EnchantmentUIRenderer.PANEL_WIDTH - EnchantmentUIRenderer.PADDING));

        //? if >=26 {
        widgets.addSlot(EmiStack.of(recipe.enchantedBook()),
                        EnchantmentUIRenderer.SLOT_X, EnchantmentUIRenderer.SLOT_Y)
                .recipeContext(this);
        //?} else {
        /*widgets.addSlot(EmiIngredient.of(this.outputs),
                        EnchantmentUIRenderer.SLOT_X, EnchantmentUIRenderer.SLOT_Y)
                .recipeContext(this);
        *///?}

        int lowerX = 0;
        int lowerY = EnchantmentUIRenderer.LOWER_START_Y;
        int lowerW = getDisplayWidth();
        int lowerH = Math.max(1, Math.min(getDisplayHeight(), widgets.getHeight()) - lowerY);

        int aspacing = EnchantmentUIRenderer.APPLICABLE_SLOT_SPACING;
        int sbWidth = EnchantmentScrollContent.TRACK_WIDTH;
        int slotsPerRow = EnchantmentScrollContent.applicableSlotsPerRow(lowerW, sbWidth);
        int batchCount = applicableSlotIngredients.size();

        EmiEnchantmentScrollWidget scrollWidget = new EmiEnchantmentScrollWidget(recipe, lowerX, lowerY, lowerW, lowerH,
                batchCount, slotsPerRow);
        Bounds scrollArea = scrollWidget.getBounds();

        widgets.add(scrollWidget);

        EnchantmentScrollContent.LayoutMetrics metrics = scrollWidget.getLayoutMetrics();

        int aiy = metrics.getAppliesToSlotsY();
        if (aiy != -1) {
            for (int i = 0; i < batchCount; i++) {
                int col = i % slotsPerRow;
                int row = i / slotsPerRow;
                int sx = lowerX + EnchantmentUIRenderer.PADDING + col * aspacing;
                int sy = lowerY + aiy + row * aspacing;

                widgets.add(new ScrollSlotWidget(applicableSlotIngredients.get(i), sx, sy,
                        scrollWidget.scrollAmountSupplier(), scrollArea));
            }
        }

        int exclusiveCount = recipe.exclusiveStacks().size();
        if (exclusiveCount > 0) {
            int ciy = metrics.getExclusiveSlotsY();
            if (ciy != -1) {
                int spacing = EnchantmentUIRenderer.EXCLUSIVE_SLOT_SPACING;
                int exclusiveSlotsPerRow = EnchantmentScrollContent.exclusiveSlotsPerRow(lowerW, sbWidth);

                for (int i = 0; i < exclusiveCount; i++) {
                    int col = i % exclusiveSlotsPerRow;
                    int row = i / exclusiveSlotsPerRow;
                    int sx = lowerX + EnchantmentUIRenderer.PADDING + col * spacing;
                    int sy = lowerY + ciy + row * spacing;

                    widgets.add(new ScrollSlotWidget(exclusiveEmiIngredients.get(i), sx, sy,
                            scrollWidget.scrollAmountSupplier(), scrollArea));
                }
            }
        }
    }
}
//?}
