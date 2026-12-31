package xxarra.xvp.hullmods;

import com.fs.starfarer.api.combat.BaseHullMod;
import com.fs.starfarer.api.combat.ShipAPI;
import com.fs.starfarer.api.combat.WeaponGroupAPI;
import com.fs.starfarer.combat.systems.WeaponGroup;
import xxarra.xvp.data.scripts.util.ReflectionUtilsT;

public class XVP_ModuleWeaponGrouper extends BaseHullMod {
    @Override
    public void applyEffectsAfterShipAddedToCombatEngine(ShipAPI ship, String id) {
        super.applyEffectsAfterShipAddedToCombatEngine(ship, id);

        //Not do anything if ship already has max amount of weapon groups!
        if(ship.getWeaponGroupsCopy().size() >= 8){
            return;
        }


        final var group = (WeaponGroupAPI) ReflectionUtilsT.instantiate(WeaponGroup.class);

        if(ship.getChildModulesCopy().isEmpty()){
            return;
        }

        for(var child : ship.getChildModulesCopy()){
            var Groups = child.getWeaponGroupsCopy();

            for(var ChildGroups : child.getWeaponGroupsCopy()){
                for(var weapon : ChildGroups.getWeaponsCopy()) {
                    group.addWeaponAPI(weapon);
                    child.removeWeaponFromGroups(weapon);
                }
            }
        }

        ReflectionUtilsT.invoke("addGroup", ship, new WeaponGroupAPI[]{group}, null, null);
    }
}


//val new = ReflectionUtilsT.instantiate(WeaponGroup::class.java) as WeaponGroupAPI
//
//ship!!.childModulesCopy.forEach { child ->
//        val groups = child.weaponGroupsCopy
//    groups.forEach {
//        for (weapon in it.weaponsCopy){
//            new.addWeaponAPI(weapon)
//            child.removeWeaponFromGroups(weapon)
//        }
//    }
//}
//        ReflectionUtilsT.invoke("addGroup", ship, new)