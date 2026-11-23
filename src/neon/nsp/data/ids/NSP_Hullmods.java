package neon.nsp.data.ids;

import com.fs.starfarer.api.util.WeightedRandomPicker;

public class NSP_Hullmods {
    //V: wtf is meatsoundList??????
    //X: unused crabshack thing
    public static final WeightedRandomPicker<String> meatsoundlist = new WeightedRandomPicker<>();

    //old style of ai switch, will be unused
    public static final String NSP_AISWITCHAUTOMATED = "NSP_aiswitch_auto";
    public static final String NSP_AISWITCHMANUAL = "NSP_aiswitch_manual";

    //mk.1 style
    public static final String NSP_IMPROVISED_AUTO = "nsp_improvised_auto";
    public static final String NSP_IMPROVISED_MANUAL = "nsp_improvised_manual";

    //taskforce safeguard style
    public static final String NSP_IMPROVISED_AUTO_SG = "nsp_improvised_auto_sg";
    public static final String NSP_IMPROVISED_MANUAL_SG = "nsp_improvised_manual_sg";

    //automidline style
    public static final String NSP_IMPROVISED_AUTO_AM = "nsp_improvised_auto_am";
    public static final String NSP_IMPROVISED_MANUAL_AM = "nsp_improvised_manual_am";

}