package net.tlipinski.bitwig.controller;

import com.bitwig.extension.controller.ControllerExtension;
import com.bitwig.extension.controller.api.ControllerHost;
import com.bitwig.extension.controller.api.NoteInput;
import net.tlipinski.bitwig.controller.commands.*;
import net.tlipinski.bitwig.controller.commands.clips.*;
import net.tlipinski.bitwig.controller.commands.devices.*;
import net.tlipinski.bitwig.controller.commands.encoders.*;
import net.tlipinski.bitwig.controller.commands.mixer.*;
import net.tlipinski.bitwig.controller.commands.transport.*;
import net.tlipinski.bitwig.controller.observers.*;

import java.util.Arrays;
import java.util.List;

public class NovationImpulseExtension extends ControllerExtension {

    private Controller controller;

    protected NovationImpulseExtension(final NovationImpulseExtensionDefinition definition, final ControllerHost host) {
        super(definition, host);
    }

    @Override
    public void init() {
        final ControllerHost host = getHost();
        host.println(Version.info(host));

        MidiSend midiSend = new MidiSend(host);
        SysexSend sysexSend = new SysexSend(host);

        Preferences prefs = new Preferences(host, sysexSend);

        Tracks tracks = new Tracks(host);

        controller = new Controller(host, tracks, midiSend, sysexSend, prefs);
        new ClipLauncher(controller);

        FaderSoftTakeover faderSoftTakeover = new FaderSoftTakeover(controller);

        List<MidiCommand> midiCommands = Arrays.asList(
                new ClipStopCommand(controller),
                new ClipLauncherCommand(controller),
                new UndoCommand(controller),
                new RedoCommand(controller),
                new SceneUpCommand(controller),
                new SceneDownCommand(controller),
                new SceneLaunchCommand(controller),
                new FaderCursorCommand(controller, midiSend, sysexSend, faderSoftTakeover),
                new FaderCommand(controller, midiSend, sysexSend, faderSoftTakeover),
                new DataKnobCommand(controller),
                new ExpressionTargetCommand(controller),
                new DeviceOnOffCommand(controller, sysexSend),
                new MasterFaderToggleCommand(controller, faderSoftTakeover, sysexSend),
                new ClearAllMutesSolosCommand(controller, midiSend, sysexSend),
                new ButtonsModeCommand(controller, midiSend, sysexSend),
                new SingleMuteCommand(controller, midiSend, sysexSend),
                new SingleSoloCommand(controller, midiSend, sysexSend),
                new MuteCommand(controller, midiSend, sysexSend),
                new SoloCommand(controller, midiSend, sysexSend),
                new EncoderPluginCommand(controller, midiSend, sysexSend),
                new EncoderMixerCommand(controller, midiSend, sysexSend),
                new TrackBankUpCommand(controller, faderSoftTakeover),
                new TrackBankDownCommand(controller, faderSoftTakeover),
                new EncoderMixerPageUpCommand(controller, sysexSend),
                new EncoderMixerPageDownCommand(controller, sysexSend),
                new EncoderPageUpCommand(controller),
                new EncoderPageDownCommand(controller),
                new MetronomeCommand(controller),
                new SaveCommand(controller),
                new DeviceNavigateCommand(controller),
                new TransportRewindCommand(controller, host.createTransport()),
                new TransportForwardCommand(controller, host.createTransport()),
                new TransportStopCommand(host.createTransport()),
                new TransportPlayCommand(host.createTransport()),
                new PunchCommand(controller, host.createTransport(), sysexSend),
                new TransportArrangerLoopCommand(host.createTransport()),
                new TransportRecordCommand(host.createTransport()),
                new ShiftPressedCommand(controller),
                new ShiftReleasedCommand(controller),
                new NoOpCommand(),
                new TrackPreviousCommand(controller, sysexSend),
                new TrackNextCommand(controller, sysexSend),
                new EncoderPluginModeCommand(controller, midiSend, sysexSend),
                new EncoderMixerModeCommand(controller, midiSend, sysexSend)
        );

        new MuteObserver(controller, midiSend);
        new SoloObserver(controller, midiSend);
        new DeviceOnOffObserver(controller, midiSend);
        new ChannelCountObserver(controller, midiSend);
        new TransportLedObserver(host.createTransport(), midiSend);
        new EncoderBankIndexObserver(controller, sysexSend);
        new TrackBankIndexObserver(controller, sysexSend, faderSoftTakeover);

        host.getMidiInPort(0).setMidiCallback(new MidiCallback(host, prefs, midiCommands));
        host.getMidiInPort(1).setMidiCallback(new MidiCallback(host, prefs, midiCommands));

        host.getMidiInPort(0).setSysexCallback(new SysexCallback(host, controller, prefs));
        host.getMidiInPort(1).setSysexCallback(new SysexCallback(host, controller, prefs));

        createNoteInputs(host, 0, prefs);
        createNoteInputs(host, 1, prefs);

        sysexSend.initController();

        if (prefs.sendTemplateAtStartup()) {
            sysexSend.sendTemplate(new Template().toSysexString());
        }

        if (prefs.controlLabels()) {
            sysexSend.sendControlLabels(ControlLabels.FADERS, ControlLabels.BUTTONS, ControlLabels.KNOBS);
        }
    }

    @Override
    public void exit() {
        getHost().showPopupNotification("Novation Impulse " + controller.getModel().keys + " Exited");
    }

    @Override
    public void flush() {

    }

    private NoteInput createNoteInputs(ControllerHost host, int index, Preferences prefs) {
        String notePress = "90????";
        String noteRelease = "80????";
        String aftertouch = "D0????";
        String pitchWheel = "E0????";
        String sustainPedal = "B240??";
        String padNote = "99????";
        String padVelocity = "D9????";
        if (prefs.modExpressionTarget() < 0) {
            return host.getMidiInPort(index).createNoteInput("Impulse Keyboard",
                    notePress, noteRelease, aftertouch, pitchWheel, padNote,
                    padVelocity, "B201??", "B20B??", sustainPedal);
        }
        return host.getMidiInPort(index).createNoteInput("Impulse Keyboard",
                notePress, noteRelease, aftertouch, pitchWheel, padNote,
                padVelocity, sustainPedal);
    }

}
