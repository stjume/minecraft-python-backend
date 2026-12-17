package org.sk.skMinecraft.commands;

import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.sk.skMinecraft.SkMinecraft;
import org.sk.skMinecraft.SkMinecraft.StringCommand;
import org.sk.skMinecraft.commands.ArgumentParser.ParseResult;
import org.sk.skMinecraft.util.PlayerUtil;

public class GetInventory extends Command {

    private PlayerUtil player;

    public GetInventory(StringCommand command) {
        ArgumentParser parser = new ArgumentParser();

        parser.addPositionalArguments(
            ArgumentParser.PlayerParser
        );

        ParseResult result = parser.parse(command.arguments());

        if(!result.isValid()) {
            this.valid = false;
            return;
        }

        this.player = result.getPositional(0);
    }

    @Override
    public void apply() {
        SkMinecraft.runOnMainThread(() -> {
            Inventory inv = this.player.getPlayer().getInventory();

            StringBuilder result = new StringBuilder();

            for(int i = 0;i < inv.getSize();i++) {
                ItemStack stack = inv.getItem(i);
                if(stack == null) continue;

                ItemMeta meta = stack.getItemMeta();

                if(i != 0) {
                    result.append(SkMinecraft.seperator);
                }

                assert meta != null;
                result.append(i).append(":");
                result.append(stack.getType().name());
                result.append(";").append(meta.getDisplayName());
                result.append(":").append(stack.getAmount());
                
            }

            this.writer.println(result.toString().trim());
        });
    }
}
