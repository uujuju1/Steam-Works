package sw.content.blocks;

import arc.graphics.*;
import arc.math.*;
import arc.math.geom.*;
import mindustry.content.*;
import mindustry.entities.effect.*;
import mindustry.entities.part.*;
import mindustry.gen.*;
import mindustry.graphics.*;
import mindustry.type.*;
import mindustry.world.*;
import mindustry.world.blocks.defense.*;
import mindustry.world.draw.*;
import mindustry.world.meta.*;
import sw.ai.*;
import sw.content.*;
import sw.graphics.*;
import sw.type.*;
import sw.world.blocks.defense.*;
import sw.world.blocks.power.*;
import sw.world.blocks.units.*;
import sw.world.consumers.*;
import sw.world.draw.*;
import sw.world.meta.*;

import static mindustry.type.ItemStack.*;

public class SWDefense {
	public static Block
		repairStation,
		grindLamp, lavaLamp, lamparine,
		phantomStation, repairer,
		forceField,
		ironWall, ironWallLarge, bloomWall, bloomWallLarge,
		thoriumClump;

	public static void load() {
		//region projectors
		repairStation = new PartialRegenProjector("repair-station") {{
			requirements(Category.effect, with(
				SWItems.iron, 30,
				SWItems.aluminium, 50,
				Items.silicon, 25,
				Items.graphite, 35
			));

			size = 2;
			rotate = true;
			drawArrow = false;

			radius = 20f * 8f;

			regenAmount = 10f;
			regenPercentage = 0.01f;

			healEffect = SWFx.healEmber;

			consumeItem(SWItems.verdigris, 1);
			consume(new ConsumeSpin() {{
				minSpeed = 5f / 10f;
				maxSpeed = 15f / 10f;

				efficiencyScale = Interp.one;
			}});

			drawer = new DrawMulti(
				new DrawRegion() {{
					name = "sw-bottom-2-flat";
				}},
				new DrawArcSmelt() {{
					flameColor = Pal.missileYellow;
					drawCenter = false;

					particles = 50;
					particleLife = 240;
					particleLen = 0.5f;
					particleStroke = 0.5f;

					blending = Blending.normal;
					alpha = 1;
				}},
				new DrawParticles() {{
					particleSizeInterp = a -> Interp.circle.apply(Interp.slope.apply(a));
					particleSize = 2;
					particleLife = 120f;

					blending = Blending.additive;
				}},
				new DrawAxles() {{
					for (Point2 offset : Geometry.d8edge) {
						axles.add(Axles.halfBlock.position(6f * offset.x, 4f * offset.y, 0, 1f));
					}
					rotationOverride = DrawAxles.getSpin;
				}},
				new DrawFacingLightRegion(),
				new DrawGlowRegion(true) {{
					color = Color.scarlet;
					glowIntensity = 0.2f;
					alpha = 1f;
				}}
			);

			spinConfig = new SpinConfig() {{
				resistance = 2.5f / 600f;

				allowedEdges = new int[][] {
					new int[] {0, 1, 4, 5},
					new int[] {2, 3, 6, 7},
					new int[] {4, 5, 0, 1},
					new int[] {6, 7, 2, 3}
				};
			}};
		}};
		//endregion

		// region lamps
		grindLamp = new SWLightBlock("grind-lamp") {{
			requirements(Category.effect, with(
				SWItems.aluminium, 20,
				SWItems.verdigris, 25,
				Items.silicon, 30
			));
			size = 2;
			
			lightRadius = 120f;
			lightOpacity = 0.5f;
			lightColor = Pal.accent;
			
			updateClipRadius(120 * 3f);
			
			consumeTime = 180f;
			consumeEffect = updateEffect = SWFx.cokeIlluminate;
			updateEffectChance = 0.1f;
			
			ambientSound = Sounds.loopCombustion;
			
			consume(new ConsumeSpin() {{
				minSpeed = 2.5f/10f;
				maxSpeed = 30f/10f;
				
				efficiencyScale = a -> Mathf.log2(a * 4f);
			}});
			consumeItem(SWItems.coke, 1);
			
			drawer = new DrawMulti(
				new DrawDefault(),
				new DrawRegion("-grinder", 2) {{
					layer = Layer.block + 0.1f;
				}},
				new DrawRegion("-top") {{
					layer = Layer.block + 0.1f;
				}}
			);
			
			spinConfig = new SpinConfig() {{
				resistance = 5f/600f;
			}};
		}};
		lavaLamp = new SWLightBlock("lava-lamp") {{
			requirements(Category.effect, with(
				SWItems.aluminium, 50,
				SWItems.iron, 30
			));
			size = 2;
			
			lightRadius = 200f;
			lightOpacity = 0.5f;
			lightColor = Pal.missileYellow.cpy().mul(0.3f);
			
			consumeLiquid(Liquids.slag, 9f/60f);
			
			drawer = new DrawMulti(
				new DrawRegion("-bottom"),
				new DrawLiquidTile(Liquids.slag, 1f),
				new DrawGlowRegion() {{
					suffix = "-light";
					color = Pal.missileYellow.cpy().mul(0.3f);
					layer = -1f;
					
					alpha = 1f;
					
					glowScale = 180f/Mathf.pi;
					glowIntensity = 0.2f;
				}},
				new DrawDefault(),
				new DrawRegion("-top")
			);
		}};
		lamparine = new SWLightBlock("lamparine") {{
			requirements(Category.effect, with(
				SWItems.aluminium, 30,
				SWItems.iron, 25,
				SWItems.verdigris, 20
			));
			size = 2;
			
			lightRadius = 200f;
			lightOpacity = 0.5f;
			
			consumeTime = 10f;
			consumeEffect = updateEffect = SWFx.cokeIlluminate;
			
			ambientSound = Sounds.loopFire;
			ambientSoundVolume = 0.1f;
			
			consumeLiquids(LiquidStack.with(
				Liquids.ozone, 0.1f / 60f,
				Liquids.hydrogen, 0.3f / 60f
			));
			
			drawer = new DrawMulti(
				new DrawRegion() {{
					name = "sw-bottom-2";
				}},
				new DrawArcSmelt() {{
					midColor = Pal.accent;
					flameColor = Pal.missileYellowBack;
					
					alpha = 0.9f;
					
					flameRadiusScl = 24f;
					flameRadiusMag = 2.5f;
					
					particleRad = 6f;
					particleStroke = 2f;
				}},
				new DrawParticles() {{
					blending = Blending.additive;
					color = Pal.missileYellowBack;
					reverse = true;
				}},
				new DrawDefault()
			);
		}};
		// endregion

		phantomStation = new BuilderPad("phantom-station") {{
			requirements(Category.effect, with(
				SWItems.bloom, 100,
				SWItems.aluminium, 120,
				Items.silicon, 150,
				Items.graphite, 130
			));
			size = 3;
			rotate = true;
			drawArrow = false;

			consume(new ConsumeSpin() {{
				minSpeed = 20f / 10f;
				maxSpeed = 80f / 10f;

				efficiencyScale = a -> Mathf.map(a, 2, 8, 0.5f, 2.5f);
				showGraph = true;
				minEfficiency = 0.5f;
				maxEfficiency = 2.5f;
			}});

			unitType = new SWUnitType("phantom") {{
				controller = u -> new BuilderPadAI();
				isEnemy = false;
				allowedInPayloads = false;
				logicControllable = false;
				playerControllable = false;
				hidden = true;

				flying = true;
				speed = 2.5f;

				buildSpeed = 0.25f;

				outlineLayerOffset = -0.002f;

				parts.add(new RegionPart("-gear") {{
					clampProgress = false;

					layerOffset = -0.001f;

					moveRot = 1f;

					progress = PartProgress.time;
				}});
			}};

			drawer = new DrawMulti(
				new DrawRegion() {{
					name = "sw-bottom-3";
				}},
				new DrawAxles() {{
					rotationOverride = DrawAxles.getSpin;

					axles.add(Axles.tripleBlock.position(0, 0, 0, 1));
				}},
				new DrawFacingLightRegion(),
				new DrawRegion("-top", 4, true)
			);

			spinConfig = new SpinConfig() {{
				resistance = 20 / 600f;

				allowedEdges = new int[][]{
					new int[]{0, 6},
					new int[]{3, 9},
					new int[]{6, 0},
					new int[]{9, 3},
				};
			}};
		}};
		repairer = new Repairer("repairer") {{
			requirements(Category.effect, with());
			size = 3;

			baseRepairTime = 600f;

			consume(new ConsumeSpin() {{
				minSpeed = maxSpeed = 100f / 10f;

				efficiencyScale = Interp.one;
			}});

			mixColor = Pal.lancerLaser.cpy().a(0.5f);
			alpha = 0.25f;
			alphaScl = 1f;
			alphaMag = 0.2f;

			drawer = new DrawMulti(
				new DrawRegion() {{
					name = "sw-bottom-3";
				}},
				new DrawAxles() {{
					rotationOverride = DrawAxles.getSpin;

					axles.add(Axles.tripleBlock.position(0, 0, 0, 1f));
				}},
				new DrawRegion(),
				new DrawGlowRegion() {{
					layer = -1f;
					color = Pal.lancerLaser;
					glowIntensity = 0.3f;
					glowScale = 20f;
				}}
			);

			spinConfig = new SpinConfig() {{
				resistance = 200f / 600f;

				allowedEdges = new int[][]{
					new int[]{0, 6}
				};
			}};
		}};

		forceField = new ForceField("force-field") {{
			requirements(Category.effect, BuildVisibility.shown, with());
			size = 3;
			scaledHealth = 160f;

			consume(new ConsumeSpin() {{
				minSpeed = maxSpeed = 50f / 10f;
				efficiencyScale = Interp.one;
			}});

			drawer = new DrawMulti(
				new DrawRegion() {{
					name = "sw-bottom-3";
				}},
				new DrawAxles() {{
					rotationOverride = DrawAxles.getSpin;
					for (Point2 offset : Geometry.d4) axles.add(Axles.halfBlock.position(10f * offset.x, 10f * offset.y, offset.y == 0 ? 0f : -90f, 1f));
				}},
				new DrawRegion(),
				new DrawParts() {{
					parts.add(new RegionPart("-rotator") {{
						moves.add(new PartMove(DrawParts.spin.loop(90f), 0, 0, 90f));
					}});
					parts.add(new RegionPart("-rotator") {{
						color = SWPal.whiteClear;
						colorTo = Color.white;

						rotation = -90f;

						progress = DrawParts.spin.loop(90f);

						moves.add(new PartMove(DrawParts.spin.loop(90f), 0, 0, 90f));
					}});
				}}
			);

			spinConfig = new SpinConfig() {{
				resistance = 100f / 600f;

				allowedEdges = new int[][]{
					new int[]{0, 3, 6, 9}
				};
			}};
		}};

		// region walls
		ironWall = new Wall("iron-wall") {{
			requirements(Category.defense, with(SWItems.iron, 6));
			scaledHealth = 300;
		}};
		ironWallLarge = new Wall("iron-wall-large") {{
			requirements(Category.defense, mult(ironWall.requirements, 4));
			size = 2;
			scaledHealth = 300;
		}};

		bloomWall = new Wall("bloom-wall") {{
			requirements(Category.defense, with(SWItems.bloom, 6));
			scaledHealth = 500;
		}};
		bloomWallLarge = new Wall("bloom-wall-large") {{
			requirements(Category.defense, mult(bloomWall.requirements, 4));
			size = 2;
			scaledHealth = 500;
		}};
		// endregion

		thoriumClump = new Wall("thorium-clump") {{
			requirements(Category.defense, BuildVisibility.editorOnly, with(Items.thorium, 50));
			size = 2;
			buildTime = 60 * 10f;
			buildCostMultiplier = 1f;
			scaledHealth = 700;

			placeEffect = new MultiEffect(
				new WrapEffect(SWFx.groundCrack, Items.thorium.color, 16f),
				new WrapEffect(SWFx.dustSmokeColor, Items.thorium.color)
			);
		}};
	}
}
