package org.sk.skMinecraft.util;

import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.sk.skMinecraft.SkMinecraft;

public class PlayerUtil {

    private int index;
    private Player player;
    private boolean valid;

    public PlayerUtil(String argument) {
        try {
            this.index = Integer.parseInt(argument);
            this.valid = this.playerFromIndex();
        } catch (NumberFormatException e) {
            parsePlayer(argument);
        }
    }

    private void parsePlayer(String argument) {
        String parts[] = argument.split(SkMinecraft.secondLevelSeperator);

        if (parts.length != 2) {
            this.valid = false;
            return;
        }

        if (parts[0].equals("index")) {
            try {
                this.index = Integer.parseInt(parts[1]);
                this.valid = playerFromIndex();
            } catch (NumberFormatException e) {
                this.valid = false;
                return;
            }
        } else if(parts[0].equals("name")){
            this.index = this.playerIndexFromName(parts[1]);
            this.valid = playerFromIndex();
        } else {
            this.valid = false;
        }
    }

    public boolean isValid() {
        return this.valid;
    }

    public int getPlayerIndex() {
        return this.index;
    }

    public Player getPlayer() {
        return this.player;
    }

    private int playerIndexFromName(String name) {
        Player[] players = Bukkit.getOnlinePlayers().toArray(new Player[0]);

        int playerIndex = -1;
        for (int i = 0; i < players.length; i++) {
            if (players[i].getName().equals(name)) {
                playerIndex = i;
                break;
            }
        }

        return playerIndex;
    }

    private boolean playerFromIndex() {
        Player[] players = Bukkit.getOnlinePlayers().toArray(new Player[0]);

        if (this.index < 0 || this.index >= players.length) {
            return false;
        }

        this.player = players[this.index];

        return true;
    }

}
