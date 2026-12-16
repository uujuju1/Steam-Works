package sw.world.blocks.defense;

import arc.graphics.*;
import arc.graphics.g2d.*;
import arc.math.*;
import arc.scene.ui.layout.*;
import arc.struct.*;
import arc.util.*;
import arc.util.io.*;
import mindustry.*;
import mindustry.content.*;
import mindustry.entities.*;
import mindustry.entities.units.*;
import mindustry.gen.*;
import mindustry.graphics.*;
import mindustry.ui.*;
import mindustry.world.draw.*;
import sw.ui.*;
import sw.world.*;

import static mindustry.Vars.*;

public class ForceField extends GenericSpinBlock {
	public DrawBlock drawer = new DrawDefault();

	public float warmupSpeed = 0.014f;
	public Color shieldColor = Pal.lancerLaser;
	public float unitBounceStrength = 4f;
	public float bulletDrag = 0.4f;

	public ForceField(String name) {
		super(name);
		update = solid = true;
		rebuildable = false;
		allowedInPayloads = false;
		configurable = true;
		clipSize = 800;

		config(Float.class, (ForceFieldBuild build, Float radius) -> build.radius = radius);
	}

	@Override
	public void drawPlanRegion(BuildPlan plan, Eachable<BuildPlan> list) {
		if (spinConfig != null) spinConfig.drawPlace(this, plan.x, plan.y, plan.rotation, true);
		drawer.drawPlan(this, plan, list);
	}

	@Override
	public void drawPlanConfigTop(BuildPlan plan, Eachable<BuildPlan> list) {
		drawer.drawPlan(this, plan, list);
	}

	@Override
	public void getRegionsToOutline(Seq<TextureRegion> out) {
		drawer.getRegionsToOutline(this, out);
	}

	@Override
	public TextureRegion[] icons(){
		return drawer.finalIcons(this);
	}

	@Override
	public void load() {
		super.load();
		drawer.load(this);
	}

	public class ForceFieldBuild extends GenericSpinBuild {
		public float radius = 10f;

		public float warmup;

		@Override
		public void buildConfiguration(Table cont) {
			cont.table(Styles.black6, table -> {
				SWTables.buildFloatSlider(table, "@stat.range", this::configure, () -> radius);
			}).margin(10f);
		}

		@Override public Object config() {
			return radius;
		}

		@Override public void draw() {
			drawer.draw(this);

			Draw.z(Layer.shields);

			Draw.color(shieldColor == null ? team.color : shieldColor);

			if(renderer.animateShields) {
				Fill.poly(x, y, Lines.circleVertices(radius * warmup), radius * warmup);
			} else {
				Lines.stroke(1.5f);
				Draw.alpha(0.09f);
				Fill.poly(x, y, Lines.circleVertices(radius * warmup), radius * warmup);
				Draw.alpha(1f);
				Lines.circle(x, y, radius * warmup);
				Draw.reset();
			}
		}
		@Override public void drawLight() {
			drawer.drawLight(this);
		}
		@Override
		public void drawSelect() {
			super.drawSelect();

			Drawf.dashCircle(x, y, radius * warmup, team.color);
		}

		public void handleBullet(Bullet b) {
			if (b.dst(this) < radius * warmup) {
				b.vel.scl(bulletDrag);
				b.team = team;
			}
		}

		public void handleUnit(Unit u) {
			Tmp.v1.set(u).sub(this);

			if (Tmp.v1.len() < radius * warmup) {
				if (Mathf.chanceDelta(0.1f)) Fx.circleColorSpark.at(u.x, u.y, shieldColor == null ? team.color : shieldColor);

				float baseDst = Tmp.v1.len();

				u.move(Tmp.v1.setLength(radius * warmup - baseDst + 1f));
				u.impulse(Tmp.v1.setLength(unitBounceStrength * u.mass()));
			}
		}

		@Override
		public void read(Reads read, byte revision) {
			super.read(read, revision);

			radius = read.f();

			warmup = read.f();
		}

		@Override public boolean shouldShowConfigure(Player player) {
			return buildVisibility.visible() || Vars.state.playtestingMap != null;
		}

		@Override
		public void updateTile() {
			if (efficiency > 0f) {
				warmup = Mathf.approachDelta(warmup, 1f, warmupSpeed);

				float rad = radius * warmup;

				Groups.bullet.intersect(x - rad, y - rad, rad * 2f, rad * 2f, this::handleBullet);
				Units.nearbyEnemies(team, x, y, rad, this::handleUnit);
			} else {
				warmup = Mathf.approachDelta(warmup, 0f, warmupSpeed);
			}
		}

		@Override
		public void write(Writes write) {
			super.write(write);

			write.f(radius);

			write.f(warmup);
		}
	}
}
