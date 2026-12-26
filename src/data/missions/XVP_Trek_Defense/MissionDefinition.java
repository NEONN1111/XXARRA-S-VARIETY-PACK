package data.missions.XVP_Trek_Defense;

import com.fs.starfarer.api.fleet.FleetGoal;
import com.fs.starfarer.api.fleet.FleetMemberType;
import com.fs.starfarer.api.mission.FleetSide;
import com.fs.starfarer.api.mission.MissionDefinitionAPI;
import com.fs.starfarer.api.mission.MissionDefinitionPlugin;

public class MissionDefinition implements MissionDefinitionPlugin {

	public void defineMission(MissionDefinitionAPI api) {

		// Set up the fleets
		api.initFleet(FleetSide.PLAYER, "AEC", FleetGoal.ATTACK, false, 10);
		api.initFleet(FleetSide.ENEMY, "SDS", FleetGoal.ATTACK, true, 10);

		// Set a blurb for each fleet
		api.setFleetTagline(FleetSide.PLAYER, "AEC squadron under Captain W. T. Riker");
		api.setFleetTagline(FleetSide.ENEMY, "Sindrian Diktat attack fleet under Admiral Kensuitae");
		
		// These show up as items in the bulleted list under 
		// "Tactical Objectives" on the mission detail screen
		api.addBriefingItem("Defeat all enemy forces");
		api.addBriefingItem("Your flagship must survive");
		//api.addBriefingItem("Civilian freighters (AEC Kobayashi, AEC Billings and AEC Superb) must survive");
		api.addBriefingItem("Your ships have superior mobility: Use their Hyper-Warp system to pick your battles.");
		api.addBriefingItem("Your flagship is powerful, but overwhelmed easily; do not be caught out.");
		
		// Set up the player's fleet
		api.addToFleet(FleetSide.PLAYER, "nsp_matterhorn_standard", FleetMemberType.SHIP, "AEC Stewart", true);
		api.addToFleet(FleetSide.PLAYER, "nsp_defiant_experimental", FleetMemberType.SHIP, false);
		api.addToFleet(FleetSide.PLAYER, "nsp_acme_standard", FleetMemberType.SHIP, false);
		api.addToFleet(FleetSide.PLAYER, "nsp_acme_standard", FleetMemberType.SHIP, false);
		api.addToFleet(FleetSide.PLAYER, "nsp_denali_standard", FleetMemberType.SHIP, false);
		api.addToFleet(FleetSide.PLAYER, "nsp_blossom_standard", FleetMemberType.SHIP, false);
		api.addToFleet(FleetSide.PLAYER, "nsp_blossom_standard", FleetMemberType.SHIP, false);

		//api.addToFleet(FleetSide.PLAYER, "atlas_Standard", FleetMemberType.SHIP, "AEC Kobayashi",false);
		//api.addToFleet(FleetSide.PLAYER, "colossus_Standard", FleetMemberType.SHIP, "AEC Billings",false);
		//api.addToFleet(FleetSide.PLAYER, "colossus_Standard", FleetMemberType.SHIP, "AEC Superb",false);

		api.defeatOnShipLoss("AEC Stewart");
		//api.defeatOnShipLoss("AEC Kobayashi");
		//api.defeatOnShipLoss("AEC Billings");
		//api.defeatOnShipLoss("AEC Superb");
		
		// Set up the enemy fleet
		api.addToFleet(FleetSide.ENEMY, "executor_Standard", FleetMemberType.SHIP, "SDS Supremator", true);
		api.addToFleet(FleetSide.ENEMY, "executor_Standard", FleetMemberType.SHIP, "SDS Imperator", false);
		api.addToFleet(FleetSide.ENEMY, "executor_Standard", FleetMemberType.SHIP, "SDS Lion's Mane", false);
		api.addToFleet(FleetSide.ENEMY, "eagle_Assault", FleetMemberType.SHIP, false);
		api.addToFleet(FleetSide.ENEMY, "eagle_Assault", FleetMemberType.SHIP, false);
		api.addToFleet(FleetSide.ENEMY, "eagle_Assault", FleetMemberType.SHIP, false);
		api.addToFleet(FleetSide.ENEMY, "falcon_Attack", FleetMemberType.SHIP, false);
		api.addToFleet(FleetSide.ENEMY, "falcon_Attack", FleetMemberType.SHIP, false);
		api.addToFleet(FleetSide.ENEMY, "sunder_Assault", FleetMemberType.SHIP, false);
		api.addToFleet(FleetSide.ENEMY, "sunder_Assault", FleetMemberType.SHIP, false);
		api.addToFleet(FleetSide.ENEMY, "centurion_Assault", FleetMemberType.SHIP, false);
		api.addToFleet(FleetSide.ENEMY, "centurion_Assault", FleetMemberType.SHIP, false);
		api.addToFleet(FleetSide.ENEMY, "centurion_Assault", FleetMemberType.SHIP, false);
		
		// Set up the map.
		float width = 24000f;
		float height = 18000f;
		api.initMap((float)-width/2f, (float)width/2f, (float)-height/2f, (float)height/2f);
		
		float minX = -width/2;
		float minY = -height/2;
		
		for (int i = 0; i < 15; i++) {
			float x = (float) Math.random() * width - width/2;
			float y = (float) Math.random() * height - height/2;
			float radius = 100f + (float) Math.random() * 900f;
			api.addNebula(x, y, radius);
		}
		
		api.addNebula(minX + width * 0.8f - 1000, minY + height * 0.4f, 2000);
		//api.addNebula(minX + width * 0.8f - 1000, minY + height * 0.5f, 2000);
		
		api.addObjective(minX + width * 0.8f - 1000, minY + height * 0.4f, "nav_buoy");
		api.addObjective(minX + width * 0.3f + 1000, minY + height * 0.7f, "comm_relay");
		api.addObjective(minX + width * 0.5f, minY + height * 0.5f, "sensor_array");
		api.addObjective(minX + width * 0.2f + 1000, minY + height * 0.5f, "sensor_array");
		
		// Add an asteroid field
		//api.addAsteroidField(minX + width * 0.3f, minY, 45, 3000f,
		//						20f, 70f, 50);
		
		// Add some planets.  These are defined in data/config/planets.json.
		api.addPlanet(0, 0, 75f, "toxic", 350f, true);
	}

}






