package com.xyrth.fishies.client.gui;

import net.minecraft.client.resources.I18n;

import com.xyrth.fishies.Config;

import cpw.mods.fml.client.config.GuiConfig;
import cpw.mods.fml.client.config.GuiConfigEntries;
import cpw.mods.fml.client.config.GuiConfigEntries.IConfigEntry;
import cpw.mods.fml.client.config.GuiUtils;
import cpw.mods.fml.client.config.IConfigElement;

/**
 * Mod Options entries for the Decorations tab that grey out while the "all decorations" switch at the top is off:
 * Shader Sway and the per-decoration buttons. They follow the switch as it's clicked, before anything is saved.
 */
public final class DecorConfigEntries {

    private DecorConfigEntries() {}

    /** The master switch's current (unsaved) value on this screen; true if it isn't there. */
    static boolean masterOn(GuiConfigEntries entries) {
        for (IConfigEntry entry : entries.listEntries) {
            if (Config.DECORATIONS_MASTER_KEY.equals(entry.getName())) {
                Object value = entry.getCurrentValue();
                return !(value instanceof Boolean) || (Boolean) value;
            }
        }
        return true;
    }

    /**
     * Shader Sway. Forge's own BooleanEntry can't be extended (its constructor is
     * private), so this is the same true/false button built on ButtonEntry.
     */
    @SuppressWarnings("rawtypes")
    public static class DecorBooleanEntry extends GuiConfigEntries.ButtonEntry {

        protected final boolean beforeValue;
        protected boolean currentValue;

        public DecorBooleanEntry(GuiConfig owningScreen, GuiConfigEntries owningEntryList,
            IConfigElement configElement) {
            super(owningScreen, owningEntryList, configElement);
            this.beforeValue = Boolean.valueOf(
                configElement.get()
                    .toString());
            this.currentValue = this.beforeValue;
            this.btnValue.enabled = enabled();
            updateValueButtonText();
        }

        @Override
        public boolean enabled() {
            return super.enabled() && masterOn(this.owningEntryList);
        }

        @Override
        public void updateValueButtonText() {
            this.btnValue.displayString = I18n.format(String.valueOf(this.currentValue));
            this.btnValue.packedFGColour = this.currentValue ? GuiUtils.getColorCode('2', true)
                : GuiUtils.getColorCode('4', true);
        }

        @Override
        public void valueButtonPressed(int slotIndex) {
            if (enabled()) {
                this.currentValue = !this.currentValue;
            }
        }

        @Override
        public boolean isDefault() {
            return this.currentValue == Boolean.valueOf(
                this.configElement.getDefault()
                    .toString());
        }

        @Override
        public void setToDefault() {
            if (enabled()) {
                this.currentValue = Boolean.valueOf(
                    this.configElement.getDefault()
                        .toString());
                updateValueButtonText();
            }
        }

        @Override
        public boolean isChanged() {
            return this.currentValue != this.beforeValue;
        }

        @Override
        public void undoChanges() {
            if (enabled()) {
                this.currentValue = this.beforeValue;
                updateValueButtonText();
            }
        }

        /** Saved even while greyed out, so a change made before turning the master off isn't lost. */
        @Override
        @SuppressWarnings("unchecked")
        public boolean saveConfigElement() {
            if (isChanged()) {
                this.configElement.set(this.currentValue);
                return this.configElement.requiresMcRestart();
            }
            return false;
        }

        @Override
        public Boolean getCurrentValue() {
            return this.currentValue;
        }

        @Override
        public Boolean[] getCurrentValues() {
            return new Boolean[] { getCurrentValue() };
        }
    }

    /** A decoration's button: opens its on/off and population. */
    @SuppressWarnings("rawtypes")
    public static class DecorCategoryEntry extends GuiConfigEntries.CategoryEntry {

        public DecorCategoryEntry(GuiConfig owningScreen, GuiConfigEntries owningEntryList,
            IConfigElement configElement) {
            super(owningScreen, owningEntryList, configElement);
        }

        @Override
        public boolean enabled() {
            return super.enabled() && masterOn(this.owningEntryList);
        }
    }
}
