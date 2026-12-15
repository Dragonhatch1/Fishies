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
 * "all decorations" switch sits at the top and greys out Shader Sway and the per-decoration buttons while it's off.
 */
public class FishiesConfigGui extends GuiConfig {

    public FishiesConfigGui(GuiScreen parent) {
        super(parent, elements(), Fishies.MODID, false, false, "Fishies");
    }

    @SuppressWarnings({ "rawtypes", "unchecked" })
    private static List<IConfigElement> elements() {
        List<IConfigElement> list = new ArrayList<IConfigElement>();
        list.add(decorations());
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
     * The decorations tab: the All Decorations switch and Shader Sway at the top, then one button per decoration that
     * opens its on/off and population. Shader Sway and the buttons grey out while All Decorations is off.
     */
    @SuppressWarnings({ "rawtypes", "unchecked" })
    private static IConfigElement decorations() {
        ConfigCategory decor = Config.configuration.getCategory(Config.CATEGORY_DECORATIONS);
        List<IConfigElement> children = new ArrayList<IConfigElement>();
        if (decor.containsKey(Config.DECORATIONS_MASTER_KEY)) {
            children.add(new ConfigElement(decor.get(Config.DECORATIONS_MASTER_KEY)));
        }
        if (decor.containsKey("shaderSway")) {
            Property sway = decor.get("shaderSway");
            sway.setConfigEntryClass(DecorConfigEntries.DecorBooleanEntry.class);
            children.add(new ConfigElement(sway));
        }
        for (Config.Decor d : Config.DECORATIONS) {
            List<IConfigElement> settings = new ArrayList<IConfigElement>();
            for (String key : new String[] { d.key + "Enabled", d.key + "Population" }) {
                if (decor.containsKey(key)) {
                    Property property = decor.get(key);
                    property.setLanguageKey(
                        key.endsWith("Enabled") ? "fishies.config.decor.enabled" : "fishies.config.decor.population");
                    settings.add(new ConfigElement(property));
                }
            }
            children.add(
                new DummyConfigElement.DummyCategoryElement(
                    d.key,
                    "fishies.config.decor." + d.key,
                    settings,
                    DecorConfigEntries.DecorCategoryEntry.class));
        }
        return new DummyConfigElement.DummyCategoryElement(
            Config.CATEGORY_DECORATIONS,
            "fishies.config.decorations",
            children);
    }

    /**
     * The hud tab: the Tourney Tracker's on/off and a Move Tourney Tracker button that opens the drag screen. Its
     * position and size stay in the file only; dragging and scrolling on that screen set them.
     */
    @SuppressWarnings({ "rawtypes", "unchecked" })
    private static IConfigElement hud() {
        ConfigCategory hud = Config.configuration.getCategory(Config.CATEGORY_HUD);
        List<IConfigElement> children = new ArrayList<IConfigElement>();
        if (hud.containsKey("tourneyHud")) {
            children.add(new ConfigElement(hud.get("tourneyHud")));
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
