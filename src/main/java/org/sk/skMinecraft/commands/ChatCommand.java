package org.sk.skMinecraft.commands;

import java.util.Arrays;
import java.util.stream.Collectors;

import org.bukkit.Bukkit;
import org.sk.skMinecraft.SkMinecraft;
import org.sk.skMinecraft.SkMinecraft.StringCommand;

public class ChatCommand extends Command {

    private String command;

    public ChatCommand(StringCommand command) {
        this.command = Arrays.stream(command.arguments()).collect(Collectors.joining(""));
    }

    @Override
    public void apply() {
        SkMinecraft.runOnMainThread(() -> {
            Bukkit.dispatchCommand(Bukkit.getConsoleSender(), this.command);
        });
    }
}