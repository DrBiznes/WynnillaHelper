package com.wynnillahelper.respackopts;

import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import net.fabricmc.loader.api.FabricLoader;

/**
 * Every Respackopts call in the mod lives here. Respackopts is optional and has no public API for
 * other mods, so this goes through reflection and treats any failure as "not available".
 *
 * Packs are found by their Respackopts id (the {@code id} in the pack's respackopts.json5), which
 * stays the same across pack versions.
 */
public final class RespackoptsBridge {
    private static final String META_CACHE = "io.gitlab.jfronny.respackopts.util.MetaCache";
    private static final String SAVE_ARGUMENTS = "io.gitlab.jfronny.respackopts.integration.SaveHook$Arguments";

    private RespackoptsBridge() {}

    public static boolean isLoaded() {
        return FabricLoader.getInstance().isModLoaded("respackopts");
    }

    /** An enum option of a pack, as currently held in memory by Respackopts. */
    public record EnumOption(Object entry, String value, String defaultValue, List<String> values) {}

    /**
     * Reads a top-level enum option of the pack with the given Respackopts id, or returns null when
     * Respackopts does not know the pack or the pack has no such option.
     */
    public static EnumOption findEnumOption(String packId, String optionName) throws ReflectiveOperationException {
        Class<?> metaCache = Class.forName(META_CACHE);
        Field statesField = metaCache.getDeclaredField("PACK_STATES");
        statesField.setAccessible(true);
        Map<?, ?> states = (Map<?, ?>) statesField.get(null);

        for (Object state : new ArrayList<>(states.values())) {
            if (!packId.equals(call(state, "packId"))) continue;

            Object branch = call(state, "configBranch");
            if (branch == null) return null;
            Object entry = branch.getClass().getMethod("get", String.class).invoke(branch, optionName);
            if (entry == null) return null;

            Method getValues;
            try {
                getValues = entry.getClass().getMethod("getValues");
            } catch (NoSuchMethodException e) {
                return null; // not an enum option
            }
            List<String> values = new ArrayList<>();
            for (Object value : (List<?>) getValues.invoke(entry)) {
                values.add(String.valueOf(value));
            }

            return new EnumOption(
                    entry, String.valueOf(call(entry, "getValue")), String.valueOf(call(entry, "getDefault")), values);
        }
        return null;
    }

    /**
     * Sets an option and has Respackopts save it to the pack's .rpo file and reload resources, the
     * same as pressing Done in its config screen.
     */
    public static void setAndSave(EnumOption option, String value) throws ReflectiveOperationException {
        option.entry().getClass().getMethod("setValue", Object.class).invoke(option.entry(), value);

        Class<?> argumentsClass = Class.forName(SAVE_ARGUMENTS);
        Constructor<?> constructor = argumentsClass.getConstructor(boolean.class, boolean.class, boolean.class);
        // flagResourcesForReload, reloadResourcesImmediately, reloadData
        Object arguments = constructor.newInstance(true, true, false);
        Class.forName(META_CACHE).getMethod("save", argumentsClass).invoke(null, arguments);
    }

    private static Object call(Object target, String method) throws ReflectiveOperationException {
        return target.getClass().getMethod(method).invoke(target);
    }
}
