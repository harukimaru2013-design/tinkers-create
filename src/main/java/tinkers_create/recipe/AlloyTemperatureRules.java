package tinkers_create.recipe;

import com.simibubi.create.content.processing.burner.BlazeBurnerBlock.HeatLevel;

public final class AlloyTemperatureRules {

    public static final int MAX_TEMP_KINDLED = 1500;
    public static final int MAX_TEMP_SEETHING = 3000;

    public static final int VANILLA_MIXER_MAX_TEMP = 600;

    private AlloyTemperatureRules() {}

    public static int getBurnerMaxTemperature(HeatLevel heatLevel) {
        return switch (heatLevel) {
            case SEETHING -> MAX_TEMP_SEETHING;
            case KINDLED, FADING -> MAX_TEMP_KINDLED;
            default -> 0;
        };
    }

    public static int getAlloyTempCapForHeadMeltingTemp(int headMeltingTemp) {
        if (headMeltingTemp >= 1200) {
            return 1500;
        }
        if (headMeltingTemp >= 950) {
            return 1200;
        }
        if (headMeltingTemp >= 800) {
            return 1000;
        }
        if (headMeltingTemp >= 500) {
            return 850;
        }
        return VANILLA_MIXER_MAX_TEMP;
    }

    public static int getMeltingStep(HeatLevel heatLevel, int recipeTemperature) {
        return (heatLevel == HeatLevel.SEETHING && recipeTemperature <= MAX_TEMP_KINDLED) ? 2 : 1;
    }
}
