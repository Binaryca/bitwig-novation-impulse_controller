package net.tlipinski.bitwig.controller;

import com.bitwig.extension.controller.api.ControllerHost;
import com.bitwig.extension.controller.api.SettableEnumValue;
import com.bitwig.extension.controller.api.Signal;

public class Preferences {

    public Preferences(ControllerHost host, SysexSend sysexSend) {
        SettableEnumValue debugLogging = host.getPreferences().getEnumSetting("Debug logging", "Debug", new String[]{"on", "off"}, "off");
        debugLogging.addValueObserver((String value) -> {
            this.debug = value.equals("on");
            host.println("Debug logging: " + value);
        });

        SettableEnumValue controlLabels = host.getPreferences().getEnumSetting("Control labels", "Display", new String[]{"on", "off"}, "off");
        this.controlLabels = "on".equals(controlLabels.get());
        controlLabels.addValueObserver((String value) -> {
            this.controlLabels = value.equals("on");
            host.println("Control labels: " + value);
            if (this.controlLabels) {
                sysexSend.sendControlLabels(ControlLabels.FADERS, ControlLabels.BUTTONS, ControlLabels.KNOBS);
            }
        });

        SettableEnumValue sendTemplateAtStartup = host.getPreferences().getEnumSetting("Send template at startup", "MIDI", new String[]{"on", "off"}, "on");
        this.sendTemplateAtStartup = !"off".equals(sendTemplateAtStartup.get());
        sendTemplateAtStartup.addValueObserver((String value) -> {
            this.sendTemplateAtStartup = value.equals("on");
            host.println("Send template at startup: " + value);
        });

        SettableEnumValue previewWhileTurning = host.getPreferences().getEnumSetting("Preview while turning", "Data knob", new String[]{"on", "off"}, "off");
        this.previewWhileTurning = "on".equals(previewWhileTurning.get());
        previewWhileTurning.addValueObserver((String value) -> {
            this.previewWhileTurning = value.equals("on");
            host.println("Preview while turning: " + value);
        });

        String[] expressionTargets = {
                "note input", "cursor parameter 1", "cursor parameter 2",
                "cursor parameter 3", "cursor parameter 4", "cursor parameter 5",
                "cursor parameter 6", "cursor parameter 7", "cursor parameter 8"
        };
        SettableEnumValue modExpressionTarget = host.getPreferences().getEnumSetting(
                "Mod/expression target", "Input", expressionTargets, "note input");
        this.modExpressionTarget = targetIndex(modExpressionTarget.get());
        modExpressionTarget.addValueObserver((String value) -> {
            this.modExpressionTarget = targetIndex(value);
            host.println("Mod/expression target: " + value
                    + " (restart the controller to apply NoteInput routing)");
        });

        Signal sendTemplate = host.getPreferences().getSignalSetting("Template", "MIDI", "Send template");
        sendTemplate.addSignalObserver(new SendTemplateCallback(host, sysexSend));
    }

    public boolean debug() {
        return debug;
    }

    public boolean controlLabels() {
        return controlLabels;
    }

    public boolean sendTemplateAtStartup() {
        return sendTemplateAtStartup;
    }

    public boolean previewWhileTurning() {
        return previewWhileTurning;
    }

    /** -1 = NoteInput, 0..7 = cursor remote-control parameter. */
    public int modExpressionTarget() {
        return modExpressionTarget;
    }

    static int targetIndex(String value) {
        if ("note input".equals(value)) {
            return -1;
        }
        if (value != null && value.startsWith("cursor parameter ")) {
            try {
                int index = Integer.parseInt(value.substring("cursor parameter ".length())) - 1;
                return index >= 0 && index < 8 ? index : -1;
            } catch (NumberFormatException ignored) {
                // Fall through to the safe NoteInput target.
            }
        }
        return -1;
    }

    private boolean debug = false;
    private boolean controlLabels = false;
    private boolean sendTemplateAtStartup = true;
    private boolean previewWhileTurning = false;
    private int modExpressionTarget = -1;
}
