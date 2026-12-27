package net.augustus.modules;

import fr.augustusfabric.added.PacketUtilsStatics;
import java.util.Iterator;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;
import net.augustus.ClientManagers;
import net.augustus.modules.combat.AntiBot;
import net.augustus.modules.combat.AntiFireBall;
import net.augustus.modules.combat.AutoGapple;
import net.augustus.modules.combat.AutoPot;
import net.augustus.modules.combat.AutoSoup;
import net.augustus.modules.combat.BowAimbot;
import net.augustus.modules.combat.Criticals;
import net.augustus.modules.combat.GommeMode;
import net.augustus.modules.combat.KBDisplacement;
import net.augustus.modules.combat.KeepSprint;
import net.augustus.modules.combat.KillAura;
import net.augustus.modules.combat.MoreKB;
import net.augustus.modules.combat.MoveHelper;
import net.augustus.modules.combat.ProjectileAimBot;
import net.augustus.modules.combat.SilentMurder;
import net.augustus.modules.combat.TPAura;
import net.augustus.modules.combat.TargetArea;
import net.augustus.modules.combat.Teams;
import net.augustus.modules.combat.TntBlock;
import net.augustus.modules.combat.Velocity;
import net.augustus.modules.fun.AutoJumpAndRun;
import net.augustus.modules.fun.AutoReport;
import net.augustus.modules.fun.DeathCommand;
import net.augustus.modules.fun.FriendFinder;
import net.augustus.modules.fun.Hotkeys;
import net.augustus.modules.fun.KillMessage;
import net.augustus.modules.fun.Lag;
import net.augustus.modules.fun.MLG;
import net.augustus.modules.fun.PartySpammer;
import net.augustus.modules.fun.ShuffleMode;
import net.augustus.modules.fun.SkinDerp;
import net.augustus.modules.fun.Spammer;
import net.augustus.modules.fun.SpinBot;
import net.augustus.modules.latency.BackTrack;
import net.augustus.modules.latency.Blink;
import net.augustus.modules.latency.LagRange;
import net.augustus.modules.latency.PacketHandler;
import net.augustus.modules.latency.Ping;
import net.augustus.modules.latency.PulseBlink;
import net.augustus.modules.latency.TimerRange;
import net.augustus.modules.latency.TimerRangeV2;
import net.augustus.modules.legit.AimAssist;
import net.augustus.modules.legit.AimBot;
import net.augustus.modules.legit.AutoBlock;
import net.augustus.modules.legit.AutoClicker;
import net.augustus.modules.legit.AutoEagle;
import net.augustus.modules.legit.AutoRod;
import net.augustus.modules.legit.AutoRodNew;
import net.augustus.modules.legit.AutoWater;
import net.augustus.modules.legit.HitBox;
import net.augustus.modules.legit.InventoryClicker;
import net.augustus.modules.legit.MLGHelper;
import net.augustus.modules.legit.PerfectHit;
import net.augustus.modules.legit.Range;
import net.augustus.modules.legit.Refill;
import net.augustus.modules.legit.SmartClicking;
import net.augustus.modules.legit.ThrowPots;
import net.augustus.modules.legit.ThrowRod;
import net.augustus.modules.misc.AntiAFK;
import net.augustus.modules.misc.AntiAchievement;
import net.augustus.modules.misc.AutoDisable;
import net.augustus.modules.misc.AutoLeave;
import net.augustus.modules.misc.AutoPlay;
import net.augustus.modules.misc.AutoReconnect;
import net.augustus.modules.misc.AutoRegister;
import net.augustus.modules.misc.Baritone;
import net.augustus.modules.misc.BeverageNotify;
import net.augustus.modules.misc.ClientAntiCheat;
import net.augustus.modules.misc.ClientSettings;
import net.augustus.modules.misc.ClientSpoofer;
import net.augustus.modules.misc.CombatRotationTracker;
import net.augustus.modules.misc.Debug;
import net.augustus.modules.misc.Disabler;
import net.augustus.modules.misc.EnderPearlNotify;
import net.augustus.modules.misc.ExploitFixer;
import net.augustus.modules.misc.FakeGamemode;
import net.augustus.modules.misc.Fixes;
import net.augustus.modules.misc.FlagDetector;
import net.augustus.modules.misc.FlyDebug;
import net.augustus.modules.misc.MidClick;
import net.augustus.modules.misc.MurdererFinder;
import net.augustus.modules.misc.NoDiscordRPC;
import net.augustus.modules.misc.Panic;
import net.augustus.modules.misc.PortalScreens;
import net.augustus.modules.misc.ProtocolVersion;
import net.augustus.modules.misc.Radio;
import net.augustus.modules.misc.RawMouseInput;
import net.augustus.modules.misc.RotationHandler;
import net.augustus.modules.misc.RotationRecorder;
import net.augustus.modules.misc.RotationRenderer;
import net.augustus.modules.misc.StaffDetector;
import net.augustus.modules.misc.TimeManipulation;
import net.augustus.modules.movement.ArrowDodger;
import net.augustus.modules.movement.AutoJump;
import net.augustus.modules.movement.AutoWalk;
import net.augustus.modules.movement.Booster;
import net.augustus.modules.movement.BugUp;
import net.augustus.modules.movement.Clip;
import net.augustus.modules.movement.ExplosionModifier;
import net.augustus.modules.movement.FastLadder;
import net.augustus.modules.movement.FastStop;
import net.augustus.modules.movement.Fly;
import net.augustus.modules.movement.FreeCam;
import net.augustus.modules.movement.HeadHitter;
import net.augustus.modules.movement.HighJump;
import net.augustus.modules.movement.Jesus;
import net.augustus.modules.movement.LongJump;
import net.augustus.modules.movement.MotionModifier;
import net.augustus.modules.movement.MovementRecorder;
import net.augustus.modules.movement.NoJumpDelay;
import net.augustus.modules.movement.NoSlow;
import net.augustus.modules.movement.NoWeb;
import net.augustus.modules.movement.Parkour;
import net.augustus.modules.movement.SafeWalk;
import net.augustus.modules.movement.SaveMoveKeys;
import net.augustus.modules.movement.SnapTap;
import net.augustus.modules.movement.Sneak;
import net.augustus.modules.movement.Speed;
import net.augustus.modules.movement.Spider;
import net.augustus.modules.movement.Sprint;
import net.augustus.modules.movement.Step;
import net.augustus.modules.movement.Strafe;
import net.augustus.modules.movement.TargetStrafe;
import net.augustus.modules.movement.Timer;
import net.augustus.modules.movement.VClip;
import net.augustus.modules.player.AirStuck;
import net.augustus.modules.player.AntiCactus;
import net.augustus.modules.player.AntiFire;
import net.augustus.modules.player.AntiHunger;
import net.augustus.modules.player.AutoEat;
import net.augustus.modules.player.AutoEnderPearl;
import net.augustus.modules.player.AutoExtinguish;
import net.augustus.modules.player.AutoRespawn;
import net.augustus.modules.player.AutoTool;
import net.augustus.modules.player.AutoUse;
import net.augustus.modules.player.ChestAura;
import net.augustus.modules.player.ChestStealer;
import net.augustus.modules.player.CombatPearl;
import net.augustus.modules.player.Crafter;
import net.augustus.modules.player.FastUse;
import net.augustus.modules.player.GuiMove;
import net.augustus.modules.player.InvManager;
import net.augustus.modules.player.NoFall;
import net.augustus.modules.player.NoRotationSet;
import net.augustus.modules.player.NoScreenClosing;
import net.augustus.modules.player.Phase;
import net.augustus.modules.player.QuickTurn;
import net.augustus.modules.player.Regen;
import net.augustus.modules.player.ReverseAutoArmor;
import net.augustus.modules.player.SelfDamage;
import net.augustus.modules.player.Stealer;
import net.augustus.modules.player.Teleport;
import net.augustus.modules.player.Xcarry;
import net.augustus.modules.render.Ambiance;
import net.augustus.modules.render.AntiBlind;
import net.augustus.modules.render.AntiInvisibles;
import net.augustus.modules.render.AntiStrike;
import net.augustus.modules.render.ArmorStatus;
import net.augustus.modules.render.ArrayList;
import net.augustus.modules.render.ArrowHitboxes;
import net.augustus.modules.render.AspectRatio;
import net.augustus.modules.render.AttackEffects;
import net.augustus.modules.render.Barriers;
import net.augustus.modules.render.BedPlates;
import net.augustus.modules.render.BlockAnimation;
import net.augustus.modules.render.BlockESP;
import net.augustus.modules.render.BlockMarker;
import net.augustus.modules.render.BlockOverlay;
import net.augustus.modules.render.BlockTraceESP;
import net.augustus.modules.render.Blur;
import net.augustus.modules.render.BreakIndicator;
import net.augustus.modules.render.BrightPlayers;
import net.augustus.modules.render.CameraNoClip;
import net.augustus.modules.render.CenteredPotionInventory;
import net.augustus.modules.render.Chams;
import net.augustus.modules.render.Chat;
import net.augustus.modules.render.Child;
import net.augustus.modules.render.ChinaHat;
import net.augustus.modules.render.ChunkAnimator;
import net.augustus.modules.render.ClickGui;
import net.augustus.modules.render.Coordinates;
import net.augustus.modules.render.Cosmetics;
import net.augustus.modules.render.Crosshair;
import net.augustus.modules.render.CustomCamera;
import net.augustus.modules.render.CustomCape;
import net.augustus.modules.render.CustomClientColor;
import net.augustus.modules.render.CustomFireHeight;
import net.augustus.modules.render.CustomGlint;
import net.augustus.modules.render.CustomGuiBGColor;
import net.augustus.modules.render.CustomHurtCam;
import net.augustus.modules.render.CustomItemPos;
import net.augustus.modules.render.CustomName;
import net.augustus.modules.render.CustomSkin;
import net.augustus.modules.render.CustomZoom;
import net.augustus.modules.render.DebugInformation;
import net.augustus.modules.render.ESP;
import net.augustus.modules.render.Emojify;
import net.augustus.modules.render.EntityColor;
import net.augustus.modules.render.FovArrows;
import net.augustus.modules.render.FovModifier;
import net.augustus.modules.render.Freelook;
import net.augustus.modules.render.FullBright;
import net.augustus.modules.render.GoldSpawnTimer;
import net.augustus.modules.render.HUD;
import net.augustus.modules.render.HealthDisplay;
import net.augustus.modules.render.Hotbar;
import net.augustus.modules.render.InvisMode;
import net.augustus.modules.render.ItemESP;
import net.augustus.modules.render.ItemPhysics;
import net.augustus.modules.render.KeyStrokes;
import net.augustus.modules.render.KillEffects;
import net.augustus.modules.render.LegacyAnimations;
import net.augustus.modules.render.Line;
import net.augustus.modules.render.M2DItems;
import net.augustus.modules.render.MiniMap;
import net.augustus.modules.render.Model;
import net.augustus.modules.render.ModelRenderer;
import net.augustus.modules.render.MoreSwing;
import net.augustus.modules.render.MotionBlur;
import net.augustus.modules.render.MoveCircles;
import net.augustus.modules.render.NameTags;
import net.augustus.modules.render.NoArmorOverlay;
import net.augustus.modules.render.NoBlockParticles;
import net.augustus.modules.render.NoBob;
import net.augustus.modules.render.NoPotionParticles;
import net.augustus.modules.render.Notifications;
import net.augustus.modules.render.OldNotification;
import net.augustus.modules.render.Particle;
import net.augustus.modules.render.Pathfinder;
import net.augustus.modules.render.PotionHUD;
import net.augustus.modules.render.Projectiles;
import net.augustus.modules.render.Protector;
import net.augustus.modules.render.Scoreboard;
import net.augustus.modules.render.ServerPinger;
import net.augustus.modules.render.Shadow;
import net.augustus.modules.render.SkeletonESP;
import net.augustus.modules.render.StorageESP;
import net.augustus.modules.render.SwingAnimation;
import net.augustus.modules.render.TabList;
import net.augustus.modules.render.TargetESP;
import net.augustus.modules.render.TargetHud;
import net.augustus.modules.render.TntESP;
import net.augustus.modules.render.Tracers;
import net.augustus.modules.render.Trajectories;
import net.augustus.modules.render.XRay;
import net.augustus.modules.world.FastBreak;
import net.augustus.modules.world.FastPlace;
import net.augustus.modules.world.Fucker;
import net.augustus.modules.world.NoMiningTrace;
import net.augustus.modules.world.NoPlaceDelay;
import net.augustus.modules.world.Scaffold;
import net.augustus.modules.world.SmartRaytrace;
import net.augustus.settings.Setting;
import net.minecraft.client.Minecraft;

public class ModuleManager {
   public final Blur blur = new Blur();
   public final Shadow shadow = new Shadow();
   public final MotionBlur motionBlur = new MotionBlur();
   public final Velocity velocity = new Velocity();
   public final AntiBot antiBot = new AntiBot();
   public final Teams teams = new Teams();
   public final TargetArea targetArea = new TargetArea();
   public final AutoSoup autoSoup = new AutoSoup();
   public final AutoPot autoPot = new AutoPot();
   public final AntiFireBall antiFireBall = new AntiFireBall();
   public final TimerRange timerRange = new TimerRange();
   public final Criticals criticals = new Criticals();
   public final MoreKB moreKB = new MoreKB();
   public final KillAura killAura = new KillAura();
   public final TPAura tpAura = new TPAura();
   public final HitBox hitBox = new HitBox();
   public final KBDisplacement kbDisplacement = new KBDisplacement();
   public final AutoGapple autoGapple = new AutoGapple();
   public final BowAimbot bowAimbot = new BowAimbot();
   public final TimerRangeV2 timerRangeV2 = new TimerRangeV2();
   public final KeepSprint keepSprint = new KeepSprint();
   public final LagRange lagRange = new LagRange();
   public final BackTrack backTrack = new BackTrack();
   public final TntBlock tntBlock = new TntBlock();
   public final SilentMurder silentMurder = new SilentMurder();
   public final MoveHelper moveHelper = new MoveHelper();
   public final ProjectileAimBot projectileAimBot = new ProjectileAimBot();
   public final GommeMode gommeMode = new GommeMode();
   public final SmartClicking smartClicking = new SmartClicking();
   public final PulseBlink pulseBlink = new PulseBlink();
   public final AimBot aimBot = new AimBot();
   public final AimAssist aimAssist = new AimAssist();
   public final Range range = new Range();
   public final AutoRod autoRod = new AutoRod();
   public final AutoRodNew autoRodNew = new AutoRodNew();
   public final AutoWater autoWater = new AutoWater();
   public final AutoEagle autoEagle = new AutoEagle();
   public final MLGHelper mlgHelper = new MLGHelper();
   public final Refill refill = new Refill();
   public final PerfectHit perfectHit = new PerfectHit();
   public final AutoClicker autoClicker = new AutoClicker();
   public final InventoryClicker inventoryClicker = new InventoryClicker();
   public final ThrowPots throwPots = new ThrowPots();
   public final AutoBlock autoBlock = new AutoBlock();
   public final ThrowRod throwRod = new ThrowRod();
   public final CustomClientColor customClientColor = new CustomClientColor();
   public final ArrayList arrayList = new ArrayList();
   public final ClickGui clickGui = new ClickGui();
   public final AttackEffects attackEffects = new AttackEffects();
   public final ESP esp = new ESP();
   public final StorageESP storageESP = new StorageESP();
   public final BlockAnimation blockAnimation = new BlockAnimation();
   public final FullBright fullBright = new FullBright();
   public final Protector protector = new Protector();
   public final NameTags nameTags = new NameTags();
   public final HUD hud = new HUD();
   public final Tracers tracers = new Tracers();
   public final ItemESP itemESP = new ItemESP();
   public final Scoreboard scoreboard = new Scoreboard();
   public final BlockESP blockESP = new BlockESP();
   public final BedPlates bedPlates = new BedPlates();
   public final Barriers barriers = new Barriers();
   public final Line line = new Line();
   public final Ambiance ambiance = new Ambiance();
   public final Crosshair crosshair = new Crosshair();
   public final ArrowHitboxes arrowHitboxes = new ArrowHitboxes();
   public final Trajectories trajectories = new Trajectories();
   public final Projectiles projectiles = new Projectiles();
   public final CustomGlint customGlint = new CustomGlint();
   public final CustomItemPos customItemPos = new CustomItemPos();
   public final OldNotification oldNotification = new OldNotification();
   public final Notifications notifications = new Notifications();
   public final EntityColor entityColor = new EntityColor();
   public final Chams chams = new Chams();
   public final LegacyAnimations legacyAnimations = new LegacyAnimations();
   public final BlockOverlay blockOverlay = new BlockOverlay();
   public final Coordinates coordinates = new Coordinates();
   public final CustomHurtCam customHurtCam = new CustomHurtCam();
   public final CustomName customName = new CustomName();
   public final AntiInvisibles antiInvisibles = new AntiInvisibles();
   public final FovArrows fovArrows = new FovArrows();
   public final KeyStrokes keyStrokes = new KeyStrokes();
   public final ItemPhysics itemPhysics = new ItemPhysics();
   public final AntiBlind antiBlind = new AntiBlind();
   public final InvisMode invisMode = new InvisMode();
   public final TargetHud targetHud = new TargetHud();
   public final CustomSkin customSkin = new CustomSkin();
   public final CustomCape customCape = new CustomCape();
   public final CustomCamera customCamera = new CustomCamera();
   public final TabList tabList = new TabList();
   public final Chat chat = new Chat();
   public final AntiStrike antiStrike = new AntiStrike();
   public final NoArmorOverlay noArmorOverlay = new NoArmorOverlay();
   public final Model model = new Model();
   public final PotionHUD potionHUD = new PotionHUD();
   public final Particle particle = new Particle();
   public final CustomZoom customZoom = new CustomZoom();
   public final MoveCircles moveCircles = new MoveCircles();
   public final CenteredPotionInventory centeredPotionInventory = new CenteredPotionInventory();
   public final TntESP tntESP = new TntESP();
   public final Child child = new Child();
   public final FovModifier fovModifier = new FovModifier();
   public final TargetESP targetESP = new TargetESP();
   public final ChinaHat chinaHat = new ChinaHat();
   public final M2DItems m2DItems = new M2DItems();
   public final Hotbar hotbar = new Hotbar();
   public final Emojify emojify = new Emojify();
   public final BlockTraceESP blockTraceESP = new BlockTraceESP();
   public final GoldSpawnTimer goldSpawnTimer = new GoldSpawnTimer();
   public final NoBob noBob = new NoBob();
   public final NoBlockParticles noBlockParticles = new NoBlockParticles();
   public final KillEffects killEffects = new KillEffects();
   public final CameraNoClip cameraNoClip = new CameraNoClip();
   public final Freelook freelook = new Freelook();
   public final BrightPlayers brightPlayers = new BrightPlayers();
   public final MoreSwing moreSwing = new MoreSwing();
   public final AspectRatio aspectRatio = new AspectRatio();
   public final CustomFireHeight customFireHeight = new CustomFireHeight();
   public final DebugInformation debugInformation = new DebugInformation();
   public final BreakIndicator breakIndicator = new BreakIndicator();
   public final SwingAnimation swingAnimation = new SwingAnimation();
   public final ModelRenderer modelRenderer = new ModelRenderer();
   public final ChunkAnimator chunkAnimator = new ChunkAnimator();
   public final ServerPinger serverPinger = new ServerPinger();
   public final Cosmetics cosmetics = new Cosmetics();
   public final MiniMap miniMap = new MiniMap();
   public final CustomGuiBGColor customGuiBGColor = new CustomGuiBGColor();
   public final Pathfinder pathfinder = new Pathfinder();
   public final XRay xRay = new XRay();
   public final ArmorStatus armorStatus = new ArmorStatus();
   public final SkeletonESP skeletonESP = new SkeletonESP();
   public final HealthDisplay healthDisplay = new HealthDisplay();
   public final BlockMarker blockMarker = new BlockMarker();
   public final NoPotionParticles noPotionParticles = new NoPotionParticles();
   public final Sprint sprint = new Sprint();
   public final Jesus jesus = new Jesus();
   public final NoSlow noSlow = new NoSlow();
   public final Speed speed = new Speed();
   public final Timer timer = new Timer();
   public final Strafe strafe = new Strafe();
   public final Blink blink = new Blink();
   public final Fly fly = new Fly();
   public final BugUp bugUp = new BugUp();
   public final TargetStrafe targetStrafe = new TargetStrafe();
   public final FastLadder fastLadder = new FastLadder();
   public final Spider spider = new Spider();
   public final NoWeb noWeb = new NoWeb();
   public final Booster booster = new Booster();
   public final Step step = new Step();
   public final LongJump longJump = new LongJump();
   public final VClip vClip = new VClip();
   public final SafeWalk safeWalk = new SafeWalk();
   public final HighJump highJump = new HighJump();
   public final Parkour parkour = new Parkour();
   public final FreeCam freeCam = new FreeCam();
   public final Sneak sneak = new Sneak();
   public final NoJumpDelay noJumpDelay = new NoJumpDelay();
   public final AutoJump autoJump = new AutoJump();
   public final Clip clip = new Clip();
   public final SaveMoveKeys saveMoveKeys = new SaveMoveKeys();
   public final MotionModifier motionModifier = new MotionModifier();
   public final ExplosionModifier explosionModifier = new ExplosionModifier();
   public final HeadHitter headHitter = new HeadHitter();
   public final ArrowDodger arrowDodger = new ArrowDodger();
   public final MovementRecorder movementRecorder = new MovementRecorder();
   public final SnapTap snapTap = new SnapTap();
   public final FastStop fastStop = new FastStop();
   public final NoFall noFall = new NoFall();
   public final ChestStealer chestStealer = new ChestStealer();
   public final GuiMove guiMove = new GuiMove();
   public final AutoTool autoTool = new AutoTool();
   public final Teleport teleport = new Teleport();
   public final Phase phase = new Phase();
   public final Regen regen = new Regen();
   public final NoRotationSet noRotationSet = new NoRotationSet();
   public final AirStuck airStuck = new AirStuck();
   public final ChestAura chestAura = new ChestAura();
   public final FastUse fastUse = new FastUse();
   public final AntiCactus antiCactus = new AntiCactus();
   public final AntiFire antiFire = new AntiFire();
   public final AutoRespawn autoRespawn = new AutoRespawn();
   public final AutoEnderPearl autoEnderPearl = new AutoEnderPearl();
   public final ReverseAutoArmor reverseAutoArmor = new ReverseAutoArmor();
   public final Crafter crafter = new Crafter();
   public final SelfDamage selfDamage = new SelfDamage();
   public final InvManager invManager = new InvManager();
   public final NoScreenClosing noScreenClosing = new NoScreenClosing();
   public final AutoEat autoEat = new AutoEat();
   public final AutoExtinguish autoExtinguish = new AutoExtinguish();
   public final Xcarry xcarry = new Xcarry();
   public final CombatPearl combatPearl = new CombatPearl();
   public final AntiHunger antiHunger = new AntiHunger();
   public final Stealer stealer = new Stealer();
   public final AutoUse autoUse = new AutoUse();
   public final QuickTurn quickTurn = new QuickTurn();
   public final FastBreak fastBreak = new FastBreak();
   public final Fucker fucker = new Fucker();
   public final FastPlace fastPlace = new FastPlace();
   public final Scaffold scaffold = new Scaffold();
   public final NoMiningTrace noMiningTrace = new NoMiningTrace();
   public final NoPlaceDelay noPlaceDelay = new NoPlaceDelay();
   public final SmartRaytrace smartRaytrace = new SmartRaytrace();
   public final Radio radio = new Radio();
   public final MidClick midClick = new MidClick();
   public final AutoPlay autoPlay = new AutoPlay();
   public final AutoRegister autoRegister = new AutoRegister();
   public final Fixes fixes = new Fixes();
   public final AutoWalk autoWalk = new AutoWalk();
   public final Debug debug = new Debug();
   public final StaffDetector staffDetector = new StaffDetector();
   public final FlagDetector flagDetector = new FlagDetector();
   public final ClientAntiCheat clientAntiCheat = new ClientAntiCheat();
   public final AutoDisable autoDisable = new AutoDisable();
   public final AntiAchievement antiAchievement = new AntiAchievement();
   public final TimeManipulation timeManipulation = new TimeManipulation();
   public final AntiAFK antiAFK = new AntiAFK();
   public final ExploitFixer exploitFixer = new ExploitFixer();
   public final PacketHandler packetHandler = new PacketHandler();
   public final Disabler disabler = new Disabler();
   public final AutoLeave autoLeave = new AutoLeave();
   public final Panic panic = new Panic();
   public final NoDiscordRPC noDiscordRPC = new NoDiscordRPC();
   public final ClientSpoofer clientSpoofer = new ClientSpoofer();
   public final Ping ping = new Ping();
   public final FakeGamemode fakeGamemode = new FakeGamemode();
   public final MurdererFinder murdererFinder = new MurdererFinder();
   public final RotationHandler rotationHandler = new RotationHandler();
   public final ClientSettings clientSettings = new ClientSettings();
   public final RotationRecorder rotationRecorder = new RotationRecorder();
   public final CombatRotationTracker combatRotationTracker = new CombatRotationTracker();
   public final RotationRenderer rotationRenderer = new RotationRenderer();
   public final RawMouseInput rawMouseInput = new RawMouseInput();
   public final BeverageNotify beverageNotify = new BeverageNotify();
   public final EnderPearlNotify enderPearlNotify = new EnderPearlNotify();
   public final ProtocolVersion protocolVersion = new ProtocolVersion();
   public final Baritone baritone = new Baritone();
   public final PortalScreens portalScreens = new PortalScreens();
   public final AutoReconnect autoReconnect = new AutoReconnect();
   private final FlyDebug flyDebug = null;
   public final AutoJumpAndRun autoJumpAndRun = new AutoJumpAndRun();
   public final PartySpammer partySpammer = new PartySpammer();
   public final ShuffleMode shuffleMode = new ShuffleMode();
   public final AutoReport autoReport = new AutoReport();
   public final SpinBot spinBot = new SpinBot();
   public final KillMessage killMessage = new KillMessage();
   public final FriendFinder friendFinder = new FriendFinder();
   public final Lag lag = new Lag();
   public final Spammer spammer = new Spammer();
   public final MLG mlg = new MLG();
   public final DeathCommand deathCommand = new DeathCommand();
   public final Hotkeys hotkeys = new Hotkeys();
   public final SkinDerp skinDerp = new SkinDerp();

   public ModuleManager() {
      for (Module module : this.getModules()) {
         java.util.ArrayList list = new java.util.ArrayList();

         for (Object obj : module.getSettings()) {
            String name = ((Setting)obj).getName();
            if (!list.contains(name)) {
               list.add(name);
            } else {
               System.err.println("DoubledNamedModule! ModuleName: " + module.getModuleName() + "; SettingName: " + name);
               System.exit(0);
            }
         }
      }

      this.setSortedModules(new CopyOnWriteArrayList(this.getModules()));
   }

   public void initModules() {
      for (Object obj : this.getModules()) {
         ((Module)obj).onClientInit();
      }
   }

   public List<Module> getModulesByCategory(Categorys categorys) {
      return categorys.getModules();
   }

   public CopyOnWriteArrayList<Module> getModules() {
      return ClientManagers.moduleRegistry.getModules();
   }

   public Module getModuleByName(String str) {
      for (Object obj : ClientManagers.moduleRegistry.getModules()) {
         Module module = (Module)obj;
         if (module.getName().equalsIgnoreCase(str)) {
            return module;
         }
      }

      return null;
   }

   public void setModules(CopyOnWriteArrayList copyOnWriteArrayList) {
      ClientManagers.moduleRegistry.setModules(copyOnWriteArrayList);
   }

   public CopyOnWriteArrayList<Module> getSortedModules() {
      return ClientManagers.moduleRegistry.getSortedModules();
   }

   public void setSortedModules(CopyOnWriteArrayList copyOnWriteArrayList) {
      ClientManagers.moduleRegistry.setSortedModules(copyOnWriteArrayList);
   }

   public void sortModules() {
      if (!Minecraft.m_20213497().m_33616981()) {
         PacketUtilsStatics.runOnMainThreadImmediate(() -> sortModulesOnMainThread());
      } else {
         for (Object obj : ClientManagers.moduleRegistry.getSortedModules()) {
            ((Module)obj).updateDisplayDimensions();
         }

         ClientManagers.moduleRegistry.getSortedModules().sort((obj2, obj3) -> ((Module)obj2).compareDisplayOrder((Module)obj3));
      }
   }

   private static void sortModulesOnMainThread() {
      Iterator it = ClientManagers.moduleRegistry.getSortedModules().iterator();

      while (it.hasNext()) {
         ((Module)it.next()).updateDisplayDimensions();
      }

      ClientManagers.moduleRegistry.getSortedModules().sort((obj, obj2) -> ((Module)obj).compareDisplayOrder((Module)obj2));
   }
}
