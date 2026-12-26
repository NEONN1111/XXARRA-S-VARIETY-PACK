package xxarra.xvp.data.scripts

import com.fs.starfarer.api.Global
import com.fs.starfarer.api.campaign.econ.MonthlyReport
import com.fs.starfarer.api.campaign.econ.MonthlyReport.FDNode
import com.fs.starfarer.api.campaign.listeners.EconomyTickListener
import com.fs.starfarer.api.impl.campaign.shared.SharedData
import com.fs.starfarer.api.util.Misc

class NSP_permaMerc: EconomyTickListener {
    /*
    makes mercs with specific memkey never try to leave
    mults their salary by value of memkey
    currently used for forming fluid clones and the mechanic/tinkerer
     */
    override fun reportEconomyTick(iterIndex: Int) {
        val lastIterInMonth = Global.getSettings().getFloat("economyIterPerMonth").toInt() - 1
        val playerFleet = Global.getSector().playerFleet ?: return

        val report = SharedData.getData().getCurrentReport()
        val fleetNode: FDNode = report.getNode(MonthlyReport.FLEET)
        val officersNode = report.getNode(fleetNode, MonthlyReport.OFFICERS)

        for (od in playerFleet.fleetData.officersCopy) {
            val person = od.person
            if (!person.memoryWithoutUpdate.contains(permaMercKey)) continue
            Misc.setMercHiredNow(person)
            if (iterIndex != lastIterInMonth) { // only run once on last economy tick in the month
                continue
            }
            val salaryMult = person.memoryWithoutUpdate.getFloat(permaMercKey)
            val oNode = report.getNode(officersNode, od.person.id)
            if (oNode != null) oNode.upkeep *= salaryMult
        }
    }

    override fun reportEconomyMonthEnd() {

    }
    companion object {
        const val permaMercKey = "\$nsp_permaMerc"
    }
}