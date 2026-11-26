package sw.world.draw;

import arc.graphics.g2d.*;
import arc.struct.*;
import mindustry.gen.*;
import mindustry.graphics.*;
import mindustry.world.*;
import mindustry.world.blocks.defense.turrets.*;
import mindustry.world.draw.*;
import sw.world.interfaces.*;

public class DrawSWTurret extends DrawTurret {
	public DrawSWTurret(String basePrefix) {
		super(basePrefix);
	}
	public DrawSWTurret() {
		super();
	}

	@Override
	public void draw(Building build) {
		Turret turret = (Turret)build.block;
		Turret.TurretBuild tb = (Turret.TurretBuild)build;

		Draw.rect(base, build.x, build.y);
		Draw.color();

		Draw.z(shadowLayer);

		Drawf.shadow(preview, build.x + tb.recoilOffset.x - turret.elevation, build.y + tb.recoilOffset.y - turret.elevation, tb.drawrot());

		Draw.z(turretLayer);

		drawTurret(turret, tb);
		drawHeat(turret, tb);

		if(parts.size > 0){
			if(outline.found()){
				//draw outline under everything when parts are involved
				Draw.z(turretLayer - 0.01f);
				Draw.rect(outline, build.x + tb.recoilOffset.x, build.y + tb.recoilOffset.y, tb.drawrot());
				Draw.z(turretLayer);
			}

			float progress = tb.progress();

			//TODO no smooth reload
			DrawParts.BlockParams params = (DrawParts.BlockParams) DrawParts.params.set(build.warmup(), 1f - progress, 1f - progress, tb.heat, tb.curRecoil, tb.charge, tb.x + tb.recoilOffset.x, tb.y + tb.recoilOffset.y, tb.rotation);

			params.warmup = build.warmup();
			params.progress = build.progress();
			params.totalProgress = build.totalProgress();
			params.efficiency = build.efficiency;

			params.spin = build instanceof HasSpin spin && spin.spin() != null ? spin.getRotation() : 0f;
			params.ratio = build instanceof HasSpin spin && spin.spin() != null ? spin.getRatio() : 1f;
			params.speed = build instanceof HasSpin spin && spin.spin() != null ? spin.getSpeed() : 1f;

			for(var part : parts){
				params.setRecoil(part.recoilIndex >= 0 && tb.curRecoils != null ? tb.curRecoils[part.recoilIndex] : tb.curRecoil);
				part.draw(params);
			}
		}
	}

	@Override public void getRegionsToOutline(Block block, Seq<TextureRegion> out) {}
}
