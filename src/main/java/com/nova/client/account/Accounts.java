package com.nova.client.account;

import com.nova.client.mixin.MinecraftAccessor;
import net.minecraft.client.Minecraft;
import net.minecraft.client.User;

import java.lang.reflect.Constructor;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

/** Saved nicknames and switching the in-game session (offline mode) without restarting the game. */
public final class Accounts {
    public static final List<String> NAMES = new ArrayList<>();

    private Accounts() {}

    public static String current() {
        return Minecraft.getInstance().getUser().getName();
    }

    public static boolean valid(String name) {
        return name != null && name.matches("[A-Za-z0-9_]{3,16}");
    }

    /** @return true on success. Works for offline-mode servers; takes effect on the next server join. */
    public static boolean switchTo(String name) {
        if (!valid(name)) return false;
        try {
            UUID uuid = UUID.nameUUIDFromBytes(("OfflinePlayer:" + name).getBytes(StandardCharsets.UTF_8));
            User user = create(name, uuid);
            if (user == null) return false;
            ((MinecraftAccessor) (Object) Minecraft.getInstance()).akuma$setUser(user);
            return true;
        } catch (Exception e) {
            return false;
        }
    }

    /** Builds a User through whichever constructor this game version has (found by parameter types). */
    private static User create(String name, UUID uuid) throws Exception {
        for (Constructor<?> c : User.class.getDeclaredConstructors()) {
            Class<?>[] pt = c.getParameterTypes();
            Object[] args = new Object[pt.length];
            int strings = 0;
            boolean ok = true;
            for (int i = 0; i < pt.length; i++) {
                if (pt[i] == String.class) {
                    args[i] = strings == 0 ? name : "0";
                    strings++;
                } else if (pt[i] == UUID.class) {
                    args[i] = uuid;
                } else if (pt[i] == Optional.class) {
                    args[i] = Optional.empty();
                } else if (pt[i].isEnum()) {
                    Object[] consts = pt[i].getEnumConstants();
                    Object pick = consts[0];
                    for (Object k : consts) if (k.toString().equalsIgnoreCase("LEGACY")) pick = k;
                    args[i] = pick;
                } else {
                    ok = false;
                    break;
                }
            }
            if (!ok) continue;
            c.setAccessible(true);
            return (User) c.newInstance(args);
        }
        return null;
    }
}
