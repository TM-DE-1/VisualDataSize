package de.visualdatasize;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.command.v2.ClientCommandRegistrationCallback;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import net.fabricmc.fabric.api.client.item.v1.ItemTooltipCallback;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.Style;

import java.util.List;

public final class VisualDataSizeClient implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        ModConfig.load(FabricLoader.getInstance().getConfigDir());
        registerTooltip();
        registerCommands();
    }

    private static void registerTooltip() {
        ItemTooltipCallback.EVENT.register((stack, context, lines) -> {
            if (!ModConfig.enabled || stack.isEmpty() || !context.isAdvanced()) {
                return;
            }

            try {
                ItemSizeCalculator.Result result = ItemSizeCalculator.measure(
                        stack,
                        ModConfig.showSlotSize,
                        ModConfig.showTagCount
                );

                StringBuilder sizeLine = new StringBuilder();
                sizeLine.append("Size: ").append(ItemSizeCalculator.format(result.dataBytes()));

                if (ModConfig.showTagCount) {
                    sizeLine.append(" (Tags: ").append(result.tagCount()).append(")");
                }

                lines.add(Component.literal(sizeLine.toString()).withStyle(tooltipStyle()));

                if (ModConfig.showSlotSize) {
                    lines.add(Component.literal("Slot: " + result.slotBytes() + " B").withStyle(tooltipStyle()));
                }
            } catch (Exception e) {
                lines.add(Component.literal("Size: unavailable").withStyle(tooltipStyle()));
            }
        });
    }

    private static Style tooltipStyle() {
        // Matches the muted style used by vanilla advanced tooltips.
        return Style.EMPTY.withColor(ChatFormatting.DARK_GRAY);
    }

    private static void registerCommands() {
        ClientCommandRegistrationCallback.EVENT.register((dispatcher, registryAccess) -> dispatcher.register(
                LiteralArgumentBuilder.<net.fabricmc.fabric.api.client.command.v2.FabricClientCommandSource>literal("visualdatasize")
                        .then(LiteralArgumentBuilder.<net.fabricmc.fabric.api.client.command.v2.FabricClientCommandSource>literal("toggle").executes(context -> {
                            ModConfig.enabled = !ModConfig.enabled;
                            ModConfig.save();
                            context.getSource().sendFeedback(Component.literal(
                                    "VisualDataSize " + (ModConfig.enabled ? "enabled" : "disabled")));
                            return 1;
                        }))
                        .then(LiteralArgumentBuilder.<net.fabricmc.fabric.api.client.command.v2.FabricClientCommandSource>literal("slot").executes(context -> {
                            ModConfig.showSlotSize = !ModConfig.showSlotSize;
                            ModConfig.save();
                            context.getSource().sendFeedback(Component.literal(
                                    "Slot size " + (ModConfig.showSlotSize ? "shown" : "hidden")));
                            return 1;
                        }))
                        .then(LiteralArgumentBuilder.<net.fabricmc.fabric.api.client.command.v2.FabricClientCommandSource>literal("tags").executes(context -> {
                            ModConfig.showTagCount = !ModConfig.showTagCount;
                            ModConfig.save();
                            context.getSource().sendFeedback(Component.literal(
                                    "Tag count " + (ModConfig.showTagCount ? "shown" : "hidden")));
                            return 1;
                        }))
                        .then(LiteralArgumentBuilder.<net.fabricmc.fabric.api.client.command.v2.FabricClientCommandSource>literal("format")
                                .then(LiteralArgumentBuilder.<net.fabricmc.fabric.api.client.command.v2.FabricClientCommandSource>literal("smart")
                                        .executes(context -> setFormat(context.getSource(), ModConfig.Format.SMART)))
                                .then(LiteralArgumentBuilder.<net.fabricmc.fabric.api.client.command.v2.FabricClientCommandSource>literal("bytes")
                                        .executes(context -> setFormat(context.getSource(), ModConfig.Format.BYTES)))
                                .then(LiteralArgumentBuilder.<net.fabricmc.fabric.api.client.command.v2.FabricClientCommandSource>literal("kib")
                                        .executes(context -> setFormat(context.getSource(), ModConfig.Format.KIB)))
                                .then(LiteralArgumentBuilder.<net.fabricmc.fabric.api.client.command.v2.FabricClientCommandSource>literal("mib")
                                        .executes(context -> setFormat(context.getSource(), ModConfig.Format.MIB)))
                                .then(LiteralArgumentBuilder.<net.fabricmc.fabric.api.client.command.v2.FabricClientCommandSource>literal("bits")
                                        .executes(context -> setFormat(context.getSource(), ModConfig.Format.BITS))))
        ));
    }

    private static int setFormat(net.fabricmc.fabric.api.client.command.v2.FabricClientCommandSource source,
                                 ModConfig.Format format) {
        ModConfig.format = format;
        ModConfig.save();
        source.sendFeedback(Component.literal("VisualDataSize format: " + format.name().toLowerCase(java.util.Locale.ROOT)));
        return 1;
    }
}
