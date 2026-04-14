package src;

import javax.sound.midi.*;
public class MusicPlayer {
    private Sequencer sequencer;
    public MusicPlayer() {
        try {
            sequencer = MidiSystem.getSequencer();
            sequencer.open();
            createMelody();
        } catch (Exception e) { System.err.println("MIDI 初始化失败"); }
    }
    private void createMelody() throws InvalidMidiDataException {
        Sequence seq = new Sequence(Sequence.PPQ, 24);
        Track track = seq.createTrack();
        ShortMessage inst = new ShortMessage(ShortMessage.PROGRAM_CHANGE, 0, 0, 0);
        track.add(new MidiEvent(inst, 0));
        int[] notes = {60,62,64,67,69,71,72,71,69,67,64,62,60,64,67,69};
        int[] durs = {24,24,24,24,24,24,48,24,24,24,24,24,24,24,48,48};
        long tick = 0;
        for (int i=0; i<notes.length; i++) {
            ShortMessage on = new ShortMessage(ShortMessage.NOTE_ON, 0, notes[i], 80);
            ShortMessage off = new ShortMessage(ShortMessage.NOTE_OFF, 0, notes[i], 0);
            track.add(new MidiEvent(on, tick));
            track.add(new MidiEvent(off, tick + durs[i]));
            tick += durs[i];
        }
        sequencer.setSequence(seq);
    }
    public void playLoop() {
        if (sequencer!=null && !sequencer.isRunning()) {
            sequencer.setLoopCount(Sequencer.LOOP_CONTINUOUSLY);
            sequencer.start();
        }
    }
    public void stop() { if (sequencer!=null && sequencer.isRunning()) sequencer.stop(); }
    public void close() { if (sequencer!=null) sequencer.close(); }
}