package srmast3r.waterVisionPaper;

import io.netty.buffer.ByteBuf;
import io.netty.buffer.Unpooled;
import org.bukkit.Bukkit;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.command.TabCompleter;
import org.bukkit.entity.Player;
import org.bukkit.plugin.Plugin;

import java.nio.charset.StandardCharsets;
import java.util.*;

public class VideoPaperCommand implements CommandExecutor, TabCompleter {
    private final Plugin plugin;

    public VideoPaperCommand(Plugin plugin) {
        this.plugin = plugin;
        plugin.getServer().getMessenger().registerOutgoingPluginChannel(plugin, "watervision:video_command_execution");
    }

    private void writeVarInt(ByteBuf buf, int value) {
        while ((value & 0xFFFFFF80) != 0L) {
            buf.writeByte(value & 0x7F | 0x80);
            value >>>= 7;
        }
        buf.writeByte(value);
    }

    private void writeUtf(ByteBuf buf, String string) {
        byte[] bytes = string.getBytes(StandardCharsets.UTF_8);
        writeVarInt(buf, bytes.length);
        buf.writeBytes(bytes);
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (args.length < 2) {
            sender.sendMessage("§cUso: /videopaper <@a|@p|nick> <url> [volume] [speed] [stretch] [gameFade] [videoFade] [controls] [exit] [globalvolume]");
            return true;
        }

        // === Selector de jugadores ===
        String selector = args[0];
        Collection<? extends Player> targets = resolveTargets(sender, selector);
        if (targets.isEmpty()) {
            sender.sendMessage("§cNo se encontraron jugadores para el selector: " + selector);
            return true;
        }

        // === Argumentos del video ===
        String url = args[1];
        int volume = args.length > 2 ? parseIntOrDefault(args[2], 100) : 100;
        float speed = args.length > 3 ? parseFloatOrDefault(args[3], 1.0f) : 1.0f;
        boolean stretch = args.length > 4 ? parseBooleanOrDefault(args[4], false) : false;
        float gameFade = args.length > 5 ? parseFloatOrDefault(args[5], 20f) : 20f;
        float videoFade = args.length > 6 ? parseFloatOrDefault(args[6], 20f) : 20f;
        boolean controls = args.length > 7 ? parseBooleanOrDefault(args[7], true) : true;
        boolean exit = args.length > 8 ? parseBooleanOrDefault(args[8], true) : true;
        int globalvolume = args.length > 9 ? parseIntOrDefault(args[9], -1) : -1;

        for (Player player : targets) {
            ByteBuf buf = Unpooled.buffer();
            writeUtf(buf, url);
            buf.writeInt(volume);
            buf.writeFloat(speed);
            buf.writeBoolean(stretch);
            buf.writeFloat(gameFade);
            buf.writeFloat(videoFade);
            buf.writeBoolean(controls);
            buf.writeBoolean(exit);
            buf.writeInt(globalvolume);

            byte[] bytes = new byte[buf.readableBytes()];
            buf.readBytes(bytes);

            player.sendPluginMessage(plugin, "watervision:video_command_execution", bytes);
        }

        sender.sendMessage("§aVideo enviado a §f" + targets.size() + " §ajugador(es) con url: " + url +
                (globalvolume >= 0 ? " §7(globalvolume=" + globalvolume + ")" : ""));
        return true;
    }

    // === TAB COMPLETER ===
    @Override
    public List<String> onTabComplete(CommandSender sender, Command command, String alias, String[] args) {
        if (args.length == 1) {
            List<String> completions = new ArrayList<>(List.of("@a", "@p"));
            Bukkit.getOnlinePlayers().forEach(p -> completions.add(p.getName()));
            return filter(completions, args[0]);
        }
        if (args.length == 3) return List.of("100"); // volumen sugerido
        if (args.length == 4) return List.of("1.0"); // velocidad sugerida
        if (args.length == 5) return List.of("true", "false"); // stretch
        if (args.length == 6) return List.of("20"); // gameFade
        if (args.length == 7) return List.of("20"); // videoFade
        if (args.length == 8) return List.of("true", "false"); // controls
        if (args.length == 9) return List.of("true", "false"); // exit
        if (args.length == 10) return List.of("0", "50", "100"); // globalvolume
        return Collections.emptyList();
    }

    private List<String> filter(Collection<String> base, String arg) {
        String lower = arg.toLowerCase();
        List<String> result = new ArrayList<>();
        for (String s : base) {
            if (s.toLowerCase().startsWith(lower)) {
                result.add(s);
            }
        }
        return result;
    }

    private Collection<? extends Player> resolveTargets(CommandSender sender, String selector) {
        if (selector.equalsIgnoreCase("@a")) {
            return Bukkit.getOnlinePlayers();
        }
        if (selector.equalsIgnoreCase("@p")) {
            if (sender instanceof Player p) {
                return Collections.singleton(p);
            } else if (!Bukkit.getOnlinePlayers().isEmpty()) {
                return Collections.singleton(Bukkit.getOnlinePlayers().iterator().next());
            } else {
                return Collections.emptyList();
            }

            
        }
        Player target = Bukkit.getPlayer(selector);
        return target != null ? Collections.singleton(target) : Collections.emptyList();
    }

    private int parseIntOrDefault(String input, int def) {
        try {
            return Integer.parseInt(input);
        } catch (NumberFormatException e) {
            return def;
        }
    }

    private float parseFloatOrDefault(String input, float def) {
        try {
            return Float.parseFloat(input);
        } catch (NumberFormatException e) {
            return def;
        }
    }

    private boolean parseBooleanOrDefault(String input, boolean def) {
        try {
            return Boolean.parseBoolean(input);
        } catch (Exception e) {
            return def;
        }
    }
}
