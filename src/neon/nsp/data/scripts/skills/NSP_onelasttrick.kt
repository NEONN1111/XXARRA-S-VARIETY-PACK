package neon.nsp.data.scripts.skills

import com.fs.starfarer.api.Global
import com.fs.starfarer.api.characters.AfterShipCreationSkillEffect
import com.fs.starfarer.api.characters.MutableCharacterStatsAPI
import com.fs.starfarer.api.characters.SkillSpecAPI
import com.fs.starfarer.api.combat.EmpArcEntityAPI.EmpArcParams
import com.fs.starfarer.api.combat.MutableShipStatsAPI
import com.fs.starfarer.api.combat.ShipAPI
import com.fs.starfarer.api.combat.listeners.AdvanceableListener
import com.fs.starfarer.api.combat.listeners.HullDamageAboutToBeTakenListener
import com.fs.starfarer.api.impl.campaign.ids.HullMods
import com.fs.starfarer.api.impl.campaign.ids.Personalities
import com.fs.starfarer.api.impl.campaign.skills.BaseSkillEffectDescription
import com.fs.starfarer.api.ui.TooltipMakerAPI
import com.fs.starfarer.api.util.Misc
import neon.nsp.data.scripts.skills.NSP_absolution.Companion.FLUX_MULT
import neon.nsp.data.scripts.skills.NSP_absolution.Companion.ROF_MULT
import org.lazywizard.lazylib.combat.CombatUtils
import org.lwjgl.util.vector.Vector2f
import java.awt.Color
import kotlin.math.roundToInt

class NSP_onelasttrick: AfterShipCreationSkillEffect, BaseSkillEffectDescription() {

    val CR_MULT = 5f

    val DAMAGE_REDUCTION = 0.5f

    val PHASE_COOLDDOWN_MULT = 0.6f

    // When the ship is destroyed, overloads all other ships within x units,
    // drains their ship system ammo and places it on cooldown
    // ???
    override fun apply(stats: MutableShipStatsAPI?, hullSize: ShipAPI.HullSize?, id: String?, level: Float) {
        var ship = stats!!.entity

        val v = stats?.variant ?: return
        if (v.hasHullMod(HullMods.ILL_ADVISED)) {
            stats.apply {
                weaponMalfunctionChance.unmodify("ill_advised")
                criticalMalfunctionChance.unmodify("ill_advised")
                energyRoFMult.modifyMult(id, ROF_MULT)
                energyAmmoRegenMult.modifyMult(id, ROF_MULT)
                energyWeaponFluxCostMod.modifyMult(id, FLUX_MULT)
                ballisticRoFMult.modifyMult(id, ROF_MULT)
                ballisticAmmoRegenMult.modifyMult(id, ROF_MULT)
                ballisticWeaponFluxCostMod.modifyMult(id, FLUX_MULT)
                missileRoFMult.modifyMult(id, ROF_MULT)
                missileAmmoRegenMult.modifyMult(id, ROF_MULT)
                missileWeaponFluxCostMod.modifyMult(id, FLUX_MULT)
            }
        }

        if (v.hasHullMod("rugged")) {
            stats.apply {
                peakCRDuration.modifyMult(id, CR_MULT)
                armorDamageTakenMult.modifyMult(id, DAMAGE_REDUCTION)
                hullDamageTakenMult.modifyMult(id, DAMAGE_REDUCTION)
                phaseCloakCooldownBonus.modifyMult(id, PHASE_COOLDDOWN_MULT)
                phaseCloakUpkeepCostBonus.modifyMult(id, PHASE_COOLDDOWN_MULT)
                phaseCloakActivationCostBonus.modifyMult(id, PHASE_COOLDDOWN_MULT)
            }
        }

        if (v.hasHullMod(HullMods.SAFETYOVERRIDES)) {
            stats.apply {
                weaponRangeThreshold.unmodify(HullMods.SAFETYOVERRIDES)
                weaponRangeMultPastThreshold.unmodify(HullMods.SAFETYOVERRIDES)
            }
        }

        var timeMod = 1.05f
        stats!!.timeMult.modifyMult(id, timeMod);


        if (ship is ShipAPI) {

            ship.addListener(object: AdvanceableListener {
                override fun advance(amount: Float) {
                    if (ship == Global.getCombatEngine().playerShip)
                    {
                        Global.getCombatEngine().timeMult.modifyMult(id + ship.id, 1 / timeMod)
                    }
                    else
                    {
                        Global.getCombatEngine().timeMult.unmodify(id + ship.id)
                    }
                }

            })
        }


        if (stats.fleetMember != null && stats.fleetMember.captain != null && stats.fleetMember.captain.stats.hasSkill("rat_biomutant")) {
            stats.fleetMember.captain.setPersonality(Personalities.RECKLESS)
        }


        stats.damageToFrigates.modifyMult(id, 1.05f)
        stats.damageToDestroyers.modifyMult(id, 1.05f)
        stats.damageToCruisers.modifyMult(id, 1.05f)
        stats.damageToCapital.modifyMult(id, 1.05f)

        stats.maxSpeed.modifyFlat(id, 10f)
        stats.acceleration.modifyMult(id, 1.25f)
        stats.deceleration.modifyMult(id, 1.25f)
        stats.maxTurnRate.modifyMult(id, 1.25f)
        stats.turnAcceleration.modifyMult(id, 1.25f)

        stats.hullDamageTakenMult.modifyMult(id, 0.9f)
        stats.shieldDamageTakenMult.modifyMult(id, 0.9f)
        stats.armorDamageTakenMult.modifyMult(id, 0.9f)

        stats.maxCombatReadiness.modifyFlat(id, -0.1f, "Biomutant")

    }

    override fun unapply(stats: MutableShipStatsAPI?, hullSize: ShipAPI.HullSize?, id: String?) {

    }

    override fun applyEffectsAfterShipCreation(ship: ShipAPI?, id: String?) {
        if (!ship!!.hasListenerOfClass(NSP_spiteListener::class.java) && ship.stationSlot == null && !ship.isFighter){
            ship.addListener(NSP_spiteListener(ship))
        }
    }

    override fun unapplyEffectsAfterShipCreation(ship: ShipAPI?, id: String?) {
    }

    override fun hasCustomDescription(): Boolean {
        return true
    }

    override fun createCustomDescription(
        stats: MutableCharacterStatsAPI?,
        skill: SkillSpecAPI?,
        info: TooltipMakerAPI?,
        width: Float
    ) {
        val rofmult = ((ROF_MULT - 1f)*100f).roundToInt()
        val sys = (SYSTEM_MULT *100f).roundToInt()
        val minsys = (OVERLOAD_SECONDS * MIN_SYS_MULT).roundToInt()
        info!!.addPara("When destroyed, overloads all ships within ${RANGE.roundToInt()} units for ${OVERLOAD_SECONDS.roundToInt()} seconds", 0f).color = Misc.getHighlightColor()
        info.addPara("Will also drain victims' ship system ammo and place it on an extended cooldown equal to $sys% of base cooldown or $minsys seconds, whichever is greater", 0f).color = Misc.getHighlightColor()
        info.addPara("If the ship has Ill-Advised Modifications, negates its penalties and instead increases all weapon rate of fire and ammo reload rate by $rofmult% with a corresponding reduction in flux costs", 0f).color = Misc.getHighlightColor()
        info.addPara("Max Combat Readiness is reduced by -10%.", 0f).color = Misc.getNegativeHighlightColor()
        info.addPara("In combat, this officer will always act recklessly.", 0f).color = Misc.getNegativeHighlightColor()
    }
    class NSP_spiteListener(var s: ShipAPI): HullDamageAboutToBeTakenListener {
        val params = EmpArcParams()
        init {
            params.segmentLengthMult = 8f
            params.zigZagReductionFactor = 0.15f
            params.fadeOutDist = 50f
            params.minFadeOutMult = 10f
            params.flickerRateMult = 0.3f
        }
        var did = false
        override fun notifyAboutToTakeHullDamage(
            param: Any?, ship: ShipAPI?, point: Vector2f?, damageAmount: Float
        ): Boolean {
            if (damageAmount >= ship!!.hitpoints && !did && !ship.isFighter && !ship.isStationModule){
                did = true // probably not needed but whatever
                val ships = CombatUtils.getShipsWithinRange(ship.location, RANGE)
                ships.forEach {
                    val arc = Global.getCombatEngine().spawnEmpArcVisual(ship.location, ship, it.location, it, 40f,  // thickness
                        Color.RED, Color(255, 255, 255, 255), params)
                    arc.coreWidthOverride = 20f
                    arc.setRenderGlowAtStart(false)
                    arc.setWarping(0.5f)
                    arc.setFadedOutAtStart(true)
                    arc.setSingleFlickerMode()
                    it.fluxTracker.beginOverloadWithTotalBaseDuration(OVERLOAD_SECONDS)
                    if (it.system != null){
                        if (it.system.ammoPerSecond > 0f){
                            it.system.ammo = 0
                        }
                        it.system.cooldownRemaining += (it.system.cooldown* SYSTEM_MULT).coerceAtLeast(OVERLOAD_SECONDS * MIN_SYS_MULT)
                    }
                    if (it.phaseCloak != null){
                        if (it.phaseCloak.ammoPerSecond > 0f){
                            it.phaseCloak.ammo = 0
                        }
                        it.phaseCloak.cooldownRemaining += (it.phaseCloak.cooldown* SYSTEM_MULT).coerceAtLeast(
                            OVERLOAD_SECONDS * MIN_SYS_MULT
                        )
                    }
                }
                ship.removeListener(this)
            }
            return false
        }
    }

    companion object{
        val SYSTEM_MULT = 2.50f
        val MIN_SYS_MULT = 1.50f
        val OVERLOAD_SECONDS = 5f
        val RANGE = 1200f
    }


}