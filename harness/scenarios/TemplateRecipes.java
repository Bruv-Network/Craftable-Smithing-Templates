import dev.golem.harness.api.*;
import java.io.IOException;
import java.io.Reader;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Properties;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Collectors;
import java.util.stream.Stream;

// Every recipe in src/ (minus the node's data.exclude) must unlock once and lock once, and granting the unlock
// advancement must hand back each one. Command results reach the log as chat lines through tellraw.
public class TemplateRecipes implements Scenario {
    private static final String ADVANCEMENT = "craftabletrims:unlocks/unlock_all_trims";
    private static final Pattern RESULT = Pattern.compile("CS_(GIVE|TAKE|REWARD) (\\w+)=(-?\\d+)");

    public void run(Client c) throws Exception {
        List<String> recipes = recipes(c.node());
        Expect.that(!recipes.isEmpty(), "recipes found in src/ for " + c.node());
        c.waitInWorld(120_000);
        c.markLog();

        c.cmd("scoreboard objectives add cs dummy");
        c.cmd("recipe take @s *");
        c.cmd("advancement revoke @s only " + ADVANCEMENT);
        runEach(c, recipes, "GIVE", "recipe give");
        runEach(c, recipes, "TAKE", "recipe take");
        c.cmd("advancement grant @s only " + ADVANCEMENT);
        runEach(c, recipes, "REWARD", "recipe take");
        c.cmd("execute if entity @s[advancements={" + ADVANCEMENT + "=true}] run tellraw @s \"CS_ADV_DONE\"");
        c.waitServerTicks(20);

        Map<String, Integer> results = new HashMap<>();
        for (String line : c.logSinceMark("CS_")) {
            Matcher m = RESULT.matcher(line);
            if (m.find()) results.put(m.group(1) + " " + m.group(2), Integer.parseInt(m.group(3)));
        }
        for (String phase : List.of("GIVE", "TAKE", "REWARD")) {
            int total = 0;
            for (String recipe : recipes) {
                Integer changed = results.get(phase + " " + recipe);
                Expect.equal(1, changed, phase + " craftabletrims:" + recipe);
                total += changed;
            }
            System.out.println("[TemplateRecipes] " + c.node() + " " + phase + " " + total + " of " + recipes.size());
        }
        Expect.that(!c.logSinceMark("CS_ADV_DONE").isEmpty(), ADVANCEMENT + " is done after the grant");

        c.key("key.chat");
        c.waitScreen("ChatScreen", 5_000);
        c.screenshot("results");
        c.key("escape");

        Expect.logCleanSinceMark(c, "/(ERROR|FATAL)[]]");
        Expect.logClean(c, "/(WARN|ERROR|FATAL)[]].*craftabletrims", 4000);
    }

    // The score is how many recipes the command changed for the player. It is reset to -1 first because a command that
    // fails (an unknown recipe) stores nothing.
    private static void runEach(Client c, List<String> recipes, String phase, String command) {
        for (String recipe : recipes) {
            c.cmd("scoreboard players set #r cs -1");
            c.cmd("execute store result score #r cs run " + command + " @s craftabletrims:" + recipe);
            c.cmd("tellraw @s [\"CS_" + phase + " " + recipe + "=\",{\"score\":{\"name\":\"#r\",\"objective\":\"cs\"}}]");
        }
    }

    private static List<String> recipes(String node) throws IOException {
        Path root = Path.of(System.getenv().getOrDefault("HARNESS_CONFIG", "harness.json")).toAbsolutePath().getParent();
        String exclude = property(root.resolve("versions").resolve(node).resolve("gradle.properties"), "data.exclude");
        if (exclude == null) exclude = property(root.resolve("gradle.properties"), "data.exclude");
        Set<String> excluded = Stream.of(exclude.split(",")).map(String::trim).collect(Collectors.toSet());
        try (Stream<Path> files = Files.list(root.resolve("src/main/resources/data/craftabletrims/recipe"))) {
            return files.map(f -> f.getFileName().toString())
                    .filter(name -> name.endsWith(".json"))
                    .map(name -> name.substring(0, name.length() - ".json".length()))
                    .filter(name -> !excluded.contains(name))
                    .sorted()
                    .toList();
        }
    }

    private static String property(Path file, String key) throws IOException {
        Properties props = new Properties();
        try (Reader reader = Files.newBufferedReader(file)) {
            props.load(reader);
        }
        return props.getProperty(key);
    }
}
