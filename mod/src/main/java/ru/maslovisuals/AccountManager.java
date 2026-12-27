package ru.maslovisuals;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.session.Session;
import ru.maslovisuals.mixin.MinecraftClientAccessor;

import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.Random;
import java.util.UUID;

public class AccountManager {
    public static final List<String> ACCOUNTS = new ArrayList<>();
    private static final String[] PREFIXES = {"Maslo", "Olive", "Mint", "Fresh", "Pure", "Leaf"};
    private static final String[] SUFFIXES = {"Drop", "Glow", "Cube", "Dash", "Lite", "Wave"};
    private static final Random RNG = new Random();

    public static void ensureCurrentSaved() {
        MinecraftClient mc = MinecraftClient.getInstance();
        String current = mc.getSession().getUsername();
        if (!ACCOUNTS.contains(current)) {
            ACCOUNTS.add(0, current);
        }
    }

    public static String createRandomNick() {
        String nick = PREFIXES[RNG.nextInt(PREFIXES.length)]
            + SUFFIXES[RNG.nextInt(SUFFIXES.length)]
            + (10 + RNG.nextInt(90));
        return nick.length() > 16 ? nick.substring(0, 16) : nick;
    }

    public static void addAndSwitch(String rawNick) {
        String nick = rawNick == null ? "" : rawNick.trim();
        if (nick.isEmpty()) {
            return;
        }
        if (nick.length() > 16) {
            nick = nick.substring(0, 16);
        }
        if (!ACCOUNTS.contains(nick)) {
            ACCOUNTS.add(nick);
        }
        switchTo(nick);
    }

    public static void switchTo(String nick) {
        MinecraftClient mc = MinecraftClient.getInstance();
        UUID offlineUuid = UUID.nameUUIDFromBytes(
            ("OfflinePlayer:" + nick).getBytes(StandardCharsets.UTF_8)
        );
        Session newSession = new Session(
            nick,
            offlineUuid,
            "0",
            Optional.empty(),
            Optional.empty(),
            Session.AccountType.LEGACY
        );
        ((MinecraftClientAccessor) mc).maslovisuals$setSession(newSession);
    }
}
