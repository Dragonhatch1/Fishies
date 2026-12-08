package com.xyrth.fishies.client.gui;

import java.util.ArrayList;
import java.util.List;

import net.minecraft.client.gui.GuiScreen;
import net.minecraftforge.common.config.ConfigCategory;
import net.minecraftforge.common.config.ConfigElement;
import net.minecraftforge.common.config.Property;

import com.xyrth.fishies.Config;
import com.xyrth.fishies.Fishies;

import cpw.mods.fml.client.config.GuiConfig;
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
            if (!name.equals(Config.CATEGORY_DECORATIONS)) {
                list.add(new ConfigElement(Config.configuration.getCategory(name)));
            }
        }
        return list;
    }
}
