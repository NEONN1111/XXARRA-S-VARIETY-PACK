package neon.nsp.data.world;

import com.fs.starfarer.api.Global;
import com.fs.starfarer.api.campaign.*;
import com.fs.starfarer.api.impl.MusicPlayerPluginImpl;
import com.fs.starfarer.api.impl.campaign.DerelictShipEntityPlugin;
import com.fs.starfarer.api.impl.campaign.enc.AbyssalRogueStellarObjectEPEC;
import com.fs.starfarer.api.impl.campaign.ids.*;
import com.fs.starfarer.api.impl.campaign.procgen.StarSystemGenerator;
import com.fs.starfarer.api.impl.campaign.procgen.themes.BaseThemeGenerator;
import com.fs.starfarer.api.impl.campaign.procgen.themes.SalvageSpecialAssigner;
import com.fs.starfarer.api.impl.campaign.rulecmd.salvage.special.ShipRecoverySpecial;
import com.fs.starfarer.api.impl.campaign.world.GateHaulerLocation;
import com.fs.starfarer.api.util.Misc;
import com.fs.starfarer.api.util.WeightedRandomPicker;
import org.lazywizard.lazylib.MathUtils;
import org.lwjgl.util.vector.Vector2f;

import java.awt.*;
import java.util.Random;

import static com.fs.starfarer.api.impl.campaign.terrain.HyperspaceTerrainPlugin.ABYSS_PARTICLE_COLOR;
import static com.fs.starfarer.api.impl.campaign.world.TTBlackSite.addDerelict;

public class nsp_ironlungsystem {

    protected static void addDerelict(StarSystemAPI system,
                                      SectorEntityToken focus,
                                      String variantId,
                                      ShipRecoverySpecial.ShipCondition condition,
                                      float orbitRadius,
                                      float angle,
                                      boolean recoverable) {
        DerelictShipEntityPlugin.DerelictShipData params = new DerelictShipEntityPlugin.DerelictShipData(new ShipRecoverySpecial.PerShipData(variantId, condition), true);
        SectorEntityToken ship = BaseThemeGenerator.addSalvageEntity(system, Entities.WRECK, Factions.NEUTRAL, params);
        ship.setDiscoverable(true);

        float orbitDays = orbitRadius * MathUtils.getRandomNumberInRange(0.7f, 1.3f) / 50;
        ship.setCircularOrbit(focus, (float) MathUtils.getRandomNumberInRange(-10, 10) + angle, orbitRadius, orbitDays);

        WeightedRandomPicker<String> factions = new WeightedRandomPicker<>();
        if (recoverable) {
            SalvageSpecialAssigner.ShipRecoverySpecialCreator creator = new SalvageSpecialAssigner.ShipRecoverySpecialCreator(null, 0, 0, false, null, factions);
            Misc.setSalvageSpecial(ship, creator.createSpecial(ship, null));
        }
    }

    public static void generate(SectorAPI sector) {

        LocationAPI hyper = Global.getSector().getHyperspace();

        StarSystemAPI system = sector.createStarSystem("...?");
        //system.setType(StarSystemType.NEBULA);
        system.setName("...?"); // to get rid of "Star System" at the end of the name
        system.setOptionalUniqueId("nsp_ironglungsystem"); // used to retrieve system later if needed, we don't really need to but i didn't comment this out

        system.setType(StarSystemGenerator.StarSystemType.DEEP_SPACE);
        system.addTag(Tags.THEME_HIDDEN);
        system.addTag(Tags.THEME_SPECIAL);
        system.addTag(Tags.SYSTEM_ABYSSAL);


        system.setBackgroundTextureFilename("graphics/backgrounds/the_stars_are_dying.png");

        Random random = StarSystemGenerator.random;

        float w = Global.getSettings().getFloat("sectorWidth"); // used to scale the map so the system spawns in the abyss
        float h = Global.getSettings().getFloat("sectorHeight"); // otherwise would cause issues if map size changed

        Vector2f systemLoc = new Vector2f();
        float outsideMapPad = 4000;
        float outsideMapRand = 4000f;
        float r = random.nextFloat();
        // this whole block is used to find a semi-random location for the system
        if (r < 0.5f) { // left
            systemLoc.x = -w / 2f - outsideMapPad - outsideMapRand * random.nextFloat();
            //systemLoc.y = -h/2f - outsideMapPad + (h + outsideMapPad * 2f) * random.nextFloat();
            systemLoc.y = -h / 2f + (h + outsideMapPad * 1f) * random.nextFloat();
        } else { //if (r < 0.75f) { // bottom
            systemLoc.x = -w / 2f + (w + outsideMapPad * 1f) * random.nextFloat();
            systemLoc.y = -h / 2f - outsideMapPad - outsideMapRand * random.nextFloat();
        }



        system.getLocation().set(systemLoc); // use tempLocation for now so we don't have to fuck around with finding it while testing

        system.getMemoryWithoutUpdate().set(MusicPlayerPluginImpl.MUSIC_SET_MEM_KEY, "nsp_bloodmoon_ambience");

        SectorEntityToken center = system.initNonStarCenter();

        system.setLightColor(GateHaulerLocation.ABYSS_AMBIENT_LIGHT_COLOR); // light color in entire system, affects all entities
        center.addTag(Tags.AMBIENT_LS);

        //String name = Misc.genEntityCatalogId(2700, 11, 7, CatalogEntryType.PLANET);
        String name = "Designation AT-5";

        PlanetAPI bloodmoon = system.addPlanet("nsp_at5", null, name, "nsp_barren_blood", 0, 100, 0, 0);


        bloodmoon.setCustomDescriptionId("nsp_bloodmoon");
        bloodmoon.getMemoryWithoutUpdate().set("$nsp_BloodMoon", true);

        bloodmoon.getMarket().addCondition(Conditions.THIN_ATMOSPHERE);
        bloodmoon.getMarket().addCondition(Conditions.VERY_COLD);
        bloodmoon.getMarket().addCondition(Conditions.DARK);





        bloodmoon.setOrbit(null);
        bloodmoon.setLocation(0, 0);

        NascentGravityWellAPI well = Global.getSector().createNascentGravityWell(bloodmoon, 0f);
        well.addTag(Tags.NO_ENTITY_TOOLTIP);
        well.setColorOverride(new Color(255, 30, 30, 100));
        well.setId("nsp_at5_well");
        hyper.addEntity(well);
        //well.autoUpdateHyperLocationBasedOnInSystemEntityAtRadius(rock, 10);

        bloodmoon.getContainingLocation().getBackgroundParticleColorShifter().shift("abyss_color", ABYSS_PARTICLE_COLOR, 1f, 1f, 0);

        system.getBackgroundColorShifter().setBase(new Color(100,100,100,0));

        system.autogenerateHyperspaceJumpPoints(false, false);

        AbyssalRogueStellarObjectEPEC.setAbyssalDetectedRanges(system);

     //   SectorEntityToken bloodmoonwreck = createWreckEntity(system, "apogee_Balanced", ShipRecoverySpecial.ShipCondition.WRECKED, "Derelict Ship", bloodmoon, true, false, new Vector2f());
      //  bloodmoonwreck.getMemoryWithoutUpdate().set("$nsp_apogeeWreck", true); // used for dialog
      //  bloodmoonwreck.setId("nsp_apogeeWreck");

        SectorEntityToken bloodmoonwreck = system.addCustomEntity(
                "nsp_bloodmoonwreck",
                "Derelict Ship",
                "nsp_bloodmoonwreck",
                "neutral");
        bloodmoonwreck.setId("nsp_apogeeWreck");
        bloodmoonwreck.setCircularOrbitPointingDown(bloodmoon, 270, 300, 175);
        bloodmoonwreck.getMemoryWithoutUpdate().set("$nsp_bloodMoonWreck", true);
        Misc.makeImportant(bloodmoonwreck, "nsp_apogeeWreck");




    }

    public static SectorEntityToken createWreckEntity(StarSystemAPI system, String variantID, ShipRecoverySpecial.ShipCondition condition, String shipName, SectorEntityToken orbitFocus, boolean unscrappable, boolean unique, Vector2f location) {
        // in order:
        // system to place wreck in
        // variant ID to create ship recovery data
        // ship condition on recovery
        // name of ship
        // orbit (can be null, if it is uses location and sets fixed location)
        // whether wreck can be scrapped or not (if true,  data.notNowOptionExits = true)
        // if wreck is unique (makes it unable to be scuttled + notable sig)
        // location (used if null orbit)
        // result returns our entity so we can do stuff to it


        // makes it unpilotable by the the player with Neural Link, don't want that
//		AICoreOfficerPlugin plugin = Misc.getAICoreOfficerPlugin(Commodities.GAMMA_CORE);
//		if (plugin != null) {
//			copy.captain = plugin.createPerson(Commodities.GAMMA_CORE, Factions.PLAYER, null);
//			copy.captain.getStats().setSkillLevel(Skills.POLARIZED_ARMOR, 2);
//			copy.captain.getStats().setLevel(copy.captain.getStats().getLevel() + 1);
//			Misc.setUnremovable(copy.captain, true);
//			Misc.setKeepOnShipRecovery(copy.captain, true);
//		}

        return orbitFocus;
    }

}
