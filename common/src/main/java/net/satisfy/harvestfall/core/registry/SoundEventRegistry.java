package net.satisfy.harvestfall.core.registry;

import dev.architectury.registry.registries.DeferredRegister;
import dev.architectury.registry.registries.RegistrySupplier;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvent;
import net.satisfy.harvestfall.Harvestfall;

@SuppressWarnings("unused")
public class SoundEventRegistry {
    public static final DeferredRegister<SoundEvent> SOUND_EVENTS = DeferredRegister.create(Harvestfall.MOD_ID, Registries.SOUND_EVENT);

    public static final RegistrySupplier<SoundEvent> AMBIENT_HARVESTFALL_LOOP = create("ambient.harvestfall.loop");
    public static final RegistrySupplier<SoundEvent> MUSIC_HARVESTFALL = create("music.harvestfall");
    public static final RegistrySupplier<SoundEvent> MUSIC_BIG_CHEESE = create("music.big_cheese");
    public static final RegistrySupplier<SoundEvent> MUSIC_BIG_CHEESE_BASS = create("music.big_cheese_bass");
    public static final RegistrySupplier<SoundEvent> MUSIC_BIG_CHEESE_AFTERHOUR = create("music.big_cheese_afterhour");
    public static final RegistrySupplier<SoundEvent> MUSIC_MINE = create("music.mine");
    public static final RegistrySupplier<SoundEvent> SPEAKER_BASS = create("entity.speaker.bass");
    public static final RegistrySupplier<SoundEvent> HARVEST_BELL_RING_1 = create("block.harvest_bell.ring_1");
    public static final RegistrySupplier<SoundEvent> HARVEST_BELL_RING_2 = create("block.harvest_bell.ring_2");
    public static final RegistrySupplier<SoundEvent> WINDMILL_RUN = create("block.windmill_bearing.run");
    public static final RegistrySupplier<SoundEvent> WIND_VANE_CREAK = create("block.wind_vane.creak");
    public static final RegistrySupplier<SoundEvent> SHUTTER_CREAK = create("block.shutter.creak");
    public static final RegistrySupplier<SoundEvent> PAPER_STACK_BREAK = create("block.paper_stack.break");
    public static final RegistrySupplier<SoundEvent> WATER_PUMP_CRANK = create("block.water_pump.crank");
    public static final RegistrySupplier<SoundEvent> WATER_PIPE_SPRAY = create("block.pipe.spray");
    public static final RegistrySupplier<SoundEvent> CELLAR_DOOR_UNLOCK = create("block.cellar_door.unlock");
    public static final RegistrySupplier<SoundEvent> MAILBOX_OPEN = create("block.mailbox.open");
    public static final RegistrySupplier<SoundEvent> MAILBOX_CLOSE = create("block.mailbox.close");
    public static final RegistrySupplier<SoundEvent> MAILBOX_INSERT = create("block.mailbox.insert");
    public static final RegistrySupplier<SoundEvent> MAILBOX_TAKE = create("block.mailbox.take");
    public static final RegistrySupplier<SoundEvent> WARNING_LIGHT_ALARM = create("block.warning_light.alarm");
    public static final RegistrySupplier<SoundEvent> TRANSFORMER_BACKFIRE = create("block.transformer.backfire");
    public static final RegistrySupplier<SoundEvent> TRANSFORMER_RUN = create("block.transformer.run");
    public static final RegistrySupplier<SoundEvent> HAY_PILE_RUSTLE = create("block.hay_pile.rustle");
    public static final RegistrySupplier<SoundEvent> HARVESTER_AMBIENT = create("entity.harvester.ambient");
    public static final RegistrySupplier<SoundEvent> HARVESTER_HURT = create("entity.harvester.hurt");
    public static final RegistrySupplier<SoundEvent> HARVESTER_DEATH = create("entity.harvester.death");
    public static final RegistrySupplier<SoundEvent> HARVESTER_ATTACK = create("entity.harvester.attack");
    public static final RegistrySupplier<SoundEvent> HARVESTER_CRITICAL = create("entity.harvester.critical");
    public static final RegistrySupplier<SoundEvent> AMBIENT_DUST_STORM = create("ambient.dust_storm");
    public static final RegistrySupplier<SoundEvent> OUTLAW_LAUGH = create("entity.outlaw.laugh");
    public static final RegistrySupplier<SoundEvent> OUTLAW_STEALTH = create("entity.outlaw.stealth");
    public static final RegistrySupplier<SoundEvent> BIG_CHEESE_RAVE_STAB = create("entity.big_cheese.rave_stab");
    public static final RegistrySupplier<SoundEvent> BIG_CHEESE_RAVE_SPIN_DOWN = create("entity.big_cheese.rave_spin_down");
    public static final RegistrySupplier<SoundEvent> MUSIC_DISC_BASSAGEDDON = create("music_disc.bassageddon");
    public static final RegistrySupplier<SoundEvent> MUSIC_DISC_BAD_OMEN = create("music_disc.bad_omen");
    public static final RegistrySupplier<SoundEvent> TRUESIGHT_GOGGLES_EQUIP = create("item.truesight_goggles.equip");
    public static final RegistrySupplier<SoundEvent> WARD_BEACON_BROKEN = create("block.ward_beacon.broken");
    public static final RegistrySupplier<SoundEvent> WARD_BEACON_BEAM = create("block.ward_beacon.beam");

    private static RegistrySupplier<SoundEvent> create(String name) {
        ResourceLocation id = Harvestfall.identifier(name);
        return SOUND_EVENTS.register(id, () -> SoundEvent.createVariableRangeEvent(id));
    }

    public static void init() {
        SOUND_EVENTS.register();
    }
}
