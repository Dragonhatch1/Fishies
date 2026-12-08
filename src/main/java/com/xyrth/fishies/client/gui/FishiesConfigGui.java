package com.xyrth.fishies.client.gui;

import java.util.ArrayList;
import java.util.List;

import net.minecraft.client.gui.GuiScreen;
import net.minecraftforge.common.config.ConfigElement;

import com.xyrth.fishies.Config;
import com.xyrth.fishies.Fishies;

import cpw.mods.fml.client.config.GuiConfig;
import cpw.mods.fml.client.config.IConfigElement;

/** The Fishies settings screen in Mod Options: one button per config section (decorations first). */
public class FishiesConfigGui extends GuiConfig {

    public FishiesConfigGui(GuiScreen parent) {
        super(parent, elements(), Fishies.MODID, false, false, "Fishies");
    }

    @SuppressWarnings({ "rawtypes", "unchecked" })
    private static List<IConfigElement> elements() {
        List<IConfigElement> list = new ArrayList<IConfigElement>();
        list.add(new ConfigElement(Config.configuration.getCategory(Config.CATEGORY_DECORATIONS)));
        for (String name : Config.configuration.getCategoryNames()) {
            if (!name.equals(Config.CATEGORY_DECORATIONS)) {
                list.add(new ConfigElement(Config.configuration.getCategory(name)));
            }
        }
        return list;
    }
}
