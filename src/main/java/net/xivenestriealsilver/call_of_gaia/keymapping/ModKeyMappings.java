package net.xivenestriealsilver.call_of_gaia.keymapping;

import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.client.KeyMapping;
import net.neoforged.neoforge.common.util.Lazy;
import org.lwjgl.glfw.GLFW;

public class ModKeyMappings {
    private static final KeyMapping KEY_MAPPING_ACTIVATE_TAROT = new KeyMapping("key.call_of_gaia.tarot",
            InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_G, "key.call_of_gaia.category");
    public static final Lazy<KeyMapping> PRESS_ACTIVATE_TAROT = Lazy.of(() -> KEY_MAPPING_ACTIVATE_TAROT);

    private static final KeyMapping KEY_MAPPING_TOGGLE_SPELL_WHEEL = new KeyMapping("key.call_of_gaia.toggle_spell_wheel",
            InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_H, "key.call_of_gaia.category");
    public static final Lazy<KeyMapping> OPEN_SPELL_WHEEL_TOGGLE = Lazy.of(() -> KEY_MAPPING_TOGGLE_SPELL_WHEEL);

    private static final KeyMapping KEY_MAPPING_HOLD_SPELL_WHEEL = new KeyMapping("key.call_of_gaia.hold_spell_wheel",
            InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_H, "key.call_of_gaia.category");
    public static final Lazy<KeyMapping> OPEN_SPELL_WHEEL_HOLD = Lazy.of(() -> KEY_MAPPING_HOLD_SPELL_WHEEL);

    public static void register() {
        // Register key mappings here if needed
    }

}
