package net.tlipinski.bitwig.controller.commands;

import com.bitwig.extension.controller.api.RemoteControl;
import net.tlipinski.bitwig.controller.Controller;
import net.tlipinski.bitwig.controller.Midi;
import net.tlipinski.bitwig.controller.MidiCommand;

/**
 * Routes Mod Wheel (CC 1) and Expression (CC 11) to a selected cursor
 * remote-control parameter when the preference requests it. With the
 * default NoteInput target this command does not match, preserving the
 * original NoteInput routing.
 *
 * <p>The NoteInput routing is selected during extension initialization, so
 * changing the preference requires restarting the controller extension (or
 * Bitwig) to switch between NoteInput and parameter routing.</p>
 */
public class ExpressionTargetCommand implements MidiCommand {

    public ExpressionTargetCommand(Controller controller) {
        this.controller = controller;
        for (int i = 0; i < 8; i++) {
            RemoteControl parameter = controller.getTracks().getCursorRemoteControlsPage()
                    .getParameter(i);
            parameter.markInterested();
            parameter.exists().markInterested();
        }
    }

    @Override
    public boolean triggersWhen(int statusByte, int data1, int data2) {
        return controller.getPreferences().modExpressionTarget() >= 0
                && statusByte == Midi.CH1_CC
                && (data1 == MOD_WHEEL || data1 == EXPRESSION);
    }

    @Override
    public void handle(int data1, int data2) {
        int index = controller.getPreferences().modExpressionTarget();
        RemoteControl parameter = controller.getTracks().getCursorRemoteControlsPage()
                .getParameter(index);
        if (!parameter.exists().get()) {
            return;
        }
        parameter.set(data2, 127);
    }

    private static final int MOD_WHEEL = 1;
    private static final int EXPRESSION = 11;
    private final Controller controller;
}
