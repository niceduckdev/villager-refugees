package dev.niceduck.villager_refugees;

import com.mojang.serialization.Codec;
import dev.niceduck.villager_refugees.items.Refugee;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.client.item.v1.ItemTooltipCallback;
import net.minecraft.ChatFormatting;
import net.minecraft.core.Holder;
import net.minecraft.core.Registry;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.TextColor;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.entity.npc.villager.VillagerType;
import net.minecraft.world.item.Item;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class VillagerRefugees implements ModInitializer {
	public static final String MOD_ID = "villager-refugees";

    public static final ResourceKey<Item> VILLAGER_REFUGEE_KEY = ResourceKey.create(
            Registries.ITEM, Identifier.fromNamespaceAndPath(MOD_ID, "refugee"));

    public static final Item VILLAGER_REFUGEE = Registry.register(
            BuiltInRegistries.ITEM, VILLAGER_REFUGEE_KEY,
            new Refugee(new Item.Properties()
                    .setId(VILLAGER_REFUGEE_KEY)
                    .stacksTo(1)));

    @Override
    public void onInitialize() {
        ItemTooltipCallback.EVENT.register((stack, context, flag, lines) -> {
            if (!stack.is(VILLAGER_REFUGEE)) return;

            Holder<VillagerType> variant = stack.get(DataComponents.VILLAGER_VARIANT);
            if (variant == null) return;

            variant.unwrapKey().ifPresent(key -> lines.add(
                    Component.translatable("tooltip.villager-refugees.variant." + key.identifier().getPath()).withColor(TextColor.GRAY)));
        });
    }
}
