package net.hyper.nicknames.registry;

import com.mojang.brigadier.Command;
import com.mojang.brigadier.arguments.StringArgumentType;
import net.hyper.nicknames.Nicknames;
import net.hyper.nicknames.config.NicknamesConfig;
import net.minecraft.ChatFormatting;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.Style;
import net.minecraft.world.entity.player.Player;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.neoforge.event.RegisterCommandsEvent;

public interface NicknameCommands {
    @SubscribeEvent
    static void regNickCommand(RegisterCommandsEvent event) {
        event.getDispatcher().register(Commands.literal("nick")
                .then(Commands.literal("set")
                        .then(Commands.argument("nick", StringArgumentType.string())
                                .executes(context -> {
                                    CommandSourceStack source = context.getSource();
                                    Player player = source.getPlayer();
                                    String nick = StringArgumentType.getString(context, "nick");

                                    if (player != null) {
                                        if (nick.isEmpty()) {
                                            player.setData(NicknameDataAttachments.HAS_NICKNAME, false);
                                            player.setData(NicknameDataAttachments.NICKNAME, "");
                                            player.displayClientMessage(Component.literal("Removed your nickname").withStyle(ChatFormatting.GRAY), false);
                                        } else {
                                            int length = nick.length();
                                            if (length > NicknamesConfig.maxNick) {
                                                player.displayClientMessage(Component.literal("Nickname exceeds character limit").withStyle(ChatFormatting.RED), false);
                                            } else if (nick.equals(" ")) {
                                                player.displayClientMessage(Component.literal("Nickname cannot be empty").withStyle(ChatFormatting.RED), false);
                                            } else {
                                                player.setData(NicknameDataAttachments.HAS_NICKNAME, true);
                                                player.setData(NicknameDataAttachments.NICKNAME, nick);
                                                player.displayClientMessage(Component.literal("Set nickname to: " + nick).withStyle(ChatFormatting.GRAY), false);
                                            }
                                        }
                                    }
                                    
                                    return Command.SINGLE_SUCCESS;
                                })
                        )
                )
                .then(Commands.literal("clear")
                        .executes(context -> {
                            CommandSourceStack source = context.getSource();
                            Player player = source.getPlayer();

                            if (player != null) {
                                player.setData(NicknameDataAttachments.HAS_NICKNAME, false);
                                player.setData(NicknameDataAttachments.NICKNAME, "");
                                player.displayClientMessage(Component.literal("Removed your nickname").withStyle(ChatFormatting.GRAY), false);
                            }

                            return Command.SINGLE_SUCCESS;
                        })
                )
                .then(Commands.literal("color").requires((serverCommandSource -> NicknamesConfig.showColor))
                        .then(Commands.argument("color", StringArgumentType.string())
                                .executes(context -> {
                                    String color = StringArgumentType.getString(context, "color");
                                    CommandSourceStack source = context.getSource();
                                    Player player = source.getPlayer();

                                    if (player != null) {
                                        if (!NicknamesConfig.showColor) {
                                            player.displayClientMessage(Component.literal("Changing your color has been disabled").withStyle(ChatFormatting.GRAY), false);
                                            return Command.SINGLE_SUCCESS;
                                        }

                                        if (Nicknames.isValidHex(color)) {
                                            player.setData(NicknameDataAttachments.HAS_COLOR, true);
                                            player.setData(NicknameDataAttachments.COLOR, color);
                                            int nameColor = Nicknames.convertToHex(color);

                                            player.displayClientMessage(Component.literal("Changed name color to: ").withStyle(ChatFormatting.GRAY).append(Component.literal("0x" + color.toUpperCase()).setStyle(Style.EMPTY.withColor(nameColor))), false);

                                        } else {
                                            player.setData(NicknameDataAttachments.HAS_COLOR, false);
                                            player.setData(NicknameDataAttachments.COLOR, "");
                                            player.displayClientMessage(Component.literal("Should be a valid hex code, removed your color.").withStyle(ChatFormatting.GRAY), false);
                                        }
                                    }

                                    return Command.SINGLE_SUCCESS;
                                })
                        )
                )
        );
    }
}
