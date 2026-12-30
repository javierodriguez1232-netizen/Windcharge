package showcase.windmacro;

import com.mojang.blaze3d.platform.InputConstants;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.resources.Identifier;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import org.lwjgl.glfw.GLFW;

public class WindMacro implements ClientModInitializer {
    // Ticks to hold each pose (20 ticks = 1 second). Raise these to make it slower on camera.
    private static final int AIM_TICKS = 2;
    private static final int RETURN_TICKS = 2;

    private KeyMapping key;
    private int tick = -1; // -1 means idle
    private int oldSlot;
    private float oldPitch;

    @Override
    public void onInitializeClient() {
        KeyMapping.Category category = KeyMapping.Category.register(
                Identifier.fromNamespaceAndPath("windmacro", "main"));
        key = KeyBindingHelper.registerKeyBinding(new KeyMapping(
                "key.windmacro.throw", InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_R, category));
        ClientTickEvents.END_CLIENT_TICK.register(this::onTick);
    }

    private void onTick(Minecraft mc) {
        boolean pressed = false;
        while (key.consumeClick()) pressed = true;

        LocalPlayer player = mc.player;
        // Singleplayer only.
        if (player == null || mc.gameMode == null || !mc.hasSingleplayerServer() || !player.isAlive()) {
            tick = -1;
            return;
        }

        if (tick < 0) {
            if (!pressed || mc.screen != null) return;
            int slot = findWindCharge(player);
            if (slot < 0) return;
            oldSlot = player.getInventory().getSelectedSlot();
            oldPitch = player.getXRot();
            player.getInventory().setSelectedSlot(slot);
            player.setXRot(90.0F); // straight down
            tick = 0;
            return;
        }

        tick++;
        if (tick == AIM_TICKS) {
            player.setXRot(90.0F);
            if (mc.gameMode.useItem(player, InteractionHand.MAIN_HAND) instanceof InteractionResult.Success) {
                player.swing(InteractionHand.MAIN_HAND);
            }
        } else if (tick >= AIM_TICKS + RETURN_TICKS) {
            player.setXRot(oldPitch);
            player.getInventory().setSelectedSlot(oldSlot);
            tick = -1;
        }
    }

    private static int findWindCharge(LocalPlayer player) {
        for (int i = 0; i < 9; i++) {
            ItemStack stack = player.getInventory().getItem(i);
            if (stack.is(Items.WIND_CHARGE)) return i;
        }
        return -1;
    }
}
