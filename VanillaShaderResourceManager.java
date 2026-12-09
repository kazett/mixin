package dev.shaderbypass;

import net.minecraft.client.MinecraftClient;
import net.minecraft.resource.*;
import net.minecraft.util.Identifier;

import java.io.IOException;
import java.io.InputStream;
import java.util.*;
import java.util.function.Predicate;
import java.util.stream.Stream;

/** Delegating ResourceManager: gui.* and rendertype_text.* core shaders always come from vanilla. */
public class VanillaShaderResourceManager implements ResourceManager {
    private final ResourceManager delegate;

    public VanillaShaderResourceManager(ResourceManager delegate) { this.delegate = delegate; }

    private static boolean targeted(Identifier id) {
        if (!"minecraft".equals(id.getNamespace())) return false;
        String p = id.getPath();
        return p.startsWith("shaders/core/gui.") || p.startsWith("shaders/core/rendertype_text.");
    }

    private Optional<Resource> vanilla(Identifier id) {
        try {
            ResourcePack pack = MinecraftClient.getInstance().getDefaultResourcePack();
            InputSupplier<InputStream> in = pack.open(ResourceType.CLIENT_RESOURCES, id);
            return in == null ? Optional.empty() : Optional.of(new Resource(pack, in));
        } catch (Exception e) {
            return Optional.empty();
        }
    }

    @Override public Set<String> getAllNamespaces() { return delegate.getAllNamespaces(); }

    @Override public Optional<Resource> getResource(Identifier id) {
        if (targeted(id)) { Optional<Resource> v = vanilla(id); if (v.isPresent()) return v; }
        return delegate.getResource(id);
    }

    @Override public List<Resource> getAllResources(Identifier id) {
        if (targeted(id)) { Optional<Resource> v = vanilla(id); if (v.isPresent()) return List.of(v.get()); }
        return delegate.getAllResources(id);
    }

    @Override public Map<Identifier, Resource> findResources(String start, Predicate<Identifier> filter) {
        Map<Identifier, Resource> out = new LinkedHashMap<>(delegate.findResources(start, filter));
        for (Map.Entry<Identifier, Resource> e : out.entrySet()) {
            if (targeted(e.getKey())) vanilla(e.getKey()).ifPresent(e::setValue);
        }
        return out;
    }

    @Override public Map<Identifier, List<Resource>> findAllResources(String start, Predicate<Identifier> filter) {
        Map<Identifier, List<Resource>> out = new LinkedHashMap<>(delegate.findAllResources(start, filter));
        for (Map.Entry<Identifier, List<Resource>> e : out.entrySet()) {
            if (targeted(e.getKey())) vanilla(e.getKey()).ifPresent(r -> e.setValue(List.of(r)));
        }
        return out;
    }

    @Override public Stream<ResourcePack> streamResourcePacks() { return delegate.streamResourcePacks(); }
}
