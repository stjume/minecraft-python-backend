package org.sk.skMinecraft.commands;

import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.World;
import org.bukkit.entity.Player;
import org.sk.skMinecraft.SkMinecraft;
import org.sk.skMinecraft.SkMinecraft.StringCommand;
import org.sk.skMinecraft.commands.ArgumentParser.ParseResult;
import org.sk.skMinecraft.util.PlayerUtil;

public class SetPlayerPos extends Command {

    private double x;
    private double y;
    private double z;
    private World world;
    private int rot;
    private boolean setRot;
    private PlayerUtil player;

    public SetPlayerPos(StringCommand command ){
        ArgumentParser parser = new ArgumentParser();

        parser.addPositionalArguments(
            ArgumentParser.PlayerParser,
            ArgumentParser.DoubleParser,
            ArgumentParser.DoubleParser,  
            ArgumentParser.DoubleParser, 
            ArgumentParser.StringParser
        );

        parser.addOptionalArgument("rotation", Integer::parseInt);

        ParseResult result = parser.parse(command.arguments());

        if(!result.isValid()) {
            this.valid = false;
            return;
        }

        this.player = result.getPositional(0);
        this.x = result.getPositional(1);
        this.y = result.getPositional(2);
        this.z = result.getPositional(3);
        String worldName = result.getPositional(4);
        this.world = Bukkit.getWorld(worldName);

        this.setRot = result.isSet("rotation");
        if(this.setRot) {
            this.rot = result.getOptional("rotation");
        }
    }

    @Override
    public void apply() {
        SkMinecraft.runOnMainThread(() -> {
            Player player = this.player.getPlayer();
            Location loc = new Location(this.world, this.x, this.y, this.z);
            if(!this.setRot) {
                loc.setYaw(player.getLocation().getYaw());
            }else {
                loc.setYaw(this.rot);
            }
            player.teleport(loc);
        });

    }
}
