package de.visualdatasize.client;

import de.visualdatasize.ModConfig;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.TextComponent;

import java.util.Locale;

public final class ConfigScreen extends Screen {
    private final Screen parent;

    public ConfigScreen(Screen parent) {
        super(new TextComponent("VisualDataSize"));
        this.parent = parent;
    }

    @Override
    protected void init() {
        int left = width / 2 - 120;
        int top = height / 2 - 55;

        addRenderableWidget(new Button(left, top, 240, 20, enabledText(), button -> {
            ModConfig.enabled = !ModConfig.enabled;
            button.setMessage(enabledText());
        }));

        addRenderableWidget(new Button(left, top + 25, 240, 20, formatText(), button -> {
            ModConfig.format = nextFormat(ModConfig.format);
            button.setMessage(formatText());
        }));

        addRenderableWidget(new Button(left, top + 50, 240, 20, slotText(), button -> {
            ModConfig.showSlotSize = !ModConfig.showSlotSize;
            button.setMessage(slotText());
        }));

        addRenderableWidget(new Button(left, top + 75, 240, 20, tagsText(), button -> {
            ModConfig.showTagCount = !ModConfig.showTagCount;
            button.setMessage(tagsText());
        }));

        addRenderableWidget(new Button(left, top + 110, 240, 20, new TextComponent("Done"), button -> {
            ModConfig.save();
            minecraft.setScreen(parent);
        }));
    }

    private static ModConfig.Format nextFormat(ModConfig.Format current) {
        ModConfig.Format[] formats = ModConfig.Format.values();
        return formats[(current.ordinal() + 1) % formats.length];
    }

    private static Component enabledText() {
        return new TextComponent("Enabled: " + (ModConfig.enabled ? "Yes" : "No"));
    }

    private static Component formatText() {
        return new TextComponent("Format: " + ModConfig.format.name().toLowerCase(Locale.ROOT));
    }

    private static Component slotText() {
        return new TextComponent("Show slot size: " + (ModConfig.showSlotSize ? "Yes" : "No"));
    }

    private static Component tagsText() {
        return new TextComponent("Show tag count: " + (ModConfig.showTagCount ? "Yes" : "No"));
    }
}
