package neon.nsp.data.hullmods.MeridianArmor

import assortment_of_things.exotech.ExoUtils
import neon.nsp.data.hullmods.MeridianArmor.GraphicLibEffects
import neon.nsp.data.hullmods.MeridianArmor.getAndLoadSprite
import neon.nsp.data.hullmods.MeridianArmor.levelBetween
import com.fs.starfarer.api.Global
import com.fs.starfarer.api.combat.*
import com.fs.starfarer.api.combat.listeners.ApplyDamageResultAPI
import com.fs.starfarer.api.combat.listeners.DamageListener
import com.fs.starfarer.api.combat.listeners.DamageTakenModifier
import com.fs.starfarer.api.graphics.SpriteAPI
import com.fs.starfarer.api.input.InputEventAPI
import com.fs.starfarer.api.ui.TooltipMakerAPI
import com.fs.starfarer.api.util.Misc
import lunalib.lunaExtensions.addLunaElement
import org.dark.shaders.util.ShaderLib
import org.lazywizard.lazylib.MathUtils
import org.lazywizard.lazylib.ui.LazyFont
import org.lwjgl.opengl.GL11
import org.lwjgl.opengl.GL13
import org.lwjgl.opengl.GL20
import org.lwjgl.util.vector.Vector2f
import org.magiclib.util.MagicUI
import java.awt.Color
import java.util.*

class PhaseshiftShield : BaseHullMod() {

    override fun shouldAddDescriptionToTooltip(hullSize: ShipAPI.HullSize?, ship: ShipAPI?, isForModSpec: Boolean): Boolean {
        return false
    }

    override fun addPostDescriptionSection(tooltip: TooltipMakerAPI?, hullSize: ShipAPI.HullSize?, ship: ShipAPI?, width: Float, isForModSpec: Boolean) {

       // var sprite = Global.getSettings().getAndLoadSprite("graphics/ui/rat_exo_hmod.png")

        var initialHeight = tooltip!!.heightSoFar
        var element = tooltip!!.addLunaElement(0f, 0f)

        tooltip!!.addSpacer(10f)

        tooltip!!.addPara("The Gilgamesh is capable of generating a thin layer of energy around its hull. " +
                "This layer of energy performs similar to shields on a normal ship. "
            , 0f,
            Misc.getTextColor(), Misc.getHighlightColor(), " ")

        tooltip.addSpacer(10f)

        tooltip.addPara("This shield can absorb up to ${PhaseshiftShieldListener.maxShieldHP.toInt()} units of damage. " +
                "It regenerates at ${PhaseshiftShieldListener.regenerationRate.toInt()} units per second " +
                "when no significant enemies are nearby and you haven't taken a hit recently. " +
                "When depleted, it shuts down for ${PhaseshiftShieldListener.reactivationDelay.toInt()} seconds " +
                "(longer on heavier overkill) before it comes back online.",
            0f, Misc.getTextColor(), Misc.getHighlightColor(),
            "${PhaseshiftShieldListener.maxShieldHP.toInt()}",
            "${PhaseshiftShieldListener.regenerationRate.toInt()}",
            "${PhaseshiftShieldListener.reactivationDelay.toInt()}")

        tooltip.addSpacer(10f)

        tooltip.addPara("It has a shield efficiency of ${PhaseshiftShieldListener.shieldEfficiency}. Damage past your flux capacity can overload the ship and venting will rapidly drain the shield of charge.", 0f, Misc.getTextColor(), Misc.getHighlightColor(), "${PhaseshiftShieldListener.shieldEfficiency}", "overload")

      //  element.render {
       //     sprite.setSize(tooltip.widthSoFar + 20, tooltip.heightSoFar + 10)
       //     sprite.setAdditiveBlend()
       //     sprite.alphaMult = 0.5f
      //      sprite.render(tooltip.position.x, tooltip.position.y)
       // }
    }

    override fun applyEffectsBeforeShipCreation(hullSize: ShipAPI.HullSize?, stats: MutableShipStatsAPI, id: String?) {

    }

    override fun applyEffectsAfterShipCreation(ship: ShipAPI, id: String?) {

        if (Global.getCombatEngine() == null) return

        Global.getCombatEngine().addPlugin(PhaseshiftShieldListener(ship))

    }

    override fun getDisplaySortOrder(): Int {
        return 2
    }

    override fun getNameColor(): Color {
        return Color(125, 125, 255)
    }

    override fun getBorderColor(): Color {
        return Color(125, 125, 255)
    }


    class PhaseshiftShieldListener(var ship: ShipAPI) : BaseEveryFrameCombatPlugin() {



        var text: LazyFont.DrawableString
        var uiColor = Misc.getPositiveHighlightColor()

        var appliedShield = false

        init {

            ship.addListener(PhaseshiftShieldDamageModifier(this))
            ship.addListener(PhaseshiftShieldDamageConverter(this))
            Global.getCombatEngine().addLayeredRenderingPlugin(PhaseshiftShieldRenderer(ship, this))

            val font = LazyFont.loadFont("graphics/fonts/victor14.fnt")
            text = font.createText()
            text.baseColor = uiColor

            ship.setCustomData("nsp_phaseshift_listener", this)
        }

        companion object {
            var maxShieldHP = 10000f
            var regenerationRate = 400f
            var shieldEfficiency = 0.8f
            var reactivationDelay = 3f
            const val OUT_OF_COMBAT_REGEN_MULT = 2f
            const val HIT_DELAY_BEFORE_REGEN = 2f
        }

        var shieldHP = maxShieldHP
        var shieldDisrupted = false
        var disruptionTimer = 0f
        var reactivationDelay = PhaseshiftShieldListener.reactivationDelay

        var mostRecentDamage: Float? = null
        var mostRecentDamageHardflux: Boolean? = null
        var mostRecentDamagePoint: Vector2f? = null

        var timeSinceLastHit = 999f
        var effectLevel = 1f

        override fun advance(amount: Float, events: MutableList<InputEventAPI>?) {

            if (!appliedShield) {
                appliedShield = true
                ship.setShield(ShieldAPI.ShieldType.FRONT, 0f, 1f, 1f)
            }

            if (!ship.isAlive) return

            if (ship.shield?.isOn == true) ship.shield?.toggleOff()

            val engine = Global.getCombatEngine()
            val paused = engine.isPaused
            if (!paused) timeSinceLastHit += amount

            if (shieldDisrupted && !paused) {
                disruptionTimer += amount
                if (disruptionTimer >= reactivationDelay) {
                    disruptionTimer = 0f
                    shieldDisrupted = false
                }
            }

            if (ship.fluxTracker.isVenting && !paused) {
                shieldHP -= regenerationRate * amount * 2f
            }

            val noEnemies = !ship.areSignificantEnemiesInRange()
            val canRegen = !shieldDisrupted && noEnemies && timeSinceLastHit > HIT_DELAY_BEFORE_REGEN
            if (canRegen && !paused) {
                val timeMult = ship.mutableStats.timeMult.modifiedValue
                shieldHP += regenerationRate * amount * OUT_OF_COMBAT_REGEN_MULT * timeMult
            }

            shieldHP = MathUtils.clamp(shieldHP, 0f, maxShieldHP)

            if (!shieldDisrupted && shieldHP <= 0f) {
                shieldDisrupted = true
                disruptionTimer = 0f
            }

            val targetEffect = if (!shieldDisrupted && shieldHP > 0f) 1f else 0f
            effectLevel = MathUtils.clamp(effectLevel + (targetEffect - effectLevel) * 5f * amount, 0f, 1f)

            val shieldLevel = getShieldLevel()
            var renderLevel = shieldHP.levelBetween(-100f, maxShieldHP * 0.2f)
            renderLevel = MathUtils.clamp(renderLevel, 0.7f, 1f)
            if (shieldHP <= 0f) renderLevel = 0f

            val color = Misc.interpolateColor(ExoUtils.color1, Color(130, 4, 189, 255), (1f - shieldLevel) * 0.4f)
            ship.setJitter(this, color, 0.1f * effectLevel * renderLevel, 3, 0f, 2f)
            ship.setJitterUnder(this, color, 0.5f * effectLevel * renderLevel, 25, 0f, 9f)

            if (shieldHP > 0.1f && !shieldDisrupted) {
                ship.mutableStats.armorDamageTakenMult.modifyMult("ablative_shield", 0.00001f)
                ship.mutableStats.hullDamageTakenMult.modifyMult("ablative_shield", 0.00001f)
                ship.mutableStats.empDamageTakenMult.modifyMult("ablative_shield", 0.00001f)
                ship.mutableStats.weaponDamageTakenMult.modifyMult("ablative_shield", 0.00001f)
                ship.mutableStats.engineDamageTakenMult.modifyMult("ablative_shield", 0.00001f)
            } else {
                ship.mutableStats.armorDamageTakenMult.unmodify("ablative_shield")
                ship.mutableStats.hullDamageTakenMult.unmodify("ablative_shield")
                ship.mutableStats.empDamageTakenMult.unmodify("ablative_shield")
                ship.mutableStats.weaponDamageTakenMult.unmodify("ablative_shield")
                ship.mutableStats.engineDamageTakenMult.unmodify("ablative_shield")
            }
        }

        fun getShieldLevel() = MathUtils.clamp(shieldHP / maxShieldHP, 0f, 1f)

        fun getRenderLevel(): Float {
            var renderLevel = shieldHP.levelBetween(-100f, maxShieldHP * 0.2f)
            renderLevel = MathUtils.clamp(renderLevel, 0.7f, 1f)
            if (shieldHP <= 0f) renderLevel = 0f
            return renderLevel
        }

        override fun renderInUICoords(viewport: ViewportAPI?) {
            super.renderInUICoords(viewport)

            if (ship != Global.getCombatEngine().playerShip) return
            if (!Global.getCombatEngine().isUIShowingHUD || Global.getCombatEngine().combatUI?.isShowingCommandUI == true) return

            var scale = Global.getSettings().screenScaleMult

            var loc = MagicUI.getInterfaceOffsetFromStatusBars(ship, ship.variant)
            var x = (loc.x + 176f)
            var y = (loc.y + 130f)

            var shadowC = Color(0, 0, 0)

            uiColor = Misc.getPositiveHighlightColor()
            if (ship.owner == 1) uiColor = Misc.getNegativeHighlightColor()
            if (ship.owner == 100) uiColor = Misc.getDarkPlayerColor()

            text.baseColor = Color(0, 0, 0)
            text.text = "Shield"
            text.draw(x + 1, y - 1)

            text.baseColor = uiColor
            text.text = "Shield"
            text.draw(x, y)

            var barX = x + 48f
            var barY = y - 3f

            var barW = 80f
            var barH = 7f

            text.baseColor = Color(0, 0, 0)
            text.text = "${shieldHP.toInt()}"
            text.draw(x + 180 - text.width + 1, y - 1)

            text.baseColor = uiColor
            text.text = "${shieldHP.toInt()}"
            text.draw(x + 180 - text.width, y)

            var barLevel = getShieldLevel()

            var indicatorWidthMin = barX + (barW * barLevel) - 1
            var indicatorWidthMax = barX + (barW * barLevel) + 1
            indicatorWidthMin = MathUtils.clamp(indicatorWidthMin, barX, barX + barW)
            indicatorWidthMax = MathUtils.clamp(indicatorWidthMax, barX, barX + barW)

            if (barW * barLevel <= 2) {
                GL11.glPushMatrix()
                GL11.glDisable(GL11.GL_TEXTURE_2D)
                GL11.glDisable(GL11.GL_CULL_FACE)

                GL11.glDisable(GL11.GL_BLEND)

                GL11.glColor4f(shadowC.red / 255f,
                    shadowC.green / 255f,
                    shadowC.blue / 255f,
                    shadowC.alpha / 255f)

                GL11.glRectf(barX + 1, barY - 1, barX + 3 + 1, barY)

                GL11.glPopMatrix()

                GL11.glPushMatrix()
                GL11.glDisable(GL11.GL_TEXTURE_2D)
                GL11.glDisable(GL11.GL_CULL_FACE)

                GL11.glDisable(GL11.GL_BLEND)

                GL11.glColor4f(uiColor.red / 255f,
                    uiColor.green / 255f,
                    uiColor.blue / 255f,
                    uiColor.alpha / 255f)

                GL11.glRectf(barX, barY - 1 + 1, barX + 3, barY + 1)

                GL11.glPopMatrix()

                GL11.glPushMatrix()
                GL11.glDisable(GL11.GL_TEXTURE_2D)
                GL11.glDisable(GL11.GL_CULL_FACE)

                GL11.glDisable(GL11.GL_BLEND)

                GL11.glColor4f(shadowC.red / 255f,
                    shadowC.green / 255f,
                    shadowC.blue / 255f,
                    shadowC.alpha / 255f)

                GL11.glRectf(barX + 1, barY - 1 - barH - 1, barX + 3 + 1, barY - barH - 1)

                GL11.glPopMatrix()

                GL11.glPushMatrix()
                GL11.glDisable(GL11.GL_TEXTURE_2D)
                GL11.glDisable(GL11.GL_CULL_FACE)

                GL11.glDisable(GL11.GL_BLEND)

                GL11.glColor4f(uiColor.red / 255f,
                    uiColor.green / 255f,
                    uiColor.blue / 255f,
                    uiColor.alpha / 255f)

                GL11.glRectf(barX, barY - 1 - barH, barX + 3, barY - barH)

                GL11.glPopMatrix()
            }

            GL11.glPushMatrix()
            GL11.glDisable(GL11.GL_TEXTURE_2D)
            GL11.glDisable(GL11.GL_CULL_FACE)

            GL11.glDisable(GL11.GL_BLEND)

            GL11.glColor4f(shadowC.red / 255f,
                shadowC.green / 255f,
                shadowC.blue / 255f,
                shadowC.alpha / 255f)

            GL11.glRectf(barX + barW - 1 + 1, barY - barH - 1, barX + barW + 1, barY - 1)

            GL11.glPopMatrix()

            GL11.glPushMatrix()
            GL11.glDisable(GL11.GL_TEXTURE_2D)
            GL11.glDisable(GL11.GL_CULL_FACE)

            GL11.glDisable(GL11.GL_BLEND)

            GL11.glColor4f(uiColor.red / 255f,
                uiColor.green / 255f,
                uiColor.blue / 255f,
                uiColor.alpha / 255f)

            GL11.glRectf(barX + barW - 1, barY - barH, barX + barW, barY)

            GL11.glPopMatrix()

            if (barLevel > 0f) {
                GL11.glPushMatrix()
                GL11.glDisable(GL11.GL_TEXTURE_2D)
                GL11.glDisable(GL11.GL_CULL_FACE)

                GL11.glDisable(GL11.GL_BLEND)

                GL11.glColor4f(shadowC.red / 255f,
                    shadowC.green / 255f,
                    shadowC.blue / 255f,
                    shadowC.alpha / 255f)

                GL11.glRectf(barX + 1, barY - barH - 1, barX + ((barW + 1) * barLevel), barY - 1)

                GL11.glPopMatrix()

                GL11.glPushMatrix()
                GL11.glDisable(GL11.GL_TEXTURE_2D)
                GL11.glDisable(GL11.GL_CULL_FACE)

                GL11.glDisable(GL11.GL_BLEND)

                GL11.glColor4f(uiColor.red / 255f,
                    uiColor.green / 255f,
                    uiColor.blue / 255f,
                    uiColor.alpha / 255f)

                GL11.glRectf(barX, barY - barH, barX + (barW * barLevel), barY)

                GL11.glPopMatrix()

                GL11.glPushMatrix()
                GL11.glDisable(GL11.GL_TEXTURE_2D)
                GL11.glDisable(GL11.GL_CULL_FACE)

                GL11.glDisable(GL11.GL_BLEND)

                GL11.glColor4f(shadowC.red / 255f,
                    shadowC.green / 255f,
                    shadowC.blue / 255f,
                    shadowC.alpha / 255f)

                GL11.glRectf(indicatorWidthMin + 1, barY - barH - 1 - 1, indicatorWidthMax + 1, barY + 1 - 1)

                GL11.glPopMatrix()

                GL11.glPushMatrix()
                GL11.glDisable(GL11.GL_TEXTURE_2D)
                GL11.glDisable(GL11.GL_CULL_FACE)

                GL11.glDisable(GL11.GL_BLEND)

                GL11.glColor4f(uiColor.red / 255f,
                    uiColor.green / 255f,
                    uiColor.blue / 255f,
                    uiColor.alpha / 255f)

                GL11.glRectf(indicatorWidthMin, barY - barH - 1, indicatorWidthMax, barY + 1)

                GL11.glPopMatrix()
            }
        }
    }

    class PhaseshiftShieldRenderer(var ship: ShipAPI, var listener: PhaseshiftShieldListener) : BaseCombatLayeredRenderingPlugin() {

        var noise1 = Global.getSettings().getAndLoadSprite("graphics/fx/nsp_phaseshift_shield_noise1.png")
        var noise2 = Global.getSettings().getAndLoadSprite("graphics/fx/nsp_phaseshift_shield_noise2.png")

        var shader: Int = 0

        init {
            if (shader == 0) {
                shader = ShaderLib.loadShader(
                    Global.getSettings().loadText("data/shaders/baseVertex.shader"),
                    Global.getSettings().loadText("data/shaders/nsp_phaseshift_shield.shader"))
                if (shader != 0) {
                    GL20.glUseProgram(shader)

                    GL20.glUniform1i(GL20.glGetUniformLocation(shader, "tex"), 0)
                    GL20.glUniform1i(GL20.glGetUniformLocation(shader, "noiseTex1"), 1)
                    GL20.glUniform1i(GL20.glGetUniformLocation(shader, "noiseTex2"), 2)

                    GL20.glUseProgram(0)
                } else {
                    var test = ""
                }
            }
        }

        override fun getActiveLayers(): EnumSet<CombatEngineLayers> {
            return EnumSet.of(CombatEngineLayers.ABOVE_SHIPS_LAYER)
        }

        override fun getRenderRadius(): Float {
            return 1000000f
        }

        override fun advance(amount: Float) {

        }

        override fun render(layer: CombatEngineLayers?, viewport: ViewportAPI?) {

            if (!ship.isAlive) return

            val renderLevel = listener.getRenderLevel()
            if (renderLevel <= 0f) return

            val alpha = listener.effectLevel * renderLevel

            renderGlow(ship.spriteAPI, ship.location, ship.facing, alpha, 1.25f)


        }

        fun renderGlow(sprite: SpriteAPI, loc: Vector2f, angle: Float, alpha: Float, intensity: Float) {

            var level = listener.getShieldLevel()

            level = 1f - ((1f - level) * 0.4f)

            GL20.glUseProgram(shader)

            GL20.glUniform1f(GL20.glGetUniformLocation(shader, "iTime"), Global.getCombatEngine().getTotalElapsedTime(false) / 12f)
            GL20.glUniform1f(GL20.glGetUniformLocation(shader, "alphaMult"), alpha)
            GL20.glUniform1f(GL20.glGetUniformLocation(shader, "level"), level)
            GL20.glUniform1f(GL20.glGetUniformLocation(shader, "intensity"), intensity)

            GL13.glActiveTexture(GL13.GL_TEXTURE0 + 0)
            GL11.glBindTexture(GL11.GL_TEXTURE_2D, sprite.textureId)

            GL13.glActiveTexture(GL13.GL_TEXTURE0 + 1)
            GL11.glBindTexture(GL11.GL_TEXTURE_2D, noise1!!.textureId)

            GL11.glTexParameteri(GL11.GL_TEXTURE_2D, GL11.GL_TEXTURE_MIN_FILTER, GL11.GL_NEAREST)
            GL11.glTexParameteri(GL11.GL_TEXTURE_2D, GL11.GL_TEXTURE_MAG_FILTER, GL11.GL_NEAREST)

            GL11.glTexParameteri(GL11.GL_TEXTURE_2D, GL11.GL_TEXTURE_WRAP_S, GL11.GL_REPEAT)
            GL11.glTexParameteri(GL11.GL_TEXTURE_2D, GL11.GL_TEXTURE_WRAP_T, GL11.GL_REPEAT)

            GL13.glActiveTexture(GL13.GL_TEXTURE0 + 2)
            GL11.glBindTexture(GL11.GL_TEXTURE_2D, noise1!!.textureId)

            GL11.glTexParameteri(GL11.GL_TEXTURE_2D, GL11.GL_TEXTURE_MIN_FILTER, GL11.GL_NEAREST)
            GL11.glTexParameteri(GL11.GL_TEXTURE_2D, GL11.GL_TEXTURE_MAG_FILTER, GL11.GL_NEAREST)

            GL11.glTexParameteri(GL11.GL_TEXTURE_2D, GL11.GL_TEXTURE_WRAP_S, GL11.GL_REPEAT)
            GL11.glTexParameteri(GL11.GL_TEXTURE_2D, GL11.GL_TEXTURE_WRAP_T, GL11.GL_REPEAT)

            GL13.glActiveTexture(GL13.GL_TEXTURE0 + 0)

            var width = sprite.width
            var height = sprite.width

            sprite.setNormalBlend()
            sprite.alphaMult = 1f
            sprite.angle = angle - 90f
            sprite.renderAtCenter(loc.x, loc.y)

            GL20.glUseProgram(0)
        }
    }

    class PhaseshiftShieldDamageConverter(var listener: PhaseshiftShieldListener) : DamageListener {
        override fun reportDamageApplied(source: Any?, target: CombatEntityAPI?, result: ApplyDamageResultAPI?) {

            if (!listener.ship.isAlive) return

            var recent = listener.mostRecentDamage ?: return
            var hardflux = listener.mostRecentDamageHardflux ?: return
            var point = listener.mostRecentDamagePoint ?: return

            var damage = recent * PhaseshiftShieldListener.shieldEfficiency

            var active = listener.shieldHP > 0.1f && !listener.shieldDisrupted
            if (active) {

                var ship = listener.ship
                var tracker = ship.fluxTracker

                listener.timeSinceLastHit = 0f

                tracker.increaseFlux(damage, hardflux)

                val hpBefore = listener.shieldHP
                listener.shieldHP = MathUtils.clamp(
                    listener.shieldHP - damage, 0f, PhaseshiftShieldListener.maxShieldHP
                )

                if (listener.shieldHP <= 0f && !listener.shieldDisrupted) {
                    val overkill = (damage - hpBefore).coerceAtLeast(0f)
                    val overkillFraction = (overkill / PhaseshiftShieldListener.maxShieldHP).coerceIn(0f, 1f)
                    listener.reactivationDelay =
                        PhaseshiftShieldListener.reactivationDelay + overkillFraction * 3f
                    listener.shieldDisrupted = true
                    listener.disruptionTimer = 0f
                }

                result?.damageToShields = damage

                if (listener.shieldHP <= 0f) {
                    Global.getSoundPlayer().playSound(
                        "shield_burnout",
                        0.65f + MathUtils.getRandomNumberInRange(-0.2f, 0.2f),
                        1.3f, ship.location, ship.velocity
                    )

                    GraphicLibEffects.CustomRippleDistortion(ship.location,
                        Vector2f(),
                        ship.collisionRadius + 200f,
                        3f,
                        false,
                        0f,
                        360f,
                        1f,
                        0f, 0f, 3f,
                        0.3f, 0f
                    )
                }

                var rippleLevel = damage.levelBetween(100f, 400f)

                if (rippleLevel >= 0.05f) {
                    GraphicLibEffects.CustomRippleDistortion(point,
                        Vector2f(),
                        300f * rippleLevel,
                        2f,
                        false,
                        0f,
                        360f,
                        1f,
                        0f, 0f, 0.6f,
                        0.3f, 0f
                    )
                }

            } else {
                listener.timeSinceLastHit = 0f
            }

            listener.mostRecentDamage = null
            listener.mostRecentDamageHardflux = null
            listener.mostRecentDamagePoint = null
        }
    }

    class PhaseshiftShieldDamageModifier(var listener: PhaseshiftShieldListener) : DamageTakenModifier {

        override fun modifyDamageTaken(param: Any?, target: CombatEntityAPI?, damage: DamageAPI?, point: Vector2f?,
                                       shieldHit: Boolean): String? {

            if (!listener.ship.isAlive) return null

            var dam = damage!!.damage
            if (param is BeamAPI) {
                dam = damage.damage * damage.dpsDuration
            }

            dam *= damage.type.shieldMult

            listener.mostRecentDamage = dam
            listener.mostRecentDamageHardflux = !damage.isSoftFlux || damage.isForceHardFlux
            listener.mostRecentDamagePoint = point

            return null
        }
    }
}

