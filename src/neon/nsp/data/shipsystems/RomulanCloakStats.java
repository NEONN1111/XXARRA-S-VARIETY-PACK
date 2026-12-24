package neon.nsp.data.shipsystems;

import java.awt.Color;

import com.fs.starfarer.api.Global;
import com.fs.starfarer.api.combat.*;
import com.fs.starfarer.api.graphics.SpriteAPI;
import com.fs.starfarer.api.impl.campaign.ids.Stats;
import com.fs.starfarer.api.impl.campaign.ids.Tags;
import com.fs.starfarer.api.impl.combat.BaseShipSystemScript;
import com.fs.starfarer.api.plugins.ShipSystemStatsScript;
import com.fs.starfarer.api.util.IntervalUtil;
import data.scripts.util.MagicRender;
import org.dark.shaders.distortion.DistortionShader;
import org.dark.shaders.distortion.RippleDistortion;
import org.dark.shaders.lens.LensShader;
import org.dark.shaders.distortion.WaveDistortion;
import org.dark.shaders.light.LightShader;
import org.dark.shaders.light.StandardLight;
import org.lazywizard.lazylib.MathUtils;
import org.lwjgl.util.vector.Vector2f;

public class RomulanCloakStats extends BaseShipSystemScript {

	public static Color JITTER_COLOR = new Color(175,255,175,255);
	public static float JITTER_FADE_TIME = 0.5f;

	public static float SHIP_ALPHA_MULT = 0.05f;
	//public static float VULNERABLE_FRACTION = 0.875f;
	public static float VULNERABLE_FRACTION = 0f;
	public static float INCOMING_DAMAGE_MULT = 0.25f;
	private boolean hasTriggeredInitialRipple = false;
	private boolean hasTriggeredInitialCloak = false;


	public static float MAX_TIME_MULT = 3f;

//	/**
//	 * Top speed multiplier when at 100% disruption.  
//	 */
//	public static float DISRUPT_SPEED_MULT = 0.33f;
//	/**
//	 * Disruption clears up at this rate. Always clears up fully when cloak is turned off.
//	 */
//	public static float DISRUPT_DECAY_RATE = 0.25f;
//	/**
//	 * Seconds that need to elapse since a disruption increase before it starts to decay.
//	 */
//	public static float DISRUPT_DECAY_DELAY = 2f;
//	
//	// Compared to ship's max flux to figure out how quickly things disrupt.
//	public static float PROJECTILE_DAMAGE_MULT = 3f;
//	public static float BEAM_DAMAGE_MULT = 0.1f;
//	public static float MASS_DAMAGE_MULT = 1f;

	public static boolean FLUX_LEVEL_AFFECTS_SPEED = false;
	public static float MIN_SPEED_MULT = 0.33f;
	public static float BASE_FLUX_LEVEL_FOR_MIN_SPEED = 0.5f;

	protected Object STATUSKEY1 = new Object();
	protected Object STATUSKEY2 = new Object();
	protected Object STATUSKEY3 = new Object();
	protected Object STATUSKEY4 = new Object();

	float timer = 0.5f;

	public float elapsed = 0f;

	IntervalUtil rippleTimer = new IntervalUtil(timer, timer);


	public static float getMaxTimeMult(MutableShipStatsAPI stats) {
		return 1f + (MAX_TIME_MULT - 1f) * stats.getDynamic().getValue(Stats.PHASE_TIME_BONUS_MULT);
	}

	protected boolean isDisruptable(ShipSystemAPI cloak) {
		return cloak.getSpecAPI().hasTag(Tags.DISRUPTABLE);
	}

	protected float getDisruptionLevel(ShipAPI ship) {
		//return disruptionLevel;
		//if (true) return 0f;
		if (FLUX_LEVEL_AFFECTS_SPEED) {
			float threshold = ship.getMutableStats().getDynamic().getMod(Stats.PHASE_CLOAK_FLUX_LEVEL_FOR_MIN_SPEED_MOD).computeEffective(BASE_FLUX_LEVEL_FOR_MIN_SPEED);
			if (threshold <= 0) return 1f;
			float level = ship.getHardFluxLevel() / threshold;
			if (level > 1f) level = 1f;
			return level;
		}
		return 0f;
	}

	protected void maintainStatus(ShipAPI playerShip, State state, float effectLevel) {
		float level = effectLevel;

		ShipSystemAPI cloak = playerShip.getPhaseCloak();
		if (cloak == null) cloak = playerShip.getSystem();
		if (cloak == null) return;

		if (level > VULNERABLE_FRACTION) {
//			Global.getCombatEngine().maintainStatusForPlayerShip(STATUSKEY1,
//					cloak.getSpecAPI().getIconSpriteName(), cloak.getDisplayName(), "can not be hit", false);
			Global.getCombatEngine().maintainStatusForPlayerShip(STATUSKEY2,
					cloak.getSpecAPI().getIconSpriteName(), cloak.getDisplayName(), "time flow altered", false);
		} else {
//			float INCOMING_DAMAGE_MULT = 0.25f;
//			float percent = (1f - INCOMING_DAMAGE_MULT) * getEffectLevel() * 100;
//			Global.getCombatEngine().maintainStatusForPlayerShip(STATUSKEY3,
//					spec.getIconSpriteName(), cloak.getDisplayName(), "damage mitigated by " + (int) percent + "%", false);
		}

		if (FLUX_LEVEL_AFFECTS_SPEED) {
			if (level > VULNERABLE_FRACTION) {
				if (getDisruptionLevel(playerShip) <= 0f) {
					Global.getCombatEngine().maintainStatusForPlayerShip(STATUSKEY3,
							cloak.getSpecAPI().getIconSpriteName(), "phase coils stable", "top speed at 100%", false);
				} else {
					//String disruptPercent = "" + (int)Math.round((1f - disruptionLevel) * 100f) + "%";
					//String speedMultStr = Strings.X + Misc.getRoundedValue(getSpeedMult());
					String speedPercentStr = (int) Math.round(getSpeedMult(playerShip, effectLevel) * 100f) + "%";
					Global.getCombatEngine().maintainStatusForPlayerShip(STATUSKEY3,
							cloak.getSpecAPI().getIconSpriteName(),
							//"phase coils at " + disruptPercent,
							"phase coil stress",
							"top speed at " + speedPercentStr, true);
				}
			}
		}
	}

//	protected float disruptionLevel = 0f;
//	//protected Set<CombatEntityAPI> hitBy = new LinkedHashSet<CombatEntityAPI>();
//	protected TimeoutTracker<Object> hitBy = new TimeoutTracker<Object>();
//	protected float sinceHit = 1000f;

    private void WarpingSpriteRendererUtilV2(SpriteAPI sprite, int verticesWide, int verticesTall, float minWarpRadius, float maxWarpRadius, float warpRateMult) {
        minWarpRadius = 1f;
		maxWarpRadius = 10f;
		warpRateMult = 1f;
    }


    private void createRippleEffect(ShipAPI ship) {
		if (rippleTimer.intervalElapsed() && elapsed < 1f)
		{
			RippleDistortion ripple = new RippleDistortion(ship.getLocation(), new Vector2f());
			ripple.setCurrentFrame(20);
			ripple.setIntensity(90);

			//Ensure the effect fades out properly
			ripple.setLifetime(2.5f);
			ripple.fadeOutIntensity(2.5f);

			//The ripple need needs to grow over time, or there's not much of a ripple!
			//Also adds animation
			ripple.setSize(200f);
			ripple.fadeInIntensity(1);
			//ripple.fadeInSize(2);
			ripple.setFrameRate(40);
			DistortionShader.addDistortion(ripple);
		}
	}

	public float getSpeedMult(ShipAPI ship, float effectLevel) {
		if (getDisruptionLevel(ship) <= 0f) return 1f;
		return MIN_SPEED_MULT + (1f - MIN_SPEED_MULT) * (1f - getDisruptionLevel(ship) * effectLevel);
	}
	
	public void apply(MutableShipStatsAPI stats, String id, State state, float effectLevel) {

		if (Global.getCombatEngine().isPaused()) return;

		ShipAPI ship = (ShipAPI) stats.getEntity();
		if (ship == null) return;

		ShipSystemAPI cloak = ship.getPhaseCloak();
		if (cloak == null) cloak = ship.getSystem();
		if (cloak == null) return;

		boolean player = ship == Global.getCombatEngine().getPlayerShip();
		String otherID = id + "_" + ship.getId();
		float amount = Global.getCombatEngine().getElapsedInLastFrame();

		switch (state) {
            case IN:
            case ACTIVE:
            case OUT:

                //advance the ripple timer
                if (!hasTriggeredInitialRipple) {
                    createRippleEffect(ship);
                    hasTriggeredInitialRipple = true;
                } else {
                    rippleTimer.advance(amount);
                    if (rippleTimer.intervalElapsed() && elapsed < 1f) {
                        createRippleEffect(ship);
                    }
                }

                //apply the flux level speed thingimajig
                if (FLUX_LEVEL_AFFECTS_SPEED) {
                    float mult = getSpeedMult(ship, effectLevel);
                    if (mult < 1f) {
                        stats.getMaxSpeed().modifyMult(id + "_2", mult);
                    } else {
                        stats.getMaxSpeed().unmodifyMult(id + "_2");
                    }
                    ((PhaseCloakSystemAPI) cloak).setMinCoilJitterLevel(getDisruptionLevel(ship));
                }

                //actually make it phase / unphase
                if (state == State.OUT) {
                    if (effectLevel > 0.5f) {
                        ship.setPhased(true);
                    } else {
                        ship.setPhased(false);
                    }
                } else {
                    ship.setPhased(true);
                }
                break;

            case COOLDOWN:
            case IDLE:
                //unapply things
                unapply(stats, id);
                return;
        }

        float shipTimeMult = 1f + (getMaxTimeMult(stats) - 1f) * effectLevel;
        stats.getTimeMult().modifyMult(id, shipTimeMult);

        if (player) {
            maintainStatus(ship, state, effectLevel);
            Global.getCombatEngine().getTimeMult().modifyMult(id, 1f / shipTimeMult);
        } else {
            Global.getCombatEngine().getTimeMult().unmodify(id);
        }

        float speedPercentMod = stats.getDynamic().getMod(Stats.PHASE_CLOAK_SPEED_MOD).computeEffective(0f);
        float accelPercentMod = stats.getDynamic().getMod(Stats.PHASE_CLOAK_ACCEL_MOD).computeEffective(0f);
        float speedMultMod = stats.getDynamic().getMod(Stats.PHASE_CLOAK_SPEED_MOD).getMult();
        float accelMultMod = stats.getDynamic().getMod(Stats.PHASE_CLOAK_ACCEL_MOD).getMult();
        stats.getMaxSpeed().modifyPercent(id, speedPercentMod * effectLevel);
        stats.getAcceleration().modifyPercent(id, accelPercentMod * effectLevel);
        stats.getDeceleration().modifyPercent(id, accelPercentMod * effectLevel);
        stats.getMaxSpeed().modifyMult(id, speedMultMod * effectLevel);
        stats.getAcceleration().modifyMult(id, accelMultMod * effectLevel);
        stats.getDeceleration().modifyMult(id, accelMultMod * effectLevel);

        float jitterLevel = 0f;
        float jitterRangeBonus = 0f;
        ship.setExtraAlphaMult(1f - (1f - SHIP_ALPHA_MULT) * effectLevel);
        ship.setApplyExtraAlphaToEngines(true);
    }

	private void WarpingSpriteRendererUtilV2(ShipAPI ship) {
	}


	public void unapply(MutableShipStatsAPI stats, String id) {

		ShipAPI ship = (ShipAPI) stats.getEntity(); //you can assume that this is always true as nothing else will ever have a system and ship will never be null
		
		Global.getCombatEngine().getTimeMult().unmodify(id);
		stats.getTimeMult().unmodify(id);
		stats.getMaxSpeed().unmodify(id);
		stats.getMaxSpeed().unmodifyMult(id + "_2");
		stats.getAcceleration().unmodify(id);
		stats.getDeceleration().unmodify(id);
		
		ship.setPhased(false);
		ship.setExtraAlphaMult(1f);
		hasTriggeredInitialRipple = false;
		
		ShipSystemAPI cloak = ship.getPhaseCloak();
		if (cloak == null) cloak = ship.getSystem();
		if (cloak != null) {
			((PhaseCloakSystemAPI)cloak).setMinCoilJitterLevel(0f);
		}
	}

	public StatusData getStatusData(int index, State state, float effectLevel) {
//		if (index == 0) {
//			return new StatusData("time flow altered", false);
//		}
//		float percent = (1f - INCOMING_DAMAGE_MULT) * effectLevel * 100;
//		if (index == 1) {
//			return new StatusData("damage mitigated by " + (int) percent + "%", false);
//		}
		return null;
	}
}
