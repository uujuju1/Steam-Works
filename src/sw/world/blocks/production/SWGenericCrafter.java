package sw.world.blocks.production;

import arc.audio.*;
import arc.func.*;
import arc.graphics.g2d.*;
import arc.util.*;
import arc.util.io.*;
import mindustry.*;
import mindustry.ctype.*;
import mindustry.entities.units.*;
import mindustry.game.*;
import mindustry.gen.*;
import mindustry.graphics.*;
import mindustry.type.*;
import mindustry.world.*;
import mindustry.world.blocks.production.*;
import mindustry.world.consumers.*;
import mindustry.world.meta.*;
import sw.world.graph.*;
import sw.world.interfaces.*;
import sw.world.meta.*;
import sw.world.modules.*;

public class SWGenericCrafter extends AttributeCrafter {
	public SpinConfig spinConfig;

	public boolean researchConsumers = true;

	public boolean hasAttribute = false;

	public boolean consumerScaleEfficiency = true;

	public boolean forceDrawStatus = false;

	/*
	* ScaleLiquidConsumption makes it so that instead of the attribute boosting the craft time directly it boosts the efficiency instead
	*/

	public float outputRotation = -1;
	public float outputRotationForce = 0;
	public boolean speedScales = false;
	public boolean forceScales = false;

	public boolean rotateCraftEffect = false;
	public Sound craftSound = Sounds.none;
	public float craftSoundVolume = 1f;
	
	public float ambientSoundPitch = 1f;

	public SWGenericCrafter(String name) {
		super(name);
		displayEfficiency = false;
	}

	@Override public boolean canPlaceOn(Tile tile, Team team, int rotation) {
		return super.canPlaceOn(tile, team, rotation) || !hasAttribute;
	}

	@Override
	public void drawPlanRegion(BuildPlan plan, Eachable<BuildPlan> list) {
		if (spinConfig != null) spinConfig.drawPlace(this, plan.x, plan.y, plan.rotation, true);
		drawer.drawPlan(this, plan, list);
	}

	@Override
	public void drawPlanConfigTop(BuildPlan plan, Eachable<BuildPlan> list) {
		drawer.drawPlan(this, plan, list);
	}

	@Override
	public void init() {
		super.init();
		if (spinConfig != null) spinConfig.init(this);
	}

	@Override
	public void getDependencies(Cons<UnlockableContent> cons){
		//just requires items
		for(ItemStack stack : requirements){
			cons.get(stack.item);
		}

		if (researchConsumers) for(var c : consumeBuilder){
			if(c.optional) continue;

			if(c instanceof ConsumeItems i){
				for(ItemStack stack : i.items){
					cons.get(stack.item);
				}
			}
		}
	}

	@Override
	public void setBars() {
		super.setBars();
		if (spinConfig != null) spinConfig.addBars(this);

		if (displayEfficiency && !hasAttribute) removeBar("efficiency");
	}

	@Override
	public void setStats() {
		super.setStats();
		if (spinConfig != null) spinConfig.addStats(stats);
		
		if (spinConfig != null && outputRotation > 0 && outputRotationForce > 0) {
			stats.add(SWStat.spinOutput, StatValues.number(outputRotation * 10f, SWStat.spinMinute));
			stats.add(SWStat.spinOutputForce, StatValues.number(outputRotationForce * 600f, SWStat.force));
		}

		if (!hasAttribute) stats.remove(baseEfficiency <= 0.0001f ? Stat.tiles : Stat.affinities);
	}

	public class SWGenericCrafterBuild extends AttributeCrafterBuild implements HasSpin {
		public SpinModule spin;

		@Override
		public void craft() {
			consume();

			if(outputItems != null){
				for(var output : outputItems){
					for(int i = 0; i < output.amount; i++){
						offload(output.item);
					}
				}
			}

			if(wasVisible){
				craftEffect.at(x, y, rotateCraftEffect ? rotdeg() : 0f);
			}
			progress %= 1f;

			craftSound.at(x, y, 1f, craftSoundVolume);
		}
		
		@Override
		public Building create(Block block, Team team) {
			if (spinConfig != null) spin = new SpinModule();
			return super.create(block, team);
		}

		@Override
		public void draw() {
			super.draw();

			if (((enableDrawStatus && consumers.length > 0) || (!hasConsumers && forceDrawStatus)) && Vars.renderer.drawStatus) drawStatus();
		}

		@Override public void drawSelect() {
			drawOverlay(x, y, rotation);
			if (spin != null) spinConfig.drawPlace(block, tileX(), tileY(), rotation, true);
		}

		@Override
		public void drawStatus() {
			if ((enableDrawStatus && consumers.length > 0) || forceDrawStatus) {
				float multiplier = size > 1 ? 1f : 0.64f;
				float brcx = x + size * 8f / 2f - 8f * multiplier / 2f;
				float brcy = y - size * 8f / 2f + 8f * multiplier / 2f;
				Draw.z(71f);
				Draw.color(Pal.gray);
				Fill.square(brcx, brcy, 2.5f * multiplier, 45f);
				Draw.color(status().color);
				Fill.square(brcx, brcy, 1.5f * multiplier, 45f);
				Draw.color();
			}
		}

		@Override
		public float efficiencyMultiplier() {
			float mul = 1f;
			if (consumerScaleEfficiency) for(Consume cons : nonOptionalConsumers) {
				mul *= cons.efficiencyMultiplier(this);
			}
			return (hasAttribute ? super.efficiencyMultiplier() : 1f) * mul;
		}

		@Override public float getForce() {
			if (spinConfig != null && spinConfig.hasStaticTorque) return outputRotationForce / getRatio();
			return (efficiency > 0 && outputRotation > 0 && outputRotationForce > 0) ? outputRotationForce * (forceScales ? efficiency : 1) * warmup / getRatio() : 0;
		}

		@Override
		public float getProgressIncrease(float base){
			return super.getProgressIncrease(base) / (scaleLiquidConsumption && efficiencyMultiplier() != 0 ? efficiencyMultiplier() : 1f);
		}

		@Override public float getTargetSpeed() {
			if (spinConfig != null && spinConfig.hasStaticTorque) return outputRotation * getRatio();
			return (efficiency > 0 && outputRotation > 0 && outputRotationForce > 0) ? outputRotation * (speedScales ? efficiency : 1) * warmup * getRatio() : 0;
		}
		
		@Override
		public void read(Reads read, byte revision) {
			super.read(read, revision);

			if (spinConfig != null) (spin == null ? new SpinModule() : spin).read(read);
		}

		@Override
		public SpinModule spin() {
			return spin;
		}
		@Override
		public SpinConfig spinConfig() {
			return spinConfig;
		}

		@Override
		public void onProximityUpdate() {
			super.onProximityUpdate();

			if (spin != null) new SpinGraph().mergeFlood(this);
		}
		
		@Override
		public void onProximityRemoved() {
			super.onProximityRemoved();
			
			if (spin != null) spinGraph().removeBuild(this);
		}

		@Override
		public void update() {
			timeScaleDuration -= Time.delta;
			if (timeScaleDuration <= 0f || !canOverdrive) timeScale = 1f;
			
			if (!Vars.headless && ambientSound != Sounds.none && shouldAmbientSound()) {
				Vars.control.sound.loop(ambientSound, this,ambientSoundVolume * ambientVolume(), ambientSoundPitch);
			}
			
			updateConsumption();
			if (enabled || !noUpdateDisabled) updateTile();
		}

		@Override
		public void write(Writes write) {
			super.write(write);
			
			if (spinConfig != null) spin.write(write);
		}
	}
}
