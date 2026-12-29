package net.satisfy.harvestfall.core.ward;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;

import java.util.Locale;

public final class WardCode {
    public static final int LENGTH = 6;
    private static final long SALT = 0x48415256L;

    private WardCode() {
    }

    public static String of(ServerLevel level) {
        RandomSource random = RandomSource.create(level.getSeed() ^ SALT);
        return String.format(Locale.ROOT, "%06d", random.nextInt(1_000_000));
    }

    public static boolean matches(ServerLevel level, String code) {
        return of(level).equals(code);
    }
}
