package com.bala.customenu.mixin;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.screen.TitleScreen;
import net.minecraft.client.gui.screen.multiplayer.ConnectScreen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.network.ServerAddress;
import net.minecraft.client.network.ServerInfo;
import net.minecraft.text.Text;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(TitleScreen.class)
public abstract class TitleScreenMixin {


    @Inject(method = "init", at = @At("TAIL"))
    private void customenu$replaceMainButtons(CallbackInfo ci) {
        String singleplayerText =
            Text.translatable("menu.singleplayer").getString();

        String multiplayerText =
            Text.translatable("menu.multiplayer").getString();

        String realmsText =
            Text.translatable("menu.online").getString();

        ButtonWidget multiplayerButton = null;

        for (var child : ((TitleScreen) (Object) this).children()) {
            if (!(child instanceof ButtonWidget button)) {
                continue;
            }

            String label = button.getMessage().getString();

            System.out.println(
                "[customenu] Trouvé : \"" + label + "\""
            );

            if (label.equals(singleplayerText)) {
                button.visible = false;
                button.active = false;

                System.out.println("[customenu] Singleplayer masqué.");
            }

            if (label.equals(multiplayerText)) {
                multiplayerButton = button;
                try {
                    button.setMessage(Text.literal("Entrée sur le serveur"));
                } catch (Throwable ignored) {
                }
            }

            if (
                label.equals(realmsText)
                || label.toLowerCase().contains("realms")
            ) {
                button.visible = false;
                button.active = false;

                System.out.println("[customenu] Realms masqué.");
            }
        }

        if (multiplayerButton == null) {
            System.out.println(
                "[customenu] Multiplayer introuvable."
            );
            return;
        }

        int x = multiplayerButton.getX();
        int y = multiplayerButton.getY();
        int width = multiplayerButton.getWidth();
        int height = multiplayerButton.getHeight();

        System.out.println("[customenu] Multiplayer button found at " + x + "," + y);

        // Replace the multiplayer button with a direct-connect button that
        // connects to the configured server when pressed.
        ButtonWidget connectBtn = ButtonWidget.builder(
            Text.literal("Entrée sur le serveur"),
            button -> customenu$connectToServer()
        )
        .dimensions(x, y, width, height)
        .build();

        boolean replaced = false;
        try {
            for (Class<?> cc = TitleScreen.class; cc != null && !replaced; cc = cc.getSuperclass()) {
                for (var f : cc.getDeclaredFields()) {
                    if (!java.util.List.class.isAssignableFrom(f.getType())) continue;
                    f.setAccessible(true);
                    try {
                        Object val = f.get((TitleScreen) (Object) this);
                        if (val instanceof java.util.List list) {
                            int idx = -1;
                            for (int i = 0; i < list.size(); i++) {
                                if (list.get(i) == multiplayerButton) {
                                    idx = i;
                                    break;
                                }
                            }
                            if (idx != -1) {
                                list.set(idx, connectBtn);
                                replaced = true;
                                break;
                            }
                        }
                    } catch (Throwable ignored) {
                    }
                }
            }
        } catch (Throwable t) {
            t.printStackTrace();
        }

        if (!replaced) {
            // Fallback: try to invoke an add method (if replacement failed, add instead)
            try {
                Class<?> c = TitleScreen.class;
                while (c != null && !replaced) {
                    for (var m : c.getDeclaredMethods()) {
                        if (m.getParameterCount() != 1) continue;
                        Class<?> p = m.getParameterTypes()[0];
                        if (p.isAssignableFrom(connectBtn.getClass())) {
                            m.setAccessible(true);
                            m.invoke((TitleScreen) (Object) this, connectBtn);
                            replaced = true;
                            break;
                        }
                    }
                    c = c.getSuperclass();
                }
            } catch (Throwable t) {
                t.printStackTrace();
            }
        }

        System.out.println(replaced ? "[customenu] Multiplayer replaced with direct-connect." : "[customenu] Failed to replace multiplayer button.");
    }

    @Unique
    private void customenu$connectToServer() {
        MinecraftClient client = MinecraftClient.getInstance();

        if (client == null) {
            System.out.println("[customenu] MinecraftClient introuvable.");
            return;
        }

        try {
            ServerAddress address = ServerAddress.parse("92.222.197.65:25565");

            ServerInfo serverInfo = new ServerInfo(
                "92.222.197.65",
                "92.222.197.65:25565",
                ServerInfo.ServerType.OTHER
            );

            ConnectScreen.connect(
                (TitleScreen) (Object) this,
                client,
                address,
                serverInfo,
                false,
                null
            );
        } catch (Throwable t) {
            t.printStackTrace();
        }
    }
}