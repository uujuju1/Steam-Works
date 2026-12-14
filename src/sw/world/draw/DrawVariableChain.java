package sw.world.draw;

import arc.graphics.*;
import arc.graphics.g2d.*;
import arc.math.*;
import mindustry.gen.*;
import mindustry.graphics.*;
import mindustry.world.draw.*;
import sw.graphics.*;
import sw.world.blocks.power.*;
import sw.world.blocks.power.ShaftTransmission.*;

public class DrawVariableChain extends DrawBlock {
	public float layer = -1;
	public float radiusMin = 3f;
	public float radiusMax = 3f;
	public float rollerSpacing = 2f;
	public float spacing = 8f;
	public float rotation = 0f;
	public float spinScl = 1f / 4f;
	public float stroke = 0.5f;
	public int points = 5;
	public Color outlineColor = Pal.darkestMetal;
	public Color inColor = Pal.darkestMetal.cpy().mul(0.5f);
	public Color boltColor = Pal.darkestMetal.cpy().mul(1.5f);
	public Color circleColor = Color.valueOf("BAA697");

	@Override
	public void draw(Building build) {
		ShaftTransmissionBuild transmission = getBuild(build);

		float z = Draw.z();
		if (layer > 0) Draw.z(layer);

		float progress;
		if (transmission.currentRatioScale < 1) {
			progress = ((ShaftTransmission) transmission.block).multiplier - 1f / transmission.currentRatioScale;
		} else progress = transmission.currentRatioScale + 10;

		progress /= ((ShaftTransmission) transmission.block).multiplier * 2f;

		float spin = transmission.getRotation() * spinScl;

		float offsetX = Angles.trnsx(rotation, spacing), offsetY = Angles.trnsy(rotation, spacing);
		float curRadiusMin = Mathf.lerp(radiusMin, radiusMax, progress);
		float curRadiusMax = Mathf.lerp(radiusMax, radiusMin, progress);

		Draws.palette(boltColor, outlineColor, inColor);
		Draws.chainBelt(
			build.x + offsetX, build.y + offsetY,
			build.x - offsetX, build.y - offsetY,
			curRadiusMin, curRadiusMax,
			rollerSpacing,
			spin
		);

		float map = Mathf.map(
			Mathf.mod(spin, Mathf.PI * curRadiusMin * 2),
			0f, Mathf.PI * curRadiusMin * 2f,
			0, 360f
		);
		float map2 = Mathf.map(
			Mathf.mod(spin, Mathf.PI * curRadiusMax * 2),
			0f, Mathf.PI * curRadiusMax * 2f,
			0, 360f
		);

		Draw.color(circleColor);
		Fill.circle(build.x + offsetX, build.y + offsetY, curRadiusMin);
		Fill.circle(build.x - offsetX, build.y - offsetY, curRadiusMax);
		Draw.color(circleColor.cpy().mul(0.75f));
		for (int i = 0; i < points; i++) {
			Drawf.tri(build.x + offsetX, build.y + offsetY, curRadiusMin / 2f, curRadiusMin / 1.25f, map + 360f / points * i);
			Drawf.tri(build.x - offsetX, build.y - offsetY, curRadiusMax / 2f, curRadiusMax / 1.25f, map2 + 360f / points * i);
		}
		Draw.color(circleColor.cpy().mul(0.5f));
		Fill.circle(build.x + offsetX, build.y + offsetY, curRadiusMin / 2f);
		Fill.circle(build.x - offsetX, build.y - offsetY, curRadiusMax / 2f);

		Draw.z(z);
	}

	public ShaftTransmissionBuild getBuild(Building build) {
		if (build instanceof ShaftTransmissionBuild transmission) return transmission;
		throw new IllegalStateException("Use a different drawer. This is for a ShaftTranmissionBuild and not for " + build.getClass());
	}
}
