package xxarra.xvp.hullmods;

import com.fs.starfarer.api.Global;
import com.fs.starfarer.api.combat.BaseHullMod;
import com.fs.starfarer.api.combat.ShipAPI;
import com.fs.starfarer.api.fleet.FleetMemberAPI;
import com.fs.starfarer.api.ui.TooltipMakerAPI;

public class NSP_HyperDrive extends BaseHullMod {

    int BURN_BONUS = 2;
    String MOD_ID = "nsp_hyperdrive";

    @Override
    public void addPostDescriptionSection(TooltipMakerAPI tooltip, ShipAPI.HullSize hullSize, ShipAPI ship, float width, boolean isForModSpec) {
        //tooltip.addPara("This vessel is equipped with an advanced hyperdrive that stabilizes it's drive-field, and increases burn speed in %s by %s.", 5f, Color.ORANGE, "Hyperspace", "" + BURN_BONUS);
    }

    @Override
    public String getDescriptionParam(int index, ShipAPI.HullSize hullSize) {
        if (index == 0) return ""+ BURN_BONUS;
        if (index == 1) return "Hyperspace";
        return null;
    }

    @Override
    //So this works with displaying stats to player in refit and such, but will not apply tp NPCs (probably)
    public void advanceInCampaign(FleetMemberAPI member, float amount) {
        super.advanceInCampaign(member, amount);

        if(Global.getSector() == null || Global.getSector().getPlayerFleet() == null){
            return;
        }

        if(Global.getSector().getPlayerFleet().isInHyperspace()) { //check that fleet is in hyperspace
            member.getStats().getMaxBurnLevel().modifyFlat(MOD_ID, BURN_BONUS);
        }
        else {
            member.getStats().getMaxBurnLevel().unmodifyFlat(MOD_ID);
        }

    }
}
