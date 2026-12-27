package org.wildeprojekt.pronouns.impl.command;

import com.mojang.brigadier.Command;
import com.mojang.brigadier.CommandDispatcher;
import org.wildeprojekt.pronouns.api.Pronouns;
import org.wildeprojekt.pronouns.api.PronounsApi;
import org.wildeprojekt.pronouns.impl.ProjektPronouns;
import org.wildeprojekt.pronouns.impl.data.PronounList;
import me.lucko.fabric.api.permissions.v0.Permissions;
import net.minecraft.ChatFormatting;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import java.util.Map;

import static com.mojang.brigadier.arguments.StringArgumentType.getString;
import static org.wildeprojekt.pronouns.impl.command.PronounsArgument.pronouns;
import static net.minecraft.commands.Commands.literal;

public class PronounsCommand {
    public static void register(CommandDispatcher<CommandSourceStack> dispatcher) {
        dispatcher.register(literal("pronouns")
//                .then(literal("set")
                        .then(pronouns("pronouns")
                                .executes(ctx -> {
                                    ServerPlayer player = ctx.getSource().getPlayerOrException();
                                    String pronounsString = getString(ctx, "pronouns");

                                    Map<String, Component> pronounTexts = PronounList.get().getCalculatedPronounStrings();
                                    boolean isCustom = !pronounTexts.containsKey(pronounsString);
                                    if (isCustom && !ProjektPronouns.config.allowCustom()) {
                                        ctx.getSource().sendFailure(Component.translatable("wildeprojekt.command.pronouns.set_fail"));
                                        return 0;
                                    }

//                                    int maxLength = ProjektPronouns.config.maxPronounLength();
//                                    if (isCustom && maxLength > 0 && pronounsString.length() > maxLength) {
//                                        ctx.getSource().sendFailure(Component.translatable("The server administrator has limited the length of custom pronouns to " + maxLength + "."));
//                                        return 0;
//                                    }

                                    Pronouns pronouns = Pronouns.fromString(pronounsString);

                                    if (!PronounsApi.getSetter().setPronouns(player, pronouns)) {
                                        ctx.getSource().sendFailure(Component.translatable("wildeprojekt.command.pronouns.set_fail"));
                                    } else {
                                        ctx.getSource().sendSuccess(() -> Component.translatable("wildeprojekt.command.pronouns.set")
                                                .append(pronouns.formatted())
                                                .withStyle(ChatFormatting.GREEN), false);
                                    }

                                    return Command.SINGLE_SUCCESS;
                                })
//                        )
                ).then(literal("reload")
                        .requires(ctx -> Permissions.check(ctx, "wildeprojekt.pronouns.reload", 4))
                        .executes(ctx -> {
                            ProjektPronouns.reloadConfig();
                            ctx.getSource().sendSuccess(() -> Component.translatable("wildeprojekt.command.pronouns.reload").withStyle(ChatFormatting.GREEN), true);
                            return Command.SINGLE_SUCCESS;
                        })
//                ).then(literal("unset")
//                        .executes(ctx -> {
//                            ServerPlayer player = ctx.getSource().getPlayerOrException();
//                            if (!PronounsApi.getSetter().setPronouns(player, null)) {
//                                ctx.getSource().sendFailure(Component.translatable("Failed to update pronouns, sorry"));
//                            } else {
//                                ctx.getSource().sendSuccess(() -> Component.translatable("Cleared your pronouns!")
//                                        .withStyle(ChatFormatting.GREEN), false);
//                            }
//                            return Command.SINGLE_SUCCESS;
//                        })
//                ).then(literal("show")
//                        .then(argument("player", EntityArgument.player())
//                                .executes(ctx -> {
//                                    ServerPlayer player = EntityArgument.getPlayer(ctx, "player");
//                                    Pronouns pronouns = PronounsApi.getReader().getPronouns(player);
//                                    if (pronouns != null) {
//                                        ctx.getSource().sendSuccess(() -> Component.translatable("")
//                                                .append(player.getDisplayName())
//                                                .append(Component.translatable("'s pronouns are ")
//                                                        .append(pronouns.formatted())), false);
//                                    } else {
//                                        ctx.getSource().sendSuccess(() -> Component.translatable("")
//                                                .append(player.getDisplayName())
//                                                .append(Component.translatable(" has not set any pronouns.")), false);
//                                    }
//                                    return Command.SINGLE_SUCCESS;
//                                })
//                        )
                )
        );
    }
}
