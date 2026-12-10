package sw.entities.part;

import arc.*;
import arc.graphics.*;
import arc.graphics.g2d.*;
import arc.math.*;
import arc.util.*;
import mindustry.gen.*;
import mindustry.type.*;

public class LinearEngine extends UnitType.UnitEngine {
	private static final Rand rand = new Rand();

	public float minLength;
	public float maxLength;

	public int minParticles = 2;
	public int maxParticles = 5;
	public Interp particleProgress = Interp.linear;
	public float particleIncreaseSpeed = 2;
	public float particleStroke = 1f;
	public float particleTime = 30f;
	public float particleLength = 4f;

	public LinearEngine(float x, float y, float width, float minLength, float maxLength, float rotation) {
		super(x, y, width, rotation);
		this.minLength = minLength;
		this.maxLength = maxLength;
	}

	public LinearEngine() {
	}

	@Override
	public void draw(Unit unit) {
		UnitType type = unit.type;

		float engineX = unit.x + Angles.trnsx(unit.rotation - 90f, x, y);
		float engineY = unit.y + Angles.trnsy(unit.rotation - 90f, x, y);

		float scale = type.useEngineElevation ? unit.elevation : 1f;

		Color color = this.color != null ? this.color : type.engineColor == null ? unit.team.color : type.engineColor;
		Tmp.c1.set(color).a(0f);

		Tmp.v1.trns(unit.rotation - 90f + rotation, 0f, radius / 2f).add(engineX, engineY);
		Tmp.v2.trns(unit.rotation - 90f + rotation, 0f, -radius / 2f).add(engineX, engineY);
		Tmp.v3.trns(unit.rotation - 90f + rotation, Mathf.lerp(minLength, maxLength, Mathf.absin(Time.time, 2f, radius / 4f)) * scale, -radius / 2f).add(engineX, engineY);
		Tmp.v4.trns(unit.rotation - 90f + rotation, Mathf.lerp(minLength, maxLength, Mathf.absin(Time.time, 2f, radius / 4f)) * scale, radius / 2f).add(engineX, engineY);
		Draw.quad(
			Core.atlas.white(),
			Tmp.v1.x, Tmp.v1.y, color.toFloatBits(),
			Tmp.v2.x, Tmp.v2.y, color.toFloatBits(),
			Tmp.v3.x, Tmp.v3.y, Tmp.c1.toFloatBits(),
			Tmp.v4.x, Tmp.v4.y, Tmp.c1.toFloatBits()
		);

		rand.setSeed(unit.id + unit.type.engines.indexOf(this));
		Draw.color(Tmp.c1.a(1f).mul(1.5f));
		for (int i = 0; i < maxParticles; i++) {
			float widthOffset = rand.range((radius - particleStroke) / 2f);
			float lengthOffset = (rand.random(particleTime) + Time.time) % particleTime;

			// shut up intellij, this is correct
			Tmp.v1.trns(unit.rotation - 90f + rotation, particleProgress.apply(lengthOffset / particleTime) * maxLength, widthOffset).add(engineX, engineY);

			Draw.alpha(Mathf.clamp(Mathf.lerp(minParticles, maxParticles, unit.vel.len() / particleIncreaseSpeed) - i));
			Lines.lineAngle(Tmp.v1.x, Tmp.v1.y, unit.rotation - 90f + rotation, Mathf.slope(lengthOffset / particleTime) * particleLength, false);
		}
	}
}
