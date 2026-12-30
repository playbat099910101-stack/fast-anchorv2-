package fastanchor;

import net.fabricmc.api.ClientModInitializer;
import net.minecraft.block.AbstractBlock;
import net.minecraft.block.Block;
import net.minecraft.block.Material;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.minecraft.block.BlockRenderType;
import net.minecraft.block.BlockState;
import net.minecraft.client.options.KeyBinding;
import net.minecraft.text.LiteralText;
import org.lwjgl.glfw.GLFW;
import net.minecraft.sound.BlockSoundGroup;
import net.minecraft.util.Identifier;
import net.minecraft.util.registry.Registry;

public class FastAnchor implements ClientModInitializer {
    public static final Block GHOST = new Block(AbstractBlock.Settings.of(Material.STONE)
            .strength(50.0F, 1200.0F).nonOpaque().sounds(BlockSoundGroup.STONE)) {
        // Invisible, but still solid and clickable until the server updates it.
        @Override
        public BlockRenderType getRenderType(BlockState state) {
            return BlockRenderType.INVISIBLE;
        }
    };
    public static boolean enabled = true;

    @Override
    public void onInitializeClient() {
        Registry.register(Registry.BLOCK, new Identifier("herosanchoroptimizer", "fake_anchor"), GHOST);

        KeyBinding toggle = KeyBindingHelper.registerKeyBinding(
                new KeyBinding("Toggle Fast Anchor", GLFW.GLFW_KEY_K, "Fast Anchor"));
        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            while (toggle.wasPressed()) {
                enabled = !enabled;
                if (client.player != null) {
                    client.player.sendMessage(new LiteralText("Fast Anchor: " + (enabled ? "ON" : "OFF")), true);
                }
            }
        });
    }
}
