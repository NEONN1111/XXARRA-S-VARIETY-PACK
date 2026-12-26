package xxarra.xvp.rulecmd;

import com.fs.starfarer.api.Global;
import com.fs.starfarer.api.campaign.InteractionDialogAPI;
import com.fs.starfarer.api.campaign.SectorEntityToken;
import com.fs.starfarer.api.campaign.rules.MemoryAPI;
import com.fs.starfarer.api.impl.campaign.rulecmd.BaseCommandPlugin;
import xxarra.xvp.intel.XVP_DominatorMk1Intel;
import xxarra.xvp.intel.XVP_LegionMk1Intel;
import com.fs.starfarer.api.util.Misc;


import java.util.List;
import java.util.Map;

public class nsp_addViableMK1Intel extends BaseCommandPlugin {
    @Override
    public boolean execute(String ruleId, InteractionDialogAPI dialog, List<Misc.Token> params, Map<String, MemoryAPI> memoryMap) {
        SectorEntityToken dominator = Global.getSector().getEntityById("nsp_dominatorWreck"); // giga jank bypass because i forgot to tell the mod author to give the entities an ID
        SectorEntityToken legion = Global.getSector().getEntityById("nsp_legionWreck"); // it works, so who cares. not me!
        SectorEntityToken enforcer = Global.getSector().getEntityById("nsp_enforcerWreck");

        if (dominator != null){
            Global.getSector().getIntelManager().addIntel(new XVP_DominatorMk1Intel());
            Global.getSector().getIntelManager().addIntelToTextPanel(new XVP_DominatorMk1Intel(), dialog.getTextPanel());


        }
        if (legion != null){
            Global.getSector().getIntelManager().addIntel(new XVP_LegionMk1Intel());
            Global.getSector().getIntelManager().addIntelToTextPanel(new XVP_LegionMk1Intel(), dialog.getTextPanel());
        }
        if (enforcer != null){
            Global.getSector().getIntelManager().addIntel(new XVP_LegionMk1Intel());
            Global.getSector().getIntelManager().addIntelToTextPanel(new XVP_LegionMk1Intel(), dialog.getTextPanel());
        }



        return true;
    }
}
