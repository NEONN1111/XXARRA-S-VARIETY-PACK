package neon.nsp.data.hullmods;

import com.fs.starfarer.api.Global;
import com.fs.starfarer.api.campaign.CampaignFleetAPI;
import com.fs.starfarer.api.combat.BaseHullMod;
import com.fs.starfarer.api.combat.HullModFleetEffect;
import com.fs.starfarer.api.combat.ShipAPI;
import com.fs.starfarer.api.fleet.FleetMemberAPI;
import com.fs.starfarer.api.loading.HullModSpecAPI;
import com.fs.starfarer.api.ui.Alignment;
import com.fs.starfarer.api.ui.TooltipMakerAPI;
import com.fs.starfarer.api.util.Misc;

import java.awt.*;

public class NSP_HyperDrive extends BaseHullMod implements HullModFleetEffect {

    int BURN_BONUS = 2;
    String MOD_ID = "nsp_hyperdrive";
    String HULLMOD_ID = "nsp_hyperdrive";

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

    @Override
    //And this is with fixed crashing but will constantly apply/unapply effect
    // (functionally same, but with not reflect in refit and sometimes in burn ui)
    // because it for some reason iterates over all fleets
    //I think first approach is more preferable, even if it
    //todo if first approach chosen may remove HullModFleetEffect and associated methods
    public void advanceInCampaign(CampaignFleetAPI fleet) {
//        if(!fleet.isInHyperspace()) { //check that fleet is in hyperspace
//            //ideally some way to remove unmodify from everyframe but idk what logic to use
//            for (FleetMemberAPI member : fleet.getMembersWithFightersCopy()) {
//                member.getStats().getMaxBurnLevel().unmodifyFlat(MOD_ID);
//            }
//            return;
//        }
//
//        //check though fleet members
//        for(FleetMemberAPI member : fleet.getMembersWithFightersCopy()){
//            if(member.getVariant().hasHullMod(HULLMOD_ID)){
//                member.getStats().getMaxBurnLevel().modifyFlat(MOD_ID, BURN_BONUS); //that will modify burn of ships with this hullmod only
//            }
//        }
    }

    @Override
    public boolean withAdvanceInCampaign() {
        return false; //make sure this is true
    }

    @Override
    public boolean withOnFleetSync() {
        return false;
    }

    @Override
    public void onFleetSync(CampaignFleetAPI fleet) {

    }
}
