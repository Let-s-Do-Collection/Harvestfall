# Harvestfall-Biomgenerierung

Das Harvestfall-Biom wird **nicht** über die normalen Klimaparameter der Overworld eingetragen,
sondern nachträglich in fertige Welten „hineingestanzt“. Dieser Ordner und `mixin/worldgen/`
enthalten alles, was dafür nötig ist. Der Code ist bewusst ungewöhnlich, hier steht warum.

## Warum nicht der normale Weg?

Ein Biom über `MultiNoiseBiomeSourceParameterList` (bzw. TerraBlender o. Ä.) einzutragen liefert
nur „Klima-Flecken“: Das Biom taucht dort auf, wo Temperatur/Feuchte/Kontinentalität passen –
zerrissen, beliebig groß, an Küsten, an Bergen. Harvestfall braucht dagegen:

- **eine zusammenhängende, runde Region** (ca. 320–480 Blöcke Radius) mit weichem Rand,
- **flaches, höhlenfreies Terrain** an der Oberfläche (Felder, Straßen, Farmen),
- **kein Wasser** aus Aquiferen innerhalb der Region,
- **Straßen**, die nach der Oberfläche über Chunk-Grenzen hinweg gelegt werden,
- und das ohne Abhängigkeit zu TerraBlender, identisch auf Fabric und NeoForge.

Das geht mit Datapack-Mitteln nicht, deshalb greifen Mixins an vier Stellen der Generierung ein.

## Ablauf

1. **Wo liegen Regionen?** – `HarvestfallRegions`
   Die Welt wird in Zellen zu 2048 × 2048 Blöcken geteilt. Pro Zelle wird deterministisch aus dem
   Seed entschieden, ob (70 %) und wo eine Region liegt. Ein Kandidat wird nur akzeptiert, wenn das
   *originale* Vanilla-Biom an Mittelpunkt und mind. 5 von 8 Messpunkten Plains/Savanna ist und
   in drei Ringen um die Region kein Ozean, Strand, Sumpf oder Dschungel liegt.
   Ergebnis wird pro Zelle gecacht. `edgeDistance` / `influence` / `terrainInfluence` liefern für
   jede Blockposition, wie tief sie in einer Region liegt.

2. **Welche Welt ist die Overworld? Woher kennt die Region das Vanilla-Biom?** – `mixin/worldgen/ChunkMapMixin`
   Das ist die **einzige** Stelle, die entscheidet, was die echte Overworld ist (`level.dimension()`).
   Für sie wird der Noise-Router umgehüllt (`HarvestfallRegionRouter`) und der Biome-Source markiert
   (`HarvestfallRegionSource`). Die anderen Mixins prüfen nur diese Markierungen pro Objekt, keine
   eigenen Heuristiken. Ausnahme: `collectPossibleBiomes` läuft schon im `ChunkMap`-Konstruktor
   (`createState`), bevor markiert wird, und rät deshalb weiterhin „sieht aus wie Overworld“.
   Die Platzierung muss das Biom *ohne* Harvestfall abfragen können. Beim Erzeugen des
   Overworld-`ChunkMap` steht der fertige `BiomeSource` + `Climate.Sampler` zur Verfügung; daraus wird
   eine `BiomeProbe` gebaut. Sie ruft `getNoiseBiome(TargetPoint)` auf – diese Überladung wird von
   unserem Biom-Mixin **nicht** verändert, dadurch entsteht keine Rekursion.

3. **Biom ersetzen** – `mixin/worldgen/MultiNoiseBiomeSourceMixin`
   Hängt sich an `getNoiseBiome(x, y, z, sampler)` (das ist die Methode, die Chunks und
   `/locate` benutzen) und ersetzt das Ergebnis innerhalb einer Region durch Harvestfall.
   Ausnahmen, die bewusst erhalten bleiben:
   - **Höhlenbiome** (Lush/Dripstone/Deep Dark, `c:is_cave`) bleiben unterhalb der Oberfläche
     erhalten. Im Übergangsbereich werden sie an der Oberfläche durch das Biom darüber ersetzt,
     damit keine Höhlenbiome durch das abgeflachte Terrain an die Luft kommen.
   - **Flüsse** am Regionsrand werden durch das nächste Land-Biom ersetzt (Ufer), weil das
     abgeflachte Terrain den Flusslauf abschneidet.
   - **Ozeane** nah am Rand bleiben Ozean.
   Außerdem wird Harvestfall in `collectPossibleBiomes` ergänzt, sonst kennen Features, Mobs und
   `/locate` das Biom nicht.

4. **Welches Holder-Objekt?** – `mixin/worldgen/MultiNoiseBiomeSourceParameterListMixin`
   Der `BiomeSource` hat keinen Registry-Zugriff. Die Overworld-Parameterliste bekommt beim
   Dekodieren aber den `HolderGetter<Biome>` der aktuellen Welt – den merken wir uns und holen
   daraus den Harvestfall-Holder (`HarvestfallBiomeSource`). Fallback ist der statische Holder,
   den `Harvestfall#init` beim Serverstart setzt.

5. **Terrain flach machen** – `mixin/worldgen/RandomStateMixin`, `HarvestfallTerrain`, `HarvestfallDryRegions`
   Der `NoiseRouter` der Overworld wird beim Erstellen von `RandomState` umhüllt:
   - `HarvestfallTerrain` blendet `finalDensity` / `initialDensityWithoutJaggedness` in Regionen
     auf eine flache Oberfläche um `BASE_HEIGHT` und füllt die obersten Blöcke höhlenfrei.
     Außerhalb (`terrainInfluence == 0`) wird die Originaldichte unverändert durchgereicht.
   - `HarvestfallDryRegions` drückt `fluidLevelFloodedness` in Regionen auf −1, damit Aquifere
     dort kein Wasser an die Oberfläche bringen.
   Nur für die echte Overworld, ausgelöst von `ChunkMapMixin`.

6. **Straßen & Felder** – `mixin/worldgen/NoiseBasedChunkGeneratorMixin`, `surface/*`
   Nach `buildSurface` legt `HarvestfallRoads` Straßen, Felder und Wegränder.
   `HarvestfallRoadLayer` ist ein reines Positions-Rauschen (nur Seed + x/z), deshalb passen die
   Straßen ohne Nachbar-Chunks zusammen.

## Bekannte Einschränkungen

- `HarvestfallRegions` ist **global/statisch** (Seed, Probe, Cache). Das funktioniert für genau
  eine Overworld pro Server. Eine zweite Dimension mit Overworld-Parametern würde die Regionen
  der Overworld mitbenutzen.
- Regionen sind selten, wenn der Seed wenig Plains/Savanna ohne Küste hat. Stellschrauben:
  `CELL_SIZE`, `REGION_CHANCE`, `PROBE_MATCHES`, `COAST_RINGS`.
- Mixin-Ziele sind Vanilla-Internas (Methodensignaturen von `MultiNoiseBiomeSource`, Felder von
  `NoiseRouter`). Bei MC-Updates zuerst hier prüfen.
