package de.visualdatasize;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.command.v1.ClientCommandManager;
import net.fabricmc.fabric.api.client.item.v1.ItemTooltipCallback;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.network.chat.Style;
import net.minecraft.network.chat.TextComponent;

public final class VisualDataSizeClient implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        registerTooltip();
        registerCommands();
    }

    private static void registerTooltip() {
        ItemTooltipCallback.EVENT.register((stack, flag, lines) -> {
            if (!ModConfig.enabled || stack.isEmpty() || !flag.isAdvanced()) {
                return;
            }

            try {
                ItemSizeCalculator.Result result = ItemSizeCalculator.measure(
                        stack, ModConfig.showSlotSize, ModConfig.showTagCount);

                StringBuilder sizeLine = new StringBuilder("Size: ");
                sizeLine.append(ItemSizeCalculator.format(result.dataBytes()));
                if (ModConfig.showTagCount) {
                    sizeLine.append("  |  Tags: ").append(result.tagCount());
                }

                lines.add(styled(new TextComponent(sizeLine.toString())));
                if (ModConfig.showSlotSize) {
                    lines.add(styled(new TextComponent(
                            "Slot: " + ItemSizeCalculator.format(result.slotBytes()))));
                }
            } catch (Exception e) {
                lines.add(styled(new TextComponent("Size: unavailable")));
            }
        });
    }

    private static Component styled(MutableComponent component) {
        component.setStyle(Style.EMPTY.withColor(ChatFormatting.DARK_GRAY));
        return component;
    }

    private static void registerCommands() {
        ClientCommandManager.DISPATCHER.register(
                ClientCommandManager.literal("visualdatasize")
                        .then(ClientCommandManager.literal("toggle").executes(context -> {
                            ModConfig.enabled = !ModConfig.enabled;
                            ModConfig.save();
                            context.getSource().sendFeedback(new TextComponent(
                                    "VisualDataSize " + (ModConfig.enabled ? "enabled" : "disabled")));
                            return 1;
                        }))
                        .then(ClientCommandManager.literal("slot").executes(context -> {
                            ModConfig.showSlotSize = !ModConfig.showSlotSize;
                            ModConfig.save();
                            context.getSource().sendFeedback(new TextComponent(
                                    "Slot size " + (ModConfig.showSlotSize ? "shown" : "hidden")));
                            return 1;
                        }))
                        .then(ClientCommandManager.literal("tags").executes(context -> {
                            ModConfig.showTagCount = !ModConfig.showTagCount;
                            ModConfig.save();
                            context.getSource().sendFeedback(new TextComponent(
                                    "Tag count " + (ModConfig.showTagCount ? "shown" : "hidden")));
                            return 1;
                        }))
                        .then(ClientCommandManager.literal("format")
                                .then(ClientCommandManager.literal("smart")
                                        .executes(context -> setFormat(context.getSource(), ModConfig.Format.SMART)))
                                .then(ClientCommandManager.literal("bytes")
                                        .executes(context -> setFormat(context.getSource(), ModConfig.Format.BYTES)))
                                .then(ClientCommandManager.literal("kib")
                                        .executes(context -> setFormat(context.getSource(), ModConfig.Format.KIB)))
                                .then(ClientCommandManager.literal("mib")
                                        .executes(context -> setFormat(context.getSource(), ModConfig.Format.MIB)))
                                .then(ClientCommandManager.literal("bits")
                                        .executes(context -> setFormat(context.getSource(), ModConfig.Format.BITS)))));
    }

    private static int setFormat(net.fabricmc.fabric.api.client.command.v1.FabricClientCommandSource source,
                                 ModConfig.Format format) {
        ModConfig.format = format;
        ModConfig.save();
        source.sendFeedback(new TextComponent(
                "VisualDataSize format: " + format.name().toLowerCase(java.util.Locale.ROOT)));
        return 1;
    }
}
