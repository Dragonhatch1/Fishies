package com.xyrth.fishies.mixins;

import net.minecraft.block.Block;
import net.minecraft.client.renderer.RenderBlocks;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import com.xyrth.fishies.client.decor.RiverDecorations;

/**
 * After any block is drawn into a chunk, lets the river decorations add a plant above suitable ground. This vanilla
 * method is used by both vanilla chunk building and Angelica's, so the plants work with either.
 */
@Mixin(RenderBlocks.class)
public abstract class MixinRenderBlocks {

    @Inject(method = "renderBlockByRenderType", at = @At("RETURN"), cancellable = true)
    private void fishies$renderRiverDecorations(Block block, int x, int y, int z, CallbackInfoReturnable<Boolean> cir) {
        if (RiverDecorations.render((RenderBlocks) (Object) this, block, x, y, z)) {
            cir.setReturnValue(Boolean.TRUE);
        }
    }
}
