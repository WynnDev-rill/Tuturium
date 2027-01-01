#include <dlfcn.h>
#include <vulkan/vulkan.h>

// Android 26-27 provide Vulkan 1.0. Keep the CPU backend loadable there,
// and resolve ggml's direct Vulkan 1.1 call only on newer devices.
extern "C" void __wrap_vkGetPhysicalDeviceFeatures2(
        VkPhysicalDevice device, VkPhysicalDeviceFeatures2 *features) {
    static auto query = reinterpret_cast<PFN_vkGetPhysicalDeviceFeatures2>(
        dlsym(RTLD_DEFAULT, "vkGetPhysicalDeviceFeatures2"));
    if (query) query(device, features);
    else vkGetPhysicalDeviceFeatures(device, &features->features);
}
