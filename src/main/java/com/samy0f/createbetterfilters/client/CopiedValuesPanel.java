package com.samy0f.createbetterfilters.client;

import com.mojang.blaze3d.systems.RenderSystem;
import com.samy0f.createbetterfilters.mixin.ClipboardScreenAccessor;
import com.samy0f.createbetterfilters.screen.ModGuiTextures;
import com.samy0f.createbetterfilters.screen.custom.FilterPickerMenu;
import com.samy0f.createbetterfilters.screen.custom.FilterPickerScreen;
import com.samy0f.createbetterfilters.screen.custom.LinkFrequencyMenu;
import com.samy0f.createbetterfilters.screen.custom.LinkFrequencyScreen;
import com.simibubi.create.AllDataComponents;
import com.simibubi.create.content.equipment.clipboard.ClipboardContent;
import com.simibubi.create.content.equipment.clipboard.ClipboardEditPacket;
import com.simibubi.create.content.equipment.clipboard.ClipboardOverrides.ClipboardType;
import com.simibubi.create.content.equipment.clipboard.ClipboardScreen;
import com.simibubi.create.foundation.blockEntity.behaviour.ValueSettingsBehaviour.ValueSettings;
import com.simibubi.create.foundation.blockEntity.behaviour.ValueSettingsBoard;
import com.simibubi.create.foundation.blockEntity.behaviour.ValueSettingsFormatter;
import com.simibubi.create.foundation.blockEntity.behaviour.scrollValue.INamedIconOptions;
import com.simibubi.create.foundation.gui.AllGuiTextures;
import com.simibubi.create.foundation.utility.CreateLang;
import net.createmod.catnip.gui.UIRenderHelper;
import net.createmod.catnip.gui.element.ScreenElement;
import net.createmod.catnip.platform.CatnipServices;
import net.minecraft.client.renderer.Rect2i;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.component.DataComponentMap;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.narration.NarrationElementOutput;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtUtils;
import net.minecraft.network.chat.Component;
import net.minecraft.util.FormattedCharSequence;
import net.minecraft.world.item.ItemStack;
import org.lwjgl.glfw.GLFW;

import javax.annotation.Nullable;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public class CopiedValuesPanel extends AbstractWidget {
    private final ClipboardScreen screen;
    private final @Nullable CompoundTag copied;
    private final CopiedData data;
    private final Font font = Minecraft.getInstance().font;

    private int editX, editY, editWidth, editHeight;
    private final List<Rect2i> itemAreas = new ArrayList<>();

    public CopiedValuesPanel(int x, int y, ClipboardScreen screen) {
        super(x, y, ModGuiTextures.CLIPBOARD_PAGE.getWidth(), ModGuiTextures.CLIPBOARD_PAGE.getHeight(), Component.empty());
        this.screen = screen;
        this.copied = screen.content.copiedValues().orElse(null);
        this.data = CopiedData.parse(copied, Minecraft.getInstance().level.registryAccess());

        if (copied != null)
            Minecraft.getInstance().gui.getChat().addMessage(NbtUtils.toPrettyComponent(copied));

        visible = true;
        active = true;
    }

    @Override
    protected void renderWidget(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        ModGuiTextures.CLIPBOARD_PAGE.render(graphics, getX(), getY());
        setEditArea(0, 0, 0, 0);
        itemAreas.clear();

        graphics.drawString(font, "Copied:", getX() + 8, getY() + 8, 0xfab22d, false);

        if (data.filter() != null)
            renderFilter(graphics, data.filter(), getY() + 9, mouseX, mouseY);
       else if (data.amountFilter() != null)
            renderAmountFilter(graphics, data.amountFilter(),getY() + 9, mouseX, mouseY);
        else if (data.link() != null)
            renderLink(graphics, data.link(), getY() + 9, mouseX, mouseY);
        else if (data.speed() != null)
            renderSpeed(graphics, data.speed(), getY() + 9, mouseX, mouseY);
        else if (data.option() != null)
            renderOption(graphics, data.option(), getY() + 9);
        else if (data.settings() != null)
            renderSettings(graphics, data.settings(), getY() + 9);
        else
            renderEmpty(graphics, getX(), getY());
    }

    private void renderFilter(GuiGraphics graphics, CopiedData.FilterData filter, int y, int mouseX, int mouseY) {
        Component text = Component.literal("Filter");
        graphics.drawString(font, text, getCenterX(font.width(text)), y + 10, 0x66625b, false);

        renderItem(graphics, filter.item(), getCenterX(16), y + 38, mouseX, mouseY, null);

        Component ItemName = filter.item().isEmpty() ? Component.literal("[Empty]").withStyle(ChatFormatting.ITALIC) : filter.item().getHoverName();
        int centerX = getX() + getWidth() / 2;
        int lineY = y + 62;
        for (FormattedCharSequence line : font.split(ItemName, 80)) {
            graphics.drawString(font, line, centerX - font.width(line) / 2, lineY, 0x66625b, false);
            lineY += font.lineHeight;
        }
    }

    private void renderAmountFilter(GuiGraphics graphics, CopiedData.AmountFilterData filter, int y, int mouseX, int mouseY) {
        Component text = Component.literal("Filter With Amount");
        graphics.drawString(font, text, getCenterX(font.width(text)), y + 10, 0x66625b, false);

        String amount = (filter.row() == 0 ? "≤" : "=") + filter.amount();
        if (filter.amount() == 64 && filter.row() == 0) amount = "Any";
        String toolTip = (filter.row() == 0 ? "Up to " : "Exactly ") + amount;

        Component ItemName = filter.item().isEmpty() ? Component.literal("[Empty]").withStyle(ChatFormatting.ITALIC) : filter.item().getHoverName();
        List<FormattedCharSequence> lines = font.split(ItemName, 80);

        int startY = y + 44 - (lines.size() * 8);
        int centerX = getX() + getWidth() / 2;
        int lineY = startY + 22;

        for (FormattedCharSequence line : lines) {
            graphics.drawString(font, line, centerX - font.width(line) / 2, lineY, 0x66625b, false);
            lineY += font.lineHeight;
        }

        renderItem(graphics, filter.item(), getCenterX(16), startY, mouseX, mouseY, null);
        renderScroller(graphics, lineY + 6, filter.row(), Component.literal(amount), Component.literal(toolTip), mouseX, mouseY);
    }

    private void renderLink(GuiGraphics graphics, CopiedData.LinkData link, int y, int mouseX, int mouseY) {
        Component text = Component.literal("Frequencies");
        graphics.drawString(font, text, getCenterX(font.width(text)), y + 10, 0x66625b, false);

        int centerX = getCenterX(42);

        renderItem(graphics, link.last(), centerX, y + 36, mouseX, mouseY, ModGuiTextures.PAPER_ITEM_SLOT_BLUE);
        renderItem(graphics, link.first(), centerX + 28, y + 36, mouseX, mouseY, ModGuiTextures.PAPER_ITEM_SLOT_RED);

    }

    private void renderSpeed(GuiGraphics graphics, CopiedData.SpeedData speed, int y, int mouseX, int mouseY) {
        Component text = Component.literal("Speed");
        graphics.drawString(font, text, getCenterX(font.width(text)), y + 10, 0x66625b, false);

        String toolTip = speed.value() + " RPM " + (speed.row() == 0 ? "Clockwise" : "Anticlockwise");
        Component value = Component.literal(String.valueOf(speed.value())).append(Component.literal((speed.row() == 0 ? "\u27f3" : "\u27f2")).withStyle(ChatFormatting.BOLD));

        renderScroller(graphics, y + 40, speed.row(), value, Component.literal(toolTip), mouseX, mouseY);
    }

    private void renderOption(GuiGraphics graphics, CopiedData.OptionData option, int y) {
        Component text = option.blockName() != null ? option.blockName() : Component.literal("Mode");
        graphics.drawString(font, text, getCenterX(font.width(text)), y + 10, 0x66625b, false);

        int count = option.options().length;
        int barWidth = count * 10 + 1;
        int x = getCenterX(barWidth);
        int barY = y + 40;

        renderBrassFrame(graphics, x - 4, barY - 3, barWidth + 8, 16);
        setEditArea(x - 4, barY - 3, barWidth + 8, 16);
        UIRenderHelper.drawStretched(graphics, x - 1, barY, barWidth + 2, 10, 0, AllGuiTextures.VALUE_SETTINGS_BAR_BG);
        for (int i = 0; i < count; i++)
            AllGuiTextures.VALUE_SETTINGS_WIDE_MILESTONE.render(graphics, x + i * 10, barY + 1);

        INamedIconOptions selected = option.options()[option.selected()];
        int cursorX = x + option.selected() * 10;
        AllGuiTextures.VALUE_SETTINGS_CURSOR_ICON.render(graphics, cursorX - 6, barY - 5);
        RenderSystem.setShaderColor(0.265625f, 0.125f, 0, 1);
        selected.getIcon().render(graphics, cursorX - 3, barY - 3);
        RenderSystem.setShaderColor(1, 1, 1, 1);

        Component name = Component.translatable(selected.getTranslationKey());
        int lineY = barY + 20;
        for (FormattedCharSequence line : font.split(name, 80)) {
            graphics.drawString(font, line, getCenterX(font.width(line)), lineY, 0x66625b, false);
            lineY += font.lineHeight;
        }
    }

    // Copy of ValueSettingsScreen.renderBrassFrame, which is protected.
    private void renderBrassFrame(GuiGraphics graphics, int x, int y, int w, int h) {
        AllGuiTextures.BRASS_FRAME_TL.render(graphics, x, y);
        AllGuiTextures.BRASS_FRAME_TR.render(graphics, x + w - 4, y);
        AllGuiTextures.BRASS_FRAME_BL.render(graphics, x, y + h - 4);
        AllGuiTextures.BRASS_FRAME_BR.render(graphics, x + w - 4, y + h - 4);
        UIRenderHelper.drawStretched(graphics, x, y + 4, 3, h - 8, 0, AllGuiTextures.BRASS_FRAME_LEFT);
        UIRenderHelper.drawStretched(graphics, x + w - 3, y + 4, 3, h - 8, 0, AllGuiTextures.BRASS_FRAME_RIGHT);
        UIRenderHelper.drawCropped(graphics, x + 4, y, w - 8, 3, 0, AllGuiTextures.BRASS_FRAME_TOP);
        UIRenderHelper.drawCropped(graphics, x + 4, y + h - 3, w - 8, 3, 0, AllGuiTextures.BRASS_FRAME_BOTTOM);
    }

    private void renderSettings(GuiGraphics graphics, CopiedData.SettingsData settings, int y) {

    }

    private void renderEmpty(GuiGraphics graphics, int sx, int sy) {
        Component text = Component.literal("Nothing copied!");
        int x = sx + (this.width / 2);
        int y = sy + ((this.height - font.lineHeight) / 2);

        graphics.drawString(font, text, x - font.width(text) / 2, y, 0x999691, false);
    }

    private void renderItem(GuiGraphics graphics, ItemStack stack, int x, int y, int mouseX, int mouseY, @Nullable ScreenElement texture) {
        if (texture != null)
            texture.render(graphics, x - 2, y - 2);
        else
            ModGuiTextures.PAPER_ITEM_SLOT.render(graphics, x - 2, y - 2);

        graphics.renderItem(stack, x, y);
        graphics.renderItemDecorations(font, stack, x, y);
        itemAreas.add(new Rect2i(x, y, 16, 16));

        boolean hovered = mouseX >= x && mouseX < x + 16 && mouseY >= y && mouseY < y + 16;
        if (hovered) {
            graphics.fillGradient(RenderType.guiOverlay(), x, y, x + 16, y + 16, 0x80FFFFFF, 0x80FFFFFF, 0);
            if (!stack.isEmpty()) graphics.renderTooltip(font, stack, mouseX, mouseY);
        }
    }

    private void renderScroller(GuiGraphics graphics, int y, int row, Component value, @Nullable Component toolTip, int mouseX, int mouseY) {
        int bgX = getCenterX(ModGuiTextures.SCROLLER_BG_OUTLINE.getWidth());
        int rowY = y + (row == 0 ? -3 : 3);

        boolean hovered = mouseX >= bgX && mouseX < bgX + ModGuiTextures.SCROLLER_BG_OUTLINE.getWidth() && mouseY >= y && mouseY < y + ModGuiTextures.SCROLLER_BG_OUTLINE.getHeight();
        setEditArea(bgX, y, ModGuiTextures.SCROLLER_BG_OUTLINE.getWidth(), ModGuiTextures.SCROLLER_BG_OUTLINE.getHeight());

        if (hovered) {
            ModGuiTextures.SCROLLER_LABEL_OUTLINE.render(graphics, getCenterX(ModGuiTextures.SCROLLER_LABEL.getWidth()), rowY);
            ModGuiTextures.SCROLLER_BG_OUTLINE.render(graphics, bgX, y);
            if (toolTip != null)
                graphics.renderTooltip(font, toolTip, mouseX, mouseY);
        }

        ModGuiTextures.SCROLLER_BG.render(graphics, bgX, y);
        ModGuiTextures.SCROLLER_LABEL.render(graphics, getCenterX(ModGuiTextures.SCROLLER_LABEL.getWidth()), rowY);

        graphics.drawString(font, value, getCenterX(font.width(value)) + 2, rowY + 3, 0x593C30, false);
    }

    private int getCenterX(int width) {
        int x = getX() + (this.width / 2);
        return x - width / 2;
    }

    private void setEditArea(int x, int y, int width, int height) {
        editX = x;
        editY = y;
        editWidth = width;
        editHeight = height;
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        if (!visible || button != GLFW.GLFW_MOUSE_BUTTON_LEFT)
            return false;
        if (mouseX >= editX && mouseX < editX + editWidth && mouseY >= editY && mouseY < editY + editHeight) {
            openEditor();
            return true;
        }
        for (Rect2i area : itemAreas) {
            if (area.contains((int) mouseX, (int) mouseY)) {
                openItemPicker();
                return true;
            }
        }
        return false;
    }

    private void openItemPicker() {
        Minecraft mc = Minecraft.getInstance();
        Inventory inv = mc.player.getInventory();
        HolderLookup.Provider registries = mc.level.registryAccess();

        ItemStack filter = data.filter() != null ? data.filter().item()
                : data.amountFilter() != null ? data.amountFilter().item()
                : null;

        if (filter != null) {
            FilterPickerScreen picker = new FilterPickerScreen(FilterPickerMenu.forCopiedValues(inv, filter), inv, Component.empty());
            picker.onDone(ghosts -> reopenClipboard(withItems("Filtering", registries, Map.of("Filter", ghosts[0]))));
            mc.setScreen(picker);
        } else if (data.link() != null) {
            LinkFrequencyScreen picker = new LinkFrequencyScreen(
                    LinkFrequencyMenu.forCopiedValues(inv, data.link().first(), data.link().last()), inv, Component.empty());
            picker.onDone(ghosts -> reopenClipboard(withItems("Frequencies", registries, Map.of("First", ghosts[0], "Last", ghosts[1]))));
            mc.setScreen(picker);
        }
    }

    private CompoundTag withItems(String key, HolderLookup.Provider registries, Map<String, ItemStack> items) {
        CompoundTag newCopied = copied == null ? new CompoundTag() : copied.copy();
        CompoundTag entry = newCopied.getCompound(key);
        items.forEach((name, stack) -> entry.put(name, stack.saveOptional(registries)));
        newCopied.put(key, entry);
        return newCopied;
    }

    private void openEditor() {
        if (data.amountFilter() != null) {
            CopiedData.AmountFilterData filter = data.amountFilter();
            int max = filter.item().isEmpty() ? 64 : filter.item().getMaxStackSize();
            ValueSettingsBoard board = new ValueSettingsBoard(CreateLang.translateDirect("logistics.filter.extracted_amount"),
                    max, 16, CreateLang.translatedOptions("logistics.filter", "up_to", "exactly"),
                    new ValueSettingsFormatter(v -> v.row() == 0 && v.value() == max
                            ? CreateLang.translateDirect("logistics.filter.any_amount_short")
                            : Component.literal((v.row() == 0 ? "\u2264" : "=") + Math.max(1, v.value()))));
            openEditor("Filtering", board, new ValueSettings(filter.row(), filter.amount()));
        } else if (data.speed() != null) {
            ValueSettingsBoard board = new ValueSettingsBoard(CreateLang.translateDirect("kinetics.speed_controller.rotation_speed"),
                    256, 32, List.of(Component.literal("\u27f3").withStyle(ChatFormatting.BOLD), Component.literal("\u27f2").withStyle(ChatFormatting.BOLD)),
                    new ValueSettingsFormatter(v -> CreateLang.number(Math.max(1, v.value()))
                            .add(CreateLang.text(v.row() == 0 ? "\u27f3" : "\u27f2").style(ChatFormatting.BOLD))
                            .component()));
            openEditor("Speed", board, new ValueSettings(data.speed().row(), data.speed().value()));
        } else if (data.option() != null) {
            CopiedData.OptionData option = data.option();
            Component title = option.blockName() != null ? option.blockName() : Component.literal("Mode");
            ValueSettingsBoard board = new ValueSettingsBoard(title, option.options().length - 1, 1,
                    List.of(Component.literal("Select")), new ValueSettingsFormatter.ScrollOptionSettingsFormatter(option.options()));
            openEditor(option.key(), board, new ValueSettings(0, option.selected()));
        }
    }

    private void openEditor(String key, ValueSettingsBoard board, ValueSettings current) {
        Minecraft.getInstance().setScreen(new ClipboardValueSettingsScreen(board, current,
                settings -> reopenClipboard(withValue(key, settings)),
                () -> reopenClipboard(copied)));
    }

    private CompoundTag withValue(String key, ValueSettings settings) {
        CompoundTag newCopied = copied == null ? new CompoundTag() : copied.copy();
        CompoundTag entry = newCopied.getCompound(key);
        entry.putInt("Value", settings.value());
        entry.putInt("Row", settings.row());
        newCopied.put(key, entry);
        return newCopied;
    }

    // Opening the value settings screen closes the clipboard screen, which already sent its pages to the
    // server. A new ClipboardScreen is opened because the old one has trimmed its pages in removed().
    private void reopenClipboard(@Nullable CompoundTag copiedValues) {
        ClipboardContent content = screen.content != null ? screen.content : ClipboardContent.EMPTY.setType(ClipboardType.WRITTEN);
        if (copiedValues != null)
            content = content.setCopiedValues(copiedValues);

        int slot = ((ClipboardScreenAccessor) screen).createbetterfilters$getTargetSlot();
        CatnipServices.NETWORK.sendToServer(new ClipboardEditPacket(slot, content, screen.targetedBlock));

        DataComponentMap components = DataComponentMap.builder()
                .set(AllDataComponents.CLIPBOARD_CONTENT, content)
                .build();
        Minecraft.getInstance().setScreen(new ClipboardScreen(slot, components, screen.targetedBlock));
    }


    @Override
    protected void updateWidgetNarration(NarrationElementOutput narrationElementOutput) {}
}
