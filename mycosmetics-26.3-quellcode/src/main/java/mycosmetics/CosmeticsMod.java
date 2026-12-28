package mycosmetics;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keymapping.v1.KeyMappingHelper;
import net.fabricmc.fabric.api.client.rendering.v1.LivingEntityRenderLayerRegistrationCallback;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.renderer.entity.player.AvatarRenderer;
import net.minecraft.resources.Identifier;
import com.mojang.blaze3d.platform.InputConstants;

import java.io.*;
import java.nio.file.*;
import java.util.Properties;

public class CosmeticsMod implements ClientModInitializer {
    public static final String[] IDS = {"wings", "hat", "fox", "bamboo"};
    public static final String[] NAMES = {"Blaue Flügel", "Pilzhut", "Schulterfuchs", "Bambusstab"};
    private static final Properties SETTINGS = new Properties();
    private static final Path FILE = FabricLoader.getInstance().getConfigDir().resolve("mycosmetics.properties");

    public static boolean isOn(String id) {
        return Boolean.parseBoolean(SETTINGS.getProperty(id, "false"));
    }

    public static void toggle(String id) {
        SETTINGS.setProperty(id, String.valueOf(!isOn(id)));
        try (OutputStream out = Files.newOutputStream(FILE)) {
            SETTINGS.store(out, "My Cosmetics");
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    @Override
    public void onInitializeClient() {
        if (Files.exists(FILE)) {
            try (InputStream in = Files.newInputStream(FILE)) {
                SETTINGS.load(in);
            } catch (IOException e) {
                e.printStackTrace();
            }
        }
        KeyMapping.Category category = KeyMapping.Category.register(Identifier.fromNamespaceAndPath("mycosmetics", "main"));
        KeyMapping key = KeyMappingHelper.registerKeyMapping(new KeyMapping(
                "Cosmetics Menü", InputConstants.Type.KEYBOARD, InputConstants.KEY_O, category));
        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            while (key.consumeClick()) client.gui.setScreen(new CosmeticsScreen());
        });
        LivingEntityRenderLayerRegistrationCallback.EVENT.register((type, renderer, helper, context) -> {
            if (renderer instanceof AvatarRenderer avatar) helper.register(new CosmeticsLayer(avatar));
        });
    }
}
