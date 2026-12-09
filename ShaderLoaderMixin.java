package dev.shaderbypass.mixin;

import dev.shaderbypass.VanillaShaderResourceManager;
import net.minecraft.client.gl.ShaderLoader;
import net.minecraft.resource.ResourceManager;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

@Mixin(ShaderLoader.class)
public class ShaderLoaderMixin {
    // Wrap the ResourceManager used while scanning/reading shaders during reload.
    @ModifyVariable(method = "prepare(Lnet/minecraft/resource/ResourceManager;Lnet/minecraft/util/profiler/Profiler;)Lnet/minecraft/client/gl/ShaderLoader$Definitions;",
            at = @At("HEAD"), argsOnly = true, ordinal = 0)
    private ResourceManager shaderbypass$wrap(ResourceManager original) {
        return new VanillaShaderResourceManager(original);
    }
}
