package net.donila.friend.forge;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Supplier;
import net.donila.friend.platform.Registry;
import net.minecraft.core.MappedRegistry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.level.block.Block;
import net.minecraftforge.common.Tags;
import net.minecraftforge.event.BuildCreativeModeTabContentsEvent;
import net.minecraftforge.event.entity.EntityAttributeCreationEvent;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.event.lifecycle.FMLLoadCompleteEvent;
import net.minecraftforge.registries.RegisterEvent;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Forge implementation of the loader-side registrations.
 *
 * <p>Forge freezes the vanilla registries before mods are constructed and opens them again only
 * for its register stage, so entries are queued here and replayed when Forge asks.
 */
public final class ForgeRegistry implements Registry {

    private static final Logger LOGGER = LoggerFactory.getLogger("mcfriend");

    private static final Map<EntityType<? extends LivingEntity>, Supplier<AttributeSupplier.Builder>> ATTRIBUTES = new LinkedHashMap<>();
    private static final Map<ResourceKey<CreativeModeTab>, TabEntries> TABS = new LinkedHashMap<>();
    private static final List<Pending<?>> PENDING = new ArrayList<>();
    private static final Map<ResourceKey<?>, MappedRegistry<?>> OPENED = new LinkedHashMap<>();

    private record Pending<T>(net.minecraft.core.Registry<T> registry, ResourceLocation id, T value) {

        void apply(RegisterEvent event) {
            if (!event.getRegistryKey().equals(registry.key())) {
                return;
            }
            // The key type is a capture of "? extends Registry<T>", which the event cannot
            // bind to the value type on its own.
            register(event);
        }

        @SuppressWarnings({"unchecked", "rawtypes"})
        private void register(RegisterEvent event) {
            event.register((ResourceKey) registry.key(), id, () -> value);
        }
    }

    static void init(IEventBus modBus) {
        // 1.20.1 fires one event per registry, so lowest priority is what puts the replay after
        // every other listener of that registry - the same moment the single 1.21 event had.
        modBus.addListener(EventPriority.LOWEST, (RegisterEvent event) -> {
            PENDING.forEach(pending -> pending.apply(event));

            // Entries are in place by now, so a registry opened for eager construction can be
            // closed again without leaving unregistered holders behind.
            MappedRegistry<?> opened = OPENED.remove(event.getRegistryKey());
            if (opened != null) {
                freeze(opened);
            }
        });

        modBus.addListener((EntityAttributeCreationEvent event) ->
                ATTRIBUTES.forEach((type, attributes) -> event.put(type, attributes.get().build())));

        modBus.addListener((BuildCreativeModeTabContentsEvent event) -> {
            TabEntries callback = TABS.get(event.getTabKey());
            if (callback != null) {
                callback.modify(entry -> event.accept(() -> entry));
            }
        });

        // Safety net: every registry opened for eager construction has to end up frozen again,
        // even if Forge never fired its own register event for that registry.
        modBus.addListener((FMLLoadCompleteEvent event) -> {
            OPENED.values().forEach(ForgeRegistry::freeze);
            OPENED.clear();
        });
    }

    /**
     * Forge freezes the vanilla registries before mods are constructed, but several vanilla
     * constructors ({@code EntityType}, {@code Item}) attach an intrusive holder to their registry,
     * and the shared code builds those objects eagerly. The affected registries are therefore
     * opened for the length of the shared init and closed once the entries have been replayed.
     */
    // BuiltInRegistries is deprecated for adding entries; reading the registry object is the only
    // way to reach the instance the vanilla constructors hold, so the warning is unavoidable.
    @SuppressWarnings("deprecation")
    static void openRegistries() {
        open(BuiltInRegistries.ENTITY_TYPE);
        open(BuiltInRegistries.ATTRIBUTE);
        open(BuiltInRegistries.ITEM);
        open(BuiltInRegistries.MENU);
        open(BuiltInRegistries.SOUND_EVENT);
    }

    // unfreeze is deprecated for mods; it is exactly the freeze control this class has to undo and
    // redo around the shared init, and Forge itself does the same around its register stage.
    @SuppressWarnings("deprecation")
    private static void open(net.minecraft.core.Registry<?> registry) {
        if (registry instanceof MappedRegistry<?> mapped) {
            mapped.unfreeze();
            OPENED.put(mapped.key(), mapped);
        }
    }

    /**
     * Closes a registry that was opened for eager construction.
     *
     * <p>1.20.1 wraps vanilla registries in its own delegate, and freezing it validates that no
     * holder was left unbound. A failed validation means the registry simply stays open, which is
     * the state it was in before this class touched it, so it is reported instead of thrown: the
     * game keeps loading and the log names the registry.
     */
    private static void freeze(MappedRegistry<?> mapped) {
        try {
            mapped.freeze();
        } catch (RuntimeException failure) {
            LOGGER.warn("mcfriend: could not close registry {} again, it stays open", mapped.key(), failure);
        }
    }

    @Override
    public <T> T register(net.minecraft.core.Registry<T> registry, ResourceLocation id, T value) {
        PENDING.add(new Pending<>(registry, id, value));
        return value;
    }

    @Override
    public void entityAttributes(EntityType<? extends LivingEntity> type, Supplier<AttributeSupplier.Builder> attributes) {
        ATTRIBUTES.put(type, attributes);
    }

    @Override
    public void creativeTab(ResourceKey<CreativeModeTab> tab, TabEntries callback) {
        TABS.put(tab, callback);
    }

    @Override
    public TagKey<Block> conventionalOres() {
        return Tags.Blocks.ORES;
    }
}
