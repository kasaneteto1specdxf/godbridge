package com.godbridge;

import java.util.Map;
import net.minecraft.command.CommandBase;
import net.minecraft.command.CommandException;
import net.minecraft.command.ICommandSender;
import net.minecraftforge.common.config.Property;

/** Client command: /gb, /gb reload, /gb <setting> <value>. */
final class GodBridgeCommand extends CommandBase {
    private final GodBridgeConfig cfg;

    GodBridgeCommand(GodBridgeConfig cfg) {
        this.cfg = cfg;
    }

    @Override
    public String getCommandName() {
        return "gb";
    }

    @Override
    public String getCommandUsage(ICommandSender sender) {
        return "/gb [reload | <setting> <value>]";
    }

    @Override
    public boolean canCommandSenderUseCommand(ICommandSender sender) {
        return true;
    }

    @Override
    public void processCommand(ICommandSender sender, String[] args) throws CommandException {
        if (args.length == 2 && cfg.set(args[0], args[1])) {
            GodBridgeController.say("Saved " + args[0]);
        } else if (args.length == 1 && args[0].equalsIgnoreCase("reload")) {
            cfg.file.load();
            cfg.read();
            GodBridgeController.say("Config reloaded");
        } else {
            GodBridgeController.say(getCommandUsage(sender));
            for (Map.Entry<String, Property> e : cfg.file.getCategory("general").getValues().entrySet()) {
                GodBridgeController.say(e.getKey() + " = " + e.getValue().getString());
            }
        }
    }
}
