package neon.nsp.data.hullmods;

import com.fs.starfarer.api.campaign.CampaignFleetAPI;
import com.fs.starfarer.api.combat.BaseHullMod;
import com.fs.starfarer.api.combat.HullModFleetEffect;
import com.fs.starfarer.api.combat.ShipAPI;
import com.fs.starfarer.api.fleet.FleetMemberAPI;
import com.fs.starfarer.api.ui.Alignment;
import com.fs.starfarer.api.ui.TooltipMakerAPI;
import com.fs.starfarer.api.util.Misc;

import java.awt.*;

public class NSP_HyperDrive extends BaseHullMod implements HullModFleetEffect {

    int BURN_BONUS = 2;
    String MOD_ID = "nsp_hyperdrive";

    @Override
    public void addPostDescriptionSection(TooltipMakerAPI tooltip, ShipAPI.HullSize hullSize, ShipAPI ship, float width, boolean isForModSpec) {
        tooltip.addPara("This vessel is equipped with an advanced hyperdrive that stabilizes it's drive-field, and increases burn speed in %s by %s.", 5f, Color.ORANGE, "Hyperspace", "2");
    }

    @Override
    public void advanceInCampaign(CampaignFleetAPI fleet) {
        if(!fleet.isInHyperspace()) { //check that fleet is in hyperspace
            //ideally some way to remove unmodify from everyframe but idk what logic to use
            for (FleetMemberAPI member : fleet.getMembersWithFightersCopy()) {
                member.getStats().getMaxBurnLevel().unmodifyFlat(MOD_ID);
            }
            return;
        }

        //check though fleet members
        for(FleetMemberAPI member : fleet.getMembersWithFightersCopy()){
            if(member.getVariant().hasHullMod(spec.getId())){
                member.getStats().getMaxBurnLevel().modifyFlat(MOD_ID, BURN_BONUS); //that will modify burn of ships with this hullmod only
            }
        }
    }

    @Override
    public boolean withAdvanceInCampaign() {
        return true; //make sure this is true
    }

    @Override
    public boolean withOnFleetSync() {
        return false;
    }

    @Override
    public void onFleetSync(CampaignFleetAPI fleet) {

    }
}
