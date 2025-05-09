package Utils;

import javafx.scene.paint.Color;
import java.util.HashMap;
import java.util.Map;

public class AnimeThemeUtils {
    public static final Map<String, AnimeTheme> ANIME_THEMES = new HashMap<>();
    
    static {
        // Original themes
        ANIME_THEMES.put("NARUTO", new AnimeTheme("Naruto", "🌀", "🍥", Color.web("#FF6B6B")));
        ANIME_THEMES.put("ONE_PIECE", new AnimeTheme("One Piece", "👒", "💀", Color.web("#4ECDC4")));
        ANIME_THEMES.put("DEMON_SLAYER", new AnimeTheme("Demon Slayer", "🔥", "⚔️", Color.web("#FFD93D")));
        ANIME_THEMES.put("ATTACK_ON_TITAN", new AnimeTheme("Attack on Titan", "🧛‍♀️", "🦅", Color.web("#95A5A6")));
        ANIME_THEMES.put("DRAGON_BALL", new AnimeTheme("Dragon Ball", "🐉", "⚡", Color.web("#FF9F1C")));
        ANIME_THEMES.put("DEATH_NOTE", new AnimeTheme("Death Note", "📓", "🍎", Color.web("#2C3E50")));
        ANIME_THEMES.put("MY_HERO_ACADEMIA", new AnimeTheme("My Hero Academia", "🦸", "💪", Color.web("#3498DB")));
        ANIME_THEMES.put("JUJUTSU_KAISEN", new AnimeTheme("Jujutsu Kaisen", "👻", "🪄", Color.web("#9B59B6")));
        
        // Additional themes
        ANIME_THEMES.put("TOKYO_GHOUL", new AnimeTheme("Tokyo Ghoul", "🎭", "👁️", Color.web("#E74C3C")));
        ANIME_THEMES.put("FAIRY_TAIL", new AnimeTheme("Fairy Tail", "🐉", "✨", Color.web("#1ABC9C")));
        ANIME_THEMES.put("BLACK_CLOVER", new AnimeTheme("Black Clover", "🍀", "⚔️", Color.web("#27AE60")));
        ANIME_THEMES.put("HUNTER_X_HUNTER", new AnimeTheme("Hunter x Hunter", "🎯", "🎪", Color.web("#F1C40F")));
        ANIME_THEMES.put("FULLMETAL_ALCHEMIST", new AnimeTheme("Fullmetal Alchemist", "⚗️", "🔮", Color.web("#E67E22")));
        ANIME_THEMES.put("BLEACH", new AnimeTheme("Bleach", "⚔️", "👻", Color.web("#34495E")));
        ANIME_THEMES.put("SAO", new AnimeTheme("Sword Art Online", "⚔️", "🎮", Color.web("#8E44AD")));
        ANIME_THEMES.put("SEVEN_DEADLY_SINS", new AnimeTheme("Seven Deadly Sins", "🦁", "⚔️", Color.web("#D35400")));
        ANIME_THEMES.put("BLACK_LAGOON", new AnimeTheme("Black Lagoon", "🔫", "⚓", Color.web("#2C3E50")));
        ANIME_THEMES.put("PSYCHO_PASS", new AnimeTheme("Psycho-Pass", "🔫", "👮", Color.web("#16A085")));
        ANIME_THEMES.put("STEINS_GATE", new AnimeTheme("Steins;Gate", "🔬", "⏰", Color.web("#2980B9")));
        ANIME_THEMES.put("CODE_GEASS", new AnimeTheme("Code Geass", "👑", "🎭", Color.web("#C0392B")));
        ANIME_THEMES.put("FATE", new AnimeTheme("Fate Series", "⚔️", "👑", Color.web("#8E44AD")));
        ANIME_THEMES.put("MONSTER", new AnimeTheme("Monster", "👨‍⚕️", "🔍", Color.web("#7F8C8D")));
        ANIME_THEMES.put("VINLAND_SAGA", new AnimeTheme("Vinland Saga", "⚔️", "🌊", Color.web("#2C3E50")));
        ANIME_THEMES.put("MADE_IN_ABYSS", new AnimeTheme("Made in Abyss", "🕳️", "🔮", Color.web("#9B59B6")));
        ANIME_THEMES.put("MAGI", new AnimeTheme("Magi", "🧞", "⚔️", Color.web("#F39C12")));
        ANIME_THEMES.put("NO_GAME_NO_LIFE", new AnimeTheme("No Game No Life", "🎮", "👑", Color.web("#3498DB")));
        ANIME_THEMES.put("RE_ZERO", new AnimeTheme("Re:Zero", "⏰", "🐱", Color.web("#E74C3C")));
        ANIME_THEMES.put("KIMI_NO_NA_WA", new AnimeTheme("Your Name", "💫", "🌠", Color.web("#3498DB")));
        ANIME_THEMES.put("AOT", new AnimeTheme("Attack on Titan", "🧛‍♀️", "🦅", Color.web("#95A5A6")));
        ANIME_THEMES.put("SPY_X_FAMILY", new AnimeTheme("Spy x Family", "🕵️", "👨‍👩‍👧", Color.web("#E74C3C")));
    }
    
    public static AnimeTheme detectTheme(String title) {
        String upperTitle = title.toUpperCase();
        
        for (Map.Entry<String, AnimeTheme> entry : ANIME_THEMES.entrySet()) {
            if (upperTitle.contains(entry.getKey().replace("_", " "))) {
                return entry.getValue();
            }
        }
        
        return null;
    }
    
    public static class AnimeTheme {
        private final String name;
        private final String icon;
        private final String progressIcon;
        private final Color color;
        
        public AnimeTheme(String name, String icon, String progressIcon, Color color) {
            this.name = name;
            this.icon = icon;
            this.progressIcon = progressIcon;
            this.color = color;
        }
        
        public String getName() { return name; }
        public String getIcon() { return icon; }
        public String getProgressIcon() { return progressIcon; }
        public Color getColor() { return color; }
    }
} 