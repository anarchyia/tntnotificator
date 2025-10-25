package lykavii.xyz;

import com.mojang.brigadier.arguments.DoubleArgumentType;
import net.fabricmc.fabric.api.client.command.v2.ClientCommandRegistrationCallback;
import net.fabricmc.fabric.api.client.command.v2.ClientCommandManager;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;

public class ModCommands {

    public static void register() {
        ClientCommandRegistrationCallback.EVENT.register((dispatcher, registryAccess) -> {
            dispatcher.register(ClientCommandManager.literal("tntnotificator")
                    .then(ClientCommandManager.literal("distance")
                            .then(ClientCommandManager.argument("blocks", DoubleArgumentType.doubleArg(0, 20))
                                    .executes(context -> {
                                        double distance = DoubleArgumentType.getDouble(context, "blocks");
                                        Config.setDetectionDistance(distance);

                                        context.getSource().sendFeedback(
                                                Text.literal("TNT detection distance set to ")
                                                        .append(Text.literal(String.format("%.1f", distance))
                                                                .formatted(Formatting.GOLD))
                                                        .append(Text.literal(" blocks."))
                                        );
                                        return 1;
                                    }))
                    )
                    .executes(context -> {
                        context.getSource().sendFeedback(
                                Text.literal("Current distance: ")
                                        .append(Text.literal(String.format("%.1f", Config.getDetectionDistance()))
                                                .formatted(Formatting.GOLD))
                                        .append(Text.literal(" blocks."))
                        );
                        return 1;
                    }));
        });
    }
}