package com.github.wolfshotz.wyrmroost;

import com.github.wolfshotz.wyrmroost.util.ModUtils;
import com.google.common.collect.ImmutableList;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.GameRules;
import net.minecraft.world.level.Level;
import net.minecraftforge.fml.config.IConfigSpec;
import net.minecraftforge.fml.event.config.ModConfigEvent;
import net.minecraftforge.common.ForgeConfigSpec;
import net.minecraftforge.registries.ForgeRegistries;
import org.apache.commons.lang3.tuple.Pair;
import org.apache.logging.log4j.core.util.Integers;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * Configuration stuff for Wyrmroost
 * Try to keep "chance" values like so: Higher values, higher chances.
 */
public class WRConfig
{
    // Common
    public static boolean debugMode = false;

    // Client
    public static boolean disableFrustumCheck = true;
    public static boolean deckTheHalls = true;
    public static boolean renderEntityOutlines = true;

    // Server
    public static double fireBreathFlammability = 0.8d;
    public static int homeRadius = 16;
    private static boolean respectMobGriefing;
    private static boolean dragonGriefing;
    public static Map<String, Integer> breedLimits;
    public static Map<String, Double> spawnRateMultipliers;

    public static boolean canGrief(Level world)
    {
        return respectMobGriefing? world.getGameRules().getBoolean(GameRules.RULE_MOBGRIEFING) : dragonGriefing;
    }

    // Fallback used only if a dragon is missing from SPAWN_RATE_DEFAULTS.
    public static final double SPAWN_RATE_DEFAULT_MULTIPLIER = 0.25;

    /**
     * @return the configured natural-spawn-frequency multiplier for a dragon type (0.0-1.0),
     * defaulting to {@link #SPAWN_RATE_DEFAULT_MULTIPLIER}.
     */
    public static double getSpawnRateMultiplier(EntityType<?> type)
    {
        if (spawnRateMultipliers == null) return SPAWN_RATE_DEFAULT_MULTIPLIER;
        String id = ForgeRegistries.ENTITY_TYPES.getKey(type) != null? ForgeRegistries.ENTITY_TYPES.getKey(type).getPath() : null;
        return id == null? SPAWN_RATE_DEFAULT_MULTIPLIER : spawnRateMultipliers.getOrDefault(id, SPAWN_RATE_DEFAULT_MULTIPLIER);
    }

    public static void configLoad(ModConfigEvent evt)
    {
        try
        {
            IConfigSpec spec = evt.getConfig().getSpec();
            if (spec == Common.SPEC) Common.reload();
            else if (spec == Client.SPEC) Client.reload();
            else if (spec == Server.SPEC) Server.reload();
        }
        catch (Throwable e)
        {
            Wyrmroost.LOG.error("Something went wrong updating Wyrmroost configs, using previous or default values! {}", e.toString());
        }
    }

    /**
     * Config Spec on COMMON Dist
     */
    public static class Common
    {
        public static final Common INSTANCE;
        public static final ForgeConfigSpec SPEC;

        static
        {
            Pair<Common, ForgeConfigSpec> pair = new ForgeConfigSpec.Builder().configure(Common::new);
            INSTANCE = pair.getLeft();
            SPEC = pair.getRight();
        }

        public final ForgeConfigSpec.BooleanValue debugMode;

        Common(ForgeConfigSpec.Builder builder)
        {
            builder.comment("Wyrmroost General Options").push("general");
            debugMode = builder.comment("Do not enable this unless you are told to!")
                    .translation("config.wyrmroost.debug")
                    .define("debugMode", false);

            builder.pop();
        }

        public static void reload()
        {
            WRConfig.debugMode = INSTANCE.debugMode.get();
        }
    }

    public static class Client
    {
        public static final Client INSTANCE;
        public static final ForgeConfigSpec SPEC;

        static
        {
            Pair<Client, ForgeConfigSpec> pair = new ForgeConfigSpec.Builder().configure(Client::new);
            INSTANCE = pair.getLeft();
            SPEC = pair.getRight();
        }

        public final ForgeConfigSpec.BooleanValue disableFrustumCheck;
        public final ForgeConfigSpec.BooleanValue renderEntityOutlines;
        public final ForgeConfigSpec.BooleanValue deckTheHalls;

        Client(ForgeConfigSpec.Builder builder)
        {
            builder.comment("Wyrmroost Client Options").push("General");
            disableFrustumCheck = builder.comment("Disables Frustum check when rendering (Dragons parts dont go poof when looking too far) - Only applies to bigger bois")
                    .translation("config.wyrmroost.disableFrustumCheck")
                    .define("disableFrustumCheck", true);
            renderEntityOutlines = builder.comment("Toggles Rendering of the Dragon Staff's Entity Color shaders", "Disable this if you're having issues with shaders")
                    .translation("config.wyrmroost.renderEntityOutlines")
                    .define("renderEntityOutlines", true);
            deckTheHalls = builder.comment("Only when the time comes...")
                    .translation("config.wyrmroost.deckTheHalls")
                    .define("deckTheHalls", true);

            builder.pop();
        }

        public static void reload()
        {
            WRConfig.disableFrustumCheck = INSTANCE.disableFrustumCheck.get();
            WRConfig.deckTheHalls = INSTANCE.deckTheHalls.get() && ModUtils.DECK_THE_HALLS;
            WRConfig.renderEntityOutlines = INSTANCE.renderEntityOutlines.get();
        }
    }

    public static class Server
    {
        public static final Server INSTANCE;
        public static final ForgeConfigSpec SPEC;

        static
        {
            Pair<Server, ForgeConfigSpec> pair = new ForgeConfigSpec.Builder().configure(Server::new);
            INSTANCE = pair.getLeft();
            SPEC = pair.getRight();
        }

        public final ForgeConfigSpec.IntValue homeRadius;
        public final ForgeConfigSpec.DoubleValue breathFlammability;
        public final ForgeConfigSpec.BooleanValue respectMobGriefing;
        public final ForgeConfigSpec.BooleanValue dragonGriefing;
        private static final List<String> BREED_LIMIT_DEFAULTS = ImmutableList.of("butterfly_leviathan:1", "royal_red:2");
        public final ForgeConfigSpec.ConfigValue<List<? extends String>> breedLimits;

        // Each default is the dragon's original spawn weight x 1.5, divided by
        // BiomeModifiersData.MAX_SPAWN_WEIGHT (35). Relative rarity between dragons is unchanged.
        private static final List<String> SPAWN_RATE_DEFAULTS = ImmutableList.of(
                "alpine:0.086",
                "butterfly_leviathan:0.043",
                "canari_wyvern:0.386",
                "dragon_fruit_drake:0.986",
                "lesser_desertwyrm:0.557",
                "overworld_drake:0.343",
                "roost_stalker:0.300",
                "royal_red:0.043",
                "silver_glider:0.429"
        );
        public final ForgeConfigSpec.ConfigValue<List<? extends String>> spawnRateMultipliers;

        Server(ForgeConfigSpec.Builder builder)
        {
            builder.comment("Wyrmroost Dragon Options").push("dragons");
            homeRadius = builder
                    .comment("How far dragons can travel from their home points")
                    .translation("config.wyrmroost.homeradius")
                    .defineInRange("home_radius", 16, 6, 1024);

            breathFlammability = builder
                    .comment("Base Flammability for Dragon Fire Breath.",
                            "A value of 0 will disable fire block damage completely.")
                    .translation("config.wyrmroost.breathFlammability")
                    .defineInRange("breath_lammability", 0.8, 0, 1);

            breedLimits = builder
                    .comment("Breed Limit for each dragon. This determines how many times a certain dragon can breed.",
                            "Leaving this blank will disable the functionality.")
                    .translation("config.wyrmroost.breedlimits")
                    .defineList("breed_limits", () -> BREED_LIMIT_DEFAULTS, o -> o instanceof String);

            spawnRateMultipliers = builder
                    .comment("Natural spawn frequency multiplier per dragon, format \"registry_name:multiplier\", range 0.0-1.0.",
                            "0.0 = never naturally spawns. 1.0 = as common as the most common dragon (Dragon Fruit Drake).",
                            "The shipped default per dragon reproduces its original, pre-config rarity relative to the others -",
                            "rarer dragons (Royal Red, Butterfly Leviathan) default much lower than common ones (Dragon Fruit Drake, Lesser Desertwyrm).",
                            "Move a dragon's value up towards 1.0 to see it more often, or down towards 0.0 to see it less (or never).",
                            "Any dragon missing from this list uses the fallback default of " + SPAWN_RATE_DEFAULT_MULTIPLIER + ".")
                    .translation("config.wyrmroost.spawnratemultipliers")
                    .defineList("spawn_rate_multipliers", () -> SPAWN_RATE_DEFAULTS, o -> o instanceof String);

            builder.push("griefing");

            respectMobGriefing = builder
                    .comment("If True, Dragons will respect the Minecraft MobGriefing Gamerule. Else, follow \"dragonGriefing\" option")
                    .translation("config.wyrmroost.respectMobGriefing")
                    .define("respect_mob_griefing", true);

            dragonGriefing = builder
                    .comment("If true and not respecting MobGriefing rules, allow dragons to grief")
                    .translation("config.wyrmroost.dragonGriefing")
                    .define("dragon_griefing", true);

            builder.pop();
            builder.pop();
        }

        public static void reload()
        {
            WRConfig.homeRadius = INSTANCE.homeRadius.get();
            WRConfig.fireBreathFlammability = INSTANCE.breathFlammability.get();
            WRConfig.respectMobGriefing = INSTANCE.respectMobGriefing.get();
            WRConfig.dragonGriefing = INSTANCE.dragonGriefing.get();
            WRConfig.breedLimits = INSTANCE.breedLimits.get().stream().collect(Collectors.toMap(s -> s.split(":")[0], s -> Integers.parseInt(s.split(":")[1])));

            Map<String, Double> spawnRates = new java.util.HashMap<>();
            for (String entry : INSTANCE.spawnRateMultipliers.get())
            {
                try
                {
                    String[] split = entry.split(":");
                    spawnRates.put(split[0], Double.parseDouble(split[1]));
                }
                catch (Exception e)
                {
                    Wyrmroost.LOG.warn("Ignoring malformed spawn_rate_multipliers entry '{}': {}", entry, e.toString());
                }
            }
            WRConfig.spawnRateMultipliers = spawnRates;
        }
    }
}
