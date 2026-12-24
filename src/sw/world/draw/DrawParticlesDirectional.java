package sw.world.draw;

import arc.graphics.*;
import arc.graphics.g2d.*;
import arc.math.*;
import mindustry.gen.*;
import mindustry.world.*;
import mindustry.world.draw.*;

public class DrawParticlesDirectional extends DrawBlock {
	public int seedOffset = 0;

	public float x, y;
	public float width = 7f, height = -1;
	public float rotation;

	public int particles = 10;
	public float particleSize = 3;
	public float particleTime = 60f;
	public float particleRotation;
	public Interp particleMoveInterp = Interp.linear;
	public Interp particleSizeInterp = Interp.slope;

	public Interp opacityInterp = Interp.reverse;

	public Color color = Color.white;
	public Blending blending = Blending.normal;

	public int sides = -1;

	public float layer = -1;

	@Override
	public void draw(Building build) {
		if(build.warmup() > 0f) {
			float z = Draw.z();
			if (layer > 0) Draw.z(layer);

			rand.setSeed(build.id + seedOffset);

			Draw.blend(blending);
			Draw.color(color);

			float base = build.totalProgress() / particleTime;
			for(int i = 0; i < particles; i++) {
				float fin = (rand.random(2f) + base) % 1f;
				float fout = 1f - fin;
				float angle = build.rotdeg() + rotation;
				float len = width * particleMoveInterp.apply(fout);
				float offsetY = rand.range(height / 2f);

				Draw.alpha(color.a * build.warmup() * opacityInterp.apply(fin));
				if (sides > 0) {
					Fill.poly(
						build.x + Angles.trnsx(angle, x - width / 2f + len, y + offsetY),
						build.y + Angles.trnsy(angle, x - width / 2f + len, y + offsetY),
						sides,
						particleSize * particleSizeInterp.apply(fin) * build.warmup(),
						particleRotation
					);
				} else {
					Fill.circle(
						build.x + Angles.trnsx(angle, x - width / 2f + len, y + offsetY),
						build.y + Angles.trnsy(angle, x - width / 2f + len, y + offsetY),
						particleSize * particleSizeInterp.apply(fin) * build.warmup()
					);
				}
			}
			Draw.z(z);
		}

		Draw.blend();
		Draw.reset();
	}

	@Override
	public void load(Block block) {
		if (height < 0) height = width;
	}
}
