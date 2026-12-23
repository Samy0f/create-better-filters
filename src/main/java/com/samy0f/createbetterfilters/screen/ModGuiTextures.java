package com.samy0f.createbetterfilters.screen;

import com.samy0f.createbetterfilters.Createbetterfilters;
import com.simibubi.create.AllBlocks;
import net.createmod.catnip.gui.TextureSheetSegment;
import net.createmod.catnip.gui.element.ScreenElement;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.block.state.BlockState;

public enum ModGuiTextures implements ScreenElement, TextureSheetSegment {

    BRASS_FILTER("basic_filter", 184, 88),
    ANDESITE_FILTER("basic_filter",0, 89, 184, 88),
    COPPER_FILTER("basic_filter_2", 184, 88),
    CREATIVE_FILTER("basic_filter_2",0, 89, 184, 88),
    FREQUENCY_FILTER("basic_filter_3", 184, 88),
    CLIPBOARD_FILTER("basic_filter_3", 0, 89, 184, 88),
    CLIPBOARD_PAGE("clipboard_page", 104, 104),
    PAPER_ITEM_SLOT("clipboard_page", 110, 0, 20, 20),
    PAPER_ITEM_SLOT_BLUE("clipboard_page", 131, 0, 20, 20),
    PAPER_ITEM_SLOT_RED("clipboard_page", 152, 0, 20, 20),
    SCROLLER_BG("clipboard_page", 0, 110, 73, 15),
    SCROLLER_BG_OUTLINE("clipboard_page", 0, 125, 73, 15),
    SCROLLER_LABEL("clipboard_page", 0, 140, 35, 14),
    SCROLLER_LABEL_OUTLINE("clipboard_page", 0, 154, 35, 14),
    ;

    public static ModGuiTextures forFilterBlock(BlockState state) {
        if (AllBlocks.BASIN.has(state) || AllBlocks.MECHANICAL_SAW.has(state) ||
                AllBlocks.DEPLOYER.has(state) || AllBlocks.MECHANICAL_ROLLER.has(state))
            return ANDESITE_FILTER;
        if (AllBlocks.CREATIVE_CRATE.has(state) || AllBlocks.CREATIVE_FLUID_TANK.has(state))
            return CREATIVE_FILTER;
        if (AllBlocks.SMART_FLUID_PIPE.has(state))
            return COPPER_FILTER;
        return BRASS_FILTER;
    }

    public final ResourceLocation location;
    private final int width, height, startX, startY;

    ModGuiTextures(String location, int width, int height) {
        this(location, 0, 0, width, height);
    }

    ModGuiTextures(String location, int startX, int startY, int width, int height) {
        this.location = ResourceLocation.fromNamespaceAndPath(
                Createbetterfilters.MOD_ID, "textures/gui/" + location + ".png");   // YOUR namespace
        this.width = width;
        this.height = height;
        this.startX = startX;
        this.startY = startY;
    }

    @Override
    public ResourceLocation getLocation() { return location; }

    @Override
    public void render(GuiGraphics graphics, int x, int y) {
        graphics.blit(location, x, y, startX, startY, width, height);
    }

    @Override public int getStartX() { return startX; }
    @Override public int getStartY() { return startY; }
    @Override public int getWidth() { return width; }
    @Override public int getHeight() { return height; }
}