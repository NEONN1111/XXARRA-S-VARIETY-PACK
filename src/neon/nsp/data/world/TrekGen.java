package neon.nsp.data.world;

import com.fs.starfarer.api.Global;
import com.fs.starfarer.api.campaign.FactionAPI;
import com.fs.starfarer.api.campaign.RepLevel;
import com.fs.starfarer.api.campaign.SectorAPI;
import com.fs.starfarer.api.campaign.SectorGeneratorPlugin;
import com.fs.starfarer.api.impl.campaign.ids.Factions;
import com.fs.starfarer.api.impl.campaign.shared.SharedData;
import neon.nsp.data.world.trek_system;
import org.json.JSONException;
import org.json.JSONObject;

import java.io.IOException;
import java.util.List;

@SuppressWarnings("unchecked")
	public class TrekGen implements SectorGeneratorPlugin {
		@Override
    	public void generate(SectorAPI sector) {
        new trek_system().generate(sector);
        SharedData.getData().getPersonBountyEventData().addParticipatingFaction("aec");

		FactionAPI notufp = sector.getFaction("aec");

		FactionAPI hegemony = sector.getFaction(Factions.HEGEMONY);
		FactionAPI tritachyon = sector.getFaction(Factions.TRITACHYON);
		FactionAPI pirates = sector.getFaction(Factions.PIRATES);
		FactionAPI independent = sector.getFaction(Factions.INDEPENDENT);
		FactionAPI kol = sector.getFaction(Factions.KOL);
		FactionAPI church = sector.getFaction(Factions.LUDDIC_CHURCH);
		FactionAPI path = sector.getFaction(Factions.LUDDIC_PATH);
		FactionAPI player = sector.getFaction(Factions.PLAYER);
		FactionAPI diktat = sector.getFaction(Factions.DIKTAT);
		FactionAPI persean = sector.getFaction(Factions.PERSEAN);
		FactionAPI remnant = sector.getFaction(Factions.REMNANTS);
		FactionAPI threat = sector.getFaction(Factions.THREAT);
		FactionAPI dweller = sector.getFaction(Factions.DWELLER);
		FactionAPI derelict = sector.getFaction(Factions.DERELICT);

		notufp.setRelationship(hegemony.getId(), 0f);
		notufp.setRelationship(tritachyon.getId(), 0f);
		notufp.setRelationship(persean.getId(), 0.2f);
		notufp.setRelationship(diktat.getId(), 0f);
		notufp.setRelationship(pirates.getId(), -0.5f);
		notufp.setRelationship(independent.getId(), 0.5f);
		notufp.setRelationship(kol.getId(), -0.2f);
		notufp.setRelationship(church.getId(), -0.2f);
		notufp.setRelationship(path.getId(), -0.5f);
			
		notufp.setRelationship(remnant.getId(), RepLevel.HOSTILE);
			
		notufp.setRelationship(threat.getId(), RepLevel.HOSTILE);
			
		notufp.setRelationship(dweller.getId(), RepLevel.HOSTILE);
    	}
	}