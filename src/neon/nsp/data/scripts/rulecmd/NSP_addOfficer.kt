package neon.nsp.data.scripts.rulecmd

import com.fs.starfarer.api.Global
import com.fs.starfarer.api.campaign.InteractionDialogAPI
import com.fs.starfarer.api.campaign.rules.MemoryAPI
import com.fs.starfarer.api.impl.campaign.rulecmd.AddRemoveCommodity
import com.fs.starfarer.api.impl.campaign.rulecmd.BaseCommandPlugin
import com.fs.starfarer.api.util.Misc
import neon.nsp.data.scripts.NSP_permaMerc.Companion.permaMercKey
import neon.nsp.data.ids.NSP_People.IRONLUNG_SIMON

class NSP_addOfficer: BaseCommandPlugin() {
    override fun execute(
        ruleId: String?,
        dialog: InteractionDialogAPI?,
        params: MutableList<Misc.Token>?,
        memoryMap: MutableMap<String, MemoryAPI>?
    ): Boolean {
        val personID = params!![0].string
        val person = Global.getSector().importantPeople.getPerson(personID) ?: return false
        Global.getSector().playerFleet.fleetData.addOfficer(person)
        if (personID == IRONLUNG_SIMON || person.memoryWithoutUpdate.contains(permaMercKey)) {
            Misc.setMercHiredNow(person)
        }
        AddRemoveCommodity.addOfficerGainText(person, dialog!!.textPanel)
        return true
    }
}