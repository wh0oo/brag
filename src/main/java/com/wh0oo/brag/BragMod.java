package com.wh0oo.brag;

import com.mojang.brigadier.CommandDispatcher;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.minecraft.ChatFormatting;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.HoverEvent;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.network.chat.TextColor;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemStackTemplate;
import net.minecraft.world.item.Rarity;

public class BragMod implements ModInitializer {
    public static final String MOD_ID = "brag";

    @Override
    public void onInitialize() {
        CommandRegistrationCallback.EVENT.register((dispatcher, registryAccess, environment) ->
            registerBragCommand(dispatcher)
        );
    }

    private static void registerBragCommand(CommandDispatcher<CommandSourceStack> dispatcher) {
        dispatcher.register(
            Commands.literal("brag")
                .requires(source -> source.getEntity() instanceof ServerPlayer)
                .executes(context -> {
                    ServerPlayer player = context.getSource().getPlayerOrException();
                    ItemStack stack = player.getMainHandItem();

                    if (stack.isEmpty()) {
                        player.sendSystemMessage(Component.literal("You are not holding anything to brag about."));
                        return 1;
                    }

                    MinecraftServer server = context.getSource().getServer();

                    ChatFormatting rarityColor = rarityColor(stack.getRarity());

                    MutableComponent itemComponent = Component.literal("[")
                        .append(stack.getCount() > 1 ? stack.getCount() + "x " : "")
                        .append(stack.getHoverName().copy())
                        .append("]")
                        .withStyle(style -> style
                            .withColor(TextColor.fromLegacyFormat(rarityColor))
			    .withUnderlined(true)
                            .withHoverEvent(
                                new HoverEvent.ShowItem(ItemStackTemplate.fromNonEmptyStack(stack))
                            )
                        );

                    Component message = Component.literal(player.getName().getString())
                        .append(" is flexing ")
                        .append(itemComponent);

                    server.getPlayerList().broadcastSystemMessage(message, false);

                    return 1;
                })
        );
    }

    private static ChatFormatting rarityColor(Rarity rarity) {
        return switch (rarity) {
            case UNCOMMON -> ChatFormatting.YELLOW;
            case RARE     -> ChatFormatting.AQUA;
            case EPIC     -> ChatFormatting.LIGHT_PURPLE;
            default       -> ChatFormatting.WHITE;
        };
    }
}