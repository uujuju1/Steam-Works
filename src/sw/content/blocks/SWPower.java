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
import mindustry.world.draw.*;
import mindustry.world.meta.*;
import sw.content.*;
import sw.entities.*;
import sw.graphics.*;
import sw.world.blocks.power.*;
import sw.world.blocks.production.*;
import sw.world.consumers.*;
import sw.world.draw.*;
import sw.world.interfaces.*;
import sw.world.meta.*;

import static mindustry.type.ItemStack.*;

public class SWPower {
	public static Block
		handWheel, evaporator, waterWheel,
		turbineIntake, turbineExhaust,
		convectionTurbine, combustionEngine,
		piston, crankshaft,
	
		wireShaft, wireShaftRouter, shaftGearbox,
		overheadBelt, largeOverheadBelt, torqueLine,

		flywheel, clutch,
		shaftTransmission, adjustableGearTrain, mechanicalGovernor;

	public static void load() {
		handWheel = new HandCrank("hand-wheel") {{
			requirements(Category.power, with(
				Items.graphite, 15,
				SWItems.verdigris, 10
			));
			
			torque = 11 / 600f;
			speed = 10 / 10f;
			spinTime = 600f;
			
			spinConfig = new SpinConfig() {{
				resistance = 1f/600f;

				hasStaticTorque = false;
				allowedEdges = new int[][]{
					new int[]{0},
					new int[]{1},
					new int[]{2},
					new int[]{3}
				};
			}};
			
			drawer = new DrawMulti(
				new DrawBitmask("-tiles", b -> 0),
				new DrawRegion("-wheel", 1f, true)
			);
		}};
		evaporator = new SWGenericCrafter("evaporator") {{
			Block self = this;
			
			requirements(Category.power, with(
				SWItems.iron, 20,
				SWItems.verdigris, 40,
				Items.graphite, 35
			));
			researchCost = with(
				SWItems.iron, 40,
				SWItems.verdigris, 80,
				Items.graphite, 70
			);
			size = 2;
			health = 160;
			ambientSound = Sounds.wind;
			ambientSoundVolume = 0.1f;
			
			spinConfig = new SpinConfig() {{
				connectors.add(self);

				hasStaticTorque = false;
				
				resistance = 4f / 600f;
			}};
			
			drawer = new DrawMulti(
				new DrawRegion() {{
					name = "sw-bottom-2-flat";
				}},
				new DrawLiquidTile(SWLiquids.solvent) {{
					alpha = 0.5f;
				}},
				new DrawDefault(),
				new DrawRegion("-blade") {{
					rotateSpeed = 5f;
				}},
				new DrawRegion("-blade") {{
					rotateSpeed = 5f;
					rotation = 30f;
				}},
				new DrawRegion("-blade") {{
					rotateSpeed = 5f;
					rotation = 60f;
				}},
				new DrawRegion("-top"),
				new DrawIcon()
			);
			
			updateEffect = new WrapEffect(SWFx.evaporate, Color.white, 8f);
			updateEffectSpread = 0f;
			updateEffectChance = 0.5f;
			forceScales = speedScales = true;
			consumeLiquid(SWLiquids.solvent, 1f/60f);
			
			outputRotation = 1f;
			outputRotationForce = 14f/600f;
		}};
		waterWheel = new FrontAttributeCrafter("water-wheel") {{
			requirements(Category.power, with(
				SWItems.iron, 10,
				SWItems.aluminium, 15
			));
			envDisabled = Env.groundWater;
			rotate = true;
			quickRotate = false;
			drawArrow = true;
			hasAttribute = true;
			
			attribute = Attribute.water;
			frontAttribute = SWAttribute.gravity;
			baseEfficiency = 0f;
			minEfficiency = 1f;
			
			spinConfig = new SpinConfig() {{
				resistance = 1f / 600f;
				allowedEdges = new int[][]{
					new int[]{1, 3},
					new int[]{2, 0},
					new int[]{3, 1},
					new int[]{0, 2}
				};
			}};
			
			drawer = new DrawMulti(
				new DrawAxles(
					building -> ((HasSpin) building).getRotation() * (building.rotation > 1 ? -1f : 1f),
					Layer.block + 0.01f,
					new Axle("-axle") {{
						circular = true;
						
						pixelHeight = 1;
						height = 3.5f;
						
						rotation = -90f;
					}}
				),
				new DrawRotated(),
				new DrawFlaps() {{
					rotationFunc = building -> ((HasSpin) building).getRotation();
					layer = Layer.block + 0.01f;
					layerOffset = 0.01f;
					
					width = height = 8f;
					rotation = 180f;
					
					radius = 3f;
					zScale = 2f;
					
					blades = 6;
				}},
				new DrawIcon()
			);
			
			outputRotation = 2f;
			outputRotationForce = 3.5f/600f;
		}};

		turbineIntake = new StackableGenericCrafter("turbine-intake") {{
			requirements(Category.power, with(
				SWItems.iron, 20,
				SWItems.aluminium, 30,
				Items.silicon, 15,
				Items.graphite, 25
			));
			size = 3;
			rotate = true;

			ambientSound = Sounds.loopSmelter;
			ambientSoundVolume = 0.03125f;
			ambientSoundPitch = 5f;

			connectSide = new boolean[]{false, false, true, false};
			useNearbyEfficiency = true;
			requireFacing = true;
			updateEfficiency = true;
			scaleLiquidConsumption = true;
			speedScales = forceScales = true;
			forceDrawStatus = true;
			boost = 1;
			minBoost = 0;
			addBoost = true;

			drawer = new DrawMulti(
				new DrawRegion() {{
					name = "sw-bottom-3";
					layer = Layer.blockUnder;
				}},
				new DrawAxles() {{
					rotationOverride = DrawAxles.getSpin;
					layer = Layer.blockUnder;

					axles.add(Axles.halfBlock.position(10f, 0f, 0f, 1f));
					axles.add(Axles.quarterBlock.position(-11f, 0f, 0f, 1f));

					Axle turbine = new SegmentedAxle() {{
						name = "sw-turbine-axle";

						pixelWidth = pixelHeight = 1;
						angle = 360f / 12f * -0.5f;

						width = 1f;
						minHeight = 3.5f;
						height = 16f;

						segmentSides = new int[]{0, 2, 4, 6, 8, 10};

						paletteLight = SWPal.axleLight;
						paletteMedium = SWPal.axleMedium;
						paletteDark = SWPal.axleDark;
					}};

					for (int i = 0; i < 7; i++) {
						axles.add(turbine.position(7.5f + i * -3f, 0f, 0f, 1f));
					}
				}},
				new DrawRotated("-blades") {{
					layer = Layer.blockUnder;
				}},
				new DrawRotated(),
				new DrawLight(Pal.darkFlame.cpy().a(0.35f), 16f) {{
					length = 72f;
					rotation = 180f;
				}}
			);

			outputRotation = 25f / 10f;
			outputRotationForce = 100f / 600f;
			forceScales = true;

			spinConfig = new SpinConfig() {{
				resistance = 10f / 600f;

				hasStaticTorque = false;

				allowedEdges = new int[][]{
					new int[]{0, 6},
					new int[]{3, 9},
					new int[]{6, 0},
					new int[]{9, 3}
				};
			}};
		}};
		turbineExhaust = new AreaAttributeCrafter("turbine-exhaust") {{
			requirements(Category.power, with(
				SWItems.iron, 20,
				SWItems.aluminium, 30,
				Items.silicon, 15,
				Items.graphite, 25
			));
			updateClipRadius(80f);
			size = 3;
			rotate = true;

			ambientSound = Sounds.loopMachine2;
			ambientSoundVolume = 0.0625f;
			ambientSoundPitch = 2f;

			((StackableGenericCrafter) turbineIntake).stackBlock = this;

			areaRect = new Rect(0, 0, 15, 3);
			ignoreAttribute = true;
			scaleLiquidConsumption = true;
			requireVisible = true;
			baseEfficiency = 0f;
			boostScale = 1/35f;
			maxBoost = 1f;

			craftTime = 180f;

			consume(new ConsumeBuilding(b -> b.front() != null && b.front().block == turbineIntake && b.front().rotation == b.rotation));
			consumeItem(SWItems.coke, 1);
			consumeLiquids(LiquidStack.with(
				Liquids.water, 4f / 60f
			));

			drawer = new DrawMulti(
				new DrawRegion() {{
					name = "sw-bottom-3";
					layer = Layer.blockUnder;
				}},
				new DrawAxles() {{
					rotationOverride = DrawAxles.getSpin;
					layer = Layer.blockUnder;

					axles.add(Axles.quarterBlock.position(11f, 0f, 0f, 1f));

					for (int i = 0; i < 5; i++) {
						int finalI = i;
						axles.add(new SegmentedAxle() {{
							name = "sw-turbine-axle";

							pixelWidth = pixelHeight = 1;
							x = 10.5f - 3f * finalI;
							angle = 360f / 12f * -0.5f;

							width = 1f;
							minHeight = 3.5f;
							height = 16f - Math.min(finalI * 2, 8f);

							segmentSides = new int[]{0, 2, 4, 6, 8, 10};

							paletteLight = SWPal.axleLight;
							paletteMedium = SWPal.axleMedium;
							paletteDark = SWPal.axleDark;
						}});
					}
				}},
				new DrawRotated("-blades") {{
					layer = Layer.blockUnder;
				}},
				new DrawRotated(),
				new DrawParticlesDirectional() {{
					layer = Layer.blockUnder + 0.25f;

					color = Color.gray;
					opacityInterp = a -> Interp.circleOut.apply(1f - a);

					x = -14f;
					width = 11f * 8f;
					height = 1.5f * 8f;
					particleMoveInterp = Interp.pow2Out;

					particles = 10;
					particleTime = 70f;
					particleSize = 4f;
					particleSizeInterp = a -> Interp.exp10Out.apply(Mathf.slope(a));
				}},
				new DrawParticlesDirectional() {{
					layer = Layer.blockUnder + 0.25f;
					seedOffset = 1;

					color = Pal.accent;
					opacityInterp = a -> Interp.circleOut.apply(1f - a);
					blending = Blending.additive;

					x = -14f;
					width = 11f * 8f;
					height = 1.5f * 8f;
					particleMoveInterp = Interp.pow2Out;

					particles = 10;
					particleTime = 50f;
					particleSize = 4f;
					particleSizeInterp = a -> Interp.exp10Out.apply(Mathf.slope(a));
				}},
				new DrawParticlesDirectional() {{
					layer = Layer.blockUnder + 0.25f;
					seedOffset = 2;

					color = Pal.turretHeat;
					opacityInterp = a -> Interp.circleOut.apply(1f - a);
					blending = Blending.additive;

					x = -14f;
					width = 11f * 8f;
					height = 1.5f * 8f;
					particleMoveInterp = Interp.pow2Out;

					particles = 10;
					particleTime = 60f;
					particleSize = 4f;
					particleSizeInterp = a -> Interp.exp10Out.apply(Mathf.slope(a));
				}}
			);

			spinConfig = new SpinConfig() {{
				resistance = 10f / 600f;

				allowedEdges = new int[][]{
					new int[]{0},
					new int[]{3},
					new int[]{6},
					new int[]{9}
				};
			}};
		}};

		convectionTurbine = new SWGenericCrafter("convection-turbine") {{
			requirements(Category.power, with(
				SWItems.verdigris, 80,
				SWItems.iron, 40,
				Items.graphite, 50,
				Items.silicon, 60
			));
			size = 3;

			hasAttribute = true;
			attribute = Attribute.water;
			baseEfficiency = 0f;
			boostScale = 1f / 36f;
			maxBoost = 1f;
			minEfficiency = 36f;
			ignoreLiquidFullness = true;

			outputLiquids = LiquidStack.with(Liquids.water, 9f / 60f);
			outputRotation = 20f / 10f;
			outputRotationForce = 39f / 600f;

			updateEffect = SWFx.evaporate;
			updateEffectChance = 0.2f;
			updateEffectSpread = 0f;

			drawer = new DrawMulti(
				new DrawRegion() {{
					name = "sw-bottom-3";
				}},
				new DrawParticles() {{
					color = Liquids.water.color.cpy().mul(1.5f);
					reverse = true;
					particleInterp = t -> Interp.sine.apply(Interp.slope.apply(t)) * 0.4f + 0.5f;
					particleSizeInterp = t -> Interp.smooth.apply(Interp.sine.apply(t));
					particleRad = 8;
					particleSize = 3;
					rotateScl = -0.5f;
				}},
				new DrawLiquidTile(Liquids.water, 2f),
				new DrawAxles() {{
					rotationOverride = DrawAxles.getSpin;

					for (Point2 offset : Geometry.d4) axles.add(Axles.quarterBlock.position(11f * offset.x, 11f * offset.y, offset.y == 0 ? 0f : -90f, 1f));
				}},
				new DrawRegion(),
				new DrawParts() {{
					for (int i = 0; i < 3; i++) {
						int finalI = i;
						parts.add(new RegionPart("-rotator") {{
							clampProgress = false;
							outline = false;

							rotation = 360f / 4f / 3f * finalI;
							moveRot = -2f;
							progress = DrawParts.spin;
						}});
					}
				}},
				new DrawRegion("-top")
			);

			spinConfig = new SpinConfig() {{
				resistance = 9f / 600f;

				hasStaticTorque = false;

				allowedEdges = new int[][]{
					new int[]{0, 3, 6, 9}
				};
			}};
		}};
		combustionEngine = new StackableGenericCrafter("combustion-engine") {{
			requirements(Category.power, with(
				SWItems.verdigris, 120,
				SWItems.aluminium, 100,
				SWItems.iron, 110,
				Items.graphite, 80,
				Items.silicon, 50
			));
			size = 3;
			
			connectSide = new boolean[]{false, true, false, true};
			addBoost = true;
			
			ambientSound = Sounds.loopCombustion;
			ambientSoundVolume = 0.25f;
			
			consumeLiquids(LiquidStack.with(
				SWLiquids.solvent, 20f / 60f
			));
			consumeItems(with(SWItems.thermite, 1));
			consume(new ConsumeSpin() {{
				minSpeed = 0.1f;
				
				efficiencyScale = Interp.one;
			}});
			craftEffect = updateEffect = SWFx.engineBurn;
			craftTime = 50f;
			updateEffectChance = 0.01f;
			updateEffectSpread = 0f;
			scaleLiquidConsumption = true;
			
			outputRotation = 50f / 10f;
			outputRotationForce = 160f / 600f;
			forceScales = true;
			
			drawer = new DrawMulti(
				new DrawRegion() {{
					name = "sw-bottom-3-flat";
				}},
				new DrawAxles() {{
					rotationOverride = DrawAxles.getSpin;
					
					axles.add(Axles.tripleBlock.position(0f, 0f, -90f, 1f));
				}},
				new DrawBitmask("-base", b -> {
					int tiling = ((StackableGenericCrafterBuild) b).tiling;

					return (tiling & 2) / 2 + (tiling & 8) / 4;
				}, 96),
				new DrawParts() {{
					name = "-pistons";
					
					float[] order = new float[]{7, 2, 1, 6, 5, 4, 3, 0};
					
					for (int i = 0; i < 8; i++) {
						int sign = Mathf.signs[i % 2];
						float offset = Mathf.floor(i / 2f);
						
						float index = order[i];
						
						parts.add(new RegionPart("-piston-" + (sign == -1 ? "l" : "r")) {{
							outline = false;
							
							x = 7.75f * sign;
							y = 4f * offset - 6f;
							
							moveX = 1.75f * -sign;
							
							progress = DrawParts.spin.mul(2).add(360f / 8f * index).loop(360f).slope().curve(Interp.smooth);
						}});
					}
				}},
				new DrawCondition(new DrawParts() {{
					name = "-pistons";
					
					for (int i : Mathf.signs) {
						parts.add(new RegionPart("-piston-" + (i == -1 ? "l" : "r")) {{
							outline = false;
							
							x = 7.75f * i;
							y = 10f;
							
							moveX = 1.75f * -i;
							
							progress = DrawParts.spin.mul(2).add(360f / 8f * (i == -1 ? 5 : 4)).loop(360f).slope().curve(Interp.smooth);
						}});
					}
				}}, b -> (((StackableGenericCrafterBuild) b).tiling & 2) != 0),
				new DrawCondition(new DrawParts() {{
					name = "-pistons";
					
					for (int i : Mathf.signs) {
						parts.add(new RegionPart("-piston-" + (i == -1 ? "l" : "r")) {{
							outline = false;
							
							x = 7.75f * i;
							y = -10f;
							
							moveX = 1.75f * -i;
							
							progress = DrawParts.spin.mul(2).add(360f / 8f * (i == -1 ? 1 : 6)).loop(360f).slope().curve(Interp.smooth);
						}});
					}
				}}, b -> (((StackableGenericCrafterBuild) b).tiling & 8) != 0),
				new DrawBitmask("-top", b -> {
					int tiling = ((StackableGenericCrafterBuild) b).tiling;

					return (tiling & 2) / 2 + (tiling & 8) / 4;
				}, 96)
			);
			
			spinConfig = new SpinConfig() {{
				resistance = 10f / 600f;

				hasStaticTorque = false;

				allowedEdges = new int[][]{
					new int[]{3, 9}
				};
			}};
		}};

		piston = new SWGenericCrafter("piston") {{
			requirements(Category.power, with(
				SWItems.iron, 100,
				SWItems.bloom, 20,
				Items.graphite, 50,
				Items.silicon, 80
			));
			size = 3;

			rotate = true;
			drawArrow = true;

			ambientSound = Sounds.loopSteam;
			ambientSoundPitch = 0.5f;
			ambientSoundVolume = 0.01f;

			rotateCraftEffect = true;
			craftEffect = SWFx.ventSmoke;
			craftTime = 10f;
			consumeLiquid(SWLiquids.steam, 200f / 60f);

			drawer = new DrawMulti(
				new DrawRegion() {{
					name = "sw-bottom-3-flat";
				}},
				new DrawRegion("-rotator", 3f),
				new DrawRotated(),
				new DrawRotated("-top") {{
					layer = Layer.block + 0.05f;
				}}
			);
		}};
		crankshaft = new StackableGenericCrafter("crankshaft") {{
			requirements(Category.power, with(
				SWItems.bloom, 40,
				SWItems.aluminium, 80,
				SWItems.verdigris, 140,
				Items.silicon, 100,
				Items.graphite, 120
			));
			size = 3;
			rotate = true;

			stackBlock = piston;
			useNearbyEfficiency = true;
			requireFacing = true;
			addBoost = true;
			boost = 0.5f;
			minBoost = 0f;
			scaleLiquidConsumption = true;
			updateEfficiency = true;

			outputRotation = 100f / 10f;
			outputRotationForce = 220f / 600f;
			speedScales = forceScales = true;

			connectSide = new boolean[]{false, true, false, true};

			drawer = new DrawMulti(
				new DrawRegion() {{
					name = "sw-bottom-3-flat";
				}},
				new DrawAxles() {{
					rotationOverride = DrawAxles.getSpin;

					axles.add(Axles.tripleBlock.position(0, 0, 0, 1f));
				}},
				new DrawRotated(),
				new DrawCondition(
					new DrawParts() {{
						parts.add(new RegionPart("-piston") {{
							outline = false;
							clampProgress = false;
							x = 6f;
							y = -12f + 5f / 4f;

							layerOffset = 0.01f;

							moveY = -14f / 4f;
							progress = DrawParts.spin.add(params -> Mathf.randomSeed((long) (params.x + params.y + 6), 360f)).loop(360f).curve(Interp.slope).curve(Interp.sine);

							moves.add(new PartMove(
								params -> -params.rotation + params.rotation % 180 + 90,
								0, 0, 0, 0, 1
							));
						}});
					}},
					b -> (((StackableGenericCrafterBuild) b).tiling & 8) != 0
				),
				new DrawCondition(
					new DrawParts() {{
						parts.add(new RegionPart("-piston") {{
							outline = false;
							clampProgress = false;
							x = -6f;
							y = 12f + 5f / 4f;

							layerOffset = 0.01f;

							moveY = -14f / 4f;
							progress = DrawParts.spin.add(params -> Mathf.randomSeed((long) (params.x + params.y - 6f), 360f)).loop(360f).curve(Interp.slope).curve(Interp.sine);

							moves.add(new PartMove(
								params -> -params.rotation + params.rotation % 180 + 90,
								0, 0, 0, 0, 1
							));
						}});
					}},
					b -> (((StackableGenericCrafterBuild) b).tiling & 2) != 0
				),
				new DrawRotated("-top") {{
					layer = Layer.block + 0.05f;
				}}
			);

			spinConfig = new SpinConfig() {{
				resistance = 20f / 600f;

				hasStaticTorque = false;

				allowedEdges = new int[][]{
					new int[]{0, 6},
					new int[]{3, 9},
					new int[]{6, 0},
					new int[]{9, 3}
				};
			}};
		}};
		
		wireShaft = new AxleBlock("wire-shaft") {{
			requirements(Category.power, with(
				SWItems.verdigris, 1,
				Items.graphite, 1,
				Items.silicon, 2
			));

			spinConfig = new SpinConfig() {{
				resistance = 1f/600f;
				allowedEdges = new int[][]{
					new int[]{0, 2},
					new int[]{1, 3},
					new int[]{2, 0},
					new int[]{3, 1}
				};
			}};

			drawer = new DrawMulti(
				new DrawRegion("-bottom"),
				new DrawAxles() {{
					axles.add(Axles.block.copy());
				}},
				new DrawBitmask("-tiles", build -> ((AxleBlockBuild) build).tiling)
			);
		}};
		wireShaftRouter = new AxleBlock("wire-shaft-router") {{
			requirements(Category.power, with(
				SWItems.verdigris, 2,
				Items.graphite, 2,
				Items.silicon, 4
			));

			spinConfig = new SpinConfig() {{
				resistance = 2f/600f;
				allowedEdges = new int[][]{
					new int[]{0, 1, 3},
					new int[]{1, 2, 0},
					new int[]{2, 3, 1},
					new int[]{3, 0, 2}
				};
			}};

			drawer = new DrawMulti(
				new DrawRegion("-bottom"),
				new DrawAxles() {{
					axles.add(
						Axles.block.position(0f, 0f, -90f, 1f),
						Axles.halfBlock.position(2f, 0f, 0f, 1f)
					);
				}},
				new DrawRotated()
			);
		}};
		shaftGearbox = new AxleBlock("shaft-gearbox") {{
			requirements(Category.power, with(
				SWItems.verdigris, 5,
				Items.graphite, 5,
				Items.silicon, 10
			));
			size = 2;

			spinConfig = new SpinConfig() {{
				resistance = 2f/600f;
				allowedEdges = new int[][]{
					new int[]{0, 1, 4, 5},
					new int[]{2, 3, 6, 7},
					new int[]{4, 5, 0, 1},
					new int[]{6, 7, 2, 3}
				};
			}};

			drawer = new DrawMulti(
				new DrawRegion() {{
					name = "sw-bottom-2-flat";
				}},
				new DrawAxles() {{
					for (Point2 offset : Geometry.d8edge) axles.add(Axles.halfBlock.position(6f * offset.x, 4f * offset.y, 0f, 1f));
					axles.addAll(
						new Axle("-shaft") {{
							circular = true;

							pixelWidth = 32;
							pixelHeight = 7;

							y = 4f;

							width = 8f;
							height = 3.5f;
						}},
						new Axle("-shaft") {{
							circular = true;

							pixelWidth = 32;
							pixelHeight = 7;

							y = -4f;

							width = 8f;
							height = 3.5f;
						}},
						new Axle("-shaft-middle") {{
							circular = true;

							pixelHeight = 9;
							pixelWidth = 16;

							spinScl = -1f;

							width = 4f;
							height = 4.5f;
						}}
					);
				}},
				new DrawFacingLightRegion()
			);
		}};
		overheadBelt = new AxleBridge("overhead-belt") {{
			requirements(Category.power, with(
				SWItems.verdigris, 5,
				Items.graphite, 5,
				Items.silicon, 10
			));

			spinConfig = new SpinConfig() {{
				resistance = 3f/600f;
				allowedEdges = new int[][]{
					new int[]{0},
					new int[]{1},
					new int[]{2},
					new int[]{3}
				};
			}};

			spinScl = 1/8f;
			stroke = 0.75f;
			spacing = 3;

			drawer = new DrawMulti(
				new DrawRegion("-bottom"),
				new DrawAxles() {{
					axles.add(Axles.halfBlock.position(2f, 0f, 0f, 1f));
				}},
				new DrawBitmask("-tiles", b -> 0)
			);
		}};
		largeOverheadBelt = new AxleBridge("large-overhead-belt") {{
			requirements(Category.power, with(
				SWItems.verdigris, 15,
				Items.graphite, 25,
				Items.silicon, 20,
				SWItems.aluminium, 30
			));
			size = 2;
			
			radius = 6f;
			range = 80f;
			ratioScl = 2f;

			spinConfig = new SpinConfig() {{
				resistance = 6f/600f;
				allowedEdges = new int[][]{
					new int[]{0, 1},
					new int[]{2, 3},
					new int[]{4, 5},
					new int[]{6, 7}
				};
			}};

			spinScl = 1/4f;
			stroke = 0.75f;
			spacing = 3;

			drawer = new DrawMulti(
				new DrawRegion() {{
					name = "sw-bottom-2";
				}},
				new DrawAxles() {{
					for (int i : Mathf.signs) axles.add(Axles.doubleBlock.position(0f, 4f * i, 0f, 1f));
				}},
				new DrawBitmask("-tiles", b -> 0, 64)
			);
		}};
		torqueLine = new AxleBridge("torque-line") {{
			buildVisibility = BuildVisibility.editorOnly;
			category = Category.power;
			size = 3;

			radius = 10f;
			range = 400 * 8f;
			ratioScl = 4f;

			spinScl = 1/20f;
			stroke = 1f;
			spacing = 6f;
			maxConnections = 1;

			drawer = new DrawMulti(
				new DrawRegion() {{
					name = "sw-bottom-3";
				}},
				new DrawAxles() {{
					for (int i : Mathf.signs) {
						axles.add(Axles.halfBlock.position(10f, 8f * i, 0, 1f));
					}
				}},
				new DrawRotated(),
				new DrawParts() {{
					for (int i = 0; i < 3; i++) {
						int finalI = i;
						parts.add(new RegionPart("-gear") {{
							clampProgress = false;
							outline = false;

							rotation = 90f;
							moveRot = -1;

							progress = params -> params.rotation;

							moves.add(
								new PartMove(params -> Mathf.cosDeg(!(params instanceof DrawParts.BlockParams p) ? 0 : -p.spin + 120 * finalI), 5, 0, 0),
								new PartMove(params -> Mathf.sinDeg(!(params instanceof DrawParts.BlockParams p) ? 0 : -p.spin + 120 * finalI), 0, 5, 0)
							);
						}});
					}

					parts.add(new RegionPart("-rotator") {{
						clampProgress = false;
						outline = false;

						progress = DrawParts.spin;

						moveRot = spinScl / (Mathf.PI * radius * 2) * 360f;
					}});
				}},
				new DrawRegion("-top")
			);

			spinConfig = new SpinConfig() {{
				allowedEdges = new int[][]{
					new int[]{1, 11},
					new int[]{4, 2},
					new int[]{7, 5},
					new int[]{10, 8}
				};
			}};
		}};

		flywheel = new AxleBlock("flywheel") {{
			requirements(Category.power, with(
				SWItems.bloom, 20,
				SWItems.aluminium, 50,
				SWItems.verdigris, 100,
				Items.silicon, 30,
				Items.graphite, 40
			));
			researchCost = mult(requirements, 10);
			size = 3;
			rotate = false;
			
			spinConfig = new SpinConfig() {{
				resistance = 10f/600f;
				inertia = 10f;
				
				allowedEdges = new int[][]{
					new int[]{0, 3, 6, 9}
				};
			}};
			
			drawer = new DrawMulti(
				new DrawRegion() {{
					name = "sw-bottom-3-flat";
				}},
				new DrawRegion("-gear", 1f, true) {{
					x = 4f;
					y = 4f;
				}},
				new DrawRegion("-gear", -1f, true) {{
					x = -4f;
					y = 4f;
				}},
				new DrawRegion("-gear", 1f, true) {{
					x = -4f;
					y = -4f;
				}},
				new DrawRegion("-gear", -1f, true) {{
					x = 4f;
					y = -4f;
				}},
				new DrawAxles() {{
					for(Point2 offset : Geometry.d4) axles.add(Axles.halfBlock.position(10f * offset.x, 10f * offset.y, offset.y != 0 ? -90f : 0f, 1f));
				}},
				new DrawRegion(),
				new DrawParts() {{
					parts.add(
						new RegionPart("-wheel") {{
							outline = false;
							clampProgress = false;
							layer = Layer.blockOver + 1f;
						
							rotation = 180f;
							moveRot = 180f;
						
							progress = DrawParts.spin.loop(180f);
						}},
						new RegionPart("-wheel") {{
							outline = false;
							clampProgress = false;
							layer = Layer.blockOver + 1f;
						
							color = Color.white;
							colorTo = SWPal.whiteClear;
						
							progress = DrawParts.spin.loop(180f).mul(2f).clamp().curve(Interp.pow5);
						
							moves.add(new PartMove(DrawParts.spin.loop(180f), 0f, 0f, 180f));
						}}
					);
				}}
			) {{
				iconOverride = new String[]{"-icon"};
			}};
		}};
		clutch = new AxleClutch("clutch") {{
			requirements(Category.power, with(
				SWItems.aluminium, 25,
				SWItems.verdigris, 20,
				Items.silicon, 10,
				Items.graphite, 50
			));
			
			clutchStrength = 50f/600f;
			
			spinConfig = new SpinConfig() {{

				allowedEdges = new int[][]{
					new int[]{0, 2},
					new int[]{1, 3},
					new int[]{2, 0},
					new int[]{3, 1}
				};
			}};
			
			drawer = new DrawMulti(
				new DrawRegion("-bottom"),
				new DrawAxles() {{
					rotationOverride = b -> b.back() instanceof HasSpin spin ? spin.getRotation() : 0f;
					axles.add(Axles.halfBlock.position(-2f, 0f, 0f, 1f));
				}},
				new DrawAxles() {{
					rotationOverride = b -> b.front() instanceof HasSpin spin ? spin.getRotation() : 0f;
					axles.add(Axles.halfBlock.position(2f, 0f, 0f, 1f));
				}},
				new DrawFacingLightRegion(),
				new DrawRegion("-top")
			);
		}};
		shaftTransmission = new ShaftTransmission("shaft-transmission") {{
			requirements(Category.power, with(
				SWItems.verdigris, 50,
				SWItems.iron, 40,
				Items.silicon, 30
			));
			size = 2;

			configurable = false;

			highEdges = new int[]{1, 2};
			spinConfig = new SpinConfig() {{
				resistance = 3f/600f;
				allowedEdges = new int[][]{
					new int[]{6, 7, 2, 3},
					new int[]{0, 1, 4, 5},
					new int[]{2, 3, 6, 7},
					new int[]{4, 5, 0, 1},
				};
			}};

			drawer = new DrawMulti(
				new DrawRegion() {{
					name = "sw-bottom-2-flat";
				}},
				new DrawAxles() {{
					for(Point2 offset : Geometry.d8edge) {
						axles.add(Axles.halfBlock.position(4f * offset.x, 6f * offset.y, -90f, offset.x > 0 ? 0.75f : 1.5f));
					}
					axles.add(
						new Axle("-axle-middle") {{
							circular = true;
							
							pixelWidth = 8;
							pixelHeight = 1;
							
							x = -4;
							
							width = 8f;
							height = 2f;
							
							rotation = -90f;

							spinScl = 1.5f;
						}},
						new Axle("-axle-center") {{
							circular = true;
							
							pixelWidth = 4;
							pixelHeight = 1;

							spinScl = -1f;

							x = -0.75f;
							
							width = 4f;
							height = 4.5f;
							
							rotation = -90f;
						}},
						new Axle("-axle-middle") {{
							circular = true;
							
							pixelWidth = 8;
							pixelHeight = 1;
							
							spinScl = 0.75f;
							
							x = 4f;
							
							width = 8f;
							height = 5f;
							
							rotation = -90f;
						}}
					);
				}},
				new DrawFacingLightRegion(true)
			);
		}};
		adjustableGearTrain = new ShaftTransmission("adjustable-gear-train") {{
			requirements(Category.power, with(
				SWItems.bloom, 50,
				SWItems.aluminium, 150,
				SWItems.verdigris, 120,
				Items.silicon, 130,
				Items.graphite, 140
			));
			size = 3;

			drawer = new DrawMulti(
				new DrawRegion() {{
					name = "sw-bottom-3-flat";
				}},
				new DrawAxles() {{
					rotationOverride = build -> {
						ShaftTransmissionBuild b = ((ShaftTransmissionBuild) build);
						return b.getRotation() * (1f + b.currentRatioScale) / 2f / b.currentRatioScale;
					};

					for (Point2 offset : Geometry.d8edge) {
						axles.add(Axles.block.position( 8f * offset.x, 8f * offset.y, -90f, 1f));
					}
				}},
				new DrawAxles() {{
					rotationOverride = build -> {
						ShaftTransmissionBuild b = ((ShaftTransmissionBuild) build);
						return b.getRotation() * (1f + b.currentRatioScale) / 2f;
					};

					for (int i : Mathf.signs) {
						axles.add(Axles.halfBlock.position(10f * i, 0f, 0f, 1f));
					}
				}},
				new DrawRegion("-gear", -1f, true),
				new DrawRotated(),
				new DrawVariableChain() {{
					layer = Layer.power;
					rotation = 45f;

					radiusMin = 2f;
					radiusMax = 6f;

					spacing = 6f * Mathf.sqrt2;
					rollerSpacing = 4f;

					points = 10;
				}}
			);

			multiplier = 10f;
			highEdges = new int[]{1, 2, 4, 5};
			spinConfig = new SpinConfig() {{
				resistance = 10f/600f;
				allowedEdges = new int[][]{
					new int[]{0, 2, 4, 6, 8, 10},
					new int[]{3, 5, 7, 9, 11, 1},
					new int[]{6, 8, 10, 0, 2, 4},
					new int[]{9, 11, 1, 3, 5, 7}
				};
			}};
		}};
		mechanicalGovernor = new AxleBrake("mechanical-governor") {{
			requirements(Category.power, with(
				SWItems.aluminium, 30,
				SWItems.verdigris, 50,
				SWItems.bloom, 30,
				Items.silicon, 40
			));
			size = 2;
			strength = 50f / 600f;
			
			drawer = new DrawMulti(
				new DrawRegion() {{
					name = "sw-bottom-2-flat";
				}},
				new DrawAxles() {{
					for(int i : Mathf.signs) axles.add(Axles.doubleBlock.position(0f, 4f * i, 0f, 1f));
				}},
				new DrawFacingLightRegion(),
				new DrawRegion("-rotator", 1, false) {{
					buildingRotate = true;
				}},
				new DrawParts() {{
					for(int i : Mathf.signs) {
						parts.add(new RegionPart("-sphere") {{
							outline = false;
							clampProgress = false;
							
							moveRot = -1f;
							progress = params -> params.rotation - 90f;
							
							layer = Layer.blockOver;
							
							moves.add(
								new PartMove(
									params -> Mathf.sinDeg((DrawParts.spin.get(params) + 90) % 360f) * DrawParts.progress.mul(2f / 6f).add(1f).get(params),
									6f * i, 0f, 0f
								),
								new PartMove(
									params -> Mathf.cosDeg((DrawParts.spin.get(params) + 90) % 360f) * DrawParts.progress.mul(2f / 6f).add(1f).get(params),
									0f, -6f * i, 0f
								)
							);
						}});
					}
				}}
			) {{
				iconOverride = new String[]{"-icon"};
			}};
			
			spinConfig = new SpinConfig() {{
				resistance = 8f / 600f;
				inertia = 5f;
				
				allowedEdges = new int[][]{
					new int[]{0, 1, 4, 5},
					new int[]{2, 3, 6, 7},
					new int[]{4, 5, 0, 1},
					new int[]{6, 7, 2, 3}
				};
			}};
		}};
	}
}
