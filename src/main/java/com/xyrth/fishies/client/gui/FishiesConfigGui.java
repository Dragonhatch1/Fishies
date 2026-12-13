package com.xyrth.fishies.client.gui;

import java.util.ArrayList;
import java.util.List;

import net.minecraft.client.gui.GuiScreen;
import net.minecraftforge.common.config.ConfigCategory;
import net.minecraftforge.common.config.ConfigElement;
import net.minecraftforge.common.config.Property;

import com.xyrth.fishies.Config;
import com.xyrth.fishies.Fishies;

import cpw.mods.fml.client.config.DummyConfigElement;
import cpw.mods.fml.client.config.GuiConfig;
import cpw.mods.fml.client.config.GuiConfigEntries;
import cpw.mods.fml.client.config.IConfigElement;

/**
 * The Fishies settings screen in Mod Options: one button per config section (decorations first). In Decorations, the
 * "all decorations" switch sits at the top and greys out every other setting there while it's off.
 */
public class FishiesConfigGui extends GuiConfig {

    public FishiesConfigGui(GuiScreen parent) {
        super(parent, elements(), Fishies.MODID, false, false, "Fishies");
    }

    @SuppressWarnings({ "rawtypes", "unchecked" })
    private static List<IConfigElement> elements() {
        ConfigCategory decorations = Config.configuration.getCategory(Config.CATEGORY_DECORATIONS);
        for (Property property : decorations.getOrderedValues()) {
            if (property.getName()
                .equals(Config.DECORATIONS_MASTER_KEY)) {
                continue;
            }
            if (property.isBooleanValue()) {
                property.setConfigEntryClass(DecorConfigEntries.DecorBooleanEntry.class);
            } else if (property.isIntValue()) {
                property.setConfigEntryClass(DecorConfigEntries.DecorIntegerEntry.class);
            }
        }

        List<IConfigElement> list = new ArrayList<IConfigElement>();
        list.add(new ConfigElement(decorations));
        for (String name : Config.configuration.getCategoryNames()) {
            if (name.equals(Config.CATEGORY_HUD)) {
                list.add(hud());
            } else if (!name.equals(Config.CATEGORY_DECORATIONS)) {
                list.add(new ConfigElement(Config.configuration.getCategory(name)));
            }
        }
        return list;
    }

    /**
     * The hud tab: the Tourney Tracker's on/off and size (a slider), and a Move Tourney Tracker button that opens the
     * drag screen. Its X/Y numbers stay in the file only; dragging sets them.
     */
    @SuppressWarnings({ "rawtypes", "unchecked" })
    private static IConfigElement hud() {
        ConfigCategory hud = Config.configuration.getCategory(Config.CATEGORY_HUD);
        List<IConfigElement> children = new ArrayList<IConfigElement>();
        if (hud.containsKey("tourneyHud")) {
            children.add(new ConfigElement(hud.get("tourneyHud")));
        }
        if (hud.containsKey("tourneyHudScale")) {
            Property scale = hud.get("tourneyHudScale");
            scale.setConfigEntryClass(GuiConfigEntries.NumberSliderEntry.class);
            children.add(new ConfigElement(scale));
        }
        children.add(
            new DummyConfigElement.DummyCategoryElement(
                "moveTourneyHud",
                "fishies.config.hud.move",
                new ArrayList<IConfigElement>(),
                MoveHudEntry.class));
        return new DummyConfigElement.DummyCategoryElement(Config.CATEGORY_HUD, "fishies.config.hud", children);
    }

    /** The Move Tourney Tracker button: opens the drag screen instead of another settings list. */
    public static class MoveHudEntry extends GuiConfigEntries.CategoryEntry {

        @SuppressWarnings("rawtypes")
        public MoveHudEntry(GuiConfig owningScreen, GuiConfigEntries owningEntryList, IConfigElement configElement) {
            super(owningScreen, owningEntryList, configElement);
        }

        @Override
        protected GuiScreen buildChildScreen() {
            return new GuiMoveTourneyHud(this.owningScreen);
        }
    }
}
