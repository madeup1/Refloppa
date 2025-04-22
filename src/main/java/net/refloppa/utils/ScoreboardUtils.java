package net.refloppa.utils;

import net.minecraft.scoreboard.Score;
import net.minecraft.scoreboard.ScoreObjective;
import net.minecraft.scoreboard.ScorePlayerTeam;
import net.minecraft.scoreboard.Scoreboard;
import net.minecraft.util.StringUtils;
import net.refloppa.ReFloppaClient;

import java.util.ArrayList;
import java.util.List;

public class ScoreboardUtils
{
    public static List<String> getLines() {
        Scoreboard scoreboard = ReFloppaClient.mc.theWorld.getScoreboard();
        ScoreObjective sidebarObjective = scoreboard.getObjectiveInDisplaySlot(1);
        ArrayList<Score> scores = new ArrayList(scoreboard.getSortedScores(sidebarObjective));
        ArrayList<String> lines = new ArrayList<String>();
        for (int i = scores.size() - 1; i >= 0; --i) {
            Score score = scores.get(i);
            ScorePlayerTeam scoreplayerteam1 = scoreboard.getPlayersTeam(score.getPlayerName());
            String line = ScorePlayerTeam.formatPlayerName(scoreplayerteam1, score.getPlayerName()).replaceAll("[🍫💣🎉🍭👽🔮🐍👾🌠⚽🏀👹🎁🎂]", "");
            lines.add(StringUtils.stripControlCodes(line));
        }
        return lines;
    }
}
