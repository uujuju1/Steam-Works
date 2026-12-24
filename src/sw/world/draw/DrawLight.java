package sw.world.draw;

import arc.graphics.*;
import arc.util.*;
import mindustry.gen.*;
import mindustry.graphics.*;
import mindustry.world.*;
import mindustry.world.draw.*;

public class DrawLight extends DrawBlock {
	public Color lightColor;
	public float lightRadius;

	public float length = -1f;
	public float rotation;

	public DrawLight(Color lightColor, float lightRadius) {
		this.lightColor = lightColor;
		this.lightRadius = lightRadius;
	}

	@Override
	public void drawLight(Building build) {
		if (length > 0) {
			Tmp.v1.trns(rotation + build.rotdeg(), length).add(build);
			Drawf.light(build.x, build.y, Tmp.v1.x, Tmp.v1.y, lightRadius * 2f * build.warmup(), build.block.lightColor, build.block.lightColor.a);
		} else {
			Drawf.light(build.x, build.y, build.block.lightRadius * build.warmup(), build.block.lightColor, build.block.lightColor.a);
		}
	}

	@Override
	public void load(Block block) {
		super.load(block);

		block.emitLight = true;
		block.lightColor = lightColor;
		block.lightRadius = lightRadius;
		block.updateClipRadius(lightRadius);
	}
}
