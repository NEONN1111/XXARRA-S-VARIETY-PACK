package xxarra.xvp.hullmods;

import com.fs.starfarer.api.Global;
import com.fs.starfarer.api.combat.BaseHullMod;
import com.fs.starfarer.api.combat.ShipAPI;
import com.fs.starfarer.api.combat.ShipVariantAPI;
import com.fs.starfarer.api.impl.campaign.ids.HullMods;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

//Used to remove automated hmod on Oldslaught?
//Actually as mod uses separate spec without vanilla automated hullmod, it's doing absolutely nothing!
//todo figure out if it actually needed
public class XVP_ImprovisedAutomationCleanup extends BaseHullMod {

    private static final String MAIN_HULLMOD = "nsp_improvised_automation";
    private static final Set<String> CLEANED_SHIPS = new HashSet<>();

    @Override
    public void applyEffectsAfterShipCreation(ShipAPI ship, String id) {
        if (ship == null || ship.getVariant() == null) return;

        String shipId = ship.getId();

        if (CLEANED_SHIPS.contains(shipId)) return;

        ShipVariantAPI variant = ship.getVariant();


        if (variant.hasHullMod(MAIN_HULLMOD)) {
            boolean removed = false;

            List<String> hullmodsCopy = new ArrayList<>(variant.getHullMods());
            for (String hmod : hullmodsCopy) {
                if (hmod.equals(HullMods.AUTOMATED)) {
                    variant.getHullMods().remove(hmod);
                    removed = true;
                }
            }

            if (variant.getPermaMods() != null) {
                List<String> permaCopy = new ArrayList<>(variant.getPermaMods());
                for (String hmod : permaCopy) {
                    if (hmod.equals(HullMods.AUTOMATED)) {
                        variant.getPermaMods().remove(hmod);
                        removed = true;
                    }
                }
            }


            if (variant.getHullSpec() != null && variant.getHullSpec().getBuiltInMods() != null) {
                if (variant.getHullSpec().getBuiltInMods().contains(HullMods.AUTOMATED)) {
                    Global.getLogger(this.getClass()).warn("Ship " + ship.getName() + " has built-in automated hullmod in hull spec");
                }
            }

            if (removed) {
                CLEANED_SHIPS.add(shipId);
                Global.getLogger(this.getClass()).info("Cleanup hullmod removed vanilla Automated from: " + ship.getName());
            }
        } else {
            variant.getHullMods().remove(id);
        }
    }

    @Override
    public boolean isApplicableToShip(ShipAPI ship) {
        return false; // Hidden hullmod - cannot be manually added
    }
}