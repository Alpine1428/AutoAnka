package com.alpine.autoanka;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.command.v2.ClientCommandRegistrationCallback;
import net.fabricmc.fabric.api.client.command.v2.ClientCommandManager;
import com.mojang.brigadier.arguments.StringArgumentType;
import net.minecraft.text.Text;

public class AutoAnkaClient implements ClientModInitializer {

    public static boolean enabled = false;

    @Override
    public void onInitializeClient() {
        ClientCommandRegistrationCallback.EVENT.register((dispatcher, registryAccess) -> {
            dispatcher.register(
                ClientCommandManager.literal("autoanka")
                    .then(ClientCommandManager.argument("toggle", StringArgumentType.word())
                        .suggests((ctx, builder) -> {
                            builder.suggest("on");
                            builder.suggest("off");
                            return builder.buildFuture();
                        })
                        .executes(ctx -> {
                            String arg = StringArgumentType.getString(ctx, "toggle");
                            if (arg.equalsIgnoreCase("on")) {
                                enabled = true;
                                ctx.getSource().sendFeedback(
                                    Text.literal("\u00a7a[AutoAnka] \u00a7fMod enabled!")
                                );
                            } else if (arg.equalsIgnoreCase("off")) {
                                enabled = false;
                                AnkaProcessor.reset();
                                ctx.getSource().sendFeedback(
                                    Text.literal("\u00a7c[AutoAnka] \u00a7fMod disabled!")
                                );
                            } else {
                                ctx.getSource().sendFeedback(
                                    Text.literal("\u00a7e[AutoAnka] \u00a7fUsage: /autoanka on/off")
                                );
                            }
                            return 1;
                        })
                    )
            );
        });
    }
}
