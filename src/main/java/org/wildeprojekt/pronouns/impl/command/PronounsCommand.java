package org.wildeprojekt.pronouns.impl.command;

import com.mojang.brigadier.Command;
import com.mojang.brigadier.CommandDispatcher;

import org.wildeprojekt.pronouns.api.Pronouns;
import org.wildeprojekt.pronouns.api.PronounsApi;
import org.wildeprojekt.pronouns.impl.data.PronounList;
import org.wildeprojekt.pronouns.impl.ProjektPronouns;
import me.lucko.fabric.api.permissions.v0.Permissions;
import net.minecraft.server.command.ServerCommandSource;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;

import java.util.Map;

import static com.mojang.brigadier.arguments.StringArgumentType.getString;
import static org.wildeprojekt.pronouns.impl.command.PronounsArgument.pronouns;
import static net.minecraft.server.command.CommandManager.literal;

public class PronounsCommand {
    public static void register(CommandDispatcher<ServerCommandSource> dispatcher) {
        dispatcher.register(literal("pronouns")
//                .then(literal("set")
                    .then(pronouns("pronouns")
                        .executes(ctx -> {
                            ServerPlayerEntity player = ctx.getSource().getPlayer();
                            String pronounsString = getString(ctx, "pronouns");

                            Map<String, Text> pronounTexts = PronounList.get().getCalculatedPronounStrings();
                            if (!ProjektPronouns.config.allowCustom() && !pronounTexts.containsKey(pronounsString)) {
                                ctx.getSource().sendError(Text.translatable("wildeprojekt.command.pronouns.custom_disabled"));
                                return 0;
                            }

                            Pronouns pronouns;
                            if (pronounTexts.containsKey(pronounsString)) {
                                pronouns = new Pronouns(pronounsString, pronounTexts.get(pronounsString), false);
                            } else {
                                pronouns = new Pronouns(pronounsString, Text.literal(pronounsString), false);
                            }

                            if (!PronounsApi.getSetter().setPronouns(player, pronouns)) {
                                ctx.getSource().sendError(Text.translatable("wildeprojekt.command.pronouns.set_fail"));
                            } else {
                                ctx.getSource().sendFeedback(() -> Text.translatable("wildeprojekt.command.pronouns.set")
                                        .append(pronouns.formatted())
                                        .formatted(Formatting.RESET), false);
                            }

                            return Command.SINGLE_SUCCESS;
                        })
//                    )
                ).then(literal("reload")
                        .requires(ctx -> Permissions.check(ctx, "wildeprojekt.pronouns.reload", 4))
                        .executes(ctx -> {
                            ProjektPronouns.reloadConfig();
                            ctx.getSource().sendFeedback(() -> Text.translatable("wildeprojekt.command.pronouns.reload").formatted(Formatting.RESET), true);
                            return Command.SINGLE_SUCCESS;
                        })
//                ).then(literal("unset")
//                        .executes(ctx -> {
//                            ServerPlayerEntity player = ctx.getSource().getPlayer();
//                            if (!PronounsApi.getSetter().setPronouns(player, null)) {
//                                ctx.getSource().sendError(Text.translatable("player_pronouns.clear_fail"));
//                            } else {
//                                ctx.getSource().sendFeedback(() -> Text.translatable("player_pronouns.clear")
//                                        .formatted(Formatting.RESET), false);
//                            }
//                            return Command.SINGLE_SUCCESS;
//                        })
//                ).then(literal("show")
//                    .then(argument("player", EntityArgumentType.player())
//                        .executes(ctx -> {
//                            ServerPlayerEntity player = EntityArgumentType.getPlayer(ctx, "player");
//                            Pronouns pronouns = PronounsApi.getReader().getPronouns(player);
//                            if (pronouns != null) {
//                                ctx.getSource().sendFeedback(() -> Text.literal("")
//                                    .append(player.getDisplayName())
//                                    .append(Text.translatable("player_pronouns.pronouns")
//                                    .append(pronouns.formatted())), false);
//                            } else {
//                                ctx.getSource().sendFeedback(() -> Text.literal("")
//                                    .append(player.getDisplayName())
//                                    .append(Text.translatable("player_pronouns.no_pronouns")), false);
//                            }
//                            return Command.SINGLE_SUCCESS;
//                        })
//                    )
                )
        );
    }
}
