package dev.bloodlust.module;

import dev.bloodlust.Bloodlust;
import dev.bloodlust.config.WaypointStore;
import dev.bloodlust.lan.PlayerRules;
import dev.bloodlust.module.combat.AimAssistModule;
import dev.bloodlust.module.combat.AntiKnockbackModule;
import dev.bloodlust.module.combat.AutoArmorModule;
import dev.bloodlust.module.combat.AutoClickerModule;
import dev.bloodlust.module.combat.AutoCrystalModule;
import dev.bloodlust.module.combat.AutoHealModule;
import dev.bloodlust.module.combat.AutoOffhandModule;
import dev.bloodlust.module.combat.AutoPearlModule;
import dev.bloodlust.module.combat.AutoPotModule;
import dev.bloodlust.module.combat.AutoShieldModule;
import dev.bloodlust.module.combat.AutoTargetModule;
import dev.bloodlust.module.combat.AutoTotemModule;
import dev.bloodlust.module.combat.AutoTrapModule;
import dev.bloodlust.module.combat.AutoWeaponModule;
import dev.bloodlust.module.combat.AutoWebModule;
import dev.bloodlust.module.combat.BowAimModule;
import dev.bloodlust.module.combat.BowSpamModule;
import dev.bloodlust.module.combat.ComboAssistModule;
import dev.bloodlust.module.combat.CriticalsModule;
import dev.bloodlust.module.combat.CrystalOptimizerModule;
import dev.bloodlust.module.combat.FastBowModule;
import dev.bloodlust.module.combat.HitBoxesModule;
import dev.bloodlust.module.combat.HitSelectModule;
import dev.bloodlust.module.combat.KillAuraModule;
import dev.bloodlust.module.combat.MaceAssistModule;
import dev.bloodlust.module.combat.ShieldBreakerModule;
import dev.bloodlust.module.combat.SpearAssistModule;
import dev.bloodlust.module.combat.TargetStrafeModule;
import dev.bloodlust.module.combat.TotemPopCounterModule;
import dev.bloodlust.module.combat.TriggerBotModule;
import dev.bloodlust.module.movement.AirJumpModule;
import dev.bloodlust.module.movement.AutoFireworkModule;
import dev.bloodlust.module.movement.AutoJumpModule;
import dev.bloodlust.module.movement.AutoSprintModule;
import dev.bloodlust.module.movement.AutoWalkModule;
import dev.bloodlust.module.movement.BoatFlyModule;
import dev.bloodlust.module.movement.BunnyHopModule;
import dev.bloodlust.module.movement.ElytraBoostModule;
import dev.bloodlust.module.movement.ElytraSwapModule;
import dev.bloodlust.module.movement.ElytraTakeoffModule;
import dev.bloodlust.module.movement.FastFallModule;
import dev.bloodlust.module.movement.FastLadderModule;
import dev.bloodlust.module.movement.FastStopModule;
import dev.bloodlust.module.movement.FastSwimModule;
import dev.bloodlust.module.movement.FlyModule;
import dev.bloodlust.module.movement.GlideModule;
import dev.bloodlust.module.movement.HighJumpModule;
import dev.bloodlust.module.movement.IceSpeedModule;
import dev.bloodlust.module.movement.InventoryMoveModule;
import dev.bloodlust.module.movement.LongJumpModule;
import dev.bloodlust.module.movement.MountSpeedModule;
import dev.bloodlust.module.movement.NoFallModule;
import dev.bloodlust.module.movement.NoJumpDelayModule;
import dev.bloodlust.module.movement.NoPushModule;
import dev.bloodlust.module.movement.NoSlowModule;
import dev.bloodlust.module.movement.ParkourModule;
import dev.bloodlust.module.movement.PhaseModule;
import dev.bloodlust.module.movement.SafeClutchModule;
import dev.bloodlust.module.movement.SafeWalkModule;
import dev.bloodlust.module.movement.SpeedModule;
import dev.bloodlust.module.movement.SpiderModule;
import dev.bloodlust.module.movement.StepModule;
import dev.bloodlust.module.movement.StrafeModule;
import dev.bloodlust.module.movement.TimerModule;
import dev.bloodlust.module.online.AntiSpamModule;
import dev.bloodlust.module.online.AutoAcceptModule;
import dev.bloodlust.module.online.AutoGgModule;
import dev.bloodlust.module.online.AutoQueueModule;
import dev.bloodlust.module.online.AutoReconnectModule;
import dev.bloodlust.module.online.AutoReplyModule;
import dev.bloodlust.module.online.AutoWelcomeModule;
import dev.bloodlust.module.online.ChatHighlightModule;
import dev.bloodlust.module.online.ChatSuffixModule;
import dev.bloodlust.module.online.ChatTimestampsModule;
import dev.bloodlust.module.online.CommandAliasesModule;
import dev.bloodlust.module.online.EventLogModule;
import dev.bloodlust.module.online.FastChatModule;
import dev.bloodlust.module.online.JoinAlertsModule;
import dev.bloodlust.module.online.KillMessageModule;
import dev.bloodlust.module.online.LagDetectorModule;
import dev.bloodlust.module.online.MessageLoggerModule;
import dev.bloodlust.module.online.PacketInspectorModule;
import dev.bloodlust.module.online.PacketLoggerModule;
import dev.bloodlust.module.online.PluginFinderModule;
import dev.bloodlust.module.online.ServerClock;
import dev.bloodlust.module.online.ServerInfoModule;
import dev.bloodlust.module.online.ServerSwitcherModule;
import dev.bloodlust.module.online.TickSyncModule;
import dev.bloodlust.module.online.VisualRangeModule;
import dev.bloodlust.module.player.AntiAfkModule;
import dev.bloodlust.module.player.AntiHungerModule;
import dev.bloodlust.module.player.AutoBonemealModule;
import dev.bloodlust.module.player.AutoBreedModule;
import dev.bloodlust.module.player.AutoCraftModule;
import dev.bloodlust.module.player.AutoDropModule;
import dev.bloodlust.module.player.AutoEatModule;
import dev.bloodlust.module.player.AutoFishModule;
import dev.bloodlust.module.player.AutoLeaveModule;
import dev.bloodlust.module.player.AutoMendModule;
import dev.bloodlust.module.player.AutoRefillModule;
import dev.bloodlust.module.player.AutoReplaceModule;
import dev.bloodlust.module.player.AutoRespawnModule;
import dev.bloodlust.module.player.AutoShearModule;
import dev.bloodlust.module.player.AutoSleepModule;
import dev.bloodlust.module.player.AutoSneakModule;
import dev.bloodlust.module.player.AutoTradeModule;
import dev.bloodlust.module.player.AutoXpModule;
import dev.bloodlust.module.player.ChestLooterModule;
import dev.bloodlust.module.player.DurabilitySaverModule;
import dev.bloodlust.module.player.FastInventoryModule;
import dev.bloodlust.module.player.HazardGuardModule;
import dev.bloodlust.module.player.HotbarCycleModule;
import dev.bloodlust.module.player.InventorySorterModule;
import dev.bloodlust.module.player.JesusModule;
import dev.bloodlust.module.player.NoRotateModule;
import dev.bloodlust.module.player.ReachModule;
import dev.bloodlust.module.player.ShulkerUnloadModule;
import dev.bloodlust.module.visuals.AutoScreenshotModule;
import dev.bloodlust.module.visuals.CapeModule;
import dev.bloodlust.module.visuals.ChinaHatModule;
import dev.bloodlust.module.visuals.ClearViewModule;
import dev.bloodlust.module.visuals.ComboCounterModule;
import dev.bloodlust.module.visuals.CompassHudModule;
import dev.bloodlust.module.visuals.CrosshairModule;
import dev.bloodlust.module.visuals.CustomSkyModule;
import dev.bloodlust.module.visuals.CustomWeatherModule;
import dev.bloodlust.module.visuals.DamageNumbersModule;
import dev.bloodlust.module.visuals.DurabilityAlertModule;
import dev.bloodlust.module.visuals.EffectTimersModule;
import dev.bloodlust.module.visuals.EntityCounterModule;
import dev.bloodlust.module.visuals.FovChangerModule;
import dev.bloodlust.module.visuals.FreecamModule;
import dev.bloodlust.module.visuals.FullbrightModule;
import dev.bloodlust.module.visuals.GearHudModule;
import dev.bloodlust.module.visuals.HitParticlesModule;
import dev.bloodlust.module.visuals.InfoHudModule;
import dev.bloodlust.module.visuals.ItemCounterModule;
import dev.bloodlust.module.visuals.ItemEspModule;
import dev.bloodlust.module.visuals.KeystrokesModule;
import dev.bloodlust.module.visuals.LowHealthWarningModule;
import dev.bloodlust.module.visuals.MobOutlinesModule;
import dev.bloodlust.module.visuals.ModuleProfilerModule;
import dev.bloodlust.module.visuals.MoonDayCounterModule;
import dev.bloodlust.module.visuals.MotionBlurModule;
import dev.bloodlust.module.visuals.NameProtectModule;
import dev.bloodlust.module.visuals.NameTagsModule;
import dev.bloodlust.module.visuals.NoBobModule;
import dev.bloodlust.module.visuals.PearlNotifierModule;
import dev.bloodlust.module.visuals.PerformanceMonitorModule;
import dev.bloodlust.module.visuals.RadarModule;
import dev.bloodlust.module.visuals.ReachDisplayModule;
import dev.bloodlust.module.visuals.SessionStatsModule;
import dev.bloodlust.module.visuals.ShadersModule;
import dev.bloodlust.module.visuals.SkeletonsModule;
import dev.bloodlust.module.visuals.SkyTimeModule;
import dev.bloodlust.module.visuals.SpeedometerModule;
import dev.bloodlust.module.visuals.StopwatchModule;
import dev.bloodlust.module.visuals.SupporterCosmeticsModule;
import dev.bloodlust.module.visuals.SwingAnimationModule;
import dev.bloodlust.module.visuals.TntTimerModule;
import dev.bloodlust.module.visuals.TracersModule;
import dev.bloodlust.module.visuals.TrailModule;
import dev.bloodlust.module.visuals.TrajectoriesModule;
import dev.bloodlust.module.visuals.ViewModelModule;
import dev.bloodlust.module.visuals.WatermarkModule;
import dev.bloodlust.module.visuals.ZoomModule;
import dev.bloodlust.module.world.AirPlaceModule;
import dev.bloodlust.module.world.AutoBuildModule;
import dev.bloodlust.module.world.AutoFarmModule;
import dev.bloodlust.module.world.AutoMineModule;
import dev.bloodlust.module.world.AutoToolModule;
import dev.bloodlust.module.world.AutoTorchModule;
import dev.bloodlust.module.world.BedFinderModule;
import dev.bloodlust.module.world.BlockEspModule;
import dev.bloodlust.module.world.BlockOverlayModule;
import dev.bloodlust.module.world.BuildAssistModule;
import dev.bloodlust.module.world.ChunkBordersModule;
import dev.bloodlust.module.world.EagleModule;
import dev.bloodlust.module.world.FastBreakModule;
import dev.bloodlust.module.world.FastPlaceModule;
import dev.bloodlust.module.world.FastUseModule;
import dev.bloodlust.module.world.GhostHandModule;
import dev.bloodlust.module.world.HoleFinderModule;
import dev.bloodlust.module.world.LightLevelsModule;
import dev.bloodlust.module.world.LiquidPlaceModule;
import dev.bloodlust.module.world.NukerModule;
import dev.bloodlust.module.world.PlayerFinderModule;
import dev.bloodlust.module.world.ScaffoldModule;
import dev.bloodlust.module.world.SlimeChunksModule;
import dev.bloodlust.module.world.SpawnerFinderModule;
import dev.bloodlust.module.world.StorageFinderModule;
import dev.bloodlust.module.world.SurroundModule;
import dev.bloodlust.module.world.TunnelMarkerModule;
import dev.bloodlust.module.world.VeinMinerModule;
import dev.bloodlust.module.world.WaypointsModule;
import dev.bloodlust.module.world.XRayModule;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;
import java.util.stream.Stream;
import net.minecraft.client.Camera;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.network.protocol.Packet;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Input;
import net.minecraft.world.entity.player.Player;

/** Owns every module, drives them once per tick and lets them draw once per frame. */
public final class ModuleManager {
	// Other modules ask these what is going on, so they come first.
	public final FreecamModule freecam = new FreecamModule();
	public final FlyModule fly = new FlyModule();
	public final ServerClock serverClock = new ServerClock();
	public final TickSyncModule tickSync = new TickSyncModule(serverClock);
	public final KillTracker kills = new KillTracker();

	public final AutoTargetModule autoTarget = new AutoTargetModule();
	public final AutoWeaponModule autoWeapon = new AutoWeaponModule();
	public final ShieldBreakerModule shieldBreaker = new ShieldBreakerModule(autoWeapon);
	public final CriticalsModule criticals = new CriticalsModule(fly);
	public final HitSelectModule hitSelect = new HitSelectModule();
	public final KillAuraModule killAura = new KillAuraModule(autoTarget, shieldBreaker, criticals, hitSelect, tickSync);
	public final TriggerBotModule triggerBot = new TriggerBotModule(freecam, criticals, hitSelect, tickSync);
	public final AimAssistModule aimAssist = new AimAssistModule(freecam);
	public final AutoClickerModule autoClicker = new AutoClickerModule();
	public final AutoShieldModule autoShield = new AutoShieldModule(killAura, triggerBot);
	public final FastBowModule fastBow = new FastBowModule();
	public final HitBoxesModule hitBoxes = new HitBoxesModule();
	public final TargetStrafeModule targetStrafe = new TargetStrafeModule(autoTarget);
	public final ComboAssistModule comboAssist = new ComboAssistModule();
	public final AutoHealModule autoHeal = new AutoHealModule();
	public final AutoCrystalModule autoCrystal = new AutoCrystalModule();
	public final CrystalOptimizerModule crystalOptimizer = new CrystalOptimizerModule();
	public final BowAimModule bowAim = new BowAimModule(freecam);
	public final AutoArmorModule autoArmor = new AutoArmorModule();
	public final AutoTotemModule autoTotem = new AutoTotemModule();
	public final AntiKnockbackModule antiKnockback = new AntiKnockbackModule();
	public final AutoPearlModule autoPearl = new AutoPearlModule();
	public final AutoPotModule autoPot = new AutoPotModule();
	public final AutoWebModule autoWeb = new AutoWebModule(autoTarget);
	public final MaceAssistModule maceAssist = new MaceAssistModule();
	public final TotemPopCounterModule totemPopCounter = new TotemPopCounterModule();
	public final AutoTrapModule autoTrap = new AutoTrapModule(autoTarget);
	public final AutoOffhandModule autoOffhand = new AutoOffhandModule(autoTotem);
	public final BowSpamModule bowSpam = new BowSpamModule();
	public final SpearAssistModule spearAssist = new SpearAssistModule();

	public final SpeedModule speed = new SpeedModule();
	public final AutoSprintModule autoSprint = new AutoSprintModule();
	public final AutoWalkModule autoWalk = new AutoWalkModule();
	public final BunnyHopModule bunnyHop = new BunnyHopModule(fly);
	public final ParkourModule parkour = new ParkourModule(fly);
	public final HighJumpModule highJump = new HighJumpModule();
	public final AirJumpModule airJump = new AirJumpModule(fly);
	public final StepModule step = new StepModule();
	public final SpiderModule spider = new SpiderModule(fly);
	public final ElytraBoostModule elytraBoost = new ElytraBoostModule();
	public final NoFallModule noFall = new NoFallModule();
	public final SafeWalkModule safeWalk = new SafeWalkModule(fly);
	public final NoSlowModule noSlow = new NoSlowModule();
	public final InventoryMoveModule inventoryMove = new InventoryMoveModule();
	public final LongJumpModule longJump = new LongJumpModule(fly);
	public final GlideModule glide = new GlideModule(fly);
	public final FastLadderModule fastLadder = new FastLadderModule();
	public final FastSwimModule fastSwim = new FastSwimModule(fly);
	public final StrafeModule strafe = new StrafeModule(fly);
	public final PhaseModule phase = new PhaseModule(fly);
	public final TimerModule timer = new TimerModule();
	public final FastStopModule fastStop = new FastStopModule(fly);
	public final BoatFlyModule boatFly = new BoatFlyModule();
	public final NoPushModule noPush = new NoPushModule();
	public final AutoJumpModule autoJump = new AutoJumpModule(fly);
	public final FastFallModule fastFall = new FastFallModule(fly, glide);
	public final NoJumpDelayModule noJumpDelay = new NoJumpDelayModule();
	public final ElytraSwapModule elytraSwap = new ElytraSwapModule();
	public final AutoFireworkModule autoFirework = new AutoFireworkModule();
	public final ElytraTakeoffModule elytraTakeoff = new ElytraTakeoffModule(fly, autoFirework);
	public final MountSpeedModule mountSpeed = new MountSpeedModule();
	public final IceSpeedModule iceSpeed = new IceSpeedModule(fly);
	public final SafeClutchModule safeClutch = new SafeClutchModule(fly, noFall);

	public final JesusModule jesus = new JesusModule(fly);
	public final AutoEatModule autoEat = new AutoEatModule();
	public final ReachModule reach = new ReachModule();
	public final AutoRefillModule autoRefill = new AutoRefillModule();
	public final InventorySorterModule inventorySorter = new InventorySorterModule();
	public final AutoDropModule autoDrop = new AutoDropModule();
	public final AutoFishModule autoFish = new AutoFishModule();
	public final ChestLooterModule chestLooter = new ChestLooterModule();
	public final AutoLeaveModule autoLeave = new AutoLeaveModule();
	public final AutoRespawnModule autoRespawn = new AutoRespawnModule();
	public final AntiAfkModule antiAfk = new AntiAfkModule();
	public final NoRotateModule noRotate = new NoRotateModule();
	public final AntiHungerModule antiHunger = new AntiHungerModule();
	public final HazardGuardModule hazardGuard = new HazardGuardModule();
	public final AutoCraftModule autoCraft = new AutoCraftModule();
	public final AutoMendModule autoMend = new AutoMendModule();
	public final AutoXpModule autoXp = new AutoXpModule();
	public final FastInventoryModule fastInventory = new FastInventoryModule();
	public final AutoReplaceModule autoReplace = new AutoReplaceModule();
	public final AutoTradeModule autoTrade = new AutoTradeModule();
	public final AutoShearModule autoShear = new AutoShearModule();
	public final AutoBreedModule autoBreed = new AutoBreedModule();
	public final AutoBonemealModule autoBonemeal = new AutoBonemealModule();
	public final ShulkerUnloadModule shulkerUnload = new ShulkerUnloadModule();
	public final DurabilitySaverModule durabilitySaver = new DurabilitySaverModule();
	public final AutoSneakModule autoSneak = new AutoSneakModule();
	public final HotbarCycleModule hotbarCycle = new HotbarCycleModule();
	public final AutoSleepModule autoSleep = new AutoSleepModule();

	public final XRayModule xray = new XRayModule();
	public final StorageFinderModule storageFinder = new StorageFinderModule();
	public final PlayerFinderModule playerFinder = new PlayerFinderModule();
	public final LightLevelsModule lightLevels = new LightLevelsModule();
	public final WaypointsModule waypoints;
	public final ScaffoldModule scaffold = new ScaffoldModule(fly);
	public final VeinMinerModule veinMiner = new VeinMinerModule();
	public final AutoToolModule autoTool = new AutoToolModule(veinMiner);
	public final FastBreakModule fastBreak = new FastBreakModule();
	public final FastPlaceModule fastPlace = new FastPlaceModule();
	public final AutoFarmModule autoFarm = new AutoFarmModule();
	public final NukerModule nuker = new NukerModule();
	public final AutoMineModule autoMine = new AutoMineModule(freecam);
	public final LiquidPlaceModule liquidPlace = new LiquidPlaceModule();
	public final BuildAssistModule buildAssist = new BuildAssistModule();
	public final AutoBuildModule autoBuild = new AutoBuildModule();
	public final SurroundModule surround = new SurroundModule();
	public final EagleModule eagle = new EagleModule();
	public final BlockOverlayModule blockOverlay = new BlockOverlayModule();
	public final HoleFinderModule holeFinder = new HoleFinderModule();
	public final BlockEspModule blockEsp = new BlockEspModule();
	public final SpawnerFinderModule spawnerFinder = new SpawnerFinderModule();
	public final ChunkBordersModule chunkBorders = new ChunkBordersModule();
	public final SlimeChunksModule slimeChunks = new SlimeChunksModule();
	public final AutoTorchModule autoTorch = new AutoTorchModule();
	public final AirPlaceModule airPlace = new AirPlaceModule();
	public final GhostHandModule ghostHand = new GhostHandModule();
	public final FastUseModule fastUse = new FastUseModule();
	public final BedFinderModule bedFinder = new BedFinderModule();
	public final TunnelMarkerModule tunnelMarker = new TunnelMarkerModule();

	public final InfoHudModule infoHud = new InfoHudModule();
	public final GearHudModule gearHud = new GearHudModule();
	public final EffectTimersModule effectTimers = new EffectTimersModule();
	public final KeystrokesModule keystrokes = new KeystrokesModule();
	public final RadarModule radar = new RadarModule();
	public final FullbrightModule fullbright = new FullbrightModule();
	public final SkyTimeModule skyTime = new SkyTimeModule();
	public final ZoomModule zoom = new ZoomModule();
	public final ClearViewModule clearView = new ClearViewModule();
	public final NameTagsModule nameTags = new NameTagsModule();
	public final MobOutlinesModule mobOutlines = new MobOutlinesModule();
	public final TracersModule tracers = new TracersModule();
	public final TrajectoriesModule trajectories = new TrajectoriesModule();
	public final TrailModule trail = new TrailModule();
	public final SkeletonsModule skeletons = new SkeletonsModule();
	public final DamageNumbersModule damageNumbers = new DamageNumbersModule();
	public final HitParticlesModule hitParticles = new HitParticlesModule();
	public final CrosshairModule crosshair = new CrosshairModule();
	public final WatermarkModule watermark = new WatermarkModule();
	public final SessionStatsModule sessionStats = new SessionStatsModule(kills);
	public final PerformanceMonitorModule performance = new PerformanceMonitorModule();
	public final ModuleProfilerModule profiler = new ModuleProfilerModule();
	public final CustomSkyModule customSky = new CustomSkyModule();
	public final CustomWeatherModule customWeather = new CustomWeatherModule();
	public final ShadersModule shaders = new ShadersModule();
	public final MotionBlurModule motionBlur = new MotionBlurModule();
	public final CapeModule cape = new CapeModule();
	public final ChinaHatModule chinaHat = new ChinaHatModule();
	public final SupporterCosmeticsModule supporterCosmetics = new SupporterCosmeticsModule();
	public final ItemEspModule itemEsp = new ItemEspModule();
	public final LowHealthWarningModule lowHealthWarning = new LowHealthWarningModule();
	public final DurabilityAlertModule durabilityAlert = new DurabilityAlertModule();
	public final FovChangerModule fovChanger = new FovChangerModule(zoom);
	public final ViewModelModule viewModel = new ViewModelModule();
	public final SwingAnimationModule swingAnimation = new SwingAnimationModule();
	public final NoBobModule noBob = new NoBobModule();
	public final EntityCounterModule entityCounter = new EntityCounterModule();
	public final SpeedometerModule speedometer = new SpeedometerModule();
	public final MoonDayCounterModule moonDayCounter = new MoonDayCounterModule();
	public final NameProtectModule nameProtect = new NameProtectModule();
	public final AutoScreenshotModule autoScreenshot = new AutoScreenshotModule(kills);
	public final PearlNotifierModule pearlNotifier = new PearlNotifierModule();
	public final CompassHudModule compassHud;
	public final ComboCounterModule comboCounter = new ComboCounterModule();
	public final ReachDisplayModule reachDisplay = new ReachDisplayModule();
	public final ItemCounterModule itemCounter = new ItemCounterModule();
	public final StopwatchModule stopwatch = new StopwatchModule();
	public final TntTimerModule tntTimer = new TntTimerModule();

	public final AutoReconnectModule autoReconnect = new AutoReconnectModule();
	public final ServerSwitcherModule serverSwitcher = new ServerSwitcherModule();
	public final ServerInfoModule serverInfo = new ServerInfoModule(serverClock);
	public final LagDetectorModule lagDetector = new LagDetectorModule(serverClock);
	public final FastChatModule fastChat = new FastChatModule();
	public final ChatSuffixModule chatSuffix = new ChatSuffixModule();
	public final AutoGgModule autoGg = new AutoGgModule();
	public final KillMessageModule killMessage = new KillMessageModule(kills);
	public final AutoQueueModule autoQueue = new AutoQueueModule();
	public final AutoAcceptModule autoAccept = new AutoAcceptModule();
	public final PluginFinderModule pluginFinder = new PluginFinderModule();
	public final PacketLoggerModule packetLogger = new PacketLoggerModule();
	public final PacketInspectorModule packetInspector = new PacketInspectorModule();
	public final EventLogModule eventLog = new EventLogModule();
	public final ChatTimestampsModule chatTimestamps = new ChatTimestampsModule();
	public final ChatHighlightModule chatHighlight = new ChatHighlightModule();
	public final AntiSpamModule antiSpam = new AntiSpamModule();
	public final MessageLoggerModule messageLogger = new MessageLoggerModule();
	public final JoinAlertsModule joinAlerts = new JoinAlertsModule();
	public final AutoReplyModule autoReply = new AutoReplyModule();
	public final AutoWelcomeModule autoWelcome = new AutoWelcomeModule();
	public final VisualRangeModule visualRange = new VisualRangeModule();
	public final CommandAliasesModule commandAliases = new CommandAliasesModule();

	private final List<Module> displayOrder;
	private final List<Module> updateOrder;

	public ModuleManager(WaypointStore waypointStore) {
		waypoints = new WaypointsModule(waypointStore);
		compassHud = new CompassHudModule(waypoints);
		displayOrder = List.of(
				killAura, triggerBot, aimAssist, autoClicker, autoTarget, targetStrafe, bowAim, fastBow, autoWeapon, criticals,
				hitSelect, comboAssist, hitBoxes, autoShield, shieldBreaker, autoArmor, autoTotem, autoHeal, antiKnockback,
				autoCrystal, crystalOptimizer,
				autoPearl, autoPot, autoWeb, maceAssist, totemPopCounter, autoTrap, autoOffhand, bowSpam, spearAssist,
				fly, phase, speed, timer, autoSprint, autoWalk, bunnyHop, strafe, parkour, highJump, longJump, airJump, glide,
				step, spider, fastLadder, fastSwim, elytraBoost, boatFly, noFall, safeWalk, fastStop, noSlow, noPush,
				inventoryMove,
				autoJump, fastFall, noJumpDelay, elytraSwap, autoFirework, elytraTakeoff, mountSpeed, iceSpeed, safeClutch,
				jesus, autoEat, reach, autoRefill, inventorySorter, autoDrop, autoFish, chestLooter, autoLeave, autoRespawn,
				antiAfk, hazardGuard, antiHunger, noRotate, autoCraft, autoMend, autoXp, fastInventory,
				autoReplace, autoTrade, autoShear, autoBreed, autoBonemeal, shulkerUnload, durabilitySaver, autoSneak,
				hotbarCycle, autoSleep,
				xray, storageFinder, playerFinder, lightLevels, waypoints, scaffold, veinMiner, autoTool, fastBreak,
				fastPlace, autoFarm, nuker, autoMine, liquidPlace, buildAssist, autoBuild, surround, eagle, blockOverlay,
				holeFinder,
				blockEsp, spawnerFinder, chunkBorders, slimeChunks, autoTorch, airPlace, ghostHand, fastUse, bedFinder,
				tunnelMarker,
				infoHud, gearHud, effectTimers, keystrokes, radar, fullbright, skyTime, zoom, clearView, nameTags,
				mobOutlines, skeletons, tracers, trajectories, trail, freecam, crosshair, damageNumbers, hitParticles,
				sessionStats, performance, profiler, watermark, customSky, customWeather, shaders, motionBlur, cape, chinaHat,
				supporterCosmetics,
				itemEsp, lowHealthWarning, durabilityAlert, fovChanger, viewModel, swingAnimation, noBob, entityCounter,
				speedometer, moonDayCounter, nameProtect, autoScreenshot,
				pearlNotifier, compassHud, comboCounter, reachDisplay, itemCounter, stopwatch, tntTimer,
				autoReconnect, serverSwitcher, serverInfo, lagDetector, tickSync, fastChat, chatSuffix, autoGg, killMessage,
				autoQueue, autoAccept, pluginFinder, packetLogger, packetInspector, eventLog,
				chatTimestamps, chatHighlight, antiSpam, messageLogger, joinAlerts, autoReply, autoWelcome, visualRange,
				commandAliases);

		// Auto Target comes first here so that Kill Aura always sees this tick's target.
		updateOrder = Stream.concat(Stream.of(autoTarget), displayOrder.stream().filter(module -> module != autoTarget))
				.toList();
	}

	public List<Module> all() {
		return displayOrder;
	}

	public List<Module> in(Category category) {
		return displayOrder.stream().filter(module -> module.category() == category).toList();
	}

	/** Everything the player has switched on, in the order of the menu. */
	public List<Module> enabled() {
		return displayOrder.stream().filter(Module::isEnabled).toList();
	}

	/** The modules the player put on the Favourites page. */
	public List<Module> favourites() {
		return displayOrder.stream().filter(Module::isFavourite).toList();
	}

	/** Modules whose name, other names, description or category contain the search text. Name matches come first. */
	public List<Module> search(String query) {
		String needle = Names.plain(query);
		return displayOrder.stream()
				.filter(module -> isCalled(module, needle)
						|| Names.plain(module.description()).contains(needle)
						|| Names.plain(module.category().label()).contains(needle))
				.sorted(Comparator.comparing(module -> !isCalled(module, needle)))
				.toList();
	}

	/** The module with exactly this name. One that only goes by it as well comes second. */
	public Optional<Module> find(String name) {
		return displayOrder.stream().filter(module -> Names.same(module.name(), name) || Names.same(module.id(), name))
				.findFirst().or(() -> displayOrder.stream()
						.filter(module -> module.aliases().stream().anyMatch(alias -> Names.same(alias, name))).findFirst());
	}

	private static boolean isCalled(Module module, String needle) {
		return Names.plain(module.name()).contains(needle)
				|| module.aliases().stream().anyMatch(alias -> Names.plain(alias).contains(needle));
	}

	/** The movement keys the player should follow, after the modules that press or take keys had their say. */
	public Input movementKeys(Input pressed) {
		Input keys = inventoryMove.apply(pressed);

		if (freecam.steer(keys)) {
			return Input.EMPTY;
		}

		return autoSneak.apply(
				eagle.apply(parkour.apply(bunnyHop.apply(comboAssist.apply(targetStrafe.apply(autoWalk.apply(keys)))))));
	}

	/** Whether a module uses an item right now, although the player does not hold the button. */
	public boolean holdsUseButton() {
		return autoEat.isEating() || autoHeal.isEating() || autoShield.isBlocking() || bowSpam.isDrawing();
	}

	/** Whether a module is mining right now, although the player does not hold the button. */
	public boolean holdsAttackButton() {
		return veinMiner.isMining() || nuker.isMining() || autoMine.isMining();
	}

	/** Runs for every attack, no matter whether the player or a module started it. */
	public void beforeAttack(LocalPlayer player, Entity target) {
		shieldBreaker.prepare(player, target);
		comboAssist.beforeAttack(player, target);
		kills.onAttack(target);
	}

	public void afterAttack(LocalPlayer player, Entity target) {
		crystalOptimizer.afterAttack(target);
		tickSync.afterAttack();
		eventLog.afterAttack(target);
		hitParticles.afterAttack(player, target);
		comboCounter.afterAttack(target);
		reachDisplay.afterAttack(player, target);
	}

	/** Something the server itself wrote in the chat or across the screen. */
	public void onGameText(String text) {
		autoGg.onGameText(text);
		autoQueue.onGameText(text);
		autoAccept.onGameText(text);
	}

	/** Called from the network thread for everything that is sent or received. */
	public void onPacket(Packet<?> packet, boolean outgoing) {
		packetLogger.onPacket(packet, outgoing);
		packetInspector.onPacket(packet, outgoing);
	}

	/** Safe to call from any thread. Normal for every player but your own. */
	public PlayerRules rulesOf(Player player) {
		return new PlayerRules(fastBreak.apply(player, 1), reach.blockRange(player, 0), reach.mobRange(player, 0),
				fly.blocksFallDamage(player) || noFall.blocksFallDamage(player) || glide.blocksFallDamage(player));
	}

	public void tick(Minecraft minecraft) {
		LocalPlayer player = minecraft.level != null ? minecraft.player : null;
		kills.tick(player != null);

		for (Module module : updateOrder) {
			runSafely(module, () -> module.update(player));
		}
	}

	public void renderWorld(Minecraft minecraft, Camera camera, float partialTick) {
		LocalPlayer player = minecraft.player;

		if (player == null || minecraft.level == null) {
			return;
		}

		for (Module module : displayOrder) {
			if (module.isActive()) {
				runSafely(module, () -> module.renderWorld(player, camera, partialTick));
			}
		}
	}

	/** One broken module should not take the whole game down with it. */
	private void runSafely(Module module, Runnable action) {
		boolean timed = profiler.isActive();
		long start = timed ? System.nanoTime() : 0;

		try {
			action.run();
		} catch (RuntimeException e) {
			Bloodlust.LOGGER.error("{} failed and was switched off", module.name(), e);
			module.setEnabled(false);
			Bloodlust.toasts().warn(module.name() + " was switched off", "It hit an error. Details are in the log");
		}

		if (timed) {
			profiler.record(module, System.nanoTime() - start);
		}
	}

	/** Toggles every module bound to this key. Returns true if there was one. */
	public boolean handleKey(int key) {
		boolean handled = false;

		for (Module module : displayOrder) {
			if (module.key() == key && !module.usesHeldKey()) {
				handled = true;
				module.setEnabled(!module.isEnabled());
				Bloodlust.toasts().toggled(module);
			}
		}

		return handled;
	}
}
