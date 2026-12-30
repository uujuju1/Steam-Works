package sw.content;

import arc.*;
import arc.struct.*;
import mindustry.content.*;
import mindustry.ctype.*;
import mindustry.game.Objectives.*;
import mindustry.type.*;

import static arc.struct.Seq.*;
import static mindustry.content.TechTree.*;
import static sw.content.SWItems.*;
import static sw.content.SWLiquids.*;
import static sw.content.SWSectorPresets.*;
import static sw.content.SWUnitTypes.*;
import static sw.content.blocks.SWCrafting.*;
import static sw.content.blocks.SWDefense.*;
import static sw.content.blocks.SWDistribution.*;
import static sw.content.blocks.SWPower.*;
import static sw.content.blocks.SWProduction.*;
import static sw.content.blocks.SWStorage.*;
import static sw.content.blocks.SWTurrets.*;
import static sw.content.blocks.SWUnits.*;

@SuppressWarnings({"UnusedReturnValue", "CodeBlock2Expr"})
public class SWTechTree {
  public static void load() {
	  SWPlanets.wendi.techTree = nodeRoot("Steam Works", coreScaffold, () -> {
      // region crafting
      root("sw-crafting", engineSmelter, () -> {
        node(cokeOven, () -> {
          node(blastFurnace, with(new OnSector(caustics)), () -> {
            node(rte, with(new OnSector(hangingGardens)), () -> {});
          });
          node(burner, with(new OnSector(bubbles)), () -> {
            node(flareStack, with(new OnSector(flarePits)), () -> {});
            node(compressor, with(new Produce(slurry), new OnSector(hangingGardens)), () -> {});
          });
        });
        node(waterBallMill, with(new Produce(Liquids.water), new OnSector(abandonedMaze)), () -> {
          node(crusher, with(new OrObjective(new OnSector(caustics), new OnSector(bayOfEmbers))), () -> {});
          node(coolingTower, with(new OrObjective(
            new Research(burner),
            new Research(rte)
          )), () -> {
            node(oilBoiler, with(new OrObjective(new Research(infusingBellow), new Research(rig)), new OnSector(flarePits)), () -> {});
            node(infusingBellow, with(new Research(flareStack)), () -> {});
          });
        });
        node(constructionManifold, with(new OnSector(brokenCorridors)), () -> {
          node(deconstructionManifold);
        });
      });
      // endregion
      // region defense
      root("sw-defense", imber, with(new Produce(coke)), () -> {
        node(trebuchet, with(new OrObjective(new OnSector(cavern), new OnSector(liveStorm))), () -> {
          node(thermikos, () -> {
            node(rainfall, with(new SectorComplete(bubbles)), () -> {});
            node(blaze, with(new SectorComplete(hangingGardens)), () -> {});
            node(flurry, with(new NonUnlockable()), () -> {});
          });
        });
        node(push, with(new OnSector(liveStorm)), () -> node(anchor, with(new OnSector(flarePits)), () -> {}));
        node(ironWall, with(new OnSector(theDelta)), () -> {
          node(ironWallLarge);
          node(bloomWall, () -> node(bloomWallLarge));
          node(repairStation, with(new OnSector(liveStorm)), () -> {
            node(phantomStation, with(new SectorComplete(flarePits)), () -> {});
          });
        });
        node(lamparine, with(new OnSector(cavern)), () -> {});
      });
      // endregion
      // region distribution
      root("sw-distribution", mechanicalConveyor, () -> {
        node(mechanicalDistributor, () -> {
          node(mechanicalBridge, () -> {
            node(mechanicalUnloader, with(new Research(compactContainer)), () -> {});
          });
          node(mechanicalGate);
          node(mechanicalSorter);
        });
        node(suspensionConveyor, () -> {
          node(belt, with(new NonUnlockable(), new Research(combustionEngine)), () -> {});
        });
        node(courierPort, with(new OnSector(brokenCorridors)), () -> {
          node(mechanicalArm, () -> {
            node(mechanicalPayloadLoader);
            node(mechanicalPayloadUnloader);
          });
          node(mechanicalPayloadConveyor, with(new OnSector(caustics)), () -> {
            node(mechanicalPayloadRouter);
          });
        });
        node(mechanicalConduit, with(new Research(liquidCollector)), () -> {
          node(mechanicalConduitJunction, () -> node(mechanicalConduitTunnel));
          node(mechanicalConduitRouter);
          node(liquidDistributor, () -> node(liquidBasin));
        });
        node(compactContainer);
      });
      // endregion
      //region power
      root("sw-power", evaporator, () -> {
        node(handWheel);
        node(combustionEngine, with(new OrObjective(new OnSector(caustics), new OnSector(bayOfEmbers))), () -> {
          node(piston, with(
            new Produce(steam),
            new SectorComplete(bubbles)
          ), () -> node(crankshaft));
        });
        node(waterWheel, with(new OnSector(abandonedMaze)), () -> {
          node(turbineIntake, with(new OnSector(bayOfEmbers)), () -> node(turbineExhaust, ItemStack.empty, Seq.with(), () -> {}));
          node(convectionTurbine, with(new OnSector(bayOfEmbers)), () -> {});
        });
        node(wireShaft, () -> {
          node(wireShaftRouter, () -> {
            node(shaftGearbox);
            node(overheadBelt, () -> node(largeOverheadBelt));
          });
          node(clutch, with(new Research(combustionEngine)), () -> {
          });
          node(flywheel, () -> {});
          node(spring, with(new Research(mechanicalPayloadUnloader)), () -> {});
          node(shaftTransmission, Seq.with(new Research(mechanicalAssembler)), () -> node(adjustableGearTrain));
        });
      });
      //endregion
      // region production
      root("sw-production", mechanicalBore, () -> {
        node(hydraulicDrill, () -> {
          node(mechanicalFracker, () -> node(auger, () -> {
            node(quarry, with(new SectorComplete(hangingGardens)), () -> {});
          }));
          node(bagger, with(new SectorComplete(flarePits)), () -> {});
        });
        node(liquidCollector, () -> {
          node(artesianWell, with(new Produce(solvent)), () -> {
            node(sieve, with(new OnSector(caustics)), () -> {});
            node(atmosphericSiphon, with(new OnSector(bubbles)), () -> {
              node(rig);
              node(aerialFilter, with(new OnSector(flarePits)), () -> {});
            });
          });
          node(centrifugalCollector, with(new SectorComplete(caustics)), () -> {});
          node(pumpjack, with(new OnSector(abandonedMaze)), () -> {
            node(castingOutlet, with(new Research(liquidBasin)), () -> {});
          });
        });
      });
      // endregion
      // region resources
      rootProduce("sw-resources", verdigris, () -> {
        nodeProduce(Items.graphite, () -> {
          nodeProduce(coke, () -> {});
        });
        nodeProduce(iron, () -> {
          nodeProduce(aluminium, () -> {});
          nodeProduce(Items.sand, () -> {
            nodeProduce(Items.silicon, () -> {});
          });
          nodeProduce(bloom, () -> {
            nodeProduce(Items.thorium, () -> {
              nodeProduce(Items.lead, () -> nodeProduce(compound, () -> {}));
            });
          });
        });
        nodeProduce(solvent, () -> {
          nodeProduce(Liquids.water, () -> {
            nodeProduce(steam, () -> {});
            nodeProduce(Liquids.ozone, () -> {});
            nodeProduce(Liquids.hydrogen, () -> {});
          });
          nodeProduce(Liquids.slag, () -> {
            nodeProduce(Liquids.oil, () -> {});
            nodeProduce(gas, () -> nodeProduce(slurry, () -> {}));
          });
        });
      });
      // endregion
      // region sectors
      root("sw-sectors", crevasse, () -> {
        node(theDelta, () -> {
          node(abandonedMaze, () -> {
            node(cavern, with(new Research(coreMole)), () -> {
              node(hangingGardens, with(new Research(rig), new Research(oilBoiler), new Produce(Items.thorium)), () -> {});
            });
          });
          node(liveStorm, with(new Produce(aluminium)), () -> {});
          node(brokenCorridors, with(new Produce(aluminium), new Research(trebuchet)), () -> {
            node(caustics, () -> {
              node(bubbles, with(new Research(centrifugalCollector)), () -> {});
              node(flarePits, with(new Research(rainfall)), () -> {

              });
            });
            node(bayOfEmbers, with(new SectorComplete(caustics)), () -> {});
          });
        });
      });
      // endregion
      //region units
      root("sw-units", mechanicalAssembler, with(new OnSector(theDelta)), () -> {
        node(assemblyOutpost, () -> {
          node(ballistra, with(new SectorComplete(caustics)), () -> {});
          node(volare, with(new OnSector(caustics)), () -> {});
        });
				node(soar, () -> node(wisp, with(new SectorComplete(cavern)), () -> {}));
        node(assemblerArm, with(new NonUnlockable()), () -> {});
      });
      //endregion
		  node(coreMole, with(new OnSector(abandonedMaze)), () -> {
        node(coreBunker, with(new SectorComplete(bayOfEmbers)), () -> {});
      });
    });
  }

  public static TechNode root(String name, UnlockableContent content, Runnable children) {
    TechNode root = node(content, children);
    root.name = name;
    return root;
  }
  public static TechNode root(String name, UnlockableContent content, Seq<Objective> objectives, Runnable children) {
    TechNode root = node(content, objectives, children);
    root.name = name;
    return root;
  }
  public static TechNode rootProduce(String name, UnlockableContent content, Runnable children) {
    TechNode root = nodeProduce(content, children);
    root.name = name;
    return root;
  }

  public static class NonUnlockable implements Objective {
    @Override public boolean complete() {
      return false;
    }

    @Override
    public String display() {
      return Core.bundle.get("requirement.sw-non-unlockable");
    }
  }
  public static class OrObjective implements Objective {
    public Objective one, another;

    public OrObjective(Objective one, Objective another) {
      this.one = one;
      this.another = another;
    }

    @Override
    public boolean complete() {
      return one.complete() || another.complete();
    }

    @Override
    public String display() {
      return Core.bundle.format("requirement.sw-or-objective", one.display(), another.display());
    }
  }
}
