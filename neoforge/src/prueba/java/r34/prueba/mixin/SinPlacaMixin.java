package r34.prueba.mixin;

import org.lwjgl.vulkan.VkPhysicalDeviceProperties;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

/** Solo para la prueba: el servidor que la corre no tiene placa de video y dibuja con el procesador. */
@Mixin(targets = "com.mojang.renderpearl.backend.vulkan.VulkanBackend")
abstract class SinPlacaMixin {
    @Redirect(method = "*", at = @At(value = "INVOKE", target = "Lorg/lwjgl/vulkan/VkPhysicalDeviceProperties;deviceType()I"), require = 0)
    private static int prueba$placa(VkPhysicalDeviceProperties p) { return p.deviceType() == 4 ? 2 : p.deviceType(); }
}
