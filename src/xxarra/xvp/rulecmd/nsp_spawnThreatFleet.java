package xxarra.xvp.rulecmd;

import com.fs.starfarer.api.Global;
import com.fs.starfarer.api.campaign.*;
import com.fs.starfarer.api.campaign.rules.MemoryAPI;
import com.fs.starfarer.api.impl.campaign.ids.FleetTypes;
import com.fs.starfarer.api.impl.campaign.rulecmd.BaseCommandPlugin;
import com.fs.starfarer.api.impl.combat.threat.DisposableThreatFleetManager;
import com.fs.starfarer.api.impl.combat.threat.ThreatFleetBehaviorScript;
import com.fs.starfarer.api.util.Misc;
import org.lwjgl.util.vector.Vector2f;

import java.util.List;
import java.util.Map;
import java.util.Random;

public class nsp_spawnThreatFleet extends BaseCommandPlugin {

    protected CampaignFleetAPI playerFleet;
    protected SectorEntityToken entity;
    protected TextPanelAPI text;
    protected OptionPanelAPI options;
    protected MemoryAPI memory;
    protected InteractionDialogAPI dialog;
    protected Map<String, MemoryAPI> memoryMap;


    public nsp_spawnThreatFleet() {
    }

    public nsp_spawnThreatFleet(SectorEntityToken entity) {
        init(entity);
    }

    protected void init(SectorEntityToken entity) {
        memory = entity.getMemoryWithoutUpdate();
        this.entity = entity;


    }
    @Override
    public boolean execute(String ruleId, InteractionDialogAPI dialog, List<Misc.Token> params, Map<String, MemoryAPI> memoryMap) {
        this.dialog = dialog;
        this.memoryMap = memoryMap;
        CampaignFleetAPI playerFleet = Global.getSector().getPlayerFleet();

        String command = params.get(0).getString(memoryMap);
        if (command == null) return false;
        if (command.equals("legion")) {

            DisposableThreatFleetManager.ThreatFleetCreationParams p = new DisposableThreatFleetManager.ThreatFleetCreationParams();

            CampaignFleetAPI fleet = DisposableThreatFleetManager.createThreatFleet(p, new Random());
            fleet.getFleetData().addFleetMember("fabricator_unit_Type450");
            fleet.getFleetData().addFleetMember("nsp_onthraught_type444");
            fleet.getFleetData().addFleetMember("nsp_throminator_type555");
            fleet.getFleetData().addFleetMember("nsp_throminator_type555");
            fleet.getFleetData().addFleetMember("hive_unit_Type350");
            fleet.getFleetData().addFleetMember("hive_unit_Type350");
            fleet.getFleetData().addFleetMember("hive_unit_Type350");
            fleet.getFleetData().addFleetMember("overseer_unit_Type250");
            fleet.getFleetData().addFleetMember("overseer_unit_Type250");
            fleet.getFleetData().addFleetMember("nsp_thremlin_type000");
            fleet.getFleetData().addFleetMember("nsp_thremlin_type000");
            fleet.getFleetData().addFleetMember("nsp_thremlin_type000");

            ThreatFleetBehaviorScript behavior = new ThreatFleetBehaviorScript(fleet, playerFleet.getStarSystem());
            behavior.setSeenByPlayer();
            fleet.addScript(behavior);

            playerFleet.getStarSystem().addEntity(fleet);
            float radius = 1000f + 500f * (float) Math.random();
            Vector2f loc = Misc.getPointAtRadius(playerFleet.getLocation(), radius);
            fleet.setLocation(loc.x, loc.y);
        }
        else if (command.equals("dominator")){
            DisposableThreatFleetManager.ThreatFleetCreationParams p = new DisposableThreatFleetManager.ThreatFleetCreationParams();

            CampaignFleetAPI fleet = DisposableThreatFleetManager.createThreatFleet(p, new Random());
            fleet.getFleetData().addFleetMember("fabricator_unit_Type450");
            fleet.getFleetData().addFleetMember("nsp_inthrictus_type350");
            fleet.getFleetData().addFleetMember("nsp_threatribution_type900");
            fleet.getFleetData().addFleetMember("assault_unit_Type200");
            fleet.getFleetData().addFleetMember("assault_unit_Type200");
            fleet.getFleetData().addFleetMember("overseer_unit_Type250");
            fleet.getFleetData().addFleetMember("nsp_thremlin_type000");
            fleet.getFleetData().addFleetMember("nsp_thremlin_type000");
            fleet.getFleetData().addFleetMember("nsp_thremlin_type000");

            ThreatFleetBehaviorScript behavior = new ThreatFleetBehaviorScript(fleet, playerFleet.getStarSystem());
            behavior.setSeenByPlayer();
            fleet.addScript(behavior);

            playerFleet.getStarSystem().addEntity(fleet);
            float radius = 1000f + 500f * (float) Math.random();
            Vector2f loc = Misc.getPointAtRadius(playerFleet.getLocation(), radius);
            fleet.setLocation(loc.x, loc.y);
        }

        return true;
    }
}
