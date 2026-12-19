package neon.nsp.data.scripts.weapons;

import java.awt.Color;

import com.fs.starfarer.api.SoundAPI;
import com.fs.starfarer.api.combat.*;
import com.fs.starfarer.api.util.IntervalUtil;
import org.lwjgl.util.vector.Vector2f;

import com.fs.starfarer.api.Global;

import com.fs.starfarer.api.loading.MuzzleFlashSpec;
import com.fs.starfarer.api.loading.ProjectileWeaponSpecAPI;
import com.fs.starfarer.api.util.Misc;

public class NSP_PhaserBeamAudio implements EveryFrameWeaponEffectPlugin {

	boolean applied = false;

	@Override
	public void advance(float amount, CombatEngineAPI engine, WeaponAPI weapon) {
		if (weapon.getChargeLevel() > 0 && weapon != null && !applied) {
			Global.getSoundPlayer().playSound("nsp_HELIOS_charge", 1f, 1f,
					weapon.getLocation(), weapon.getShip().getVelocity());
			applied = true;
		}
		else if (!weapon.isFiring() && !(weapon.getChargeLevel() > 0)) {
			applied = false;
		}
	}
}
