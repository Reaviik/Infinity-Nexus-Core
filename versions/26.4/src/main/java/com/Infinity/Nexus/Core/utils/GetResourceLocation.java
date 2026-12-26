package com.Infinity.Nexus.Core.utils;

import net.minecraft.resources.Identifier;

public class GetResourceLocation {

    public static Identifier withNamespaceAndPath(String namespace, String path) {
        return Identifier.fromNamespaceAndPath(namespace, path);
    }

    public static Identifier withPath(String path) {
        return Identifier.withDefaultNamespace(path);
    }
    public static Identifier parse(String path) {
        return Identifier.parse(path);
    }

}
