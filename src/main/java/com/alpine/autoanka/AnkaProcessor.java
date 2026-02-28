package com.alpine.autoanka;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.ClientPlayerEntity;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class AnkaProcessor {

    public enum State {
        IDLE,
        WAITING_FOR_FIND_RESULT
    }

    private static State currentState = State.IDLE;
    private static String currentNick = null;
    private static long lastCommandTime = 0;
    private static final long COMMAND_COOLDOWN = 600;

    private static final Pattern COPY_PATTERN = Pattern.compile(
        "\u0421\u043a\u043e\u043f\u0438\u0440\u043e\u0432\u0430\u043b \u043d\u0438\u043a (\\S+) \u0438 \u043a\u043b\u0438\u043a\u043d\u0443\u043b \u043f\u043e \u0441\u043b\u043e\u0442\u0443 \u0441 \u0447\u0438\u0442\u0435\u0440\u043e\u043c \u043d\u0430\u0445!"
    );

    private static final Pattern FIND_PATTERN = Pattern.compile(
        "\u0418\u0433\u0440\u043e\u043a (\\S+) \u043d\u0430\u0445\u043e\u0434\u0438\u0442\u0441\u044f \u043d\u0430 \u0441\u0435\u0440\u0432\u0435\u0440\u0435 (\\S+)"
    );

    private static final Pattern LANARCHY_PATTERN = Pattern.compile("lanarchy(\\d+)");
    private static final Pattern L2ANARCHY_PATTERN = Pattern.compile("l2anarchy(\\d+)");
    private static final Pattern ANARCHY_PATTERN = Pattern.compile("anarchy(\\d+)");

    public static void reset() {
        currentState = State.IDLE;
        currentNick = null;
    }

    public static boolean processMessage(String message) {
        if (!AutoAnkaClient.enabled) return false;

        String clean = message.replaceAll("\u00a7[0-9a-fk-or]", "").trim();

        Matcher copyMatcher = COPY_PATTERN.matcher(clean);
        if (copyMatcher.find()) {
            String nick = copyMatcher.group(1);
            currentNick = nick;
            currentState = State.WAITING_FOR_FIND_RESULT;
            sendCommand("/find " + nick);
            return false;
        }

        if (currentState == State.WAITING_FOR_FIND_RESULT && currentNick != null) {
            Matcher findMatcher = FIND_PATTERN.matcher(clean);
            if (findMatcher.find()) {
                String foundNick = findMatcher.group(1);
                String server = findMatcher.group(2).toLowerCase();

                if (!foundNick.equalsIgnoreCase(currentNick)) {
                    return false;
                }

                String joinCommand = buildJoinCommand(server);
                if (joinCommand != null) {
                    sendCommand(joinCommand);
                }

                currentState = State.IDLE;
                currentNick = null;
                return true;
            }
        }

        return false;
    }

    private static String buildJoinCommand(String server) {
        Matcher m;

        m = L2ANARCHY_PATTERN.matcher(server);
        if (m.matches()) {
            String num = m.group(1);
            return "/ln120 " + num;
        }

        m = LANARCHY_PATTERN.matcher(server);
        if (m.matches()) {
            String num = m.group(1);
            return "/ln " + num;
        }

        m = ANARCHY_PATTERN.matcher(server);
        if (m.matches()) {
            String num = m.group(1);
            return "/cn " + num;
        }

        return null;
    }

    private static void sendCommand(String command) {
        MinecraftClient client = MinecraftClient.getInstance();
        if (client == null) return;

        long now = System.currentTimeMillis();
        long delay = Math.max(0, COMMAND_COOLDOWN - (now - lastCommandTime));

        new Thread(() -> {
            try {
                if (delay > 0) Thread.sleep(delay);
            } catch (InterruptedException ignored) {}

            client.execute(() -> {
                ClientPlayerEntity player = client.player;
                if (player != null && client.getNetworkHandler() != null) {
                    String cmd = command.startsWith("/") ? command.substring(1) : command;
                    client.getNetworkHandler().sendCommand(cmd);
                    lastCommandTime = System.currentTimeMillis();
                }
            });
        }).start();
    }
}
