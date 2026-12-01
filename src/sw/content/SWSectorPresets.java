package sw.content;

import mindustry.gen.*;
import mindustry.type.*;
import mindustry.world.blocks.storage.*;
import mindustry.world.meta.*;
import sw.content.blocks.*;
import sw.gen.*;
import sw.type.*;

public class SWSectorPresets {
	public static SectorPreset
		bubbles,
		crevasse, theDelta, brokenCorridors, abandonedMaze,
		caustics, liveStorm, bayOfEmbers, cavern,
		flarePits, hangingGardens;

	public static void load() {
		crevasse = new PositionSectorPreset("crevasse", SWPlanets.wendi, 0) {{
			x = y = 0;
			width = height = 200;
			icon = () -> Icon.terrain;
			alwaysUnlocked = true;
			landMusic = SWMusics.chamadoDoVazio;

			rules = r -> r.winWave = 5;
			
			core = (CoreBlock) SWStorage.coreScaffold;
		}};
		theDelta = new PositionSectorPreset("the-delta", SWPlanets.wendi, 1) {{
			x = 300;
			y = 100;
			width = height = 200;
			icon = () -> Icon.effect;
			landMusic = SWMusics.asTerras;

			core = (CoreBlock) SWStorage.coreScaffold;
		}};
		liveStorm = new PositionSectorPreset("live-storm", SWPlanets.wendi, 2) {{
			x = 500;
			y = 200;
			width = height = 300;
			icon = () -> Icon.waves;

			landMusic = SWMusics.motorPerpetuo;

			rules = r -> r.winWave = 20;

			core = (CoreBlock) SWStorage.coreScaffold;

			launcher = (PositionSectorPreset) theDelta;
		}};
		abandonedMaze = new PositionSectorPreset("abandoned-maze", SWPlanets.wendi, 3) {{
			x = -100;
			y = 300;
			width = height = 200;
			icon = () -> Icon.terrain;

			landMusic = SWMusics.passadoEsquecido;
			
			rules = r -> r.waves = false;
			
			core = (CoreBlock) SWStorage.coreScaffold;
		}};
		cavern = new PositionSectorPreset("cavern", SWPlanets.wendi, 4) {{
			x = -400;
			y = 200;
			width = height = 300;
			icon = () -> Icon.modeSurvival;
			landMusic = SWMusics.lazaro;
			
			rules = r -> {
				r.cleanupDeadTeams = false;
				r.env = Env.terrestrial | Env.oxygen;
			};
			
			launcher = (PositionSectorPreset) abandonedMaze;
			core = (CoreBlock) SWStorage.coreMole;
		}};
		bayOfEmbers = new PositionSectorPreset("bay-of-embers", SWPlanets.wendi, 5) {{
			x = 600f;
			y = 500f;
			width = 600f;
			height = 300f;
			icon = () -> Icon.modeAttack;

			landMusic = SWMusics.pendaratanPertama;

			core = (CoreBlock) SWStorage.coreScaffold;
		}};
		brokenCorridors = new PositionSectorPreset("broken-corridors", SWPlanets.wendi, 6) {{
			x = -100;
			y = 600f;
			width = height = 200;
			icon = () -> Icon.production;

			landMusic = SWMusics.motorPerpetuo;

			rules = r -> r.winWave = 10;

			core = (CoreBlock) SWStorage.coreMole;
		}};
		caustics = new PositionSectorPreset("caustics", SWPlanets.wendi, 7) {{
			x = 200f;
			y = 300;
			width = height = 300;
			icon = () -> Icon.modeAttack;

			rules = r -> r.env = Env.terrestrial | Env.groundWater | Env.groundOil | Env.oxygen;

			landMusic = SWMusics.ouroEscuro;

			core = (CoreBlock) SWStorage.coreScaffold;
		}};
		bubbles = new PositionSectorPreset("bubbles", SWPlanets.wendi, 8) {{
			x = 100f;
			y = 500f;
			width = height = 100f;
			icon = () -> Icon.cloud;

			rules = r -> r.env = Env.terrestrial | Env.oxygen | SWEnv.gasPocket;

			landMusic = SWMusics.ignicao;

			launcher = (PositionSectorPreset) caustics;
			core = (CoreBlock) SWStorage.coreMole;
		}};
		flarePits = new PositionSectorPreset("flare-pits", SWPlanets.wendi, 9) {{
			x = 100f;
			y = 600f;
			width = height = 400;
			icon = () -> Icon.powerOld;

			rules = r -> {
				r.env = Env.terrestrial | Env.oxygen | Env.groundOil | Env.groundWater;
				r.worldProcessorPlayerLink = true;
			};

			landMusic = SWMusics.terlahirKembali;

			core = (CoreBlock) SWStorage.coreScaffold;
		}};

		hangingGardens = new PositionSectorPreset("hanging-gardens", SWPlanets.wendi, 10) {{
			x = -500f;
			y = 500f;
			width = height = 400;
			icon = () -> Icon.powerOld;

			rules = r -> {
				r.env = Env.terrestrial | Env.oxygen | Env.groundOil;
				r.worldProcessorPlayerLink = true;
			};

			landMusic = SWMusics.lazaro;

			core = (CoreBlock) SWStorage.coreMole;
		}};
	}
}
