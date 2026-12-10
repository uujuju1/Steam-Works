package sw.entities.units;

import arc.func.*;
import arc.struct.*;
import mindustry.gen.*;

public class EntityMaps {
	public static ObjectIntMap<String> ids = new ObjectIntMap<>();

	public static void load() {
		registerEntity(CopterUnit.class, CopterUnit::new);
		registerUnit("sw-soar", CopterUnit::new);
		registerUnit("sw-volare", CopterUnit::new);
		registerUnit("sw-wisp", UnitEntity::create);
		registerUnit("sw-wisp", ElevationMoveUnit::create);
		registerUnit("sw-ballistra", TankUnit::create);
		registerEntity(LambdaUnit.class, LambdaUnit::new);
		registerUnit("sw-lambda", LambdaUnit::new);
		registerUnit("sw-rho", UnitEntity::create);
		registerUnit("sw-psi", CopterUnit::new);
		registerUnit("sw-courier", BuildingTetherPayloadUnit::create);
		// TODO custom entity, don't wanna have it be and instance of payloadc
		registerUnit("sw-phantom", BuildingTetherPayloadUnit::create);
		registerUnit("sw-ball-lightning", TimedKillUnit::create);
		registerUnit("sw-shade", UnitEntity::create);
		registerEntity(SWWeatherState.class, SWWeatherState::new);
	}

	public static <T extends Entityc> void registerEntity(Class<T> type, Prov<T> provider) {
		ids.put(type.getName(), EntityMapping.register(type.getName(), provider));
	}

	public static void registerUnit(String name, Prov<Unit> constructor) {
		EntityMapping.nameMap.put(name, constructor);
	}
}
