package com.Infinity.Nexus.Core.utils;

import net.minecraft.resources.ResourceLocation;

public class GetResourceLocation {

    public static ResourceLocation withNamespaceAndPath(String namespace, String path) {
        return ResourceLocation.fromNamespaceAndPath(namespace, path);
    }

    public static ResourceLocation withPath(String path) {
        return ResourceLocation.withDefaultNamespace(path);
    }
    public static ResourceLocation parse(String path) {
        return ResourceLocation.parse(path);
    }

}
