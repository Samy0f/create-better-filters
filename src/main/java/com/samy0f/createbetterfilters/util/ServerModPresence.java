package com.samy0f.createbetterfilters.util;

import java.util.function.BooleanSupplier;

/**
 * The check needs client-only classes such as {@code Minecraft}, and dedicated servers also load this
 * class. So the client sets the check at startup (in {@code Createbetterfilters.ClientModEvents}), and
 * this class does not import client code.
 */
public final class ServerModPresence {
    private static BooleanSupplier clientCheck = () -> true;

    private ServerModPresence() {}

    public static void setClientCheck(BooleanSupplier check) {
        clientCheck = check;
    }

    /** Always true on a dedicated server, because only the client sets a check. */
    public static boolean serverHasMod() {
        return clientCheck.getAsBoolean();
    }
}
