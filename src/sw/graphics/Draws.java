package sw.graphics;

import arc.graphics.*;
import arc.graphics.g2d.*;
import arc.math.*;
import arc.math.geom.*;
import arc.util.*;

public class Draws {
	public static final Color paletteLight = new Color();
	public static final Color paletteMedium = new Color();
	public static final Color paletteDark = new Color();

	public static void chainBelt(float x, float y, float x2, float y2, float radius, float radius2, float rollerSpacing, float spin) {
		float angle = Angles.angle(x, y, x2, y2);
		float dst = Tmp.v1.trns(angle + 90f, radius).add(x, y).dst(Tmp.v2.trns(angle + 90f, radius2).add(x2, y2));
		float rad = Mathf.PI * radius;
		float rad2 = Mathf.PI * radius2;

		var mxcol = Draw.getMixColor();

		float stroke = Lines.getStroke();

		Lines.stroke(stroke * 3, Tmp.c1.set(paletteMedium).lerp(mxcol, mxcol.a));
		Lines.arc(x, y, radius, 0.52f, angle + 90);
		Lines.arc(x2, y2, radius2, 0.52f, angle - 90);
		for(int i : Mathf.signs) {
			Lines.line(
				x + Angles.trnsx(angle + 3 + 90 * i, radius),
				y + Angles.trnsy(angle + 3 + 90 * i, radius),
				x2 + Angles.trnsx(angle + 3 + 90 * i, radius2),
				y2 + Angles.trnsy(angle + 3 + 90 * i, radius2),
				false
			);
		}

		Lines.stroke(stroke, Tmp.c1.set(paletteDark).lerp(mxcol, mxcol.a));
		Lines.arc(x, y, radius, 0.52f, angle + 90);
		Lines.arc(x2, y2, radius2, 0.52f, angle - 90);
		for(int i : Mathf.signs) {
			Lines.line(
				x + Angles.trnsx(angle + 1 + 90 * i, radius),
				y + Angles.trnsy(angle + 1 + 90 * i, radius),
				x2 + Angles.trnsx(angle + 1 + 90 * i, radius2),
				y2 + Angles.trnsy(angle + 1 + 90 * i, radius2),
				false
			);
		}

		float maxLen = 2 * dst + rad + rad2;
		int divisions = Mathf.floor(maxLen/rollerSpacing);

		Draw.color(Tmp.c1.set(paletteLight).lerp(Color.white, mxcol.a));
		for(int i = 0; i < divisions; i++) {
			float num = Mathf.mod(spin + maxLen/divisions * i, maxLen);

			Vec2 res = Tmp.v1.setZero();

			if (num <= rad) {
				res = Tmp.v1.trns(angle + 90f + num/rad * 180f, radius).add(x, y);
			}
			if (num > rad && num <= rad + dst) {
				res = Tmp.v1.set(
					x + Angles.trnsx(angle + 1f - 90f, radius),
					y + Angles.trnsy(angle + 1f - 90f, radius)
				).lerp(
					x2 + Angles.trnsx(angle + 1f - 90f, radius2),
					y2 + Angles.trnsy(angle + 1f - 90f, radius2),
					(num - rad)/dst
				);
			}

			if (num > rad + dst && num <= rad + rad2 + dst) {
				res = Tmp.v1.trns(angle - 90f + (num - (rad + dst))/rad2 * 180, radius2).add(x2, y2);
			}
			if (num > rad + rad2 + dst && num <= maxLen) {
				res = Tmp.v1.set(
					x2 + Angles.trnsx(angle + 1f + 90f, radius2),
					y2 + Angles.trnsy(angle + 1f + 90f, radius2)
				).lerp(
					x + Angles.trnsx(angle + 1f + 90f, radius),
					y + Angles.trnsy(angle + 1f + 90f, radius),
					(num - (rad + rad2 + dst))/dst
				);
			}
			Fill.circle(res.x, res.y, stroke);
		}

		Draw.reset();
		Draw.mixcol(mxcol, mxcol.a);
	}

	public static void palette() {
		palette(Color.clear, Color.clear, Color.clear);
	}
	public static void palette(Color light, Color medium, Color dark) {
		paletteLight.set(light);
		paletteMedium.set(medium);
		paletteDark.set(dark);
	}

	public static void regionCylinder(TextureRegion[] regions, float x, float y, float width, float height, float angle, float rotation, boolean circular) {
		int sides = regions.length;
		for (int i = 0; i < sides; i++) {
			float mod1 = Mathf.mod(angle + 360f/regions.length * i, 360f);
			float mod2 = Mathf.mod(angle + 360f/regions.length * (i + 1), 360f);

			float cos1 = Mathf.cos(Mathf.degreesToRadians * mod1, 1f, 1f);
			float cos2 = Mathf.cos(Mathf.degreesToRadians * mod2, 1f, 1);
			float cos3 = Mathf.cos(Mathf.degreesToRadians * (angle + 360f/regions.length * (i + 0.5f)), 1, 1);

			
			if (cos3 > 0f) {
				Tmp.c1.set(paletteMedium).lerp(paletteLight, Mathf.clamp(cos3));
			} else {
				Tmp.c1.set(paletteDark).lerp(paletteMedium, Mathf.clamp(cos3 + 1f));
			}

			if (circular) {
				if (mod1 > 180) cos1 = 1f;
				if (mod2 > 180) cos2 = -1f;
			}

			Draw.mixcol(Tmp.c1, Tmp.c1.a);

			if ((cos1 - cos2 >= 0 && !circular) || (!(mod1 >= 180 && mod2 >= 180) && circular)) {
				Tmp.v1.trns(rotation, 0f, height * (cos1 + cos2)/4f);
				Draw.rect(regions[i], x + Tmp.v1.x, y + Tmp.v1.y, width, height * (cos1 - cos2)/2f, rotation);
			}
		}
	}
//	public static void polyCylinder(int sides, float x, float y, float width, float height, float angle, float rotation, boolean circular) {
//		for (int i = 0; i < sides; i++) {
//			float mod1 = Mathf.mod(angle + 360f/sides * i, 360f);
//			float mod2 = Mathf.mod(angle + 360f/sides * (i + 1), 360f);
//
//			float cos1 = Mathf.sin(Mathf.degreesToRadians * mod1, 1f, 1f);
//			float cos2 = Mathf.sin(Mathf.degreesToRadians * mod2, 1f, 1);
//			float cos3 = Mathf.sin(Mathf.degreesToRadians * (angle + 360f/sides * (i + 0.5f)), 1, 1);
//
//			if (cos3 > 0f) {
//				Tmp.c1.set(paletteMedium).lerp(paletteLight, Mathf.clamp(cos3));
//			} else {
//				Tmp.c1.set(paletteDark).lerp(paletteMedium, Mathf.clamp(cos3 + 1f));
//			}
//
//			if (circular) {
//				if (mod1 > 180) cos1 = 1f;
//				if (mod2 > 180) cos2 = -1f;
//			}
//
//			Draw.color(Tmp.c1, Tmp.c1.a);
//
//			if ((cos1 - cos2 >= 0 && !circular) || (!(mod1 >= 180 && mod2 >= 180) && circular)) {
//				Tmp.v1.trns(rotation, 0f, height * (cos1 + cos2)/4f);
//				Fill.rect(x + Tmp.v1.x, y + Tmp.v1.y, width, height/2f * (cos1 - cos2)/2f, rotation);
//			}
//		}
//	}

}
