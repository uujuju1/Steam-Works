package sw.content;

import arc.graphics.*;
import arc.graphics.g2d.*;
import arc.math.*;
import arc.math.geom.*;
import arc.util.*;
import mindustry.content.*;
import mindustry.entities.*;
import mindustry.entities.abilities.*;
import mindustry.entities.bullet.*;
import mindustry.entities.effect.*;
import mindustry.entities.part.*;
import mindustry.entities.pattern.*;
import mindustry.gen.*;
import mindustry.graphics.*;
import mindustry.type.*;
import mindustry.type.weapons.*;
import sw.*;
import sw.ai.*;
import sw.entities.bullet.*;
import sw.entities.part.*;
import sw.gen.*;
import sw.graphics.*;
import sw.type.*;
import sw.type.units.*;

public class SWUnitTypes {
  public static UnitType
		soar, volare,
		ballistra,
		wisp, tempest,
		ballLightning, shade,

	  lambda, rho, psi;

  public static void load() {
		//region copters
		soar = new SWUnitType("soar") {{
			health = 250;
			speed = 2f;
			accel = drag = 0.05f;
			rotateSpeed = 6f;
			fallSpeed = 0.005f;
			armor = 5;

			wrecks = 4;

      hitSize = 10;
			engineSize = 0f;

			flying = lowAltitude = true;

			range = maxRange = 120f;

			rotors.add(new UnitRotor("-rotor", true) {{
				x = 0f;
				y = 3.75f;
        blades = 3;

				mirrored = true;

				speed = 10f;
				shineSpeed = -2f;
				
				blurAlpha = 0.4f;

				rotorSoundVolume = 0.5f;
			}});

			weapons.addAll(
				new Weapon("sw-soar-cannon") {{
					x = 7f;
					y = 5.5f;
					layerOffset = -0.01f;

          reload = 60f;

          recoil = 4f;
          recoilTime = 60f;

          shootSound = Sounds.shootArtillery;
					bullet = new BasicBulletType(4, 30) {{
            recoil = 1f;

            width = 10f;
            height = 16f;
            lifetime = 30f;

						hitEffect = despawnEffect = Fx.hitBulletBig;

            trailEffect = Fx.disperseTrail;
            trailInterval = 1f;
            trailRotation = true;
            trailColor = Pal.accent;
					}};
				}}
			);
		}};
		
		volare = new SWUnitType("volare") {{
			health = 1200;
			speed = 2f;
			accel = drag = 0.05f;
			rotateSpeed = 3f;
			fallSpeed = 0.005f;
			wrecks = 5;
			armor = 10f;
			
			hitSize = 38f;
			engineSize = 0f;
			
			flying = lowAltitude = true;
			
			rotors.add(
				new UnitRotor("-rotor-small", true) {{
					x = 0;
					y = -9.75f;
					rotation = 90f;
					blades = 2;

					mirrored = true;
					
					speed = 8f;
					shineSpeed = -2f;

					rotorSoundVolume = 0.5f;
				}},
				new UnitRotor("-rotor", true) {{
					x = 12f;
					y = 3;
					blades = 3;
					
					mirrored = true;
					
					speed = 12f;
					shineSpeed = -3f;
					
					blurAlpha = 0.5f;

					rotorSoundVolume = 0.5f;
				}}
			);
			
			weapons.add(
				new Weapon("sw-volare-slag-gun") {{
					mirror = true;
					layerOffset = -0.01f;
					
					x = 4.5f;
					y = 13.75f;
					shootY = 6;
					
					reload = 1f;
					
					recoil = 0.5f;
					recoilTime = 60f;
					
					shootCone = 361;
					
					activeSound = Sounds.loopSpray;
					shootSound = Sounds.none;
					bullet = new LiquidBulletType(Liquids.slag) {{
						puddleSize = 12f;
						
						shootEffect = Fx.hitLiquid;
						orbSize = 2f;
						despawnHit = true;
					}};
				}},
				new Weapon("sw-volare-coil") {{
					mirror = true;
					
					x = 6.5f;
					y = 4f;
					shootY = 6f;
					
					reload = 90f;
					
					recoil = 2f;
					recoilTime = 45f;
					
					rotate = true;
					rotationLimit = 30f;
					
					shootSound = Sounds.shootEnergyField;
					
					bullet = new BasicBulletType(3f, 40f, "circle-bullet") {{
						lifetime = 70f;
						
						width = height = 6f;
						shrinkY = shrinkX = 0;
						
						frontColor = backColor = Pal.missileYellow;
						
						intervalBullets = 3;
						bulletInterval = 1;
						
						lightningColor = Pal.missileYellow;
						lightning = 10;
						lightningLength = 5;
						lightningLengthRand = 3;
						lightningDamage = 30;
						
						intervalBullet = new LightningBulletType() {{
							damage = 10f;
							
							lightningColor = Pal.missileYellow;
							lightningDamage = 10;
							lightningLength = 3;
							lightningLengthRand = 2;
						}};
					}};
				}}
			);
		}};
		//endregion

		ballistra = new SWUnitType("ballistra") {{
			health = 1500;
			speed = 0.7f;
			rotateSpeed = 2f;
			hitSize = 20f;

			wrecks = 5;
			
			omniMovement = false;
			
			outlineColor = Color.valueOf("2D2F39");
			
			range = maxRange = 160f;

			treadRects = new Rect[]{
				new Rect(8, 12, 21, 35),
				new Rect(25, 73, 20, 32)
			};
			treadTimes = new int[]{7, 8};
			
			weapons.add(new Weapon("sw-ballistra-cannon") {{
				mirror = false;
				
				x = 0f;
				y = -1f;
				shootY = 12f;
				
				reload = 30f;
				recoil = 2f;
				recoilTime = 60f;
				
				rotate = true;
				rotateSpeed = 3f;
				
				shootSound = Sounds.blockExplode2Alt;
				bullet = new RailBulletType() {{
					length = 180f;
					damage = 60f;
					
					pierceCap = 4;
					pierceDamageFactor = 0.05f;
					
					hitColor = Pal.missileYellowBack;
					
					pierceEffect = new Effect(20f, e -> {
						Lines.stroke(e.foutpowdown());
						Draw.color(Color.white, Pal.missileYellowBack, e.finpow());
						for(int i : Mathf.signs) {
							Lines.lineAngle(
								e.x + Angles.trnsx(e.rotation + 180f + 30f * i, 4f * e.finpow()),
								e.y + Angles.trnsy(e.rotation + 180f + 30f * i, 4f * e.finpow()),
								e.rotation + 180f + 30f * i,
								2f * e.foutpow()
							);
						}
					});
					lineEffect = new Effect(10f, e -> {
						if (!(e.data instanceof Vec2 data)) return;
						Tmp.v1.set(e.x, e.y).lerp(data, e.finpowdown());
						Lines.stroke(2f * e.foutpowdown());
						Draw.color(Color.white, Pal.missileYellowBack, e.finpow());
						Lines.line(Tmp.v1.x, Tmp.v1.y, data.x, data.y);
					});
					endEffect = Fx.hitBulletColor;
				}};
			}});
		}};
	  
	  wisp = new SWUnitType("wisp") {{
			health = 350;
		  speed = 2f;
		  accel = drag = 0.05f;
		  rotateSpeed = 6f;
			outlineLayerOffset = -0.002f;
			omniMovement = false;
			circleTarget = true;
			range = maxRange = 15f * 8f;
			hitSize = 10f;

			flowfieldPathType = SWVars.pathfind.costPrefferingEmpty;
			pathCost = SWVars.pathfind.getCost(SWVars.pathfind.costPrefferingEmpty);
			
//			aiController = FlyingAI::new;
			
			wrecks = 3;
			
			lightRadius = 40f;
			lightOpacity = 0.1f;
			lightColor = Color.scarlet;
			
			loopSound = Sounds.loopFire;
			loopSoundVolume = 1f;
			
			parts.addAll(
				new RegionPart("-support") {{
					outline = false;
					
					layerOffset = 0.001f;
				}},
				new RegionPart("-gear") {{
					mirror = true;
					
					outlineLayerOffset = 0f;
					
					x = 4.75f;
					
					moveRot = -360f;
					
					progress = PartProgress.time.loop(240f);
				}},
				new RegionPart("-gear-big") {{
					y = 2f;
					
					layerOffset = -0.001f;
					outlineLayerOffset = 0f;
					
					moveRot = 360f;
					
					progress = PartProgress.time.loop(480f);
				}}
			);
			
			weapons.add(new Weapon() {{
				mirror = false;
				rotate = true;
				linearWarmup = true;
				
				x = 0f;
				y = 0f;
				
				reload = 180f;
				rotateSpeed = 360f;
				recoil = 0;
				
				minWarmup = 0.999f;
				shootWarmupSpeed = 1f / 90f;
				
				shootY = 0f;
				
				shootSound = Sounds.shootArtillery;
				
				parts.addAll(
					new EffectSpawnerPart() {{
						effect = SWFx.wispFire;
						
						effectChance = 0.5f;
						
						progress = PartProgress.warmup.mul(0.8f).mul(
							PartProgress.reload.inv()
						).add(0.2f);
					}},
					new ShapePart() {{
						circle = true;
						
						layer = Layer.effect;
						
						radius = 2f;
						
						color = Pal.turretHeat.cpy().mul(3f);
						colorTo = Pal.accent;
						
						progress = PartProgress.warmup.mul(PartProgress.reload.inv());
					}}
				);
				
				bullet = new BulletType(3f, 30f) {{
					parts.addAll(
						new ShapePart() {{
							circle = true;
							
							radius = 1f;
							
							x = 3f;
							y = 0.75f;
							moveX = -6.4f;
							moveY = 3f;
							
							color = Pal.accent;
							colorTo = Pal.turretHeat;
							
							progress = PartProgress.time.add(9f).loop(60f).curve(Interp.slope).curve(Interp.sine);
						}},
						new ShapePart() {{
							circle = true;
							
							radius = 1.1f;
							
							x = 2.6f;
							y = -1.2f;
							moveX = -4f;
							moveY = 4f;
							
							color = Pal.accent;
							colorTo = Pal.turretHeat;
							
							progress = PartProgress.time.add(18f).loop(60f).curve(Interp.slope).curve(Interp.sine);
						}},
						new ShapePart() {{
							circle = true;
							
							radius = 1.8f;
							
							x = 1.2f;
							y = -1.8f;
							moveX = 1f;
							moveY = 4f;
							
							color = Pal.accent;
							colorTo = Pal.turretHeat;
							
							progress = PartProgress.time.add(34f).loop(60f).curve(Interp.slope).curve(Interp.sine);
						}},
						new ShapePart() {{
							circle = true;
							
							radius = 1.7f;
							
							x = 1f;
							y = -0.1f;
							moveX = -2.7f;
							moveY = -1.6f;
							
							color = Pal.accent;
							colorTo = Pal.turretHeat;
							
							progress = PartProgress.time.add(22f).loop(60f).curve(Interp.slope).curve(Interp.sine);
						}},
						new ShapePart() {{
							circle = true;
							
							radius = 2f;
							
							x = -1.9f;
							y = -1.2f;
							moveX = 1.9f;
							moveY = -0.8f;
							
							color = Pal.accent;
							colorTo = Pal.turretHeat;
							
							progress = PartProgress.time.add(38f).loop(60f).curve(Interp.slope).curve(Interp.sine);
						}}
					);
					
					var e = new WrapEffect(
						new Effect(120f, SWFx.parallaxFire.renderer)
							.layer(Layer.effect + 1)
							.followParent(false),
						Color.white,
						16f
					);
					
					lifetime = 60f;
					
					homingRange = 180f;
					homingPower = 3f / 200f;
					
					lightOpacity = 0.1f;
					lightColor = Color.scarlet;
					
					shootEffect = new MultiEffect(e, e, e, e, e, e);
					
					trailEffect = new MultiEffect(
						new WrapEffect(SWFx.parallaxFire, Color.white, 4f),
						new Effect(90f, effect -> Drawf.light(effect.x, effect.y, 6f * effect.foutpow(), Color.scarlet, 0.1f))
					);
					trailInterval = 2.5f;
					
					despawnEffect = new MultiEffect(e, new Effect(90f, effect -> Drawf.light(effect.x, effect.y, 24f * effect.foutpow(), Color.scarlet, 0.1f)));
					hitEffect = Fx.none;
					
					fragBullets = 5;
					fragBullet = new BulletType(2f, 20f) {{
						parts.add(new ShapePart() {{
							circle = true;
							radius = 1f;
							color = Pal.accent;
							colorTo = Pal.turretHeat;
							
							progress = DrawPart.PartProgress.time.loop(60f).curve(Interp.slope).curve(Interp.sine);
						}});
						
						lifetime = 30f;
						
						homingRange = 60f;
						homingPower = 3f / 200f;
						
						lightOpacity = 0.1f;
						lightColor = Color.scarlet;
						
						trailEffect = new MultiEffect(
							new WrapEffect(SWFx.parallaxFire, Color.white, 4f),
							new Effect(90f, effect -> Drawf.light(effect.x, effect.y, 6f * effect.foutpow(), Color.scarlet, 0.1f))
						);
						trailInterval = 2.5f;
						
						despawnEffect = new MultiEffect(e, new Effect(90f, effect -> Drawf.light(effect.x, effect.y, 24f * effect.foutpow(), Color.scarlet, 0.1f)));
						hitEffect = Fx.none;
					}};
				}};
			}});
	  }};

		tempest = new SWUnitType("tempest") {{
			health = 1000;
			speed = 2f;
			accel = drag = 0.05f;
			rotateSpeed = 3f;
			armor = 15;
			hitSize = 12;

			range = 200f;
			maxRange = 160f;
			engineSize = 0;
			useEngineElevation = false;

			outlineLayerOffset = -0.002f;

			engines.add(new LinearEngine(0f, -5f, 3.5f, 8f, 10f, 270f));
			setEnginesMirror(new LinearEngine(5.5f + Mathf.sqrt(5f) * 6.5f / 4f / 2f / Mathf.sqrt(5f) * 2f, -2.25f + Mathf.sqrt(5f) * 6.5f / 4f / 2f / Mathf.sqrt(5f), Mathf.sqrt(5f) * 6.5f / 4f, 10f, 12f, 270f + 26.6f));

			for (int i : Mathf.signs) {
				parts.add(
					new RegionPart("-mill") {{
						clampProgress = false;
						layerOffset = -0.001f;

						x = 4f * i;
						y = 1f;
						rotation = 90f;

						moves.add(new PartMove(
							params -> Mathf.mod(-params.rotation, 360f) + Mathf.mod(params.rotation - PartProgress.time.get(params) * i, 90f),
							0, 0,
							1f
						));
					}},
					new RegionPart("-mill") {{
						clampProgress = false;
						layerOffset = -0.001f;

						x = 4f * i;
						y = 1f;

						color = SWPal.whiteClear;
						colorTo = Color.white;

						progress = params -> Mathf.mod(params.rotation - PartProgress.time.get(params) * i, 90f) / 90f;

						moves.add(new PartMove(
							params -> Mathf.mod(-params.rotation, 360f) + Mathf.mod(params.rotation - PartProgress.time.get(params) * i, 90f),
							0, 0,
							1f
						));
					}}
				);
			}

			weapons.add(new Weapon() {{
				mirror = false;
				x = y = 0f;
				reload = 30;
				recoil = 0f;

				shootSound = Sounds.shootFlame;
				shoot = new ShootSummon() {{
					shots = 6;
					shotDelay = 5;

					radius = 6f;
					spread = 45f;
				}
					// iirc there is no spawning it in a non-random circle offset
					@Override
					public void shoot(int totalShots, BulletHandler handler, @Nullable Runnable barrelIncrementer){
						for(int i = 0; i < shots; i++){
							Tmp.v1.trns(90f + Mathf.range(spread), radius);

							handler.shoot(x + Tmp.v1.x, y + Tmp.v1.y, Tmp.v1.angle() - 90f, firstShotDelay + shotDelay * i);
						}
					}
				};
				shootY = 2;
				bullet = new BulletType(4f, 5) {{
					lifetime = 200f / 4f;
					ammoMultiplier = 6f;

					hitSize = 8;
					pierce = true;
					pierceBuilding = true;

					status = StatusEffects.burning;
					statusDuration = 180f;

					trailEffect = Fx.disperseTrail;
					trailColor = Pal.accent;
					trailInterval = 1f;
					trailRotation = true;

					hitSound = Sounds.shootFlame;
					hitEffect = Fx.hitBulletBig;
					shootEffect = SWFx.shootTempest;
					smokeEffect = Fx.none;
					despawnHit = true;
				}};
			}});
		}};

		ballLightning = new BallUnitType("ball-lightning") {{
			controller = u -> new RandomAI();
			omniMovement = false;
			hidden = true;
			lifetime = 600f;

			speed = 4f;
			sizeScl = 6f;
			hitSize = 12f;

			groundLayer = flyingLayer = Layer.effect - 2f;

			accel = 0.01f;
			drag = 0f;

			fallEffect = fallEngineEffect = Fx.none;
			deathExplosionEffect = SWFx.ballDeath;
			createScorch = false;

			abilities.add(
				new MoveLightningAbility(2f, 12, 0.25f, 0f, 1f, 4f, Pal.lancerLaser) {{
					shootEffect = Fx.none;

					bullet = new BulletType() {{
						instantDisappear = true;
						despawnHit = true;
						collides = false;

						hitEffect = despawnEffect = Fx.none;

						lightning = 2;
						lightningDamage = 1f;
						lightningLength = 8;
						lightningCone = 360f;
						lightningColor = Pal.lancerLaser;
					}};
				}},
				new EnergyFieldAbility(1f, 20f, 120f) {{
					maxTargets = 2;

					effectRadius = 0f;

					color = Pal.lancerLaser;
				}}
			);
		}};

		shade = new BallUnitType("shade") {{
			controller = u -> new RandomAI() {{
				turnSpeed = 20f;
				homeToTarget = true;
			}};
			omniMovement = false;
			hidden = true;
			lifetime = 600f;
			crashDamageMultiplier = 0f;

			speed = 4f;
			sizeScl = 6f;
			hitSize = 12f;
			tint = Color.black;

			range = 60f;
			maxRange = 120f;

			accel = 0.01f;
			drag = 0f;

			fallEffect = fallEngineEffect = Fx.none;
			deathExplosionEffect = new MultiEffect(
				new ParticleEffect() {{
					colorFrom = Color.black.cpy().a(0.75f);
					colorTo = Color.clear;

					particles = 12;

					interp = Interp.pow2Out;

					sizeFrom = 8f;
					sizeTo = 3f;

					length = 40f;

				}}.layer(Layer.effect + 1f),
				new WaveEffect() {{
					colorFrom = colorTo = Color.black.cpy().a(0.75f);

					sizeTo = 80f;
					strokeFrom = 4f;

					interp = Interp.pow2Out;
				}}.layer(Layer.effect + 1f)
			);
			createScorch = false;

			weapons.add(new Weapon() {{
				mirror = false;

				x = y = 0;

				rotate = true;
				rotateSpeed = 360f;

				reload = 5f;
				shootSound = Sounds.wreckFallBig;
				soundPitchMin = 0.2f;
				soundPitchMax = 0.6f;
				bullet = new RailBulletType() {{
					length = 60f;
					damage = 10f;

					pierceCap = 1;

					hitColor = Color.black;

					shootEffect = smokeEffect = Fx.none;
					pierceEffect = new ParticleEffect() {{
						lifetime = 180f;
						length = 8f;

						colorFrom = Color.black.cpy().a(0.5f);
						colorTo = Color.clear;

						sizeFrom = 3f;

						sizeInterp = Interp.pow2In;
					}}.layer(Layer.effect + 1f);
					lineEffect = new Effect(60f, e -> {
						if (!(e.data instanceof Vec2 data)) return;
						Vec2 temp = SWFx.temp;
						Rand rand = SWFx.rand;

						Draw.color(e.color, 0.75f);

						rand.setSeed(e.id);

						int lineParticles = 5;
						for (int i = 0; i < lineParticles; i++) {
							temp.set(e.x, e.y).lerp(data, (float) i / lineParticles + (1f - (float) i / lineParticles) * rand.random(1f) + 1f / lineParticles * rand.range(1f) * e.fin(Interp.smooth));
							Fill.circle(temp.x, temp.y, rand.random(2f, 4f) * e.foutpowdown());
						}

						Lines.stroke(4f * e.foutpow());
						Lines.circle(data.x, data.y, 20f * e.finpow());

						e.scaled(15f, b -> {
							Angles.randLenVectors(e.id, 3, 20f * b.finpow(), data.angleTo(e.x, e.y) + 180f, 10f, (x, y) -> {
								Fill.circle(e.x + x, e.y + y, rand.random(2f, 4f) * b.foutpowdown());
							});
						});
					}).layer(Layer.effect + 1f);
				}};
			}});

			abilities.add(new MoveEffectAbility(0, 0, Color.white, new WrapEffect(SWFx.skyWorms, Color.black, 12f), 15f) {{
				minVelocity = 0f;
			}});
		}};
	  
	  //region core
    lambda = new SWUnitType("lambda") {{
			health = 300;
			speed = 1;
			hitSize = 8f;
			range = maxRange = 100;
			engineSize = engineOffset = shadowElevationScl = 0f;
			fallSpeed = buildSpeed = 1f;
			mineTier = 1;
			mineSpeed = 5;
			boostMultiplier = 5f;
	    coreUnitDock = lowAltitude = true;
			canDrown = false;
			groundLayer = flyingLayer = Layer.flyingUnitLow;

			legCount = 8;
			legGroupSize = 2;
			legForwardScl = 0f;
	    legBaseOffset = 4f;
	    legExtension = -2f;
	    legLength = 14f;
			legContinuousMove = true;
			stepSound = Sounds.none;

			weapons.add(
				new Weapon("sw-lambda-weapon") {{
					x = 4.75f;
					y = 2.5f;
					reload = 60;
					layerOffset = -0.001f;
					shootSound = Sounds.shootBreach;
					shoot = new ShootPattern() {{
						shots = 3;
						shotDelay = 5;
					}};

					bullet = new BasicBulletType(2f, 7) {{
						lifetime = 50f;
						trailLength = 10;
						trailWidth = 1f;

						buildingDamageMultiplier = 0.01f;
					}};
				}}
			);
    }};
		
		rho = new SWUnitType("rho") {{
			health = 250;
			speed = 4f;
			accel = drag = 0.05f;
			hitSize = 8f;
			
			float r = range = maxRange = 100f;
			
			engineSize = engineOffset = shadowElevationScl = 0;
			
			fallSpeed = 1f;
			buildSpeed = 1f;
			mineTier = 1;
			mineSpeed = 5;
			
			coreUnitDock = true;
			flying = true;
			
			outlineLayerOffset = -0.002f;
			
			parts.add(new RegionPart("-gear") {{
				x = 0f;
				y = -5f;
				
				layerOffset = -0.001f;
				
				progress = DrawPart.PartProgress.time.mul(1/300f).mod(1);
				moveRot =  360f;
			}});
			
			weapons.add(new Weapon() {{
				x = y = 0;
				mirror = false;
				
				reload = 15f;
				
				shootSound = SWSounds.chain;
				soundPitchMin = 0.3f;
				soundPitchMax = 0.4f;
				
				bullet = new SegmentBulletType() {{
					layer = Layer.bullet - 0.03f;
					
					sprite = "sw-rho-tentacle";
					spriteLength = 8f;
					spriteExtension = 6f;
					
					lengthInterp = a -> (1f - 4 * Mathf.pow(Math.max(0.5f, a) - 0.5f, 2f)) * Math.min(1, 16 * a * a);
					
					damage = 10f;
					buildingDamageMultiplier = 0f;
					attackTime = 0.25f;
					
					minLength = 100f;
					length = 200f;
					
					rangeOverride = r;
				}};
			}});
		}};

		psi = new SWUnitType("psi") {{
			health = 250;
			speed = 4f;
			accel = drag = 0.05f;
			rotateSpeed = 3f;
			fallSpeed = 0.005f;
			hitSize = 20f;
			buildSpeed = 1.25f;
			mineTier = 1;
			mineSpeed = 10;

			flying = true;

			for (Point2 offset : Geometry.d8edge) {
				parts.add(new RegionPart("-gear") {{
					layerOffset = -0.001f;

					x = 5.5f * offset.x;
					y = 5.5f * offset.y;

					moveRot = offset.x * offset.y * 360;

					progress = PartProgress.time.loop(360f);
				}});
			}

			rotors.add(
				new UnitRotor("-rotor", true) {{
					x = 12f;
					y = 0f;
					rotation = 90f;
					blades = 2;

					mirrored = true;

					speed = 12f;
					shineSpeed = -3f;

					blurAlpha = 0.5f;
				}}
			);

			for (int i : Mathf.signs) {
				rotors.add(
					new UnitRotor("-rotor-vertical", true) {{
						x = 0f;
						y = 12f * i;
						rotation = 0f;
						blades = 2;
						genSprites = i == 1;

						speed = 12f * i;
						shineSpeed = -3f * i;

						blurAlpha = 0.5f;
					}}
				);
			}

			weapons.add(new TeleportWeapon(120f));

			for (Point2 offset : Geometry.d4) {
				weapons.add(new RepairBeamWeapon() {{
					x = 12f * offset.x;
					y = 12f * offset.y;

					rotate = true;
					rotateSpeed = 361f;
					minWarmup = 0.8f;
					mirror = false;

					shootY = 0f;
					beamWidth = 0.7f;
					aimDst = 0f;
					shootCone = 15f;

					repairSpeed = 10f;
					fractionRepairSpeed = 0f;
					recentDamageMultiplier = 0f;

					targetUnits = targetBuildings = true;
					laserColor = Pal.accent;
					healColor = Pal.accent;

					bullet = new BulletType(){{
						maxRange = 120f;
					}};
				}});
			}
		}};
		//endregion
  }
}
