package sw.content.blocks;

import arc.*;
import arc.func.*;
import arc.graphics.*;
import arc.math.*;
import arc.math.geom.*;
import mindustry.*;
import mindustry.content.*;
import mindustry.entities.*;
import mindustry.entities.effect.*;
import mindustry.entities.part.*;
import mindustry.game.*;
import mindustry.gen.*;
import mindustry.graphics.*;
import mindustry.type.*;
import mindustry.world.*;
import mindustry.world.blocks.production.*;
import mindustry.world.consumers.*;
import mindustry.world.draw.*;
import mindustry.world.meta.*;
import sw.content.*;
import sw.core.*;
import sw.entities.effect.*;
import sw.entities.part.*;
import sw.gen.*;
import sw.math.*;
import sw.world.blocks.payloads.*;
import sw.world.blocks.production.*;
import sw.world.consumers.*;
import sw.world.draw.*;
import sw.world.meta.*;

import static mindustry.type.ItemStack.*;

public class SWCrafting {
	public static Block
		cokeOven, engineSmelter, waterBallMill,
		
		crusher, blastFurnace, sieve, compressor,
		constructionManifold, deconstructionManifold,
		infusingBellow, flareStack, distillery, oilBoiler,
		
		burner, rte, coolingTower, churner;
	
	public static void load() {
		cokeOven = new StackableGenericCrafter("coke-oven") {{
			requirements(Category.crafting, with(
				SWItems.iron, 50,
				SWItems.verdigris, 60,
				Items.graphite, 45,
				Items.silicon, 30
			));
			researchCost = with(
				SWItems.iron, 90,
				SWItems.verdigris, 100,
				Items.graphite, 55,
				Items.silicon, 40
			);
			size = 3;
			health = 240;

			craftTime = 180f;

			connectSide = new boolean[]{true, false, true, false};
			addBoost = true;

			ambientSound = Sounds.loopSmelter;
			updateEffect = SWFx.cokeBurn;
			updateEffectChance = 0.1f;
			updateEffectSpread = 0f;
			craftEffect = SWFx.cokeCraft;

			consumeItems(with(Items.graphite, 2));
			consumeLiquid(Liquids.water, 0.1f);
			outputItems = with(SWItems.coke, 1);

			drawer = new DrawMulti(
				new DrawRegion() {{
					name = "sw-bottom-3";
				}},
				new DrawParticles() {{
					particles = 15;

					color = Pal.turretHeat;

					blending = Blending.additive;

					particleInterp = Interp.linear;

					particleRad = 5f;
					particleSize = 3f;
				}
				},
				new DrawParticles() {{
					particles = 15;

					color = Pal.turretHeat;

					blending = Blending.additive;

					particleInterp = Interp.one;

					particleRad = 8f;
					particleSize = 3f;
				}
				},
				new DrawBitmask("-tiles", b -> {
					int tiling = ((StackableGenericCrafterBuild) b).tiling;

					return (tiling & 1) + (tiling & 4) / 2;
				}, 96),
				new DrawGlowRegion() {{
					color = Pal.turretHeat;

					glowScale = 5f;
					glowIntensity = 0.1f;
				}},
				new DrawLight(Pal.darkFlame.cpy().a(0.25f), 10f * 8f)
			);
		}};
		engineSmelter = new SWGenericCrafter("engine-smelter") {{
			requirements(Category.crafting, with(
				SWItems.iron, 40,
				SWItems.verdigris, 40,
				Items.graphite, 35
			));
			researchCost = with(
				SWItems.iron, 80,
				SWItems.verdigris, 80,
				Items.graphite, 70
			);
			size = 3;
			health = 240;

			ambientSound = Sounds.loopSmelter;
			ambientSoundVolume = 0.1f;

			craftEffect = updateEffect = SWFx.combust;
			updateEffectSpread = 0f;
			updateEffectChance = 0.15f;
			craftTime = 30f;

			researchConsumers = false;
			consumeItems(with(Items.sand, 1));
			consumeLiquid(SWLiquids.solvent, 0.1f);
			consume(new ConsumeSpin() {{
				minSpeed = 0.5f;
				maxSpeed = 1f;
				efficiencyScale = Interp.one;
			}});
			outputItems = with(Items.silicon, 1);

			drawer = new DrawMulti(
				new DrawRegion() {{
					name = "sw-bottom-3";
				}},
				new DrawAxles() {{
					rotationOverride = DrawAxles.getSpin;
					for (Point2 offset : Geometry.d4) axles.add(Axles.halfBlock.position(10f * offset.x, 10f * offset.y, offset.y == 0 ? 0f : -90f, 1f));
				}},
				new DrawRegion()
			);

			spinConfig = new SpinConfig() {{
				resistance = 10f/600f;

				allowedEdges = new int[][]{
					new int[]{0, 3, 6, 9}
				};
			}};
		}};
		waterBallMill = new SWGenericCrafter("water-ball-mill") {{
			requirements(Category.crafting, with(
				SWItems.iron, 30,
				SWItems.aluminium, 20,
				Items.silicon, 30
			));
			researchCost = mult(requirements, 3);
			size = 3;
			health = 240;
			rotate = true;
			invertFlip = true;

			craftTime = 180f;

			regionRotated1 = 4;
			liquidOutputDirections = new int[]{1, 3};

			ambientSound = Sounds.loopMachineSpin;
			consume(new ConsumeSpin() {{
				minSpeed = 15f / 10f;
				maxSpeed = 25f / 10f;
				efficiencyScale = Interp.one;
			}});
			consumeLiquid(Liquids.water, 3f/60f);
			outputLiquids = LiquidStack.with(Liquids.ozone, 1f/60f, Liquids.hydrogen, 3f/60f);

			drawer = new DrawMulti(
				new DrawRegion() {{
					name = "sw-bottom-3";
				}},
				new DrawLiquidTile(Liquids.water, 2f),
				new DrawParticles() {{
					color = Color.valueOf("D1EFFF");
					
					particleRad = 1f;
					particleInterp = a -> 6f + Mathf.sin(2f * Mathf.PI * a, 1, 2f);
					
					rotateScl = 1f;
				}},
				new DrawParticles() {{
					color = Color.valueOf("FFCBDD");
					
					particleRad = 1f;
					particleInterp = a -> 6f + Mathf.sin(2f * Mathf.PI * a, 1, 2f);
					particleSize = 1.5f;
					
					rotateScl = -1f;
				}},
				new DrawAxles() {{
					rotationOverride = DrawAxles.getSpin;
					for (Point2 offset : Geometry.d4) axles.add(Axles.halfBlock.position(10f * offset.x, 10f * offset.y, offset.y == 0 ? 0f : -90f, 1f));
				}},
				new DrawRegion(),
				new DrawLiquidOutputs(),
				new DrawRegion("-mill", 10f),
				new DrawRegion("-top")
			);
			
			spinConfig = new SpinConfig() {{
				resistance = 15f / 600f;
				
				allowedEdges = new int[][]{
					new int[]{0, 3, 6, 9},
					new int[]{0, 3, 6, 9},
					new int[]{0, 3, 6, 9},
					new int[]{0, 3, 6, 9},
				};
			}};
		}};
		
		crusher = new SWGenericCrafter("crusher") {{
			requirements(Category.crafting, with(
				SWItems.verdigris, 70,
				SWItems.iron, 60,
				Items.silicon, 80,
				Items.graphite, 50
			));
			size = 3;
			health = 240;
			rotate = true;
			
			ambientSound = Sounds.loopCutter;
			ambientSoundVolume = 0.25f;
			ambientSoundPitch = 0.25f;
			
			craftTime = 72f;
			updateEffect = craftEffect = SWFx.thermiteCrush;
			updateEffectChance = 0.15f;
			
			consumeItems(with(
				SWItems.iron, 2,
				SWItems.aluminium, 1
			));
			consumeLiquid(Liquids.ozone, 1f/60f);
			consume(new ConsumeSpin() {{
				minSpeed = 1f;
				maxSpeed = 70f / 10f;

				minEfficiency = 0f;
				maxEfficiency = 1.5f;
				showGraph = true;
				
				efficiencyScale = speed -> {
					if (speed < 3) return Mathf.pow(Mathf.map(speed, 1, 3, 0f, 1f), 2f) / 2f;
					return Mathf.map(speed, 3, 7, 0.5f, 1.5f);
				};
			}});
			
			outputItems = with(SWItems.thermite, 3);
			
			drawer = new DrawMulti(
				new DrawRegion() {{
					name = "sw-bottom-3-flat";
				}},
				new DrawAxles() {{
					rotationOverride = DrawAxles.getSpin;
					for (Point2 offset : Geometry.d8edge) axles.add(Axles.halfBlock.position(10f * offset.x, 8f * offset.y, 0f, 1f));
				}},
				new DrawParts() {{
					parts.add(new SegmentedAxlePart() {{
						suffix = "-wheel1";
						
						y = -4.5f;
						minWidth = 7f;
						maxWidth = 11f;
						height = 16f;
						
						segmentSides = new int[]{0, 3, 6};
						
						progress = DrawParts.spin.mul(0.25f).mul(params -> {
							int blockRot = Mathf.round(params.rotation / 90 - 1);
							return -Mathf.sign(blockRot == 1 || blockRot == 2);
						});

						// reverse direction based on rotation
						moves.add(new PartMove(params -> {
							int blockRot = Mathf.round(params.rotation / 90 - 1);
							return blockRot == 1 || blockRot == 2 ? 180 : 0;
						}, 0, 0, 1));
					}});
					parts.add(new SegmentedAxlePart() {{
						suffix = "-wheel2";
						
						y = 4.5f;
						minWidth = 7f;
						maxWidth = 11f;
						height = 16f;
						
						segmentSides = new int[]{0, 3, 6};
						
						progress = DrawParts.spin.mul(-0.25f).mul(params -> {
							int blockRot = Mathf.round(params.rotation / 90 - 1);
							return -Mathf.sign(blockRot == 1 || blockRot == 2);
						}).add(60f);

						// reverse direction based on rotation
						moves.add(new PartMove(params -> {
							int blockRot = Mathf.round(params.rotation / 90 - 1);
							return blockRot == 1 || blockRot == 2 ? 180 : 0;
						}, 0, 0, 1));
					}});
				}},
				new DrawFacingLightRegion()
			);
			
			spinConfig = new SpinConfig() {{
				resistance = 30f/600f;
				
				allowedEdges = new int[][]{
					new int[]{11, 1, 5, 7},
					new int[]{2, 4, 8, 10},
					new int[]{5, 7, 11, 1},
					new int[]{8, 10, 2, 4}
				};
			}};
		}};
		blastFurnace = new SWGenericCrafter("blast-furnace") {{
			requirements(Category.crafting, with(
				SWItems.verdigris, 200,
				SWItems.iron, 240,
				SWItems.aluminium, 250,
				Items.graphite, 300,
				Items.silicon, 280
			));
			researchCost = mult(requirements, 10);
			size = 4;
			itemCapacity = 24;
			
			craftTime = 180f;
			consumeLiquid(Liquids.ozone, 2f / 60f);
			consumeItems(with(
				SWItems.iron, 12,
				SWItems.coke, 4
			));
			consume(new ConsumeSpin() {{
				minSpeed = 40 / 10f;
				maxSpeed = 60f / 10f;

				minEfficiency = 0.5f;
				maxEfficiency = 1.5f;
				showGraph = true;
				
				efficiencyScale = speed -> Mathf.map(speed, 4, 6, 0.5f, 1.5f);
			}});
			craftEffect = updateEffect = new MultiEffect(
				new WrapEffect(SWFx.parallaxFire, Color.white, 8),
				new WrapEffect(SWFx.parallaxFire, Color.white, 6),
				new WrapEffect(SWFx.parallaxFire, Color.white, 4)
			);
			updateEffectSpread = 0f;
			updateEffectChance = 0.07f;
			craftSound = Sounds.blockExplodeFlammable;
			craftSoundVolume = 0.025f;
			ambientSound = Sounds.shootSublimate;
			ambientSoundVolume = 0.25f;
			ambientSoundPitch = 0.5f;
			
			outputItems = with(SWItems.bloom, 9);
			outputLiquids = LiquidStack.with(Liquids.slag, 7.5f / 60f);
			
			drawer = new DrawMulti(
				new DrawRegion() {{
					name = "sw-bottom-4";
				}},
				new DrawAxles() {{
					rotationOverride = DrawAxles.getSpin;
					for (Point2 offset : Geometry.d8edge) axles.add(Axles.halfBlock.position(14f * offset.x, 4f * offset.y, 0f, 1f));
				}},
				new DrawParticles() {{
					color = Pal.lightOrange;
					blending = Blending.additive;
					
					particles = 30;
					particleRad = 11f;
					particleSize = 5f;
					particleLife = 120f;
				}},
				new DrawParallaxParticles() {{
					layer = Layer.bullet;
					
					color = Color.white.cpy().a(0.5f);
					
					x = y = -10f;
					
					reverse = true;
					setMin = false;
					particles = 14;
					particleRad = 2f;
					particleHeightMin = 0f;
					particleHeightMax = 2f;
					particleLife = 120f;
				}},
				new DrawParallaxParticles() {{
					layer = Layer.bullet;
					
					color = Color.white.cpy().a(0.5f);
					
					x = y = 10f;
					
					reverse = true;
					setMin = false;
					particles = 16;
					particleRad = 2f;
					particleHeightMin = 0f;
					particleHeightMax = 2f;
					particleLife = 120f;
				}},
				new DrawRegion(),
				new DrawLight(Color.orange.cpy().a(0.5f), 15f * 8)
			);
			
			spinConfig = new SpinConfig() {{
				resistance = 50f / 600f;
				
				allowedEdges = new int[][]{
					new int[]{0, 1, 8, 9}
				};
			}};
		}};
		sieve = new SWGenericCrafter("sieve") {{
			requirements(Category.crafting, with(
				SWItems.verdigris, 25,
				Items.silicon, 30,
				Items.graphite, 35
			));
			size = 2;

			craftTime = 240f;
			consumeLiquid(Liquids.water, 2f / 60f);
			outputItems = with(SWItems.aluminium, 1, Items.sand, 3);

			hasAttribute = true;
			displayEfficiency = true;
			attribute = SWAttribute.coveredInAlumina;
			boostScale = 1/4f;
			minEfficiency = 1f;
			baseEfficiency = 0f;
			maxBoost = 4f;

			drawer = new DrawMulti(
				new DrawRegion() {{
					name = "sw-bottom-2";
				}},
				new DrawLiquidTile(Liquids.water, 1.5f),
				new DrawParts() {{
					parts.add(new RegionPart("-sieve") {{
						clampProgress = false;
						outline = false;

						moves.add(new PartMove(params -> Mathf.sinDeg(!(params instanceof DrawParts.BlockParams p) ? 0 : p.totalProgress * 6) * DrawParts.warmup.get(params), 0f, 1f, 0));
						moves.add(new PartMove(params -> Mathf.cosDeg(!(params instanceof DrawParts.BlockParams p) ? 0 : p.totalProgress * 6) * DrawParts.warmup.get(params), 1f, 0f, 0));
					}});
				}},
				new DrawRegion()
			);
		}};
		compressor = new SWGenericCrafter("compressor") {{
			requirements(Category.crafting, with(
				SWItems.verdigris, 100,
				SWItems.iron, 120,
				Items.silicon, 80
			));
			size = 3;
			health = 240;
			rotate = true;

			rotateCraftEffect = true;
			craftSound = Sounds.payloadDrop3;
			craftTime = 180f;
			craftEffect = new MultiEffect(
				new ParticlePillarEffect() {{
					color1 = Color.white;
					color2 = Color.valueOf("98ADC1");
					x = 0f;
					y = 0f;
					radius = 2f;

					particles = 20;

					alpha = 0.25f;

					alphaInterp = a -> Interp.pow10Out.apply(Mathf.slope(a));
					heightInterp = Interp.pow2Out;
					sizeInterp = Interp.one;

					lifetime = 270f;
				}},
				new ParticlePillarEffect() {{
					color1 = Color.white;
					color2 = Color.valueOf("98ADC1");
					x = -8f;
					y = 0f;
					radius = 2f;

					particles = 20;

					alpha = 0.25f;

					alphaInterp = a -> Interp.pow10Out.apply(Mathf.slope(a));
					heightInterp = Interp.pow2Out;
					sizeInterp = Interp.one;

					lifetime = 270f;
				}},
				new ParticlePillarEffect() {{
					color1 = Color.white;
					color2 = Color.valueOf("98ADC1");
					x = 8f;
					y = 0f;
					radius = 2f;

					particles = 20;

					alpha = 0.25f;

					alphaInterp = a -> Interp.pow10Out.apply(Mathf.slope(a));
					heightInterp = Interp.pow2Out;
					sizeInterp = Interp.one;

					lifetime = 270f;
				}}
			);
			consumeLiquids(LiquidStack.with(
				SWLiquids.slurry, 25f / 60f,
				Liquids.water, 10f / 60f
			));
			consumeItems(with(SWItems.coke, 1));
			consume(new ConsumeSpin() {{
				minSpeed = 0.5f;
				maxSpeed = 1.5f;

				efficiencyScale = Interp.one;
			}});
			outputLiquids = LiquidStack.with(SWLiquids.solvent, 20f / 60f);

			drawer = new DrawMulti(
				new DrawRegion() {{
					name = "sw-bottom-3-flat";
				}},
				new DrawAxles() {{
					rotationOverride = DrawAxles.getSpin;
					for (Point2 offset : Geometry.d8edge) axles.add(Axles.halfBlock.position(10f * offset.x, 8f * offset.y, 0f, 1f));
				}},
				new DrawFacingLightRegion(),
				new DrawParts() {{
					for (int i : Mathf.signs) {
						parts.add(new RegionPart("-press-" + (i == -1 ? "light" : "dark")) {{
							outline = false;
							clampProgress = false;

							layer = Layer.block + 1f;

							moves.add(
								new PartMove(
									p -> Mathf.sign((Mathf.round(p.rotation / 90) & 2) != 0),
									0, 5 * i, 0, 0, 0
								),
								new PartMove(
									p -> Mathf.sign((Mathf.round(p.rotation / 90) & 2) != 0) * DrawParts.progress.curve(Interp.slope).curve(Interp.pow2Out).get(p),
									0, 5.5f * i, 0, 0, 0
								),
								new PartMove(
									p -> Mathf.num((Mathf.round(p.rotation / 90) & 2) != 0),
									0, 0, 0, -2f, 0
								)
							);
						}});
					}
				}},
				new DrawRotated("-top") {{
					layer = Layer.block + 2f;
				}}
			);

			spinConfig = new SpinConfig() {{
				resistance = 20f / 600f;
				allowedEdges = new int[][]{
					new int[]{11, 1, 5, 7},
					new int[]{2, 4, 8, 10},
					new int[]{5, 7, 11, 1},
					new int[]{8, 10, 2, 4}
				};
			}};
		}};

		constructionManifold = new DrawerConstructor("construction-manifold") {{
			requirements(Category.units, with(
				SWItems.aluminium, 100,
				SWItems.verdigris, 120,
				SWItems.bloom, 50,
				Items.silicon, 150
			));
			size = 3;
			rotate = false;

			consume(new ConsumeSpin() {{
				minSpeed = 5f / 10f;
				maxSpeed = 50f / 10f;
				efficiencyScale = s -> 1f + (s - 0.5f) / 4.5f;
			}});

			ambientSound = SWSounds.welding;
			ambientSoundVolume = 0.25f;
			outputsPayload = false;
			buildSpeed = 1f;
			buildSound = Sounds.payloadDrop2;

			drawer = new DrawMulti(
				new DrawRegion("-bottom"),
				new DrawAxles() {{
					rotationOverride = DrawAxles.getSpin;
					for (Point2 offset : Geometry.d4) axles.add(Axles.quarterBlock.position(11f * offset.x, 11f * offset.y, offset.y == 0 ? 0f : -90f, 1f));
				}},
				new DrawConstruct(b -> ((DrawerConstructorBuild) b).recipe() != null ? ((DrawerConstructorBuild) b).recipe().uiIcon : null),
				new DrawRegion(),
				new DrawQuadArms() {{
					armSpeedScl = 50f;
					armHeight = 1f;
					armLength = 10f;
					armExtension = 2f;
					armBaseOffset = 10f;
					maxTipRadius = b -> ((DrawerConstructorBuild) b).recipe() != null ? ((DrawerConstructorBuild) b).recipe().size * 4f : 0f;

					progressCurve = a -> 1f - Interp.smooth.apply(Math.min(a / 0.9f, -10f * (a - 1f)));

					layer = Layer.blockBuilding + 5f;

					tipEffect = SWFx.weldConstruct;
					tipEffectChance = 0.2f;
				}}
			);

			// sillies with load order
			Events.on(EventType.ClientLoadEvent.class, e -> filter.addAll(
				SWDefense.ironWall, SWDefense.ironWallLarge,
				SWDefense.bloomWall, SWDefense.bloomWallLarge,
				SWStorage.compactContainer, SWStorage.liquidDistributor
			));

			spinConfig = new SpinConfig() {{
				resistance = 5f / 600f;

				allowedEdges = new int[][]{
					new int[]{0, 3, 6, 9},
					new int[]{3, 6, 9, 0},
					new int[]{6, 9, 0, 3},
					new int[]{9, 0, 3, 6}
				};
			}};
		}};
		deconstructionManifold = new DrawerDeconstructor("deconstruction-manifold") {{
			requirements(Category.units, with(
				SWItems.aluminium, 100,
				SWItems.verdigris, 120,
				SWItems.bloom, 50,
				Items.silicon, 150
			));
			size = 3;

			consume(new ConsumeSpin() {{
				minSpeed = 5f / 10f;
				maxSpeed = 50f / 10f;
				efficiencyScale = s -> 1f + (s - 0.5f) / 4.5f;
			}});

			ambientSound = SWSounds.welding;
			ambientSoundVolume = 0.25f;
			maxPayloadSize = 2.5f;
			deconstructSpeed = 1f;
			deconstructSound = Sounds.blockBreak2;

			drawer = new DrawMulti(
				new DrawRegion("-bottom"),
				new DrawAxles() {{
					rotationOverride = DrawAxles.getSpin;
					for (Point2 offset : Geometry.d4) axles.add(Axles.quarterBlock.position(11f * offset.x, 11f * offset.y, offset.y == 0 ? 0f : -90f, 1f));
				}},
				new DrawConstruct(b -> ((PayloadDeconstructorBuild) b).deconstructing != null ? ((PayloadDeconstructorBuild) b).deconstructing.icon() : null) {{
					drawColor = Pal.remove;
					reverse = true;
				}},
				new DrawRegion(),
				new DrawQuadSaws() {{
					armSpeedScl = 50f;
					armHeight = 1f;
					armLength = 10f;
					armExtension = 2f;
					armBaseOffset = 10f;
					maxTipRadius = b -> ((PayloadDeconstructorBuild) b).deconstructing != null ? ((PayloadDeconstructorBuild) b).deconstructing.size() / 2f : 0f;
					rotateSpeed = 25f;

					progressCurve = a -> Interp.smooth.apply(Math.min(a / 0.9f, -10f * (a - 1f)));

					layer = Layer.blockBuilding + 5f;

					tipEffect = SWFx.weldDeconstruct;
					tipEffectChance = 0.2f;
				}}
			);

			spinConfig = new SpinConfig() {{
				resistance = 5f / 600f;

				allowedEdges = new int[][]{
					new int[]{0, 3, 6, 9},
					new int[]{3, 6, 9, 0},
					new int[]{6, 9, 0, 3},
					new int[]{9, 0, 3, 6}
				};
			}};
		}};

		burner = new SWGenericCrafter("burner") {{
			requirements(Category.crafting, with(
				SWItems.iron, 180,
				SWItems.aluminium, 150,
				SWItems.bloom, 50,
				Items.silicon, 200,
				Items.graphite, 190
			));
			researchCost = with(
				SWItems.iron, 360,
				SWItems.aluminium, 300,
				SWItems.bloom, 10,
				Items.silicon, 400,
				Items.graphite, 400
			);
			size = 4;
			liquidCapacity = 200;

			ambientSound = Sounds.beamLustre;
			consumeLiquids(LiquidStack.with(
				SWLiquids.gas, 50f / 60f,
				SWLiquids.solvent, 48f / 60f
			));
			consume(new ConsumeSpin() {{
				minSpeed = 5f / 10f;
				maxSpeed = 50f / 10f;

				showGraph = true;
				efficiencyScale = s -> Interp.pow5In.apply(Mathf.map(s, 0.5f, 5f, 0f, 1f));
			}});
			craftTime = 24f;
			outputItems = with(Items.graphite, 1);
			outputLiquids = LiquidStack.with(SWLiquids.steam, 110f / 60f);
			updateEffect = new ParallaxFireEffect() {{
				maxHeight = 8f;
				minHeight = 6f;
				minRadius = 8f;
				maxRadius = 24f;
				particles = 2;
				layer = Layer.effect;
				taper = 0.8f;
				taperCurve = Interp.pow2Out;
				heightCurve = Interp.pow2In;
				sizeCurve = a -> Interp.circle.apply(Interp.slope.apply(a));
				lifetime = 60f;
			}};
			updateEffectChance = 0.5f;
			updateEffectSpread = 0f;

			drawer = new DrawMulti(
				new DrawRegion() {{
					name = "sw-bottom-4";
				}},
				new DrawAxles() {{
					rotationOverride = DrawAxles.getSpin;
					for (Point2 offset : Geometry.d8edge) axles.add(Axles.halfBlock.position(4f * offset.x, 14f * offset.y, -90f, 1f));
				}},
				new DrawParts() {{
					hasIcon = false;

					parts.add(new ShapePart() {{
						radius = 7.5f;
						radiusTo = 8f;
						stroke = 0f;
						strokeTo = 1f;
						progress = DrawParts.warmup.curve(Interp.smooth);
						color = Color.valueOf("9799A3");
						sides = 28;
						hollow = true;
					}});
				}},
				new DrawRegion(),
				new DrawLightPillar() {{
					blending = Blending.additive;
					color = Pal.turretHeat;
					alpha = 0.05f;
					height = 3f;
					heightWeaveScl = 5f;
					heightWeaveMag = 0.25f;
					divisions = 40;
					radius = 12f;
					radiusTo = 6f;

					warmupCurve = Interp.pow5;
				}},
				new DrawLightPillar() {{
					blending = Blending.additive;
					color = Color.valueOf("5096D4");
					alpha = 0.1f;
					height = 1.5f;
					heightWeaveScl = 5f;
					heightWeaveMag = 0.25f;
					divisions = 20;
					radius = 8f;
					radiusTo = 4f;

					warmupCurve = Interp.pow5;
				}},
				new DrawLight(Color.valueOf("FFFF7F7F"), 15f * 8)
			);

			spinConfig = new SpinConfig() {{
				resistance = 20f / 600f;
				allowedEdges = new int[][]{
					new int[]{4, 5, 12, 13},
				};
			}};
		}};
		rte = new ReactorCrafter("rte") {{
			requirements(Category.crafting, with(
				SWItems.bloom, 250,
				SWItems.iron, 400,
				SWItems.aluminium, 500,
				Items.silicon, 200,
				Items.thorium, 300
			));
			researchCost = with(
				SWItems.bloom, 2500,
				SWItems.iron, 4000,
				SWItems.aluminium, 5000,
				Items.silicon, 2000,
				Items.thorium, 300
			);
			size = 5;

			ambientSound = Sounds.loopThoriumReactor;
			ambientSoundVolume = 0.1f;
			scaleLiquidConsumption = false;
			craftTime = 300;
			liquidCapacity = 5000;
			consumeItem(Items.thorium, 1);
			consumeLiquid(Liquids.water, 100f / 60f).optional(true, false);
			outputItems = with(Items.lead, 1);
			outputLiquids = LiquidStack.with(SWLiquids.steam, 1000f / 60f);

			meltLiquid = Liquids.slag;
			meltDamage = 0.5f;
			puddleAmount = 2;
			puddleChance = 0.125f;

			blowUpDamage = 3500;
			blowUpDamageRadius = 80f;
			blowUpEffect = new WrapEffect(Fx.dynamicExplosion, Color.white, 5f);

			updateEffect = new WrapEffect(SWFx.evaporate, Color.white, 16f);
			updateEffectSpread = 0f;
			updateEffectChance = 0.5f;

			drawer = new DrawMulti(
				new DrawRegion() {{
					name = "sw-bottom-5";
				}},
				new DrawRegion("-rods"),
				new DrawGlowRegion("-rods-glow1") {{
					layer = -1f;

					color = Color.white;

					glowScale = 25f;
				}},
				new DrawGlowRegion("-rods-glow2") {{
					layer = -1f;

					color = Color.white;

					glowScale = 50f;
				}},
				new DrawGlowRegion("-rods-glow3") {{
					layer = -1f;

					color = Color.white;

					glowScale = 75f;
				}},
				new DrawParticles() {{
					color = Liquids.water.color.cpy().mul(1.5f);

					rotateScl = 1f;

					particleInterp = Interp.pow2In;
					particleSize = 5f;
					particleRad = 16f;
				}},
				new DrawParticles() {{
					color = Liquids.water.color.cpy().mul(2f);

					rotateScl = -1f;

					particleInterp = Interp.pow2Out;
					particleSize = 5f;
					particleRad = 16f;

					reverse = true;
				}},
				new DrawParts() {{
					for (int i = 0; i < 3; i++) {
						int finalI = i;
						parts.add(new RegionPart("-blades") {{
							clampProgress = false;
							outline = false;
							rotation = 120f * finalI;
							moveRot = 3f + 0.75f * finalI;
							progress = DrawParts.totalProgress;
						}});
					}
					for (int i = 0; i < 3; i++) {
						int finalI = i;
						parts.add(new RegionPart("-blades") {{
							clampProgress = false;
							outline = false;
							rotation = 120f * finalI;
							xScl = -1f;
							moveRot = -3f - 0.75f * finalI;
							progress = DrawParts.totalProgress;
						}});
					}
				}},
				new DrawRegion(),
				new DrawLightPillar() {{
					blending = Blending.additive;
					color = Pal.turretHeat;

					x = 14f;
					y = -14f;

					height = 1f;
					divisions = 20;
					radius = 3f;
					alpha = 0.05f;
					layer = Layer.blockOver;
				}},
				new DrawLightPillar() {{
					blending = Blending.additive;
					color = Pal.turretHeat;

					x = 14f;
					y = 14f;

					height = 1f;
					divisions = 20;
					radius = 3f;
					alpha = 0.05f;
					layer = Layer.blockOver;
				}},
				new DrawLightPillar() {{
					blending = Blending.additive;
					color = Pal.turretHeat;

					x = -14f;
					y = -14f;

					height = 1f;
					divisions = 20;
					radius = 3f;
					alpha = 0.05f;
					layer = Layer.blockOver;
				}},
				new DrawLightPillar() {{
					blending = Blending.additive;
					color = Pal.turretHeat;

					x = -14f;
					y = 14f;

					height = 1f;
					divisions = 20;
					radius = 3f;
					alpha = 0.05f;
					layer = Layer.blockOver;
				}},
				new DrawLight(Pal.turretHeat.cpy().a(0.25f), 25f * 8f)
			);
		}};
		coolingTower = new GenericCrafter("cooling-tower") {{
			requirements(Category.crafting, with(
				SWItems.aluminium, 50,
				SWItems.iron, 80,
				SWItems.verdigris, 75
			));
			researchCost = mult(requirements, 10f);
			size = 3;
			health = 240;

			ambientSound = Sounds.rain;
			updateEffect = new WrapEffect(SWFx.evaporate, Color.white, 8f);
			updateEffectChance = 0.5f;
			updateEffectSpread = 0f;
			consumeLiquid(SWLiquids.steam, 110f / 60f);
			outputLiquids = LiquidStack.with(Liquids.water, 10f / 60f);

			drawer = new DrawMulti(
				new DrawRegion() {{
					name = "sw-bottom-3";
				}},
				new DrawParts() {{
					for (int i = 0; i < 3; i++) {
						int finalI = i;
						parts.add(new RegionPart("-rotator") {{
							clampProgress = false;
							outline = false;
							rotation = 120f * finalI;
							moveRot = 3f;
							progress = DrawParts.totalProgress;
						}});
					}
				}},
				new DrawRegion()
			);
		}};

//		churner = new SWGenericCrafter("churner") {{
//			requirements(Category.crafting, with());
//			size = 5;
//			rotate = true;
//
//			craftTime = 150f;
//			consume(new ConsumeSpin() {{
//				minSpeed = maxSpeed = 100f / 10f;
//
//				efficiencyScale = Interp.one;
//			}});
//			consumeItem(Items.lead, 1);
//			consumeLiquids(LiquidStack.with(
//				Liquids.oil, 100f / 60f,
//				Liquids.ozone, 2f / 60f
//			));
//			outputItems = with(SWItems.compound, 2);
//
//			outputLiquids = LiquidStack.with(SWLiquids.slurry, 50f / 60f);
//
//			drawer = new DrawMulti(
//				new DrawRegion() {{
//					name = "sw-bottom-5";
//				}},
//				new DrawLiquidTile(Liquids.oil, 3),
//				new DrawAxles() {{
//					rotationOverride = b -> ((HasSpin) b).getRotation() * -Mathf.sign(b.rotation == 1 || b.rotation == 2);
//					for (Point2 offset : Geometry.d8edge) {
//						axles.add(new Axle("-holder") {{
//							pixelWidth = 2;
//							pixelHeight = 1;
//
//							x = 13 * offset.x;
//							y = 7 * offset.y;
//
//							spinScl = 0.05f * Mathf.sign(offset.y > 0);
//
//							width = 2f;
//							height = 13f;
//
//							paletteLight = SWPal.axleLight;
//							paletteMedium = SWPal.axleMedium;
//							paletteDark = SWPal.axleDark;
//						}});
//					}
//				}},
//				new DrawAxles() {{
//					rotationOverride = DrawAxles.getSpin;
//					for (Point2 offset : Geometry.d8edge) axles.add(Axles.halfBlock.position(18f * offset.x, 8f * offset.y, 0f, 1f));
//				}},
//				new DrawParts() {{
//					for (int j : Mathf.signs) {
//						for (int i = -1; i <= 1; i++) {
//							int finalI = i;
//							parts.add(new SegmentedAxlePart() {{
//								suffix = "-wheel1";
//
//								y = -7f * j;
//								minWidth = 2f;
//								maxWidth = 4f;
//								height = 24f;
//
//								colorTo = Color.gray;
//
//								segmentSides = new int[]{0, 2, 4};
//
//								progress = DrawParts.spin.mul(-0.25f * j).mul(params -> {
//									int blockRot = Mathf.round(params.rotation / 90 - 1);
//									return -Mathf.sign(blockRot == 1 || blockRot == 2);
//								});
//								colorProgress = params -> (Mathf.cosDeg(DrawParts.spin.mul(0.05f).add(30 * j).get(params) % 120 + finalI * 120) + 1) / 2;
//
//								moves.add(new PartMove(
//									params -> Mathf.sinDeg(180 + DrawParts.spin.mul(0.05f).add(30 * j).get(params) % 120f + finalI * 120f),
//									0, 5 * j, 0
//								));
//
//								// reverse direction based on rotation
//								moves.add(new PartMove(params -> {
//									int blockRot = Mathf.round(params.rotation / 90 - 1);
//									return blockRot == 1 || blockRot == 2 ? 180 : 0;
//								}, 0, 0, 1));
//							}});
//						}
//					}
//				}},
//				new DrawParticlesDirectional() {{
//					color = Color.valueOf("313131").mul(1.5f);
//
//					rotation = 90;
//
//					particleRad = 16f;
//					particleLife = 300f;
//					particleSizeInterp = t -> Interp.circleOut.apply(Interp.slope.apply(t));
//					particles = 15;
//					fadeMargin = 0.5f;
//					alpha = 0.8f;
//				}},
//				new DrawParticlesDirectional() {{
//					seedOffset = 2;
//					color = Color.valueOf("A69A96");
//
//					rotation = 90;
//
//					particleRad = 16f;
//					particleLife = 300f;
//					particleSizeInterp = t -> Interp.circleOut.apply(Interp.slope.apply(t));
//					particles = 15;
//					fadeMargin = 0.5f;
//					alpha = 0.8f;
//				}},
//				new DrawParticlesDirectional() {{
//					seedOffset = 1;
//					color = Color.valueOf("313131").mul(1.5f);
//
//					rotation = -90;
//
//					particleRad = 16f;
//					particleLife = 300f;
//					particleSizeInterp = t -> Interp.circleOut.apply(Interp.slope.apply(t));
//					particles = 15;
//					fadeMargin = 0.5f;
//					alpha = 0.8f;
//				}},
//				new DrawParticlesDirectional() {{
//					seedOffset = 3;
//					color = Color.valueOf("A69A96");
//
//					rotation = -90;
//
//					particleRad = 16f;
//					particleLife = 300f;
//					particleSizeInterp = t -> Interp.circleOut.apply(Interp.slope.apply(t));
//					particles = 15;
//					fadeMargin = 0.5f;
//					alpha = 0.8f;
//				}},
//				new DrawRotated()
//			);
//
//			spinConfig = new SpinConfig() {{
//				resistance = 400f / 600f;
//
//				allowedEdges = new int[][]{
//					new int[]{1, 9, 11, 19},
//					new int[]{6, 14, 16, 4},
//					new int[]{11, 19, 1, 9},
//					new int[]{16, 4, 6, 14},
//				};
//			}};
//		}};
		infusingBellow = new SWGenericCrafter("infusing-bellow") {{
			requirements(Category.crafting, with(
				SWItems.bloom, 50,
				SWItems.iron, 80,
				SWItems.verdigris, 120,
				Items.silicon, 100,
				Items.graphite, 90
			));
			researchCost = mult(requirements, 5);
			size = 3;
			health = 240;

			ambientSound = Sounds.loopCultivator;
			ambientSoundVolume = 0.1f;

			warmupSpeed = 1/300f;

			craftTime = 60f;
			craftEffect = new WrapEffect(SWFx.groundWorms, SWLiquids.slurry.color, 24f);

			hasAttribute = true;
			displayEfficiency = true;
			attribute = Attribute.oil;
			minEfficiency = 4.5f;
			baseEfficiency = 0f;
			boostScale = 1f / 4.5f;
			maxBoost = 2f;

			scaleLiquidConsumption = true;
			consume(new ConsumeSpin() {{
				minSpeed = 5f / 10f;
				maxSpeed = 15f / 10f;

				showGraph = true;
				minEfficiency = 0.5f;
				maxEfficiency = 2f;

				efficiencyScale = a -> Interp.pow2.apply(Mathf.map(a, 0.5f, 1.5f, 0, 1)) * 1.5f + 0.5f;
			}});
			consumeLiquids(LiquidStack.with(
				SWLiquids.slurry, 50f / 60f,
				Liquids.hydrogen, 1f / 60f
			));
			outputLiquids = LiquidStack.with(Liquids.oil, 25f / 60f);

			drawer = new DrawMulti(
				new DrawRegion() {{
					name = "sw-bottom-3";
				}},
				new DrawParticles() {{
					color = Liquids.hydrogen.color;
					reverse = true;

					particles = 9;
					particleLife = 300;
					particleSizeInterp = a -> Interp.circleOut.apply(Interp.slope.apply(a));
				}},
				new DrawParticles() {{
					color = Liquids.oil.color.cpy().mul(1.5f);

					rotateScl = 6f;
					particles = 11;
					particleLife = 300;
					particleSizeInterp = a -> Interp.circleOut.apply(Interp.slope.apply(a));
				}},
				new DrawAxles() {{
					rotationOverride = DrawAxles.getSpin;
					for (Point2 offset : Geometry.d4) axles.add(Axles.halfBlock.position(10f * offset.x, 10f * offset.y, offset.y == 0 ? 0f : -90f, 1f));
				}},
				new DrawRegion(),
				new DrawParts() {{
					hasIcon = false;

					parts.add(new RegionPart("-bellow") {{
						outline = false;
						clampProgress = false;
						layer = Layer.flyingUnitLow - 1;

						color = Color.white.cpy().a(0);
						colorTo = Color.white;

						xScl = yScl = 64f / 160f;
						growX = growY = 96f / 160f;

						progress = p -> ModSettings.scaleOpacity(Mathf.clamp(Core.camera.position.dst(p.x, p.y) / (20f * (xScl + growProgress.get(p) * growX))));
						growProgress = p -> (Mathf.absin(DrawParts.totalProgress.get(p), 20f, 0.1f) + 0.9f) * DrawParts.warmup.curve(Interp.pow5Out).get(p);

						moves.add(new DrawPart.PartMove(
							p -> Parallax.getParallaxFrom(p.x, Core.camera.position.x, DrawParts.warmup.curve(Interp.smooth).get(p)) - p.x,
							1, 0, 0
						));
						moves.add(new DrawPart.PartMove(
							p -> Parallax.getParallaxFrom(p.y, Core.camera.position.y, DrawParts.warmup.curve(Interp.smooth).get(p)) - p.y,
							0, 1, 0
						));
					}});
				}}
			);

			spinConfig = new SpinConfig() {{
				resistance = 10f/600f;

				allowedEdges = new int[][]{
					new int[]{0, 3, 6, 9}
				};
			}};
		}};
		flareStack = new StackableGenericCrafter("flare-stack") {{
			requirements(Category.crafting, with(
				SWItems.iron, 20,
				Items.graphite, 30
			));
			size = 1;

			boost = -1f;
			addBoost = true;
			scaleLiquidConsumption = true;

			ambientSound = Sounds.loopFire;
			ambientSoundVolume = 0.005f;

			craftTime = 5;
			craftEffect = new ParallaxFireEffect() {{
				baseHeight = 2;

				minRadius = 2;
				maxRadius = 4;

				taper = 0.5f;
			}};
			consumeLiquid(SWLiquids.gas, 50f / 60f);
			outputLiquids = LiquidStack.with(SWLiquids.slurry, 25f / 60f);

			drawer = new DrawMulti(
				new DrawRegion(),
				new DrawLightPillar() {{
					layer = Layer.power + 1;
					layerHeightOffset = 0.001f;

					sprite = "sw-flare-stack-stack";

					divisions = 20;
					height = 2f;
					radius = 1f;
					radiusTo = 0.75f;

					warmupCurve = Interp.one;
				}},
				new DrawLight(Pal.darkFlame.cpy().a(0.2f), 2.5f * 8f)
			);
		}};
		distillery = new StackableGenericCrafter("distillery") {{
			requirements(Category.crafting, with(
				SWItems.iron, 120,
				SWItems.aluminium, 120,
				SWItems.bloom, 80,
				Items.graphite, 100,
				Items.silicon, 90
			));
			size = 3;

			connectSide = new boolean[]{false, true, false, true};
			minBoost = 0;
			boost = 0.25f;
			addBoost = true;

			ambientSound = Sounds.loopExtract;

			craftTime = 540f;
			consumeItem(SWItems.coke, 1);
			consumeLiquid(Liquids.oil, 100f / 180f);
			consume(new Consume() {
				@Override
				public void apply(Block block) {
					if(SWLiquids.slurry.id < block.liquidFilter.length) block.liquidFilter[SWLiquids.slurry.id] = true;
					if(SWLiquids.gas.id < block.liquidFilter.length) block.liquidFilter[SWLiquids.gas.id] = true;
				}
			}).optional(true, false);
			consume(new ConsumeBuilding(b -> ((StackableGenericCrafterBuild) b).tiling != 0));

			liquidOutputDirections = new int[]{1, 3};
			outputLiquids = LiquidStack.with(
				SWLiquids.gas, 50f / 60f,
				SWLiquids.slurry, 50f / 60f
			);

			drawer = new DrawMulti(
				new DrawBitmask("-tiles", b -> {
					int tiling = ((StackableGenericCrafterBuild) b).tiling;

					return (tiling & 2) / 2 + (tiling & 8) / 4;
				}) {{
					tileWidth = 112;
					tileHeight = 96;
					layer = Layer.block + 0.01f;
				}}
			);
		}};
		oilBoiler = new StackableGenericCrafter("oil-boiler") {{
			requirements(Category.crafting, with(
				SWItems.iron, 80,
				SWItems.aluminium, 120,
				SWItems.bloom, 100,
				Items.graphite, 130,
				Items.silicon, 70
			));
			researchCost = mult(requirements, 10);
			size = 3;
			health = 240;

			Effect smokeEffect = new ParticlePillarEffect() {{
				color1 = color2 = Color.white;

				lifetime = 150f;

				particles = 2;
				radius = 2f;
				sizeMin = 2f;
				sizeMax = 4f;

				heightInterp = Interp.pow2Out;
				sizeInterp = a -> Interp.pow2Out.apply(1 - a);
				alphaInterp = a -> Interp.circleOut.apply(Mathf.slope(a));
			}};
			updateEffect = new Effect() {
				@Override
				public void create(float x, float y, float rotation, Color color, Object data) {
					Building at = Vars.world.buildWorld(x, y);

					if (at instanceof StackableGenericCrafterBuild stack) {
						switch (stack.tiling) {
							case 2 -> {
								if (Mathf.chance(0.2f)) smokeEffect.create(x, y - 4f, 0, Color.white, null);
							}
							case 8 -> {
								if (Mathf.chance(0.2f)) smokeEffect.create(x, y + 4, 0, Color.white, null);
							}
							case 10 -> {
								if (Mathf.chance(0.2f)) smokeEffect.create(x, y, 0, Color.white, null);
								if (Mathf.chance(0.2f)) smokeEffect.create(x, y + 12f, 0, Color.white, null);
								if (Mathf.chance(0.2f)) smokeEffect.create(x, y - 12f, 0, Color.white, null);
							}
							default -> {
								if (Mathf.chance(0.2f)) smokeEffect.create(x, y, 0, Color.white, null);
							}
						}
					}
				}
			};
			updateEffectSpread = 1f;
			updateEffectChance = 0.5f;

			scaleLiquidConsumption = true;
			consumeLiquids(LiquidStack.with(
				Liquids.water, 20f / 60f,
				Liquids.oil, 50f / 60f
			));
			outputLiquids = LiquidStack.with(SWLiquids.steam, 200f / 60f);
			boost = 2f;

			Func<Vec2, DrawLightPillar> lights = pos -> new DrawLightPillar() {{
				blending = Blending.additive;
				color = Pal.turretHeat;

				x = pos.x;
				y = pos.y;

				topOffsetX = Mathf.sign(pos.x) * 8f;

				height = 1f;
				heightWeaveMag = 0.1f;
				heightWeaveScl = 40f + ((float) Math.random()) * 10f - 5f;
				divisions = 20;
				radius = 1.5f;
				radiusTo = 0.5f;
				alpha = 0.2f;
				layer = Layer.blockOver;
			}};
			drawer = new DrawMulti(
				new DrawBitmask("-tiles", b -> {
					int tiling = ((StackableGenericCrafterBuild) b).tiling;

					return (tiling & 2) / 2 + (tiling & 8) / 4;
				}, 96),
				new DrawCondition(
					new DrawMulti(
						lights.get(new Vec2(7.25f, 4)),
						lights.get(new Vec2(-7.25f, 4)),
						lights.get(new Vec2(7.25f, -4)),
						lights.get(new Vec2(-7.25f, -4))
					),
					b -> ((StackableGenericCrafterBuild) b).tiling == 0
				),
				new DrawCondition(
					new DrawMulti(
						lights.get(new Vec2(7.25f, 0)),
						lights.get(new Vec2(-7.25f, 0)),
						lights.get(new Vec2(7.25f, -8)),
						lights.get(new Vec2(-7.25f, -8)),
						lights.get(new Vec2(7.25f, 8)),
						lights.get(new Vec2(-7.25f, 8))
					),
					b -> ((StackableGenericCrafterBuild) b).tiling == 2 ^ ((StackableGenericCrafterBuild) b).tiling == 8
				),
				new DrawCondition(
					new DrawMulti(
						lights.get(new Vec2(7.25f, 4)),
						lights.get(new Vec2(-7.25f, 4)),
						lights.get(new Vec2(7.25f, -4)),
						lights.get(new Vec2(-7.25f, -4)),

						lights.get(new Vec2(7.25f, 8)),
						lights.get(new Vec2(-7.25f, 8)),
						lights.get(new Vec2(7.25f, -8)),
						lights.get(new Vec2(-7.25f, -8))
					),
					b -> ((StackableGenericCrafterBuild) b).tiling == 10
				),
				new DrawLight(Pal.darkFlame.cpy().a(0.5f), 10f * 8f)
			);
		}};
	}
}
