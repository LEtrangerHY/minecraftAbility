package org.core.main;

import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerQuitEvent;
import org.bukkit.plugin.java.JavaPlugin;
import org.core.command.gameCommand.adminCommand.cmdExtrGame;
import org.core.command.gameCommand.adminCommand.cmdGameMode;
import org.core.command.gameCommand.adminCommand.cmdGamePause;
import org.core.command.gameCommand.adminCommand.cmdGameRestart;
import org.core.game.PVP.gameManager.gameFlow.magnetField;
import org.core.game.PVP.gameManager.gameFlow.matchManager;
import org.core.game.PVP.gameManager.gameFlow.phaseLoader;
import org.core.game.PVP.gameManager.killSystem;
import org.core.game.PVP.gameManager.scoreManager;
import org.core.game.PVP.gameRule.alliesSystem;
import org.core.command.gameCommand.coreCommand.cmdCheck;
import org.core.command.gameCommand.coreCommand.cmdClear;
import org.core.command.gameCommand.coreCommand.cmdCore;
import org.core.command.serverCommand.dbCommand.cmdDBPaste;
import org.core.command.serverCommand.dbCommand.cmdDBUpdate;
import org.core.command.gameCommand.levelCommand.cmdLevelReset;
import org.core.command.gameCommand.levelCommand.cmdLevelSet;
import org.core.command.serverCommand.cmdGC;
import org.core.cool.Cool;
import org.core.coreSystem.cores.VOL5.Apocalypse.coreSystem.Apocalypse;
import org.core.coreSystem.cores.VOL5.Apocalypse.coreSystem.apoCore;
import org.core.coreSystem.cores.VOL5.Apocalypse.coreSystem.apoInventory;
import org.core.coreSystem.cores.VOL4.Warden.coreSystem.Warden;
import org.core.coreSystem.cores.VOL4.Warden.coreSystem.wrdCore;
import org.core.coreSystem.cores.VOL4.Warden.coreSystem.wrdInventory;
import org.core.coreSystem.cores.VOL6.Adam.coreSystem.Adam;
import org.core.coreSystem.cores.VOL6.Adam.coreSystem.adamCore;
import org.core.coreSystem.cores.VOL6.Adam.coreSystem.adamInventory;
import org.core.effect.effectPlugin.skillSpectatorGuard;
import org.core.effect.effectPlugin.swingEchoGuard;
import org.core.models.absModelSystem.modelManager;
import org.core.coreSystem.cores.KEY.PLAYER.coreSystem.PLAYER;
import org.core.coreSystem.cores.KEY.PLAYER.coreSystem.playerCore;
import org.core.coreSystem.cores.KEY.PLAYER.coreSystem.playerInventory;
import org.core.coreSystem.cores.VOL3.Cheshire.coreSystem.Cheshire;
import org.core.coreSystem.cores.VOL3.Cheshire.coreSystem.chesCore;
import org.core.coreSystem.cores.VOL3.Cheshire.coreSystem.chesInventory;
import org.core.coreSystem.cores.VOL5.Scout.coreSystem.Scout;
import org.core.coreSystem.cores.VOL5.Scout.coreSystem.sctCore;
import org.core.coreSystem.cores.VOL5.Scout.coreSystem.sctInventory;
import org.core.coreSystem.cores._Unused.Stroke.coreSystem.Stroke;
import org.core.coreSystem.cores._Unused.Stroke.coreSystem.strCore;
import org.core.coreSystem.cores._Unused.Stroke.coreSystem.strInventory;
import org.core.coreSystem.cores.VOL2.Undead.coreSystem.Undead;
import org.core.coreSystem.cores.VOL2.Undead.coreSystem.undeadCore;
import org.core.coreSystem.cores.VOL2.Undead.coreSystem.undeadInventory;
import org.core.coreSystem.cores.VOL6.Charlotte.coreSystem.Charlotte;
import org.core.coreSystem.cores.VOL6.Charlotte.coreSystem.charCore;
import org.core.coreSystem.cores.VOL6.Charlotte.coreSystem.charInventory;
import org.core.coreSystem.cores.VOL6.Darmes.coreSystem.Darmes;
import org.core.coreSystem.cores.VOL6.Darmes.coreSystem.darmesCore;
import org.core.coreSystem.cores.VOL6.Darmes.coreSystem.darmesInventory;
import org.core.coreSystem.cores.VOL6.Jester.coreSystem.Jester;
import org.core.coreSystem.cores.VOL6.Jester.coreSystem.jestCore;
import org.core.coreSystem.cores.VOL6.Jester.coreSystem.jestInventory;
import org.core.coreSystem.cores.VOL6.Residue.coreSystem.Residue;
import org.core.coreSystem.cores.VOL6.Residue.coreSystem.residueCore;
import org.core.coreSystem.cores.VOL6.Residue.coreSystem.residueInventory;
import org.core.coreSystem.cores.VOL6.Lavender.coreSystem.Lavender;
import org.core.coreSystem.cores.VOL6.Lavender.coreSystem.lavCore;
import org.core.coreSystem.cores.VOL6.Lavender.coreSystem.lavInventory;
import org.core.coreSystem.cores.VOL2.Rose.coreSystem.Rose;
import org.core.coreSystem.cores.VOL2.Rose.coreSystem.roseCore;
import org.core.coreSystem.cores.VOL2.Rose.coreSystem.roseInventory;
import org.core.database.dbConnect;
import org.core.effect.effectPlugin.moveCancelManager;
import org.core.game.level.LevelingManager;
import org.core.coreEntity.absEntityLeveling.EntityLevelingManager;
import org.core.coreSystem.cores.PRO.Bamboo.coreSystem.Bamboo;
import org.core.coreSystem.cores.PRO.Bamboo.coreSystem.bambCore;
import org.core.coreSystem.cores.PRO.Bamboo.coreSystem.bambInventory;
import org.core.coreSystem.cores.KEY.Benzene.coreSystem.Benzene;
import org.core.coreSystem.cores.KEY.Benzene.coreSystem.benzCore;
import org.core.coreSystem.cores.KEY.Benzene.coreSystem.benzInventory;
import org.core.coreSystem.cores.VOL4.Blaze.coreSystem.Blaze;
import org.core.coreSystem.cores.VOL4.Blaze.coreSystem.blazeCore;
import org.core.coreSystem.cores.VOL4.Blaze.coreSystem.blazeInventory;
import org.core.coreSystem.cores.VOL1.Blossom.coreSystem.Blossom;
import org.core.coreSystem.cores.VOL1.Blossom.coreSystem.blossCore;
import org.core.coreSystem.cores.VOL1.Blossom.coreSystem.blossInventory;
import org.core.coreSystem.cores.VOL4.Blue.coreSystem.Blue;
import org.core.coreSystem.cores.VOL4.Blue.coreSystem.blueCore;
import org.core.coreSystem.cores.VOL4.Blue.coreSystem.blueInventory;
import org.core.coreSystem.cores.VOL6.Carpenter.coreSystem.Carpenter;
import org.core.coreSystem.cores.VOL6.Carpenter.coreSystem.carpCore;
import org.core.coreSystem.cores.VOL6.Carpenter.coreSystem.carpInventory;
import org.core.coreSystem.cores.VOL1.Commander.coreSystem.Commander;
import org.core.coreSystem.cores.VOL1.Commander.coreSystem.comCore;
import org.core.coreSystem.cores.VOL1.Commander.coreSystem.comInventory;
import org.core.coreSystem.cores.VOL1.Dagger.coreSystem.Dagger;
import org.core.coreSystem.cores.VOL1.Dagger.coreSystem.dagCore;
import org.core.coreSystem.cores.VOL1.Dagger.coreSystem.dagInventory;
import org.core.coreSystem.cores.PRO.Glacier.coreSystem.Glacier;
import org.core.coreSystem.cores.PRO.Glacier.coreSystem.glaCore;
import org.core.coreSystem.cores.PRO.Glacier.coreSystem.glaInventory;
import org.core.coreSystem.cores.VOL1.Harvester.coreSystem.Harvester;
import org.core.coreSystem.cores.VOL1.Harvester.coreSystem.harvCore;
import org.core.coreSystem.cores.VOL1.Harvester.coreSystem.harvInventory;
import org.core.coreSystem.cores.VOL2.Knight.coreSystem.Knight;
import org.core.coreSystem.cores.VOL2.Knight.coreSystem.knightCore;
import org.core.coreSystem.cores.VOL2.Knight.coreSystem.knightInventory;
import org.core.coreSystem.cores.VOL6.Luster.coreSystem.Luster;
import org.core.coreSystem.cores.VOL6.Luster.coreSystem.lustCore;
import org.core.coreSystem.cores.VOL6.Luster.coreSystem.lustInventory;
import org.core.coreSystem.cores.KEY.Nightel.coreSystem.Nightel;
import org.core.coreSystem.cores.KEY.Nightel.coreSystem.nightCore;
import org.core.coreSystem.cores.KEY.Nightel.coreSystem.nightInventory;
import org.core.coreSystem.cores.VOL1.Pyro.coreSystem.Pyro;
import org.core.coreSystem.cores.VOL1.Pyro.coreSystem.pyroCore;
import org.core.coreSystem.cores.VOL1.Pyro.coreSystem.pyroInventory;
import org.core.coreSystem.cores._Unused.Saboteur.coreSystem.Saboteur;
import org.core.coreSystem.cores._Unused.Saboteur.coreSystem.sabCore;
import org.core.coreSystem.cores._Unused.Saboteur.coreSystem.sabInventory;
import org.core.coreSystem.cores.VOL6.Swordsman.coreSystem.Swordsman;
import org.core.coreSystem.cores.VOL6.Swordsman.coreSystem.swordCore;
import org.core.coreSystem.cores.VOL6.Swordsman.coreSystem.swordInventory;
import org.core.coreSystem.cores.VOL3.Burst.coreSystem.Burst;
import org.core.coreSystem.cores.VOL3.Burst.coreSystem.burstCore;
import org.core.coreSystem.cores.VOL3.Burst.coreSystem.burstInventory;

import java.util.Collection;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;
import java.util.logging.Level;

public final class Core extends JavaPlugin implements Listener {

    private static Core instance;

    private dbConnect dbConn;

    private coreConfig config;

    private LevelingManager level;

    private Cool cool;

    private playerCore player;
    private nightCore nightel;
    private benzCore benz;
    private bambCore bamb;
    private carpCore carp;
    private dagCore dag;
    private pyroCore pyro;
    private glaCore glacier;
    private knightCore knight;
    private lustCore luster;
    private blazeCore blaze;
    private comCore commander;
    private harvCore harvester;
    private blossCore bloom;
    private blueCore blue;
    private swordCore swordsman;
    private sabCore saboteur;
    private burstCore burst;
    private lavCore lavender;
    private roseCore rose;
    private residueCore residue;
    private darmesCore darmes;
    private charCore charlotte;
    private undeadCore undead;
    private jestCore jester;
    private chesCore cheshire;
    private strCore stroke;
    private sctCore scout;
    private apoCore apocalypse;
    private wrdCore warden;
    private adamCore adam;

    private playerInventory playerInv;
    private nightInventory nightInv;
    private benzInventory benzInv;
    private bambInventory bambInv;
    private carpInventory carpInv;
    private dagInventory dagInv;
    private pyroInventory pyroInv;
    private glaInventory glaInv;
    private knightInventory knightInv;
    private lustInventory lustInv;
    private blazeInventory blazeInv;
    private comInventory comInv;
    private harvInventory harvInv;
    private blossInventory bloomInv;
    private blueInventory blueInv;
    private swordInventory swordInv;
    private sabInventory sabInv;
    private burstInventory burstInv;
    private lavInventory lavInv;
    private roseInventory roseInv;
    private residueInventory residueInv;
    private darmesInventory darmesInv;
    private charInventory charInv;
    private undeadInventory undeadInv;
    private jestInventory jestInv;
    private chesInventory chesInv;
    private strInventory strInv;
    private sctInventory sctInv;
    private apoInventory apoInv;
    private wrdInventory wrdInv;
    private adamInventory adamInv;

    private EntityLevelingManager Elevel;

    public static Core getInstance() {
        return instance;
    }

    public LevelingManager getLevelingManager() {
        return level;
    }

    @Override
    public void onEnable() {
        getLogger().info("CORE downloading...");

        instance = this;
        Bukkit.getPluginManager().registerEvents(this, this);

        saveDefaultConfig();

        PLAYER playerConfig = new PLAYER();
        Nightel nightConfig = new Nightel();
        Benzene benzConfig = new Benzene();
        Bamboo bambConfig = new Bamboo();
        Carpenter carpConfig = new Carpenter();
        Dagger dagConfig = new Dagger();
        Pyro pyroConfig = new Pyro();
        Glacier glaConfig = new Glacier();
        Knight knightConfig = new Knight();
        Luster lustConfig = new Luster();
        Blaze blazeConfig = new Blaze();
        Commander comConfig = new Commander();
        Harvester harvConfig = new Harvester();
        Blossom blossomConfig = new Blossom();
        Blue blueConfig = new Blue();
        Swordsman swordConfig = new Swordsman();
        Saboteur sabConfig = new Saboteur();
        Burst burstConfig = new Burst();
        Lavender lavConfig = new Lavender();
        Rose roseConfig = new Rose();
        Residue residueConfig = new Residue();
        Darmes darmesConfig = new Darmes();
        Charlotte charConfig = new Charlotte();
        Undead undeadConfig = new Undead();
        Jester jestConfig = new Jester();
        Cheshire chesConfig = new Cheshire();
        Stroke strConfig = new Stroke();
        Scout sctConfig = new Scout();
        Apocalypse apoConfig = new Apocalypse();
        Warden wrdConfig = new Warden();
        Adam adamConfig = new Adam();

        this.cool = new Cool(this);

        Bukkit.getPluginManager().registerEvents(new skillSpectatorGuard(this), this);
        Bukkit.getPluginManager().registerEvents(new swingEchoGuard(), this);

        this.config = new coreConfig(this, cool);

        this.dbConn = new dbConnect(config, this);

        this.level = new LevelingManager(this, this.config);
        Bukkit.getPluginManager().registerEvents(this.level, this);

        this.player = new playerCore(this, this.config, playerConfig, cool);
        Bukkit.getPluginManager().registerEvents(this.player, this);
        this.config.registerCore("player", this.player);

        this.playerInv = new playerInventory(this, this.config);
        Bukkit.getPluginManager().registerEvents(this.playerInv, this);

        this.nightel = new nightCore(this, this.config, nightConfig, cool);
        Bukkit.getPluginManager().registerEvents(this.nightel, this);
        this.config.registerCore("nightel", this.nightel);

        this.nightInv = new nightInventory(this, this.config);
        Bukkit.getPluginManager().registerEvents(this.nightInv, this);

        this.bamb = new bambCore(this, this.config, bambConfig, cool);
        Bukkit.getPluginManager().registerEvents(this.bamb, this);
        this.config.registerCore("bamboo", this.bamb);

        this.bambInv = new bambInventory(this, this.config);
        Bukkit.getPluginManager().registerEvents(this.bambInv, this);

        this.carp = new carpCore(this, this.config, carpConfig, cool);
        Bukkit.getPluginManager().registerEvents(this.carp, this);
        this.config.registerCore("carpenter", this.carp);

        this.carpInv = new carpInventory(this, this.config);
        Bukkit.getPluginManager().registerEvents(this.carpInv, this);

        this.dag = new dagCore(this, this.config, dagConfig, cool);
        Bukkit.getPluginManager().registerEvents(this.dag, this);
        this.config.registerCore("dagger", this.dag);

        this.dagInv = new dagInventory(this, this.config);
        Bukkit.getPluginManager().registerEvents(this.dagInv, this);

        this.pyro = new pyroCore(this, config, pyroConfig, cool);
        Bukkit.getPluginManager().registerEvents(this.pyro, this);
        this.config.registerCore("pyro", this.pyro);

        this.pyroInv = new pyroInventory(this, this.config);
        Bukkit.getPluginManager().registerEvents(this.pyroInv, this);

        this.glacier = new glaCore(this, config, glaConfig, cool);
        Bukkit.getPluginManager().registerEvents(this.glacier, this);
        this.config.registerCore("glacier", this.glacier);

        this.glaInv = new glaInventory(this, this.config);
        Bukkit.getPluginManager().registerEvents(this.glaInv, this);

        this.knight = new knightCore(this, config, knightConfig, cool);
        Bukkit.getPluginManager().registerEvents(this.knight, this);
        this.config.registerCore("knight", this.knight);

        this.knightInv = new knightInventory(this, this.config);
        Bukkit.getPluginManager().registerEvents(this.knightInv, this);

        this.luster = new lustCore(this, config, lustConfig, cool);
        Bukkit.getPluginManager().registerEvents(this.luster, this);
        this.config.registerCore("luster", this.luster);

        this.lustInv = new lustInventory(this, this.config);
        Bukkit.getPluginManager().registerEvents(this.lustInv, this);

        this.blaze = new blazeCore(this, config, blazeConfig, cool);
        Bukkit.getPluginManager().registerEvents(this.blaze, this);
        this.config.registerCore("blaze", this.blaze);

        this.blazeInv = new blazeInventory(this, this.config);
        Bukkit.getPluginManager().registerEvents(this.blazeInv, this);

        this.commander = new comCore(this, config, comConfig, cool);
        Bukkit.getPluginManager().registerEvents(this.commander, this);
        this.config.registerCore("commander", this.commander);

        this.comInv = new comInventory(this, this.config);
        Bukkit.getPluginManager().registerEvents(this.comInv, this);

        this.harvester = new harvCore(this, config, harvConfig, cool);
        Bukkit.getPluginManager().registerEvents(this.harvester, this);
        this.config.registerCore("harvester", this.harvester);

        this.harvInv = new harvInventory(this, this.config);
        Bukkit.getPluginManager().registerEvents(this.harvInv, this);

        this.bloom = new blossCore(this, config, blossomConfig, cool);
        Bukkit.getPluginManager().registerEvents(this.bloom, this);
        this.config.registerCore("blossom", this.bloom);

        this.bloomInv = new blossInventory(this, this.config);
        Bukkit.getPluginManager().registerEvents(this.bloomInv, this);

        this.blue = new blueCore(this, config, blueConfig, cool);
        Bukkit.getPluginManager().registerEvents(this.blue, this);
        this.config.registerCore("blue", this.blue);

        this.blueInv = new blueInventory(this, this.config);
        Bukkit.getPluginManager().registerEvents(this.blueInv, this);

        this.swordsman = new swordCore(this, config, swordConfig, cool);
        Bukkit.getPluginManager().registerEvents(this.swordsman, this);
        this.config.registerCore("swordsman", this.swordsman);

        this.swordInv = new swordInventory(this, this.config);
        Bukkit.getPluginManager().registerEvents(this.swordInv, this);

        this.saboteur = new sabCore(this, config, sabConfig, cool);
        Bukkit.getPluginManager().registerEvents(this.saboteur, this);
        this.config.registerCore("saboteur", this.saboteur);

        this.sabInv = new sabInventory(this, this.config);
        Bukkit.getPluginManager().registerEvents(this.sabInv, this);

        this.burst = new burstCore(this, this.config, burstConfig, cool);
        Bukkit.getPluginManager().registerEvents(this.burst, this);
        this.config.registerCore("burst", this.burst);

        this.burstInv = new burstInventory(this, this.config);
        Bukkit.getPluginManager().registerEvents(this.burstInv, this);

        this.lavender = new lavCore(this, this.config, lavConfig, cool);
        Bukkit.getPluginManager().registerEvents(this.lavender, this);
        this.config.registerCore("lavender", this.lavender);

        this.lavInv = new lavInventory(this, this.config);
        Bukkit.getPluginManager().registerEvents(this.lavInv, this);

        this.rose = new roseCore(this, this.config, roseConfig, cool);
        Bukkit.getPluginManager().registerEvents(this.rose, this);
        this.config.registerCore("rose", this.rose);

        this.roseInv = new roseInventory(this, this.config);
        Bukkit.getPluginManager().registerEvents(this.roseInv, this);

        this.residue = new residueCore(this, this.config, residueConfig, cool);
        Bukkit.getPluginManager().registerEvents(this.residue, this);
        this.config.registerCore("residue", this.residue);

        this.residueInv = new residueInventory(this, this.config);
        Bukkit.getPluginManager().registerEvents(this.residueInv, this);

        this.darmes = new darmesCore(this, this.config, darmesConfig, cool);
        Bukkit.getPluginManager().registerEvents(this.darmes, this);
        this.config.registerCore("darmes", this.darmes);

        this.darmesInv = new darmesInventory(this, this.config);
        Bukkit.getPluginManager().registerEvents(this.darmesInv, this);

        this.charlotte = new charCore(this, this.config, charConfig, cool);
        Bukkit.getPluginManager().registerEvents(this.charlotte, this);
        this.config.registerCore("charlotte", this.charlotte);

        this.charInv = new charInventory(this, this.config);
        Bukkit.getPluginManager().registerEvents(this.charInv, this);

        this.undead = new undeadCore(this, this.config, undeadConfig, cool);
        Bukkit.getPluginManager().registerEvents(this.undead, this);
        this.config.registerCore("undead", this.undead);

        this.undeadInv = new undeadInventory(this, this.config);
        Bukkit.getPluginManager().registerEvents(this.undeadInv, this);

        this.jester = new jestCore(this, this.config, jestConfig, cool);
        Bukkit.getPluginManager().registerEvents(this.jester, this);
        this.config.registerCore("jester", this.jester);

        this.jestInv = new jestInventory(this, this.config);
        Bukkit.getPluginManager().registerEvents(this.jestInv, this);

        this.cheshire = new chesCore(this, this.config, chesConfig, cool);
        Bukkit.getPluginManager().registerEvents(this.cheshire, this);
        this.config.registerCore("cheshire", this.cheshire);

        this.chesInv = new chesInventory(this, this.config);
        Bukkit.getPluginManager().registerEvents(this.chesInv, this);

        this.stroke = new strCore(this, this.config, strConfig, cool);
        Bukkit.getPluginManager().registerEvents(this.stroke, this);
        this.config.registerCore("stroke", this.stroke);

        this.strInv = new strInventory(this, this.config);
        Bukkit.getPluginManager().registerEvents(this.strInv, this);

        this.scout = new sctCore(this, this.config, sctConfig, cool);
        Bukkit.getPluginManager().registerEvents(this.scout, this);
        this.config.registerCore("scout", this.scout);

        this.sctInv = new sctInventory(this, this.config);
        Bukkit.getPluginManager().registerEvents(this.sctInv, this);

        this.apocalypse = new apoCore(this, this.config, apoConfig, cool);
        Bukkit.getPluginManager().registerEvents(this.apocalypse, this);
        this.config.registerCore("apocalypse", this.apocalypse);

        this.apoInv = new apoInventory(this, this.config);
        Bukkit.getPluginManager().registerEvents(this.apoInv, this);

        this.warden = new wrdCore(this, this.config, wrdConfig, cool);
        Bukkit.getPluginManager().registerEvents(this.warden, this);
        this.config.registerCore("warden", this.warden);

        this.wrdInv = new wrdInventory(this, this.config);
        Bukkit.getPluginManager().registerEvents(this.wrdInv, this);

        this.adam = new adamCore(this, this.config, adamConfig, cool);
        Bukkit.getPluginManager().registerEvents(this.adam, this);
        this.config.registerCore("adam", this.adam);

        this.adamInv = new adamInventory(this, this.config);
        Bukkit.getPluginManager().registerEvents(this.adamInv, this);

        this.benz = new benzCore(this, this.config, benzConfig, cool);
        Bukkit.getPluginManager().registerEvents(this.benz, this);
        this.config.registerCore("benzene", this.benz);

        this.benzInv = new benzInventory(this, this.config);
        Bukkit.getPluginManager().registerEvents(this.benzInv, this);

        this.Elevel = new EntityLevelingManager(this);
        Bukkit.getPluginManager().registerEvents(this.Elevel, this);

        getServer().getPluginManager().registerEvents(new moveCancelManager(), this);

        phaseLoader pvpPhase = new phaseLoader(this, this.config, this.level);
        magnetField pvpField = new magnetField();
        alliesSystem pvpAllies = new alliesSystem();
        scoreManager pvpScore = new scoreManager(this, pvpPhase, pvpAllies);
        killSystem pvpKill = new killSystem(this, this.config, pvpPhase, pvpField, pvpScore, pvpAllies);
        pvpPhase.link(pvpKill, pvpField);
        pvpField.link(pvpKill);
        matchManager.init(this, this.level, pvpPhase, pvpField, pvpKill, pvpScore, pvpAllies);
        Bukkit.getPluginManager().registerEvents(pvpPhase, this);
        Bukkit.getPluginManager().registerEvents(pvpField, this);
        Bukkit.getPluginManager().registerEvents(pvpAllies, this);
        Bukkit.getPluginManager().registerEvents(pvpScore, this);
        Bukkit.getPluginManager().registerEvents(pvpKill, this);

        if (getCommand("core") != null) {
            cmdCore cmd = new cmdCore(this.config, this.level);
            getCommand("core").setExecutor(cmd);
            getCommand("core").setTabCompleter(cmd);
        }

        if (getCommand("corecheck") != null) {
            cmdCheck cmd = new cmdCheck(this.config);
            getCommand("corecheck").setExecutor(cmd);
            getCommand("corecheck").setTabCompleter(cmd);
        }

        if (getCommand("coreclear") != null) {
            cmdClear cmd = new cmdClear(this.config, this.level);
            getCommand("coreclear").setExecutor(cmd);
            getCommand("coreclear").setTabCompleter(cmd);
        }

        if (getCommand("corelevelreset") != null) {
            cmdLevelReset cmd = new cmdLevelReset(this, this.level);
            getCommand("corelevelreset").setExecutor(cmd);
            getCommand("corelevelreset").setTabCompleter(cmd);
        }

        if (getCommand("corelevelset") != null) {
            cmdLevelSet cmd = new cmdLevelSet(this, this.level);
            getCommand("corelevelset").setExecutor(cmd);
            getCommand("corelevelset").setTabCompleter(cmd);
        }

        if (getCommand("gc") != null) {
            cmdGC cmd = new cmdGC();
            getCommand("gc").setExecutor(cmd);
            getCommand("gc").setTabCompleter(cmd);
        }

        if (getCommand("coredbpaste") != null) {
            cmdDBPaste cmd = new cmdDBPaste(this.dbConn, this.level);
            getCommand("coredbpaste").setExecutor(cmd);
            getCommand("coredbpaste").setTabCompleter(cmd);
        }

        if (getCommand("coredbupdate") != null) {
            cmdDBUpdate cmd = new cmdDBUpdate(this.dbConn);
            getCommand("coredbupdate").setExecutor(cmd);
            getCommand("coredbupdate").setTabCompleter(cmd);
        }

        if (getCommand("coregamestart") != null) {
            cmdGameMode cmd = new cmdGameMode(this);
            getCommand("coregamestart").setExecutor(cmd);
            getCommand("coregamestart").setTabCompleter(cmd);
        }

        if (getCommand("coregamefinish") != null) {
            cmdExtrGame cmd = new cmdExtrGame(this);
            getCommand("coregamefinish").setExecutor(cmd);
            getCommand("coregamefinish").setTabCompleter(cmd);
        }

        if (getCommand("coregamepause") != null) {
            cmdGamePause cmd = new cmdGamePause();
            getCommand("coregamepause").setExecutor(cmd);
            getCommand("coregamepause").setTabCompleter(cmd);
        }

        if (getCommand("coregamerestart") != null) {
            cmdGameRestart cmd = new cmdGameRestart();
            getCommand("coregamerestart").setExecutor(cmd);
            getCommand("coregamerestart").setTabCompleter(cmd);
        }

        getLogger().info("CORE downloaded!");
    }

    @Override
    public void onDisable() {
        modelManager.cleanupAll();
        skillSpectatorGuard.restoreAll();

        Collection<? extends Player> players = Bukkit.getOnlinePlayers();
        int playerCount = players.size();

        getLogger().info("Server shutting down : Starting DB save for " + playerCount + " players...");

        CountDownLatch latch = new CountDownLatch(playerCount);

        Thread dbThread = new Thread(() -> {
            for (Player player : players) {
                try {
                    dbConn.insertMember(player);
                } catch (Exception e) {
                    getLogger().log(Level.SEVERE,
                            "Error occurred while saving player '" + player.getName() + "'", e);
                } finally {
                    latch.countDown();
                }
            }
        });

        dbThread.start();

        try {
            boolean finished = latch.await(30, TimeUnit.SECONDS);

            if (!finished) {
                getLogger().warning("Not all player DB saves completed within 30 seconds!");
            }
        } catch (InterruptedException e) {
            getLogger().log(Level.SEVERE, "Interrupted while waiting for DB save completion", e);
        }

        getLogger().info("CORE disabled!");
    }

    @EventHandler
    public void onPlayerQuit(PlayerQuitEvent e){
        Player player = e.getPlayer();
        player.setInvulnerable(false);

        dbConn.insertMember(player);
    }
}