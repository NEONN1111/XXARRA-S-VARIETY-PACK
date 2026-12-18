package neon.nsp.data.world;

import java.awt.Color;
import java.util.ArrayList;
import java.util.Arrays;

import com.fs.starfarer.api.Global;
import com.fs.starfarer.api.campaign.*;
import com.fs.starfarer.api.campaign.econ.MarketAPI;
import com.fs.starfarer.api.impl.campaign.ids.*;
import com.fs.starfarer.api.impl.campaign.procgen.*;
import com.fs.starfarer.api.impl.campaign.terrain.BaseTiledTerrain;
import com.fs.starfarer.api.impl.campaign.terrain.BaseRingTerrain.RingParams;
import com.fs.starfarer.api.impl.campaign.terrain.DebrisFieldTerrainPlugin.DebrisFieldParams;
import com.fs.starfarer.api.impl.campaign.terrain.DebrisFieldTerrainPlugin.DebrisFieldSource;
import com.fs.starfarer.api.impl.campaign.terrain.MagneticFieldTerrainPlugin.MagneticFieldParams;
import com.fs.starfarer.api.impl.campaign.terrain.HyperspaceTerrainPlugin;
import com.fs.starfarer.api.util.Misc;

import neon.nsp.data.scripts.starsystems.NSP_addMarketplace;
import neon.nsp.data.ids.NSP_IDs;

public class trek_system {

	public void generate(SectorAPI sector) {	
		
		StarSystemAPI system = sector.createStarSystem("Mane");
		system.getLocation().set(-13700,-14400);
		LocationAPI hyper = Global.getSector().getHyperspace();

		system.addTag(Tags.THEME_CORE);
		system.addTag(Tags.THEME_CORE_POPULATED);
		
		system.setBackgroundTextureFilename("graphics/backgrounds/background3.jpg");
		
		// create the star and generate the hyperspace anchor for this system
		PlanetAPI star = system.initStar("mane", // unique id for this star 
											    "star_orange",  // id in planets.json
											    750f, 		  // radius (in pixels at default zoom)
											    400, // corona
											    10f, // solar wind burn level
												0.3f, // flare probability
												3f); // CR loss multiplier, good values are in the range of 1-5
		
		system.setLightColor(new Color(255, 240, 200)); // light color in entire system, affects all entities

		system.addRingBand(star, "misc", "rings_dust0", 256f, 0, new Color(170,210,255,255), 256f, 2000, 150f, Terrain.RING, null);
		
		system.addRingBand(star, "misc", "rings_dust0", 256f, 1, new Color(170,210,255,255), 256f, 2400, 175f, Terrain.RING, null);

		PlanetAPI bajor = system.addPlanet("bajor", star, "Omis", "arid", 90, 120, 4300, 225);
		bajor.getSpec().setGlowTexture(Global.getSettings().getSpriteName("hab_glows", "volturn"));
		bajor.getSpec().setGlowColor(new Color(170,255,240,255));
		bajor.getSpec().setUseReverseLightForGlow(true);
		bajor.applySpecChanges();
		bajor.setCustomDescriptionId("nsp_bajor");
		bajor.setInteractionImage("illustrations", "tartessus");

		MarketAPI bajor_Marketplace = NSP_addMarketplace.NSP_addMarketplace(
                Factions.INDEPENDENT,
                bajor,
                null,
                "Omis",
                5,
                new ArrayList<>(Arrays.asList(
                        Conditions.POPULATION_5,
                        Conditions.HABITABLE,
                        Conditions.HOT,
						Conditions.FARMLAND_POOR,
                        Conditions.ORE_SPARSE,
                        Conditions.SOLAR_ARRAY,
						Conditions.LUDDIC_MAJORITY,
						Conditions.MILD_CLIMATE
                )),
                new ArrayList<>(Arrays.asList(
                        Submarkets.SUBMARKET_OPEN,
                        Submarkets.SUBMARKET_STORAGE,
                        Submarkets.SUBMARKET_BLACK
                )),
                new ArrayList<>(Arrays.asList(
                        Industries.POPULATION,
                        Industries.SPACEPORT,
                        Industries.FARMING,
						Industries.MINING,
						Industries.LIGHTINDUSTRY
                )),
                false,
                false
        );

        bajor.setMarket(bajor_Marketplace);
        bajor_Marketplace.reapplyIndustries();

		PlanetAPI moon1 = system.addPlanet("moon1", bajor, "Moon1", "barren", 160, 25, 250, 25);

		PlanetAPI moon2 = system.addPlanet("moon2", bajor, "Moon2", "barren3", 35, 25, 350, 50);

		system.addRingBand(bajor, "misc", "rings_dust0", 256f, 0, new Color(170,210,255,255), 40f, 300, 45f, Terrain.RING, null);

		PlanetAPI moon3 = system.addPlanet("moon3", bajor, "Jerrad", "barren_castiron", 270, 25, 450, 45);
		moon3.getSpec().setGlowTexture(Global.getSettings().getSpriteName("hab_glows", "volturn"));
		moon3.getSpec().setGlowColor(new Color(170,255,240,255));
		moon3.getSpec().setUseReverseLightForGlow(true);
		moon3.applySpecChanges();
		moon3.setCustomDescriptionId("nsp_aecindustrymoon");

		MarketAPI moon3_Marketplace = NSP_addMarketplace.NSP_addMarketplace(
				NSP_IDs.FACTION_AEC,
				moon3,
				null,
				"Jerrad",
				4,
				new ArrayList<>(Arrays.asList(
						Conditions.POPULATION_4,
						Conditions.NO_ATMOSPHERE,
						Conditions.RARE_ORE_SPARSE
				)),
				new ArrayList<>(Arrays.asList(
						Submarkets.SUBMARKET_OPEN,
						Submarkets.SUBMARKET_STORAGE,
						Submarkets.SUBMARKET_BLACK
				)),
				new ArrayList<>(Arrays.asList(
						Industries.POPULATION,
						Industries.SPACEPORT,
						Industries.ORBITALWORKS,
						Industries.MINING,
						Industries.HEAVYBATTERIES,
						Industries.PATROLHQ
				)),
				false,
				false
		);

		moon3.setMarket(moon3_Marketplace);
		moon3_Marketplace.reapplyIndustries();
		moon3_Marketplace.getIndustry(Industries.ORBITALWORKS).setSpecialItem(new SpecialItemData(Items.CORRUPTED_NANOFORGE, null));

		system.addRingBand(bajor, "misc", "rings_dust0", 256f, 1, new Color(170,210,255,255), 40f, 400, 45f, Terrain.RING, null);

		PlanetAPI moon4 = system.addPlanet("moon4", bajor, "Moon4", "barren2", 90, 25, 550, 30);

		system.addRingBand(bajor, "misc", "rings_dust0", 256f, 2, new Color(170,210,255,255), 40f, 500, 45f, Terrain.RING, null);

		PlanetAPI moon5 = system.addPlanet("moon5", bajor, "Moon5", "toxic", 220, 25, 650, 35);
		moon5.setCustomDescriptionId("nsp_aecfuelmoon");

		system.addRingBand(bajor, "misc", "rings_dust0", 256f, 1, new Color(170,210,255,255), 40f, 600, 45f, Terrain.RING, null);

		system.addRingBand(bajor, "misc", "rings_dust0", 256f, 0, new Color(170,210,255,255), 40f, 700, 45f, Terrain.RING, null);

		JumpPointAPI jumpPoint1 = Global.getFactory().createJumpPoint("inner_jump", "Inner Jump-point");
		jumpPoint1.setCircularOrbit( system.getEntityById("mane"), 330, 3400, 225);
		system.addEntity(jumpPoint1);

		system.addAsteroidBelt(star, 300, 7500, 255, 190, 220, Terrain.ASTEROID_BELT, "Denorios Belt");
		system.addRingBand(star, "misc", "rings_dust0", 256f, 2, new Color(170,210,255,255), 256f, 7500, 300f, null, null);

		JumpPointAPI jumpPoint2 = Global.getFactory().createJumpPoint("fringe_jump", "Fringe Jump-point");
		jumpPoint2.setCircularOrbit( system.getEntityById("mane"), 210, 8000, 300);
		system.addEntity(jumpPoint2);

		SectorEntityToken ds9 = system.addCustomEntity("deepspacenine", "AEC Dock 9A", "station_hightech1", "aec");
		ds9.setCircularOrbitPointingDown(system.getEntityById("fringe_jump"), 110, 250, 30);		
		ds9.setInteractionImage("illustrations", "orbital");
		ds9.setCustomDescriptionId("nsp_deepspacenine");

		MarketAPI ds9_Marketplace = NSP_addMarketplace.NSP_addMarketplace(
				NSP_IDs.FACTION_AEC,
                ds9,
                null,
                "AEC Dock 9A",
                4,
                new ArrayList<>(Arrays.asList(
                        Conditions.POPULATION_4,
						Conditions.OUTPOST
                )),
                new ArrayList<>(Arrays.asList(
                        Submarkets.SUBMARKET_OPEN,
                        Submarkets.SUBMARKET_STORAGE,
                        Submarkets.SUBMARKET_BLACK,
						Submarkets.GENERIC_MILITARY
                )),
                new ArrayList<>(Arrays.asList(
                        Industries.POPULATION,
                        Industries.SPACEPORT,
                        Industries.COMMERCE,
                        Industries.WAYSTATION,
                        Industries.GROUNDDEFENSES,
                        Industries.MILITARYBASE,
						Industries.BATTLESTATION_HIGH
                )),
                false,
                false
        );

		ds9.setMarket(ds9_Marketplace);
        ds9_Marketplace.reapplyIndustries();

		PlanetAPI qonos = system.addPlanet("qonos", star, "Baleth", "barren-desert", 45, 100, 9500, 275);
		qonos.getSpec().setGlowTexture(Global.getSettings().getSpriteName("hab_glows", "volturn"));
		qonos.getSpec().setGlowColor(new Color(170,255,240,255));
		qonos.getSpec().setUseReverseLightForGlow(true);
		qonos.applySpecChanges();
		qonos.setCustomDescriptionId("nsp_qonos");
		//qonos.setInteractionImage("illustrations", "tartessus");

		MarketAPI qonos_Marketplace = NSP_addMarketplace.NSP_addMarketplace(
				Factions.INDEPENDENT,
				qonos,
				null,
				"Baleth",
				5,
				new ArrayList<>(Arrays.asList(
						Conditions.POPULATION_5,
						Conditions.THIN_ATMOSPHERE,
						Conditions.POOR_LIGHT,
						Conditions.ORE_ABUNDANT,
						Conditions.RARE_ORE_SPARSE
				)),
				new ArrayList<>(Arrays.asList(
						Submarkets.SUBMARKET_OPEN,
						Submarkets.SUBMARKET_STORAGE,
						Submarkets.SUBMARKET_BLACK
				)),
				new ArrayList<>(Arrays.asList(
						Industries.POPULATION,
						Industries.SPACEPORT,
						Industries.MINING,
						Industries.PATROLHQ
				)),
				false,
				false
		);

		qonos.setMarket(qonos_Marketplace);
		qonos_Marketplace.reapplyIndustries();

		SectorEntityToken array1 = system.addCustomEntity(null, null, "comm_relay_makeshift", "aec");
		array1.setCircularOrbitPointingDown(star, 320, 4900, 300);

		system.autogenerateHyperspaceJumpPoints(true, false);
	
		HyperspaceTerrainPlugin plugin = (HyperspaceTerrainPlugin) Misc.getHyperspaceTerrain().getPlugin();
		NebulaEditor editor = new NebulaEditor(plugin);
		float minRadius = plugin.getTileSize() * 2f;

		float radius = system.getMaxRadiusInHyperspace();
		editor.clearArc(system.getLocation().x, system.getLocation().y, 0, radius + minRadius * 0.5f, 0, 360f);
		editor.clearArc(system.getLocation().x, system.getLocation().y, 0, radius + minRadius, 0, 360f, 0.25f);
	}
}
