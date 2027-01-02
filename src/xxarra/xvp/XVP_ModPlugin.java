package xxarra.xvp;

import com.fs.starfarer.api.BaseModPlugin;
import com.fs.starfarer.api.Global;
import com.fs.starfarer.api.campaign.FactionAPI;
import com.fs.starfarer.api.campaign.RepLevel;
import com.fs.starfarer.api.campaign.SectorAPI;
import com.fs.starfarer.api.campaign.StarSystemAPI;
import com.fs.starfarer.api.impl.campaign.ids.Factions;
import com.fs.starfarer.api.impl.campaign.ids.Tags;
import com.fs.starfarer.api.impl.campaign.procgen.themes.SectorThemeGenerator;
import com.fs.starfarer.api.impl.campaign.shared.SharedData;
import lunalib.lunaSettings.LunaSettings;
import xxarra.xvp.ids.NSP_IDs;
import xxarra.xvp.listeners.nsp_onslaughtMK1Listener;
import xxarra.xvp.world.*;
import xxarra.xvp.ids.NSP_People;
import xxarra.xvp.ids.NSP_lunasettings;
import xxarra.xvp.plugins.AICoreOfficerPlugins.NSP_ExponentCore_CampaignPluginImpl;
import xxarra.xvp.plugins.AICoreOfficerPlugins.NSP_ThreatProcessor_CampaignPluginImpl;
import xxarra.xvp.plugins.DerelictOddityTracker;
import xxarra.xvp.plugins.NSPSafeguard;
import xxarra.xvp.plugins.NSPThemeGenerator;
import xxarra.xvp.world.fleets.*;
import xxarra.xvp.world.procgen.XVP_DomainShipsGen;
import xxarra.xvp.world.procgen.XVP_DominatorMk1Starsystem;
import xxarra.xvp.world.procgen.XVP_LegionMk1Starsystem;
import xxarra.xvp.world.starsystems.XVP_InsulindeStarsystem;
import org.dark.shaders.util.ShaderLib;
import org.dark.shaders.util.TextureData;
import org.apache.log4j.Logger;
import xxarra.xvp.world.starsystems.XVP_StarTrekStarsystem;

import java.util.ArrayList;

public class XVP_ModPlugin extends BaseModPlugin {
    public Logger log = Logger.getLogger(this.getClass());

    //Mod interaction checks

    public static final String SPLICERS_ADDED_KEY = "$nsp_addedGeneSplicers";

    public static boolean hasMagicLib = false;
    public static boolean hasGraphicsLib = false;
    public static boolean use_lunasettings = false;

    @Override
    public void onGameLoad(boolean newGame) {
        SectorAPI sector = Global.getSector();
        //If no lunalib: if - true, if yes lunalib: checks settings
        if (!use_lunasettings || Boolean.TRUE.equals(LunaSettings.getBoolean("NSP", NSP_lunasettings.UNIQUE_SENTINELS))) {
            //As it just overrides vanilla settings should work by just preventing override
            if (!Global.getSector().getGenericPlugins().hasPlugin(NSPSafeguard.class)) {
                Global.getSector().getGenericPlugins().addPlugin(new NSPSafeguard(), true);
            }
        }

        if(!use_lunasettings || Boolean.FALSE.equals(LunaSettings.getBoolean("NSP", NSP_lunasettings.TREK_SHIPS_INDEPENDENTS))) {
            FactionAPI faction = sector.getFaction(Factions.INDEPENDENT);
            faction.removeKnownShip("nsp_matterhorn");
            faction.removeKnownShip("nsp_pinnacle");
            faction.removeKnownShip("nsp_ascent");
            faction.removeKnownShip("nsp_defiant");
            faction.removeKnownShip("nsp_summit");
            faction.removeKnownShip("nsp_denali");
            faction.removeKnownShip("nsp_acme");
            faction.removeKnownShip("nsp_crest");
            faction.removeKnownShip("nsp_sum");
            faction.removeKnownShip("nsp_blossom");

            faction.removeKnownShip("nsp_marauder");
        }

        if (!Global.getSector().getListenerManager().hasListenerOfClass(DerelictOddityTracker.class)) {
            Global.getSector().getListenerManager().addListener(new DerelictOddityTracker(), true);
        }

        try {
            //AI cores campaign plugins
            Global.getSector().registerPlugin(new NSP_ExponentCore_CampaignPluginImpl());
            Global.getSector().registerPlugin(new NSP_ThreatProcessor_CampaignPluginImpl());
        } catch (Throwable t) {
            log.error("Failed to register NSP_ExponentCore_CampaignPluginImpl", t);
        }
    }

    @Override
    public void onNewGameAfterEconomyLoad() {
        SectorAPI sector = Global.getSector();

        XVP_CustomFleets_XIVictus.spawnFleetXIVictus();

        if(!use_lunasettings || LunaSettings.getBoolean("NSP", NSP_lunasettings.DISCO_ELYSIUM).booleanValue()) {
            new XVP_InsulindeStarsystem().generate(sector); //Should be before create people so we can put them on markets in system
        }

        if(!use_lunasettings || LunaSettings.getBoolean("NSP", NSP_lunasettings.STAR_TREK).booleanValue()) {
            new XVP_StarTrekStarsystem().generate(sector);
            sector.getFaction(NSP_IDs.FACTION_AEC).setShowInIntelTab(true);
            SharedData.getData().getPersonBountyEventData().addParticipatingFaction(NSP_IDs.FACTION_AEC);
            AEC_InitRelations(sector); //Should be before create people so we can put them on markets in system
        }
        else{
            sector.getFaction(NSP_IDs.FACTION_AEC).setShowInIntelTab(false);
        }

        new NSP_People().nsp_createPeople();
    }

    @Override
    public void onNewGameAfterProcGen() {
        SectorAPI sector = Global.getSector();

        ArrayList<String> systemBL = new ArrayList<>();
        ArrayList<String> tagBL = new ArrayList<>();
        tagBL.add(Tags.THEME_HIDDEN);
        tagBL.add(Tags.SYSTEM_ALREADY_USED_FOR_STORY);
        tagBL.add(Tags.SYSTEM_ABYSSAL);
        tagBL.add(Tags.STAR_HIDDEN_ON_MAP);
        tagBL.add(Tags.THEME_DERELICT);
        StarSystemAPI system = XVP_GenUtils.getRandomSystemWithBlacklist(systemBL, tagBL, sector);
        if (system != null) XVP_DomainShipsGen.generate(system);

        //V: probably can be moved to separate gen class to not clutter plugin? Or at least be more clearly named and organised
        XVP_LegionMk1Starsystem.generate(Global.getSector());
        XVP_DominatorMk1Starsystem.generate(Global.getSector());

       // nsp_ironlungsystem.generate(Global.getSector());
        // will re-add this later when I feel like it

       // nsp_randomWorldGen worldGen = new nsp_randomWorldGen();
     //   worldGen.addGeneSplicers();
       // worldGen.modifyRemnantHabForCryos();
        // will re-add this later when I feel like it

        Global.getSector().getListenerManager().addListener(new nsp_onslaughtMK1Listener());
    }

    @Override
    public void onApplicationLoad() throws Exception {
        hasGraphicsLib = Global.getSettings().getModManager().isModEnabled("shaderLib");
        hasMagicLib = Global.getSettings().getModManager().isModEnabled("MagicLib");
        use_lunasettings = Global.getSettings().getModManager().isModEnabled("lunalib");

        if (hasGraphicsLib) {
            ShaderLib.init();
            TextureData.readTextureDataCSV("data/config/nsp_texture_data.csv");
            log.info("NSP shaders active");
        }

        log.info("Welcome to XVP! I'm in your hulls...");
    }


    @Override
    public void onNewGame() {
        SectorThemeGenerator.generators.add(1, new NSPThemeGenerator());
    }


    public void AEC_InitRelations(SectorAPI sector) {
        FactionAPI AEC = sector.getFaction(NSP_IDs.FACTION_AEC);

        AEC.setRelationship(Factions.HEGEMONY, 0f);
        AEC.setRelationship(Factions.TRITACHYON, -0.1f); //Undermined us post collapse
        AEC.setRelationship(Factions.PERSEAN, 0.2f); //Good deals
        AEC.setRelationship(Factions.DIKTAT, -1f); //Bad guys
        AEC.setRelationship(Factions.LIONS_GUARD, -1f); //Bad guys

        AEC.setRelationship(Factions.INDEPENDENT, 0.5f); //Stable customers
        AEC.setRelationship(Factions.PIRATES, -0.5f);

        AEC.setRelationship(Factions.LUDDIC_CHURCH, 0f);
        AEC.setRelationship(Factions.KOL, 0f);
        AEC.setRelationship(Factions.LUDDIC_PATH, -0.5f);

        AEC.setRelationship(Factions.DERELICT, RepLevel.NEUTRAL);

        //Death to machines and abominations
        AEC.setRelationship(Factions.REMNANTS, RepLevel.HOSTILE);
        AEC.setRelationship(Factions.THREAT, RepLevel.HOSTILE);
        AEC.setRelationship(Factions.DWELLER, RepLevel.HOSTILE);
    }

}

