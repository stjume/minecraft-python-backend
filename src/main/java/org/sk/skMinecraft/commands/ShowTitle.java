package org.sk.skMinecraft.commands;

import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.sk.skMinecraft.SkMinecraft.StringCommand;
import org.sk.skMinecraft.commands.ArgumentParser.ParseResult;
import org.sk.skMinecraft.util.PlayerUtil;

public class ShowTitle extends Command {

    private PlayerUtil player;
    private boolean all;
    private String title;
    private String subtitle;
    private int fadeIn;
    private int stay;
    private int fadeOut;

    public ShowTitle(StringCommand command) {
        ArgumentParser parser = new ArgumentParser();

        parser.addPositionalArguments(
                ArgumentParser.or(ArgumentParser.PlayerParser, ArgumentParser.AllowNegativeInteger),
                ArgumentParser.StringParser,
                ArgumentParser.StringParser,
                ArgumentParser.IntParser,
                ArgumentParser.IntParser,
                ArgumentParser.IntParser);

        ParseResult result = parser.parse(command.arguments());

        if (!result.isValid()) {
            this.valid = false;
            return;
        }

        Object playerResult = result.getPositional(0);
        if (playerResult instanceof PlayerUtil) {
            this.player = (PlayerUtil) playerResult;
        } else {
            this.all = true;
        }

        this.title = result.getPositional(1);
        this.subtitle = result.getPositional(2);
        this.fadeIn = result.getPositional(3);
        this.stay = result.getPositional(4);
        this.fadeOut = result.getPositional(5);
    }

    @Override
    public void apply() {
        if (this.all) {
            Player[] players = Bukkit.getOnlinePlayers().toArray(new Player[0]);
            for (int i = 0; i < players.length; i++) {
                players[i].sendTitle(this.title, this.subtitle, this.fadeIn, this.stay, this.fadeOut);
            }
            
            return;
        }

        this.player.getPlayer().sendTitle(this.title, this.subtitle, this.fadeIn, this.stay, this.fadeOut);
    }
}
